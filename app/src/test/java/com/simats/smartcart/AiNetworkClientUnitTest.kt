package com.simats.smartcart

import com.simats.smartcart.ai.SmartCartAiEngine
import com.simats.smartcart.network.AiNetworkClient
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class AiNetworkClientUnitTest {

    private class FakeJSONArray(private val items: List<Any?>) : JSONArray() {
        override fun length(): Int = items.size
        override fun optString(index: Int): String = optString(index, "")
        override fun optString(index: Int, fallback: String): String = items.getOrNull(index)?.toString() ?: fallback
        override fun optJSONObject(index: Int): JSONObject? = items.getOrNull(index) as? JSONObject
    }

    private class FakeJSONObject(private val data: Map<String, Any?>) : JSONObject() {
        override fun has(name: String): Boolean = data.containsKey(name)
        override fun isNull(name: String): Boolean = data[name] == null
        override fun optBoolean(name: String, fallback: Boolean): Boolean = (data[name] as? Boolean) ?: fallback
        override fun optBoolean(name: String): Boolean = optBoolean(name, false)
        override fun optInt(name: String, fallback: Int): Int = (data[name] as? Number)?.toInt() ?: fallback
        override fun optInt(name: String): Int = optInt(name, 0)
        override fun optDouble(name: String, fallback: Double): Double = (data[name] as? Number)?.toDouble() ?: fallback
        override fun optString(name: String): String = optString(name, "")
        override fun optString(name: String, fallback: String): String = data[name]?.toString() ?: fallback
        override fun optJSONObject(name: String): JSONObject? = data[name] as? JSONObject
        override fun optJSONArray(name: String): JSONArray? = data[name] as? JSONArray
    }

    @Test
    fun smartCartAiEngine_parsesCommaFormattedBudget_under20000() {
        val parsed = SmartCartAiEngine.parseQuery("Find Samsung 5G phones under ₹20,000 with good camera and battery")
        assertEquals("Mobiles", parsed.category)
        assertEquals("Samsung", parsed.detectedBrand)
        assertEquals(20000, parsed.maxBudget)
        assertTrue(parsed.detectedFeatures.contains("camera"))
        assertTrue(parsed.detectedFeatures.contains("battery"))
    }

    @Test
    fun parseSearchResponseJson_parsesFiltersAndProducts_andHandlesNullFields() {
        val json = FakeJSONObject(
            mapOf(
                "status" to "success",
                "success" to true,
                "ai_source" to "gemini",
                "fallback_reason" to null,
                "cached" to false,
                "parsed_filters" to FakeJSONObject(
                    mapOf(
                        "category" to "Mobiles",
                        "brand" to "Samsung",
                        "min_price" to null,
                        "max_price" to 20000,
                        "keywords" to FakeJSONArray(listOf("5G", "AMOLED")),
                        "preferences" to FakeJSONArray(listOf("battery")),
                        "summary" to "Samsung 5G under ₹20,000"
                    )
                ),
                "products" to FakeJSONArray(
                    listOf(
                        FakeJSONObject(
                            mapOf(
                                "id" to "sam_b0fn7rn9th",
                                "name" to "Samsung Galaxy M35 5G",
                                "brand" to "Samsung",
                                "category_name" to "Mobiles",
                                "subcategory" to "Smartphones",
                                "price_text" to "₹18,999",
                                "numeric_price" to 18999,
                                "rating" to "4.5"
                            )
                        )
                    )
                )
            )
        )

        val res = AiNetworkClient.parseSearchResponseJsonObject(json)
        assertNotNull(res)
        assertTrue(res!!.success)
        assertEquals("gemini", res.aiSource)
        assertNull(res.fallbackReason)
        assertEquals("Mobiles", res.parsedFilters?.category)
        assertEquals(20000, res.parsedFilters?.maxPrice)
        assertNull(res.parsedFilters?.minPrice)
        assertEquals(1, res.products.size)
        assertEquals("sam_b0fn7rn9th", res.products[0].id)
    }

    @Test
    fun parseChatJson_parsesReplyAndProducts() {
        val json = FakeJSONObject(
            mapOf(
                "status" to "success",
                "success" to true,
                "ai_source" to "fallback",
                "fallback_reason" to "GEMINI_DISABLED",
                "reply" to "Closest catalog match: Samsung Galaxy F07.",
                "intent" to "recommendation",
                "recommended_products" to FakeJSONArray(
                    listOf(
                        FakeJSONObject(
                            mapOf(
                                "id" to "sam_b0ft7t3gzf",
                                "name" to "Samsung Galaxy F07",
                                "brand" to "Samsung",
                                "category_name" to "Mobiles",
                                "subcategory" to "Smartphones",
                                "price_text" to "₹7,499",
                                "numeric_price" to 7499,
                                "rating" to "4.0"
                            )
                        )
                    )
                )
            )
        )

        val res = AiNetworkClient.parseChatJsonObject(json)
        assertNotNull(res)
        assertEquals("fallback", res!!.aiSource)
        assertEquals("GEMINI_DISABLED", res.fallbackReason)
        assertEquals(1, res.products.size)
        assertEquals("sam_b0ft7t3gzf", res.products[0].id)
    }

    @Test
    fun parseReviewAnalysisJson_handlesUnavailableReviews() {
        val json = FakeJSONObject(
            mapOf(
                "status" to "success",
                "success" to true,
                "reviews_available" to false,
                "ai_source" to "unavailable",
                "dataset_info" to FakeJSONObject(
                    mapOf(
                        "dataset_label" to "NO STORED REVIEW RECORDS",
                        "sample_reviews_count" to 0
                    )
                ),
                "ai_summary" to "No stored review records are available.",
                "sentiment_analysis" to null,
                "pros" to FakeJSONArray(emptyList()),
                "cons" to FakeJSONArray(emptyList()),
                "recommendation_verdict" to "Review data unavailable"
            )
        )

        val res = AiNetworkClient.parseReviewAnalysisJsonObject(json)
        assertNotNull(res)
        assertFalse(res!!.reviewsAvailable)
        assertEquals("unavailable", res.aiSource)
        assertEquals(0, res.sampleReviewsCount)
        assertTrue(res.pros.isEmpty())
        assertTrue(res.cons.isEmpty())
    }

    @Test
    fun parseWhyThisFitsJson_parsesReasonsAndLists() {
        val json = FakeJSONObject(
            mapOf(
                "status" to "success",
                "success" to true,
                "ai_source" to "gemini",
                "ai_fit_reasons" to FakeJSONObject(
                    mapOf(
                        "headline" to "Strong match",
                        "budget_fit" to "Under ₹20,000",
                        "use_case_fit" to "Great for students",
                        "routine_fit" to "All-day battery",
                        "verdict" to "Recommended"
                    )
                ),
                "pros" to FakeJSONArray(listOf("6000mAh battery")),
                "cons" to FakeJSONArray(listOf("222g weight"))
            )
        )

        val res = AiNetworkClient.parseWhyThisFitsJsonObject(json)
        assertNotNull(res)
        assertEquals("gemini", res!!.aiSource)
        assertEquals("Strong match", res.headline)
        assertEquals("Under ₹20,000", res.budgetFit)
        assertEquals(listOf("6000mAh battery"), res.pros)
    }

    @Test
    fun parseCompareJson_handlesMissingAndStaleStoredPrices() {
        val json = FakeJSONObject(
            mapOf(
                "status" to "success",
                "success" to true,
                "ai_source" to "fallback",
                "ai_summary" to "Comparison summary",
                "p1_advantages" to FakeJSONArray(listOf("40h battery")),
                "p2_advantages" to FakeJSONArray(listOf("70h battery")),
                "buyer_recommendation" to "Pick based on mic vs battery",
                "product1" to FakeJSONObject(
                    mapOf(
                        "stored_prices" to FakeJSONObject(
                            mapOf(
                                "amazon" to FakeJSONObject(mapOf("available" to true, "price_formatted" to "₹2,699", "is_stale" to true, "data_source" to "scraped_dataset")),
                                "flipkart" to FakeJSONObject(mapOf("available" to false, "price_formatted" to "Unavailable", "is_stale" to false, "data_source" to "unavailable"))
                            )
                        )
                    )
                ),
                "product2" to FakeJSONObject(
                    mapOf(
                        "stored_prices" to FakeJSONObject(
                            mapOf(
                                "amazon" to FakeJSONObject(mapOf("available" to false, "price_formatted" to "Unavailable", "is_stale" to false, "data_source" to "unavailable")),
                                "flipkart" to FakeJSONObject(mapOf("available" to false, "price_formatted" to "Unavailable", "is_stale" to false, "data_source" to "unavailable"))
                            )
                        )
                    )
                )
            )
        )

        val res = AiNetworkClient.parseCompareJsonObject(json)
        assertNotNull(res)
        assertTrue(res!!.p1Amazon!!.available)
        assertTrue(res.p1Amazon!!.isStale)
        assertEquals("₹2,699", res.p1Amazon!!.priceFormatted)
        assertFalse(res.p1Flipkart!!.available)
        assertFalse(res.p2Amazon!!.available)
        assertEquals("Pick based on mic vs battery", res.buyerRecommendation)
    }

    @Test
    fun parseInsightsJson_parsesInsightsWithNullProductId() {
        val json = FakeJSONObject(
            mapOf(
                "status" to "success",
                "success" to true,
                "ai_source" to "gemini",
                "generated_at" to "2026-12-08T03:50:00Z",
                "catalog_summary" to FakeJSONObject(mapOf("total_products" to 1511)),
                "insights" to FakeJSONArray(
                    listOf(
                        FakeJSONObject(mapOf("title" to "Mobiles lead", "summary" to "Over 500 mobiles available.", "tag" to "Catalog", "product_id" to null))
                    )
                )
            )
        )

        val res = AiNetworkClient.parseInsightsJsonObject(json)
        assertNotNull(res)
        assertEquals(1511, res!!.totalProducts)
        assertEquals(1, res.insights.size)
        assertNull(res.insights[0].productId)
    }

    @Test
    fun parseReviewAnalysisJson_parsesExactFiveStarCountsAndZeroCounts() {
        val json = FakeJSONObject(
            mapOf(
                "status" to "success",
                "success" to true,
                "reviews_available" to true,
                "ai_source" to "gemini",
                "dataset_info" to FakeJSONObject(mapOf("dataset_label" to "STORED REVIEW DATASET", "sample_reviews_count" to 100)),
                "rating_breakdown" to FakeJSONObject(
                    mapOf(
                        "overall_rating" to "4.4",
                        "star_breakdown" to FakeJSONArray(
                            listOf(
                                FakeJSONObject(mapOf("star" to "5", "count" to 60, "progress" to 0.6)),
                                FakeJSONObject(mapOf("star" to "4", "count" to 25, "progress" to 0.25)),
                                FakeJSONObject(mapOf("star" to "3", "count" to 15, "progress" to 0.15)),
                                FakeJSONObject(mapOf("star" to "2", "count" to 0, "progress" to 0.0)),
                                FakeJSONObject(mapOf("star" to "1", "count" to 0, "progress" to 0.0))
                            )
                        )
                    )
                ),
                "sentiment_analysis" to FakeJSONObject(mapOf("positive_percentage" to 85, "neutral_percentage" to 15, "negative_percentage" to 0)),
                "ai_summary" to "Stored review summary",
                "pros" to FakeJSONArray(listOf("40h battery")),
                "cons" to FakeJSONArray(listOf("No ANC"))
            )
        )

        val res = AiNetworkClient.parseReviewAnalysisJsonObject(json)!!
        assertTrue(res.reviewsAvailable)
        assertEquals(5, res.starBreakdown.size)
        assertEquals(60, res.starBreakdown[0].count)
        assertEquals(0, res.starBreakdown[3].count)
        assertEquals(0, res.starBreakdown[4].count)
        assertEquals(85, res.positivePercent)
        assertEquals(15, res.neutralPercent)
        assertEquals(0, res.criticalPercent)
    }

    @Test
    fun parseReviewAnalysisJson_handlesMissingNullAndNegativeStarBreakdownSafely() {
        val missingStars = FakeJSONObject(
            mapOf(
                "status" to "success",
                "success" to true,
                "reviews_available" to true,
                "sentiment_analysis" to FakeJSONObject(mapOf("positive_percentage" to 80, "neutral_percentage" to 10, "negative_percentage" to 10))
            )
        )
        val resMissing = AiNetworkClient.parseReviewAnalysisJsonObject(missingStars)!!
        assertTrue(resMissing.starBreakdown.isEmpty())
        assertEquals(80, resMissing.positivePercent)

        val badStars = FakeJSONObject(
            mapOf(
                "status" to "success",
                "success" to true,
                "reviews_available" to true,
                "rating_breakdown" to FakeJSONObject(
                    mapOf(
                        "star_breakdown" to FakeJSONArray(
                            listOf(
                                FakeJSONObject(mapOf("star" to "5", "count" to -5, "progress" to 0.5)),
                                FakeJSONObject(mapOf("star" to null, "count" to 10, "progress" to 0.1)),
                                FakeJSONObject(mapOf("star" to "4", "count" to null, "progress" to 0.2))
                            )
                        )
                    )
                )
            )
        )
        val resBad = AiNetworkClient.parseReviewAnalysisJsonObject(badStars)!!
        assertTrue(resBad.starBreakdown.isEmpty())
    }

    @Test
    fun malformedJson_returnsNullSafely() {
        assertNull(AiNetworkClient.parseSearchResponseJson("{bad"))
        assertNull(AiNetworkClient.parseChatJson("not json"))
        assertNull(AiNetworkClient.parseReviewAnalysisJson(""))
        assertNull(AiNetworkClient.parseWhyThisFitsJson("{"))
        assertNull(AiNetworkClient.parseCompareJson("[]"))
        assertNull(AiNetworkClient.parseInsightsJson("null"))
    }
}
