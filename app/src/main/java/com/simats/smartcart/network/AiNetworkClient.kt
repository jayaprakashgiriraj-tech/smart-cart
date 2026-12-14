package com.simats.smartcart.network

import android.net.Uri
import com.simats.smartcart.data.Product
import com.simats.smartcart.data.ProductCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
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

data class AiStoredPlatformPrice(
    val available: Boolean,
    val priceFormatted: String,
    val isStale: Boolean,
    val dataSource: String,
    val productUrl: String? = null,
    val lastSyncedAt: String? = null,
    val inStock: Boolean = true
)

data class AiProductStorePrices(
    val amazon: AiStoredPlatformPrice? = null,
    val flipkart: AiStoredPlatformPrice? = null
)

data class AiBackendSearchResponse(
    val success: Boolean,
    val aiSource: String,
    val fallbackReason: String?,
    val cached: Boolean,
    val parsedFilters: AiParsedFilters?,
    val products: List<Product>,
    val page: Int = 1,
    val pageSize: Int = 25,
    val totalCount: Int = products.size,
    val totalPages: Int = if (products.isEmpty()) 0 else 1,
    val hasMore: Boolean = false,
    val nextPage: Int? = null,
    val storePricesByProductId: Map<String, AiProductStorePrices> = emptyMap()
)

data class AiStarBreakdownItem(
    val star: Int,
    val count: Int,
    val progress: Float
)

data class AiReviewAnalysisResult(
    val success: Boolean,
    val reviewsAvailable: Boolean,
    val aiSource: String,
    val datasetLabel: String,
    val sampleReviewsCount: Int,
    val positivePercent: Int,
    val neutralPercent: Int,
    val criticalPercent: Int,
    val aiSummary: String,
    val pros: List<String>,
    val cons: List<String>,
    val verdict: String,
    val starBreakdown: List<AiStarBreakdownItem> = emptyList()
)

data class AiWhyThisFitsResult(
    val success: Boolean,
    val aiSource: String,
    val headline: String,
    val budgetFit: String,
    val useCaseFit: String,
    val routineFit: String,
    val verdict: String,
    val pros: List<String>,
    val cons: List<String>
)

data class AiCompareResult(
    val success: Boolean,
    val aiSource: String,
    val aiSummary: String,
    val p1Advantages: List<String>,
    val p2Advantages: List<String>,
    val buyerRecommendation: String,
    val p1Amazon: AiStoredPlatformPrice?,
    val p1Flipkart: AiStoredPlatformPrice?,
    val p2Amazon: AiStoredPlatformPrice?,
    val p2Flipkart: AiStoredPlatformPrice?
)

data class AiChatTurn(
    val role: String,
    val text: String
)

data class AiChatResponse(
    val success: Boolean,
    val aiSource: String,
    val fallbackReason: String?,
    val reply: String,
    val intent: String,
    val products: List<Product>
)

data class AiInsightItem(
    val title: String,
    val summary: String,
    val tag: String,
    val productId: String? = null
)

data class AiInsightsResponse(
    val success: Boolean,
    val aiSource: String,
    val generatedAt: String,
    val totalProducts: Int,
    val insights: List<AiInsightItem>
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
        sortBy: String = "match",
        page: Int = 1,
        pageSize: Int = 25,
        reuseFilters: AiParsedFilters? = null
    ): AiBackendSearchResponse? = withContext(Dispatchers.IO) {
        val cleanQuery = query.trim()
        val hasCategory = !category.isNullOrBlank() && !category.equals("All", ignoreCase = true)
        val hasBudget = maxPrice != null && maxPrice > 0
        if (cleanQuery.isBlank() && reuseFilters == null && !hasCategory && !hasBudget) {
            return@withContext null
        }

        val payload = JSONObject().apply {
            put("query", cleanQuery)
            if (hasCategory) put("category", category)
            if (hasBudget) put("max_price", maxPrice)
            put("sort_by", sortBy)
            put("page", page.coerceAtLeast(1))
            put("page_size", pageSize.coerceIn(1, 100))
            if (reuseFilters != null) {
                put("filters", JSONObject().apply {
                    if (!reuseFilters.category.isNullOrBlank()) put("category", reuseFilters.category)
                    if (!reuseFilters.brand.isNullOrBlank()) put("brand", reuseFilters.brand)
                    if (reuseFilters.minPrice != null && reuseFilters.minPrice > 0) put("min_price", reuseFilters.minPrice)
                    if (reuseFilters.maxPrice != null && reuseFilters.maxPrice > 0) put("max_price", reuseFilters.maxPrice)
                    put("keywords", JSONArray(reuseFilters.keywords))
                    put("preferences", JSONArray(reuseFilters.preferences))
                    if (!reuseFilters.summary.isNullOrBlank()) put("summary", reuseFilters.summary)
                })
            }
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
                    if (url.host.contains("ngrok", ignoreCase = true)) {
                        setRequestProperty("ngrok-skip-browser-warning", "true")
                    }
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
            parseSearchResponseJsonObject(JSONObject(jsonText))
        } catch (_: Exception) {
            null
        }
    }

    fun parseSearchResponseJsonObject(json: JSONObject): AiBackendSearchResponse? {
        return try {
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
            val storePricesMap = mutableMapOf<String, AiProductStorePrices>()
            json.optJSONArray("products")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val mapped = ProductCatalog.fromBackendJson(obj) ?: continue
                    products.add(mapped)

                    val spObj = obj.optJSONObject("store_prices")
                    if (spObj != null) {
                        val parseStore: (String) -> AiStoredPlatformPrice? = { key ->
                            spObj.optJSONObject(key)?.let { s ->
                                AiStoredPlatformPrice(
                                    available = s.optBoolean("available", false),
                                    priceFormatted = s.optString("price_formatted", "Unavailable"),
                                    isStale = s.optBoolean("is_stale", false),
                                    dataSource = s.optString("data_source", "unavailable"),
                                    productUrl = if (s.isNull("product_url")) null else s.optString("product_url", "").ifBlank { null },
                                    lastSyncedAt = if (s.isNull("last_synced_at")) null else s.optString("last_synced_at", "").ifBlank { null },
                                    inStock = s.optBoolean("in_stock", true)
                                )
                            }
                        }
                        storePricesMap[mapped.id] = AiProductStorePrices(
                            amazon = parseStore("amazon"),
                            flipkart = parseStore("flipkart")
                        )
                    }
                }
            }

            val parsedPage = json.optInt("page", 1).coerceAtLeast(1)
            val parsedPageSize = json.optInt("page_size", 25).coerceIn(1, 100)
            val parsedTotalCount = json.optInt("total_count", products.size).coerceAtLeast(products.size)
            val parsedTotalPages = json.optInt("total_pages", if (parsedTotalCount == 0) 0 else 1)
            val parsedHasMore = json.optBoolean("has_more", false)
            val parsedNextPage = if (json.has("next_page") && !json.isNull("next_page")) json.optInt("next_page") else null

            AiBackendSearchResponse(
                success = true,
                aiSource = json.optString("ai_source", "fallback").ifBlank { "fallback" },
                fallbackReason = if (json.isNull("fallback_reason")) null else json.optString("fallback_reason", "").ifBlank { null },
                cached = json.optBoolean("cached", false),
                parsedFilters = parsedFilters,
                products = products,
                page = parsedPage,
                pageSize = parsedPageSize,
                totalCount = parsedTotalCount,
                totalPages = parsedTotalPages,
                hasMore = parsedHasMore,
                nextPage = parsedNextPage,
                storePricesByProductId = storePricesMap
            )
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun getJsonFromBackend(relativePathWithQuery: String): String? = withContext(Dispatchers.IO) {
        val candidates = (listOf(AuthNetworkClient.getActiveUrl()) + AuthNetworkClient.CANDIDATE_URLS).distinct()
        for (baseUrl in candidates) {
            var conn: HttpURLConnection? = null
            try {
                val url = URL("${baseUrl.trimEnd('/')}$relativePathWithQuery")
                conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 4000
                    readTimeout = 7000
                    setRequestProperty("Accept", "application/json")
                    if (url.host.contains("ngrok", ignoreCase = true)) {
                        setRequestProperty("ngrok-skip-browser-warning", "true")
                    }
                }
                if (conn.responseCode in 200..299) {
                    return@withContext BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
                }
            } catch (_: Exception) {
                // Try next host candidate
            } finally {
                conn?.disconnect()
            }
        }
        return@withContext null
    }

    private fun JSONObject.optStringList(key: String): List<String> {
        val arr = optJSONArray(key) ?: return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val v = arr.optString(i, "").trim()
                if (v.isNotBlank()) add(v)
            }
        }
    }

    suspend fun analyzeReviews(productIdOrName: String): AiReviewAnalysisResult? {
        val body = getJsonFromBackend("/ai/review_analyzer.php?product_id=${Uri.encode(productIdOrName)}") ?: return null
        return parseReviewAnalysisJson(body)
    }

    fun parseReviewAnalysisJson(jsonText: String): AiReviewAnalysisResult? {
        return try {
            parseReviewAnalysisJsonObject(JSONObject(jsonText))
        } catch (_: Exception) {
            null
        }
    }

    fun parseReviewAnalysisJsonObject(json: JSONObject): AiReviewAnalysisResult? {
        return try {
            val ok = json.optBoolean("success", false) || json.optString("status") == "success"
            if (!ok) return null
            val datasetInfo = json.optJSONObject("dataset_info")
            val sentiment = json.optJSONObject("sentiment_analysis")
            val reviewsAvailable = json.optBoolean("reviews_available", false)

            val parsedStars = if (reviewsAvailable) {
                val rb = json.optJSONObject("rating_breakdown")
                val arr = rb?.optJSONArray("star_breakdown")
                if (arr != null) {
                    buildList {
                        for (i in 0 until arr.length()) {
                            val obj = arr.optJSONObject(i) ?: continue
                            if (obj.isNull("star") || obj.isNull("count")) continue
                            val starNum = obj.optString("star", "").trim().toIntOrNull() ?: continue
                            if (starNum !in 1..5) continue
                            val rawCount = obj.optInt("count", -1)
                            if (rawCount < 0) continue
                            val rawProg = obj.optDouble("progress", -1.0)
                            val prog = if (rawProg >= 0.0 && !rawProg.isNaN()) rawProg.toFloat().coerceIn(0f, 1f) else 0f
                            add(AiStarBreakdownItem(star = starNum, count = rawCount, progress = prog))
                        }
                    }.sortedByDescending { it.star }
                } else emptyList()
            } else emptyList()

            AiReviewAnalysisResult(
                success = true,
                reviewsAvailable = reviewsAvailable,
                aiSource = json.optString("ai_source", "fallback"),
                datasetLabel = datasetInfo?.optString("dataset_label", "STORED REVIEW DATASET") ?: "STORED REVIEW DATASET",
                sampleReviewsCount = datasetInfo?.optInt("sample_reviews_count", 0) ?: 0,
                positivePercent = sentiment?.optInt("positive_percentage", 0) ?: 0,
                neutralPercent = sentiment?.optInt("neutral_percentage", 0) ?: 0,
                criticalPercent = sentiment?.optInt("negative_percentage", 0) ?: 0,
                aiSummary = json.optString("ai_summary", ""),
                pros = json.optStringList("pros"),
                cons = json.optStringList("cons"),
                verdict = json.optString("recommendation_verdict", ""),
                starBreakdown = parsedStars
            )
        } catch (_: Exception) {
            null
        }
    }

    suspend fun whyThisFits(productIdOrName: String, budget: Int? = null, preferences: String? = null): AiWhyThisFitsResult? {
        val qs = buildString {
            append("/ai/why_this_fits.php?product_id=").append(Uri.encode(productIdOrName))
            if (budget != null && budget > 0) append("&budget=").append(budget)
            if (!preferences.isNullOrBlank()) append("&preferences=").append(Uri.encode(preferences.trim()))
        }
        val body = getJsonFromBackend(qs) ?: return null
        return parseWhyThisFitsJson(body)
    }

    fun parseWhyThisFitsJson(jsonText: String): AiWhyThisFitsResult? {
        return try {
            parseWhyThisFitsJsonObject(JSONObject(jsonText))
        } catch (_: Exception) {
            null
        }
    }

    fun parseWhyThisFitsJsonObject(json: JSONObject): AiWhyThisFitsResult? {
        return try {
            val ok = json.optBoolean("success", false) || json.optString("status") == "success"
            if (!ok) return null
            val reasons = json.optJSONObject("ai_fit_reasons") ?: JSONObject()
            AiWhyThisFitsResult(
                success = true,
                aiSource = json.optString("ai_source", "fallback"),
                headline = reasons.optString("headline", "Why this product is right for you"),
                budgetFit = reasons.optString("budget_fit", ""),
                useCaseFit = reasons.optString("use_case_fit", ""),
                routineFit = reasons.optString("routine_fit", ""),
                verdict = reasons.optString("verdict", ""),
                pros = json.optStringList("pros"),
                cons = json.optStringList("cons")
            )
        } catch (_: Exception) {
            null
        }
    }

    suspend fun compareProducts(prod1IdOrName: String, prod2IdOrName: String): AiCompareResult? {
        val qs = "/ai/compare.php?prod1=${Uri.encode(prod1IdOrName)}&prod2=${Uri.encode(prod2IdOrName)}"
        val body = getJsonFromBackend(qs) ?: return null
        return parseCompareJson(body)
    }

    fun parseCompareJson(jsonText: String): AiCompareResult? {
        return try {
            parseCompareJsonObject(JSONObject(jsonText))
        } catch (_: Exception) {
            null
        }
    }

    fun parseCompareJsonObject(json: JSONObject): AiCompareResult? {
        return try {
            val ok = json.optBoolean("success", false) || json.optString("status") == "success"
            if (!ok) return null

            fun parseStored(obj: JSONObject?): AiStoredPlatformPrice? {
                if (obj == null) return null
                return AiStoredPlatformPrice(
                    available = obj.optBoolean("available", false),
                    priceFormatted = obj.optString("price_formatted", "Unavailable"),
                    isStale = obj.optBoolean("is_stale", false),
                    dataSource = obj.optString("data_source", "unavailable")
                )
            }

            val p1Prices = json.optJSONObject("product1")?.optJSONObject("stored_prices")
            val p2Prices = json.optJSONObject("product2")?.optJSONObject("stored_prices")

            AiCompareResult(
                success = true,
                aiSource = json.optString("ai_source", "fallback"),
                aiSummary = json.optString("ai_summary", ""),
                p1Advantages = json.optStringList("p1_advantages"),
                p2Advantages = json.optStringList("p2_advantages"),
                buyerRecommendation = json.optString("buyer_recommendation", ""),
                p1Amazon = parseStored(p1Prices?.optJSONObject("amazon")),
                p1Flipkart = parseStored(p1Prices?.optJSONObject("flipkart")),
                p2Amazon = parseStored(p2Prices?.optJSONObject("amazon")),
                p2Flipkart = parseStored(p2Prices?.optJSONObject("flipkart"))
            )
        } catch (_: Exception) {
            null
        }
    }

    suspend fun chat(message: String, history: List<AiChatTurn> = emptyList()): AiChatResponse? = withContext(Dispatchers.IO) {
        val cleanMsg = message.trim()
        if (cleanMsg.isBlank()) return@withContext null

        val histArray = JSONArray()
        history.takeLast(4).forEach { turn ->
            histArray.put(JSONObject().apply {
                put("role", turn.role)
                put("text", turn.text.take(160))
            })
        }
        val payload = JSONObject().apply {
            put("message", cleanMsg)
            put("history", histArray)
        }

        val candidates = (listOf(AuthNetworkClient.getActiveUrl()) + AuthNetworkClient.CANDIDATE_URLS).distinct()
        for (baseUrl in candidates) {
            var conn: HttpURLConnection? = null
            try {
                val url = URL("${baseUrl.trimEnd('/')}/ai/chat.php")
                conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 4000
                    readTimeout = 7000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                    setRequestProperty("Accept", "application/json")
                    if (url.host.contains("ngrok", ignoreCase = true)) {
                        setRequestProperty("ngrok-skip-browser-warning", "true")
                    }
                }
                OutputStreamWriter(conn.outputStream, "UTF-8").use { writer ->
                    writer.write(payload.toString())
                    writer.flush()
                }
                if (conn.responseCode in 200..299) {
                    val body = BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
                    val parsed = parseChatJson(body)
                    if (parsed != null && parsed.success) {
                        if (parsed.products.isNotEmpty()) {
                            ProductCatalog.registerDynamicProducts(parsed.products)
                        }
                        return@withContext parsed
                    }
                }
            } catch (_: Exception) {
                // Try next host candidate
            } finally {
                conn?.disconnect()
            }
        }
        return@withContext null
    }

    fun parseChatJson(jsonText: String): AiChatResponse? {
        return try {
            parseChatJsonObject(JSONObject(jsonText))
        } catch (_: Exception) {
            null
        }
    }

    fun parseChatJsonObject(json: JSONObject): AiChatResponse? {
        return try {
            val ok = json.optBoolean("success", false) || json.optString("status") == "success"
            if (!ok) return null
            val products = mutableListOf<Product>()
            json.optJSONArray("recommended_products")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val p = ProductCatalog.fromBackendJson(obj) ?: continue
                    products.add(p)
                }
            }
            AiChatResponse(
                success = true,
                aiSource = json.optString("ai_source", "fallback"),
                fallbackReason = if (json.isNull("fallback_reason")) null else json.optString("fallback_reason", "").ifBlank { null },
                reply = json.optString("reply", ""),
                intent = json.optString("intent", "recommendation"),
                products = products
            )
        } catch (_: Exception) {
            null
        }
    }

    suspend fun fetchInsights(): AiInsightsResponse? {
        val body = getJsonFromBackend("/ai/insights.php") ?: return null
        return parseInsightsJson(body)
    }

    fun parseInsightsJson(jsonText: String): AiInsightsResponse? {
        return try {
            parseInsightsJsonObject(JSONObject(jsonText))
        } catch (_: Exception) {
            null
        }
    }

    fun parseInsightsJsonObject(json: JSONObject): AiInsightsResponse? {
        return try {
            val ok = json.optBoolean("success", false) || json.optString("status") == "success"
            if (!ok) return null
            val summaryObj = json.optJSONObject("catalog_summary")
            val insights = mutableListOf<AiInsightItem>()
            json.optJSONArray("insights")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val title = obj.optString("title", "").trim()
                    val summary = obj.optString("summary", "").trim()
                    if (title.isNotBlank() && summary.isNotBlank()) {
                        insights.add(
                            AiInsightItem(
                                title = title,
                                summary = summary,
                                tag = obj.optString("tag", "Insight"),
                                productId = if (obj.isNull("product_id")) null else obj.optString("product_id", "").ifBlank { null }
                            )
                        )
                    }
                }
            }
            AiInsightsResponse(
                success = true,
                aiSource = json.optString("ai_source", "fallback"),
                generatedAt = json.optString("generated_at", ""),
                totalProducts = summaryObj?.optInt("total_products", 0) ?: 0,
                insights = insights
            )
        } catch (_: Exception) {
            null
        }
    }
}
