package com.simats.smartcart

import com.simats.smartcart.data.Product
import com.simats.smartcart.data.StoreComparisonRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.atomic.AtomicInteger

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

    private fun storeJson(
        shortName: String,
        available: Boolean = true,
        price: Int = 11995,
        status: String = "available",
        freshnessStatus: String? = "recent",
        isStale: Boolean = false,
        matchConfidence: String = "EXACT",
        inStock: Boolean = true,
        lastSyncedAt: String? = "2026-12-11 09:00:00"
    ): JSONObject {
        val data = mutableMapOf<String, Any?>(
            "available" to available,
            "store_name" to if (shortName == "Amazon") "Amazon India" else "Flipkart",
            "short_name" to shortName,
            "data_source" to "scraped_dataset",
            "status" to status,
            "price" to if (available) price else null,
            "in_stock" to inStock,
            "is_stale" to isStale,
            "match_confidence" to matchConfidence
        )
        freshnessStatus?.let { data["freshness_status"] = it }
        lastSyncedAt?.let { data["last_synced_at"] = it }
        return FakeJSONObject(data)
    }

    private fun comparisonJson(
        amazon: JSONObject,
        flipkart: JSONObject,
        comparisonAvailable: Boolean,
        matchConfidence: String = "EXACT",
        status: String = "success"
    ): JSONObject {
        val comparison = if (comparisonAvailable) {
            jsonObj(
                "comparison_available" to true,
                "cheaper_store" to "Amazon",
                "savings" to 500,
                "lowest_price" to 11995
            )
        } else null
        return jsonObj(
            "status" to status,
            "comparison_available" to comparisonAvailable,
            "match_confidence" to matchConfidence,
            "comparison" to comparison,
            "stores" to jsonObj("amazon" to amazon, "flipkart" to flipkart)
        )
    }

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
        assertEquals("Unavailable", parsedZeroAmz.amazon.formattedPrice)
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
        assertEquals("Unavailable", parsedZeroFlp.flipkart.formattedPrice)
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

    @Test
    fun freshnessMetadata_allowsFreshSingleOffers_andBlocksStaleOrUnknownComparisons() {
        val product = sampleProduct()
        val freshAmazon = storeJson("Amazon")
        val freshFlipkart = storeJson("Flipkart", price = 12495)
        val unavailable = storeJson(
            shortName = "Flipkart",
            available = false,
            price = 0,
            status = "unavailable",
            freshnessStatus = "unknown",
            isStale = false,
            matchConfidence = "UNMATCHED",
            lastSyncedAt = null
        )

        val amazonOnly = StoreComparisonRepository.parseJsonComparison(
            product,
            comparisonJson(freshAmazon, unavailable, comparisonAvailable = false, matchConfidence = "UNMATCHED")
        )
        assertTrue(amazonOnly.amazon.isCurrentPrice)
        assertFalse(amazonOnly.comparisonAvailable)
        assertFalse(amazonOnly.flipkart.available)

        val flipkartOnly = StoreComparisonRepository.parseJsonComparison(
            product,
            comparisonJson(unavailable, freshFlipkart, comparisonAvailable = false, matchConfidence = "UNMATCHED")
        )
        assertTrue(flipkartOnly.flipkart.isCurrentPrice)
        assertFalse(flipkartOnly.comparisonAvailable)
        assertFalse(flipkartOnly.amazon.available)

        val freshPair = StoreComparisonRepository.parseJsonComparison(
            product,
            comparisonJson(freshAmazon, freshFlipkart, comparisonAvailable = true)
        )
        assertTrue(freshPair.amazon.isCurrentPrice)
        assertTrue(freshPair.flipkart.isCurrentPrice)
        assertTrue(freshPair.comparisonAvailable)
        assertEquals("Amazon", freshPair.cheaperStore)
        assertEquals(500, freshPair.savings)

        val staleAmazon = storeJson(
            shortName = "Amazon",
            status = "stale",
            freshnessStatus = "older",
            isStale = true
        )
        val staleFlipkart = storeJson(
            shortName = "Flipkart",
            status = "stale",
            freshnessStatus = "older",
            isStale = true
        )
        val staleCases = listOf(
            comparisonJson(staleAmazon, freshFlipkart, comparisonAvailable = false),
            comparisonJson(freshAmazon, staleFlipkart, comparisonAvailable = false),
            comparisonJson(staleAmazon, staleFlipkart, comparisonAvailable = false)
        )
        for (root in staleCases) {
            val parsed = StoreComparisonRepository.parseJsonComparison(product, root)
            assertFalse(parsed.comparisonAvailable)
            assertEquals("None", parsed.cheaperStore)
            assertEquals(0, parsed.savings)
            assertNull(parsed.cheaperStoreNullable)
        }
        val parsedStaleAmazon = StoreComparisonRepository.parseJsonComparison(
            product,
            staleCases.first()
        )
        assertTrue(parsedStaleAmazon.amazon.available)
        assertTrue(parsedStaleAmazon.amazon.isStale)
        assertFalse(parsedStaleAmazon.amazon.isCurrentPrice)

        val unavailableResponse = StoreComparisonRepository.parseJsonComparison(
            product,
            comparisonJson(
                storeJson("Amazon", available = false, price = 0, status = "unavailable", freshnessStatus = "unknown", matchConfidence = "UNMATCHED", lastSyncedAt = null),
                unavailable,
                comparisonAvailable = false,
                matchConfidence = "UNMATCHED",
                status = "unavailable"
            )
        )
        assertFalse(unavailableResponse.amazon.available)
        assertEquals("Unavailable", unavailableResponse.amazon.formattedPrice)
        assertFalse(unavailableResponse.comparisonAvailable)
    }

    @Test
    fun unknownFreshnessTimestamps_failClosed_andVariantMismatchNeverWins() {
        val product = sampleProduct()
        val timestampCases = listOf(
            null,
            "invalid timestamp",
            "2026-12-12 09:00:00"
        )
        for (timestamp in timestampCases) {
            val unknownFreshness = storeJson(
                shortName = "Amazon",
                status = "stale",
                freshnessStatus = "unknown",
                isStale = true,
                lastSyncedAt = timestamp
            )
            val parsed = StoreComparisonRepository.parseJsonComparison(
                product,
                comparisonJson(unknownFreshness, storeJson("Flipkart"), comparisonAvailable = false)
            )
            assertTrue(parsed.amazon.isStale)
            assertEquals("unknown", parsed.amazon.freshnessStatus)
            assertFalse(parsed.amazon.isCurrentPrice)
            assertFalse(parsed.comparisonAvailable)
        }

        val variantMismatch = StoreComparisonRepository.parseJsonComparison(
            product,
            comparisonJson(
                storeJson("Amazon"),
                storeJson("Flipkart", matchConfidence = "VARIANT_MISMATCH"),
                comparisonAvailable = true,
                matchConfidence = "VARIANT_MISMATCH"
            )
        )
        assertFalse(variantMismatch.comparisonAvailable)
        assertEquals("None", variantMismatch.cheaperStore)
        assertEquals(0, variantMismatch.savings)
    }

    @Test
    fun repositoryCache_usesProductIdForReadWriteAndAvoidsNameCollisions() = runBlocking {
        StoreComparisonRepository.clearCache()
        val product = sampleProduct()
        val response = comparisonJson(
            storeJson("Amazon"),
            storeJson("Flipkart", price = 12495),
            comparisonAvailable = true
        )
        val fetchCount = AtomicInteger()

        assertEquals("dataset:${product.id}", StoreComparisonRepository.cacheKeyForProduct(product.id))
        val fetched = StoreComparisonRepository.getLiveStoreComparisonWithFetcher(product, false) {
            fetchCount.incrementAndGet()
            response
        }
        assertEquals(1, fetchCount.get())
        assertEquals(fetched, StoreComparisonRepository.getStoreComparison(product))

        val cached = StoreComparisonRepository.getLiveStoreComparisonWithFetcher(product, false) {
            fetchCount.incrementAndGet()
            null
        }
        assertEquals(1, fetchCount.get())
        assertEquals(fetched, cached)

        val sameNameDifferentId = product.copy(id = "different_${product.id}")
        val otherProduct = StoreComparisonRepository.getLiveStoreComparisonWithFetcher(sameNameDifferentId, false) {
            fetchCount.incrementAndGet()
            response
        }
        assertEquals(2, fetchCount.get())
        assertEquals(sameNameDifferentId.id, otherProduct.productId)
        assertEquals(fetched, StoreComparisonRepository.getStoreComparison(product))

        StoreComparisonRepository.invalidateProductCache(product.id)
        assertEquals("initial", StoreComparisonRepository.getStoreComparison(product).status)
        StoreComparisonRepository.clearCache()
    }

    @Test
    fun repositoryCache_coalescesRepeatedRequestsForTheSameProduct() = runBlocking {
        StoreComparisonRepository.clearCache()
        val product = sampleProduct()
        val response = comparisonJson(
            storeJson("Amazon"),
            storeJson("Flipkart", price = 12495),
            comparisonAvailable = true
        )
        val fetchCount = AtomicInteger()

        val results = coroutineScope {
            listOf(
                async {
                    StoreComparisonRepository.getLiveStoreComparisonWithFetcher(product, false) {
                        fetchCount.incrementAndGet()
                        Thread.sleep(100)
                        response
                    }
                },
                async {
                    StoreComparisonRepository.getLiveStoreComparisonWithFetcher(product, false) {
                        fetchCount.incrementAndGet()
                        Thread.sleep(100)
                        response
                    }
                }
            ).map { it.await() }
        }

        assertEquals(1, fetchCount.get())
        assertEquals(results[0], results[1])
        StoreComparisonRepository.clearCache()
    }

    @Test
    fun repositoryErrors_returnOfflineStateAndDoNotCacheFakePrices() = runBlocking {
        StoreComparisonRepository.clearCache()
        val product = sampleProduct()
        val apiError = StoreComparisonRepository.getLiveStoreComparisonWithFetcher(product, false) {
            comparisonJson(
                storeJson("Amazon"),
                storeJson("Flipkart", price = 12495),
                comparisonAvailable = true,
                status = "error"
            )
        }
        assertEquals("error", apiError.status)
        assertFalse(apiError.comparisonAvailable)
        assertFalse(apiError.amazon.available)
        assertFalse(apiError.flipkart.available)
        assertEquals("initial", StoreComparisonRepository.getStoreComparison(product).status)

        val offline = StoreComparisonRepository.getLiveStoreComparisonWithFetcher(product, false) {
            null
        }
        assertEquals("offline", offline.status)
        assertFalse(offline.comparisonAvailable)
        assertFalse(offline.amazon.available)
        assertEquals("Unavailable", offline.amazon.formattedPrice)
        val thrownOffline = StoreComparisonRepository.getLiveStoreComparisonWithFetcher(product, false) {
            throw IllegalStateException("simulated network failure")
        }
        assertEquals("offline", thrownOffline.status)
        assertFalse(thrownOffline.amazon.available)
        StoreComparisonRepository.clearCache()
    }
}
