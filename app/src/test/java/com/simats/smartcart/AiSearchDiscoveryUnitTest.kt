package com.simats.smartcart

import com.simats.smartcart.network.AiNetworkClient
import com.simats.smartcart.network.AiParsedFilters
import com.simats.smartcart.ui.screens.formatInterpretedFiltersSummary
import com.simats.smartcart.ui.screens.isShoppingDiscoveryQuery
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AiSearchDiscoveryUnitTest {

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
    fun `isShoppingDiscoveryQuery detects natural language shopping queries and preserves chat`() {
        assertTrue(isShoppingDiscoveryQuery("I need a Samsung mobile under ₹20,000"))
        assertTrue(isShoppingDiscoveryQuery("Samsung phones below 20000"))
        assertTrue(isShoppingDiscoveryQuery("Show me mobiles under 15k"))
        assertTrue(isShoppingDiscoveryQuery("I need a laptop with 16GB RAM under 60000"))
        assertTrue(isShoppingDiscoveryQuery("Best JBL headphones below 3000"))
        assertTrue(isShoppingDiscoveryQuery("Show all available Vivo 5G phones"))
        // Bare brand & product discovery queries (Phase 2L)
        assertTrue(isShoppingDiscoveryQuery("Moto"))
        assertTrue(isShoppingDiscoveryQuery("Motorola"))
        assertTrue(isShoppingDiscoveryQuery("iPhone"))
        assertTrue(isShoppingDiscoveryQuery("Redmi"))
        assertTrue(isShoppingDiscoveryQuery("Realme"))
        assertTrue(isShoppingDiscoveryQuery("Samsung"))
        assertTrue(isShoppingDiscoveryQuery("Show me Moto"))

        // Conversational / compare prompts stay routed to AI Chat
        assertFalse(isShoppingDiscoveryQuery("Compare Samsung Galaxy S23 vs OnePlus 12R"))
        assertFalse(isShoppingDiscoveryQuery("What is the difference between Moto and Redmi?"))
        assertFalse(isShoppingDiscoveryQuery("Hi, how can you help me?"))
        assertFalse(isShoppingDiscoveryQuery(""))
    }

    @Test
    fun `parseSearchResponseJsonObject parses pagination metadata and store_prices`() {
        val json = FakeJSONObject(
            mapOf(
                "status" to "success",
                "success" to true,
                "ai_source" to "fallback",
                "fallback_reason" to "GEMINI_DISABLED",
                "cached" to false,
                "page" to 1,
                "page_size" to 25,
                "total_count" to 42,
                "total_pages" to 2,
                "has_more" to true,
                "next_page" to 2,
                "parsed_filters" to FakeJSONObject(
                    mapOf(
                        "category" to "Mobiles",
                        "brand" to "Samsung",
                        "min_price" to null,
                        "max_price" to 20000,
                        "keywords" to FakeJSONArray(listOf("5g")),
                        "preferences" to FakeJSONArray(emptyList()),
                        "summary" to "Samsung Mobiles under ₹20,000"
                    )
                ),
                "products" to FakeJSONArray(
                    listOf(
                        FakeJSONObject(
                            mapOf(
                                "id" to "amz_b0fn7qtrpy",
                                "name" to "Samsung Galaxy M07 (Black, 64 GB)",
                                "brand" to "Samsung",
                                "category_name" to "Mobiles",
                                "subcategory" to "Smartphones",
                                "price_text" to "₹11,999",
                                "numeric_price" to 11999,
                                "rating" to "4.2",
                                "review_count" to 100,
                                "stock_quantity" to 10,
                                "store_prices" to FakeJSONObject(
                                    mapOf(
                                        "amazon" to FakeJSONObject(
                                            mapOf(
                                                "available" to true,
                                                "price" to 11999,
                                                "price_formatted" to "₹11,999",
                                                "product_url" to "https://www.amazon.in/dp/B0FN7QTRPY",
                                                "last_synced_at" to "2026-12-07 08:11:06",
                                                "is_stale" to false,
                                                "in_stock" to true,
                                                "data_source" to "scraped_dataset"
                                            )
                                        ),
                                        "flipkart" to FakeJSONObject(
                                            mapOf(
                                                "available" to false,
                                                "price" to null,
                                                "price_formatted" to "Unavailable",
                                                "product_url" to null,
                                                "last_synced_at" to null,
                                                "is_stale" to false,
                                                "in_stock" to false,
                                                "data_source" to "unavailable"
                                            )
                                        )
                                    )
                                )
                            )
                        )
                    )
                )
            )
        )

        val res = AiNetworkClient.parseSearchResponseJsonObject(json)
        assertNotNull(res)
        res!!
        assertTrue(res.success)
        assertEquals("fallback", res.aiSource)
        assertEquals(1, res.page)
        assertEquals(25, res.pageSize)
        assertEquals(42, res.totalCount)
        assertEquals(2, res.totalPages)
        assertTrue(res.hasMore)
        assertEquals(2, res.nextPage)
        assertEquals(1, res.products.size)

        val stores = res.storePricesByProductId["amz_b0fn7qtrpy"]
        assertNotNull(stores)
        assertTrue(stores!!.amazon!!.available)
        assertEquals("₹11,999", stores.amazon!!.priceFormatted)
        assertEquals("https://www.amazon.in/dp/B0FN7QTRPY", stores.amazon!!.productUrl)
        assertFalse(stores.flipkart!!.available)
        assertEquals("Unavailable", stores.flipkart!!.priceFormatted)
        assertNull(stores.flipkart!!.productUrl)
    }

    @Test
    fun `formatInterpretedFiltersSummary formats extracted fields`() {
        val summary = formatInterpretedFiltersSummary(
            AiParsedFilters(
                category = "Mobiles",
                brand = "Samsung",
                maxPrice = 20000,
                keywords = listOf("5g")
            )
        )
        assertEquals("Brand: Samsung · Category: Mobiles · Max: ₹20000 · Keywords: 5g", summary)
    }
}
