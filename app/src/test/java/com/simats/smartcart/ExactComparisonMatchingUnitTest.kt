package com.simats.smartcart

import com.simats.smartcart.data.Product
import com.simats.smartcart.data.StoreComparisonRepository
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class ExactComparisonMatchingUnitTest {

    private class FakeJSONObject(private val data: Map<String, Any?>) : JSONObject() {
        override fun has(name: String): Boolean = data.containsKey(name)
        override fun isNull(name: String): Boolean = !data.containsKey(name) || data[name] == null
        override fun optString(name: String): String = optString(name, "")
        override fun optString(name: String, fallback: String): String = data[name]?.toString() ?: fallback
        override fun optInt(name: String): Int = optInt(name, 0)
        override fun optInt(name: String, fallback: Int): Int {
            val v = data[name] ?: return fallback
            return when (v) {
                is Number -> v.toInt()
                is String -> v.toIntOrNull() ?: fallback
                else -> fallback
            }
        }
        override fun optDouble(name: String): Double = optDouble(name, Double.NaN)
        override fun optDouble(name: String, fallback: Double): Double {
            val v = data[name] ?: return fallback
            return when (v) {
                is Number -> v.toDouble()
                is String -> v.toDoubleOrNull() ?: fallback
                else -> fallback
            }
        }
        override fun optBoolean(name: String): Boolean = optBoolean(name, false)
        override fun optBoolean(name: String, fallback: Boolean): Boolean {
            val v = data[name] ?: return fallback
            return when (v) {
                is Boolean -> v
                is String -> v.toBooleanStrictOrNull() ?: fallback
                else -> fallback
            }
        }
        override fun optJSONObject(name: String): JSONObject? = data[name] as? JSONObject
        override fun optJSONArray(name: String): JSONArray? = data[name] as? JSONArray
    }

    private fun jsonObj(vararg pairs: Pair<String, Any?>): JSONObject = FakeJSONObject(pairs.toMap())

    private fun sampleProduct(): Product = Product(
        id = "sam_b0ft7t3gzf",
        name = "Samsung Galaxy F07",
        brand = "Samsung",
        category = "Mobiles",
        subcategory = "Smartphones",
        price = "₹11,995",
        numericPrice = 11995
    )

    @Test
    fun exactMatchWithValidOffers_computesCheaperStoreAndDirectLinks() {
        val amz = jsonObj(
            "available" to true,
            "store_name" to "Amazon India",
            "short_name" to "Amazon",
            "data_source" to "scraped_dataset",
            "price" to 11995,
            "price_formatted" to "₹11,995",
            "in_stock" to true,
            "stock_status" to "In Stock",
            "is_cheapest" to true,
            "buy_url" to "https://www.amazon.in/dp/B0FT7T3GZF",
            "url_valid" to true,
            "is_direct_url" to true,
            "is_stale" to false,
            "freshness_status" to "recent",
            "last_synced_at" to "2026-12-09 09:00:00",
            "match_confidence" to "EXACT"
        )
        val flp = jsonObj(
            "available" to true,
            "store_name" to "Flipkart",
            "short_name" to "Flipkart",
            "data_source" to "scraped_dataset",
            "price" to 12495,
            "price_formatted" to "₹12,495",
            "in_stock" to true,
            "stock_status" to "In Stock",
            "is_cheapest" to false,
            "buy_url" to "https://www.flipkart.com/samsung-galaxy-f07/p/itm351e5b1fba4c1",
            "url_valid" to true,
            "is_direct_url" to true,
            "is_stale" to false,
            "freshness_status" to "recent",
            "last_synced_at" to "2026-12-09 09:00:00",
            "match_confidence" to "EXACT"
        )
        val root = jsonObj(
            "status" to "success",
            "comparison_available" to true,
            "match_confidence" to "EXACT",
            "match_status" to "Exact match verified",
            "stores" to jsonObj("amazon" to amz, "flipkart" to flp),
            "comparison" to jsonObj(
                "comparison_available" to true,
                "cheaper_store" to "Amazon",
                "savings" to 500,
                "savings_formatted" to "₹500",
                "lowest_price" to 11995
            )
        )

        val parsed = StoreComparisonRepository.parseJsonComparison(sampleProduct(), root)
        assertTrue(parsed.comparisonAvailable)
        assertEquals("EXACT", parsed.matchConfidence)
        assertEquals("Amazon", parsed.cheaperStore)
        assertEquals(500, parsed.savings)
        assertTrue(parsed.amazon.urlValid)
        assertTrue(parsed.flipkart.urlValid)
    }

    @Test
    fun probableMatch_neverExposesWinnerOrComparisonAvailable() {
        val amz = jsonObj(
            "available" to true,
            "price" to 16237,
            "in_stock" to true,
            "buy_url" to "https://www.amazon.in/dp/B0GN1NNYXF",
            "url_valid" to true,
            "match_confidence" to "EXACT"
        )
        val flp = jsonObj(
            "available" to true,
            "price" to 15999,
            "in_stock" to true,
            "buy_url" to "https://www.flipkart.com/samsung-galaxy-m17e/p/itm1b5a0ea459581",
            "url_valid" to true,
            "match_confidence" to "PROBABLE"
        )
        val root = jsonObj(
            "status" to "success",
            "comparison_available" to true, // even if true, PROBABLE must suppress winner
            "match_confidence" to "PROBABLE",
            "match_reason" to "RAM unconfirmed on Flipkart",
            "stores" to jsonObj("amazon" to amz, "flipkart" to flp),
            "comparison" to jsonObj("comparison_available" to true, "cheaper_store" to "Flipkart", "savings" to 238)
        )

        val parsed = StoreComparisonRepository.parseJsonComparison(sampleProduct(), root)
        assertFalse(parsed.comparisonAvailable)
        assertEquals("PROBABLE", parsed.matchConfidence)
        assertEquals("None", parsed.cheaperStore)
        assertNull(parsed.cheaperStoreNullable)
        assertEquals(0, parsed.savings)
    }

    @Test
    fun outOfStock_stale_andInvalidUrl_areParsedAccurately() {
        val amz = jsonObj(
            "available" to true,
            "price" to 11995,
            "in_stock" to true,
            "buy_url" to null,
            "url_valid" to false,
            "is_stale" to true,
            "freshness_status" to "older",
            "last_synced_at" to "2026-12-06 08:00:00"
        )
        val flp = jsonObj(
            "available" to true,
            "price" to 10999,
            "in_stock" to false,
            "stock_status" to "Out of Stock",
            "buy_url" to "https://www.flipkart.com/samsung-galaxy-f07/p/itm351e5b1fba4c1",
            "url_valid" to true,
            "is_stale" to false
        )
        val root = jsonObj(
            "status" to "success",
            "comparison_available" to false,
            "match_confidence" to "EXACT",
            "stores" to jsonObj("amazon" to amz, "flipkart" to flp)
        )

        val parsed = StoreComparisonRepository.parseJsonComparison(sampleProduct(), root)
        assertFalse(parsed.comparisonAvailable)
        assertFalse(parsed.amazon.urlValid)
        assertEquals("", parsed.amazon.buyUrl)
        assertTrue(parsed.amazon.isStale)
        assertEquals("older", parsed.amazon.freshnessStatus)
        assertFalse(parsed.flipkart.inStock)
        assertEquals("Out of Stock", parsed.flipkart.stockStatus)
    }

    @Test
    fun defensiveWinnerSuppression_whenBackendClaimsAvailableButStoreOutOfStock() {
        val amzOos = jsonObj(
            "available" to true,
            "price" to 11500,
            "in_stock" to false,
            "stock_status" to "Out of Stock",
            "buy_url" to "https://www.amazon.in/dp/B0FT7T3GZF",
            "url_valid" to true,
            "currency" to "INR"
        )
        val flpOk = jsonObj(
            "available" to true,
            "price" to 12495,
            "in_stock" to true,
            "stock_status" to "In Stock",
            "buy_url" to "https://www.flipkart.com/samsung-galaxy-f07/p/itm351e5b1fba4c1",
            "url_valid" to true,
            "currency" to "INR"
        )

        val rootAmzOos = jsonObj(
            "status" to "success",
            "comparison_available" to true,
            "match_confidence" to "EXACT",
            "stores" to jsonObj("amazon" to amzOos, "flipkart" to flpOk),
            "comparison" to jsonObj("comparison_available" to true, "cheaper_store" to "Amazon", "savings" to 995)
        )
        val parsedAmzOos = StoreComparisonRepository.parseJsonComparison(sampleProduct(), rootAmzOos)
        assertFalse(parsedAmzOos.comparisonAvailable)
        assertEquals("None", parsedAmzOos.cheaperStore)
        assertNull(parsedAmzOos.cheaperStoreNullable)
        assertEquals("INR", parsedAmzOos.amazon.currency)

        val amzOk = jsonObj("available" to true, "price" to 11995, "in_stock" to true, "buy_url" to "https://www.amazon.in/dp/B0FT7T3GZF", "url_valid" to true)
        val flpOos = jsonObj("available" to true, "price" to 10995, "in_stock" to false, "buy_url" to "https://www.flipkart.com/p/itm1", "url_valid" to true)
        val rootFlpOos = jsonObj(
            "status" to "success",
            "comparison_available" to true,
            "match_confidence" to "EXACT",
            "stores" to jsonObj("amazon" to amzOk, "flipkart" to flpOos),
            "comparison" to jsonObj("comparison_available" to true, "cheaper_store" to "Flipkart", "savings" to 1000)
        )
        val parsedFlpOos = StoreComparisonRepository.parseJsonComparison(sampleProduct(), rootFlpOos)
        assertFalse(parsedFlpOos.comparisonAvailable)
        assertEquals("None", parsedFlpOos.cheaperStore)

        val rootBothOos = jsonObj(
            "status" to "success",
            "comparison_available" to true,
            "match_confidence" to "EXACT",
            "stores" to jsonObj("amazon" to amzOos, "flipkart" to flpOos),
            "comparison" to jsonObj("comparison_available" to true, "cheaper_store" to "Flipkart", "savings" to 505)
        )
        val parsedBothOos = StoreComparisonRepository.parseJsonComparison(sampleProduct(), rootBothOos)
        assertFalse(parsedBothOos.comparisonAvailable)
        assertEquals("None", parsedBothOos.cheaperStore)
    }

    @Test
    fun defensiveWinnerSuppression_whenPriceIsZeroOrNull_withExactMatch() {
        val amzZero = jsonObj("available" to true, "price" to 0, "in_stock" to true, "url_valid" to true)
        val flpOk = jsonObj("available" to true, "price" to 12495, "in_stock" to true, "url_valid" to true)
        val parsedZeroAmz = StoreComparisonRepository.parseJsonComparison(
            sampleProduct(),
            jsonObj(
                "status" to "success",
                "comparison_available" to true,
                "match_confidence" to "EXACT",
                "stores" to jsonObj("amazon" to amzZero, "flipkart" to flpOk),
                "comparison" to jsonObj("comparison_available" to true, "cheaper_store" to "Amazon", "savings" to 12495)
            )
        )
        assertFalse(parsedZeroAmz.amazon.available)
        assertFalse(parsedZeroAmz.comparisonAvailable)
        assertEquals("None", parsedZeroAmz.cheaperStore)

        val amzOk = jsonObj("available" to true, "price" to 11995, "in_stock" to true, "url_valid" to true)
        val flpZero = jsonObj("available" to true, "price" to 0, "in_stock" to true, "url_valid" to true)
        val parsedZeroFlp = StoreComparisonRepository.parseJsonComparison(
            sampleProduct(),
            jsonObj(
                "status" to "success",
                "comparison_available" to true,
                "match_confidence" to "EXACT",
                "stores" to jsonObj("amazon" to amzOk, "flipkart" to flpZero),
                "comparison" to jsonObj("comparison_available" to true, "cheaper_store" to "Flipkart", "savings" to 11995)
            )
        )
        assertFalse(parsedZeroFlp.flipkart.available)
        assertFalse(parsedZeroFlp.comparisonAvailable)
        assertEquals("None", parsedZeroFlp.cheaperStore)

        val amzNull = jsonObj("available" to true, "price" to null, "in_stock" to true, "url_valid" to true)
        val parsedNullAmz = StoreComparisonRepository.parseJsonComparison(
            sampleProduct(),
            jsonObj(
                "status" to "success",
                "comparison_available" to true,
                "match_confidence" to "EXACT",
                "stores" to jsonObj("amazon" to amzNull, "flipkart" to flpOk),
                "comparison" to jsonObj("comparison_available" to true, "cheaper_store" to "Flipkart", "savings" to 12495)
            )
        )
        assertFalse(parsedNullAmz.amazon.available)
        assertFalse(parsedNullAmz.comparisonAvailable)
        assertEquals("INR", parsedNullAmz.amazon.currency)
    }
}
