package com.simats.smartcart.network

import com.simats.smartcart.data.Product
import com.simats.smartcart.data.ProductCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

data class AiParsedFilters(
    val category: String? = null,
    val brand: String? = null,
    val minPrice: Int? = null,
    val maxPrice: Int? = null,
    val keywords: List<String> = emptyList(),
    val preferences: List<String> = emptyList(),
    val summary: String? = null
)

data class AiBackendSearchResponse(
    val success: Boolean,
    val aiSource: String,
    val fallbackReason: String?,
    val cached: Boolean,
    val parsedFilters: AiParsedFilters?,
    val products: List<Product>
)

/**
 * Server-proxied AI client. Communicates strictly with SmartCart PHP backend (`ai/` endpoints).
 * Never stores or transmits any Gemini API key on Android.
 */
object AiNetworkClient {

    suspend fun searchProducts(
        query: String,
        category: String? = null,
        maxPrice: Int? = null,
        sortBy: String = "match"
    ): AiBackendSearchResponse? = withContext(Dispatchers.IO) {
        val cleanQuery = query.trim()
        val hasCategory = !category.isNullOrBlank() && !category.equals("All", ignoreCase = true)
        val hasBudget = maxPrice != null && maxPrice > 0
        if (cleanQuery.isBlank() && !hasCategory && !hasBudget) {
            return@withContext null
        }

        val payload = JSONObject().apply {
            put("query", cleanQuery)
            if (hasCategory) put("category", category)
            if (hasBudget) put("max_price", maxPrice)
            put("sort_by", sortBy)
        }

        val candidates = (listOf(AuthNetworkClient.getActiveUrl()) + AuthNetworkClient.CANDIDATE_URLS).distinct()
        for (baseUrl in candidates) {
            var conn: HttpURLConnection? = null
            try {
                val url = URL("${baseUrl.trimEnd('/')}/ai/search.php")
                conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 4000
                    readTimeout = 7000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                    setRequestProperty("Accept", "application/json")
                }

                OutputStreamWriter(conn.outputStream, "UTF-8").use { writer ->
                    writer.write(payload.toString())
                    writer.flush()
                }

                if (conn.responseCode in 200..299) {
                    val body = BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
                    val parsed = parseSearchResponseJson(body)
                    if (parsed != null && parsed.success) {
                        return@withContext parsed
                    }
                }
            } catch (_: Exception) {
                // Try next backend host candidate
            } finally {
                conn?.disconnect()
            }
        }
        return@withContext null
    }

    fun parseSearchResponseJson(jsonText: String): AiBackendSearchResponse? {
        return try {
            val json = JSONObject(jsonText)
            val ok = json.optBoolean("success", false) || json.optString("status") == "success"
            if (!ok) return null

            val filtersObj = json.optJSONObject("parsed_filters")
            val parsedFilters = if (filtersObj != null) {
                val keywordsList = mutableListOf<String>()
                filtersObj.optJSONArray("keywords")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val v = arr.optString(i, "").trim()
                        if (v.isNotBlank()) keywordsList.add(v)
                    }
                }
                val prefsList = mutableListOf<String>()
                filtersObj.optJSONArray("preferences")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val v = arr.optString(i, "").trim()
                        if (v.isNotBlank()) prefsList.add(v)
                    }
                }
                AiParsedFilters(
                    category = filtersObj.optString("category", "").ifBlank { null }?.takeIf { !filtersObj.isNull("category") },
                    brand = filtersObj.optString("brand", "").ifBlank { null }?.takeIf { !filtersObj.isNull("brand") },
                    minPrice = if (!filtersObj.isNull("min_price") && filtersObj.optInt("min_price", 0) > 0) filtersObj.optInt("min_price") else null,
                    maxPrice = if (!filtersObj.isNull("max_price") && filtersObj.optInt("max_price", 0) > 0) filtersObj.optInt("max_price") else null,
                    keywords = keywordsList,
                    preferences = prefsList,
                    summary = filtersObj.optString("summary", "").ifBlank { null }?.takeIf { !filtersObj.isNull("summary") }
                )
            } else null

            val products = mutableListOf<Product>()
            json.optJSONArray("products")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val mapped = ProductCatalog.fromBackendJson(obj) ?: continue
                    products.add(mapped)
                }
            }

            AiBackendSearchResponse(
                success = true,
                aiSource = json.optString("ai_source", "fallback").ifBlank { "fallback" },
                fallbackReason = if (json.isNull("fallback_reason")) null else json.optString("fallback_reason", "").ifBlank { null },
                cached = json.optBoolean("cached", false),
                parsedFilters = parsedFilters,
                products = products
            )
        } catch (_: Exception) {
            null
        }
    }
}
