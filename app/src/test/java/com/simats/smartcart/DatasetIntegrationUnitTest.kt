package com.simats.smartcart

import com.simats.smartcart.data.Product
import com.simats.smartcart.data.ProductCatalog
import com.simats.smartcart.data.StoreComparisonRepository
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class DatasetIntegrationUnitTest {

    private class FakeJSONArray(private val items: List<Any?>) : JSONArray() {
        override fun length(): Int = items.size
        override fun optString(index: Int): String = optString(index, "")
        override fun optString(index: Int, fallback: String): String {
            val v = items.getOrNull(index) ?: return fallback
            return v.toString()
        }
        override fun optJSONObject(index: Int): JSONObject? {
            return items.getOrNull(index) as? JSONObject
        }
    }

    private class FakeJSONObject(private val data: Map<String, Any?>) : JSONObject() {
        override fun has(name: String): Boolean = data.containsKey(name)
        override fun isNull(name: String): Boolean = !data.containsKey(name) || data[name] == null
        override fun optString(name: String): String = optString(name, "")
        override fun optString(name: String, fallback: String): String {
            val v = data[name] ?: return fallback
            return v.toString()
        }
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
    private fun jsonArr(vararg items: Any?): JSONArray = FakeJSONArray(items.toList())

    private fun sampleProduct(id: String = "amz_b0fn7qtrpy", name: String = "Samsung Galaxy M07"): Product {
        return Product(
            id = id,
            name = name,
            brand = "Samsung",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹11,999",
            numericPrice = 11999
        )
    }

    @Test
    fun fromBackendJson_mapsValidProduct_andHandlesMissingOrNullPrice() {
        val validJson = jsonObj(
            "id" to "amz_unit_test_1",
            "name" to "Samsung Galaxy Test 5G",
            "brand" to "Samsung",
            "category_name" to "Mobiles",
            "subcategory" to "Smartphones",
            "price_text" to "₹19,999",
            "numeric_price" to 19999,
            "rating" to "4.4",
            "specs" to "8GB RAM · 128GB",
            "image_url" to "https://example.com/p.jpg",
            "needs" to jsonArr("5G", "Camera")
        )
        val mapped = ProductCatalog.fromBackendJson(validJson)
        assertNotNull(mapped)
        assertEquals("amz_unit_test_1", mapped!!.id)
        assertEquals("Samsung Galaxy Test 5G", mapped.name)
        assertEquals("Samsung", mapped.brand)
        assertEquals("₹19,999", mapped.price)
        assertEquals(19999, mapped.numericPrice)
        assertEquals(listOf("5G", "Camera"), mapped.needs)

        val missingId = jsonObj("name" to "No ID Phone")
        assertNull(ProductCatalog.fromBackendJson(missingId))

        val missingName = jsonObj("id" to "amz_no_name")
        assertNull(ProductCatalog.fromBackendJson(missingName))

        val nullPrice = jsonObj("id" to "amz_null_price", "name" to "Null Price Phone", "numeric_price" to null)
        val mappedNullPrice = ProductCatalog.fromBackendJson(nullPrice)
        assertNotNull(mappedNullPrice)
        assertEquals(0, mappedNullPrice!!.numericPrice)
        assertEquals("Price unavailable", mappedNullPrice.price)
    }

    @Test
    fun dynamicRegistry_preservesStaticPrecedence_handlesDuplicates_andUnknownIds() {
        val staticFirst = ProductCatalog.products.first()
        val fakeStaticOverride = sampleProduct(id = staticFirst.id, name = "Fake Override")
        ProductCatalog.registerDynamicProduct(fakeStaticOverride)

        val resolvedStatic = ProductCatalog.findProductByIdOrName(staticFirst.id)
        assertNotNull(resolvedStatic)
        assertEquals(staticFirst.name, resolvedStatic!!.name)

        val dyn1 = sampleProduct(id = "amz_dyn_unit_1", name = "Dynamic Unit Phone 1")
        val dyn1Dup = sampleProduct(id = "amz_dyn_unit_1", name = "Duplicate Should Be Ignored")
        ProductCatalog.registerDynamicProduct(dyn1)
        ProductCatalog.registerDynamicProduct(dyn1Dup)

        val resolvedDyn = ProductCatalog.findProductByIdOrName("amz_dyn_unit_1")
        assertNotNull(resolvedDyn)
        assertEquals("Dynamic Unit Phone 1", resolvedDyn!!.name)

        val resolvedByName = ProductCatalog.findProductByIdOrName("Dynamic Unit Phone 1")
        assertNotNull(resolvedByName)
        assertEquals("amz_dyn_unit_1", resolvedByName!!.id)

        assertNull(ProductCatalog.findProductByIdOrName("nonexistent_id_xyz_999"))
    }

    @Test
    fun parseJsonComparison_datasetAmazonCheaper_andNotClassifiedLive() {
        val product = sampleProduct()
        val json = jsonObj(
            "status" to "success",
            "success" to true,
            "price_source" to "Scraped Dataset Price",
            "comparison_available" to true,
            "match_confidence" to "EXACT",
            "dataset_updated_at" to "2026-12-11 09:18:25",
            "message" to "Amazon is ₹166 cheaper in the scraped dataset.",
            "product" to jsonObj("base_price_formatted" to "₹11,999"),
            "comparison" to jsonObj(
                "comparison_available" to true,
                "cheaper_store" to "Amazon",
                "lowest_price" to 11999,
                "savings" to 166,
                "savings_formatted" to "₹166",
                "savings_percent" to 1.36,
                "savings_percent_basis" to "higher_store_price",
                "verdict" to "Amazon is ₹166 cheaper in the scraped dataset."
            ),
            "stores" to jsonObj(
                "amazon" to jsonObj(
                    "available" to true,
                    "store_name" to "Amazon India",
                    "short_name" to "Amazon",
                    "data_source" to "scraped_dataset",
                    "price_source" to "Scraped Dataset Price",
                    "status" to "available",
                    "price" to 11999,
                    "price_formatted" to "₹11,999",
                    "in_stock" to true,
                    "is_cheapest" to true,
                    "is_stale" to false,
                    "freshness_status" to "recent",
                    "last_synced_at" to "2026-12-11 09:18:25",
                    "match_confidence" to "EXACT",
                    "buy_url" to "https://www.amazon.in/dp/B0FN7QTRPY"
                ),
                "flipkart" to jsonObj(
                    "available" to true,
                    "store_name" to "Flipkart",
                    "short_name" to "Flipkart",
                    "data_source" to "scraped_dataset",
                    "price_source" to "Scraped Dataset Price",
                    "status" to "available",
                    "price" to 12165,
                    "price_formatted" to "₹12,165",
                    "in_stock" to true,
                    "is_cheapest" to false,
                    "is_stale" to false,
                    "freshness_status" to "recent",
                    "last_synced_at" to "2026-12-11 09:18:25",
                    "match_confidence" to "EXACT",
                    "buy_url" to "https://www.flipkart.com/p/itm0b84fbcd25ac9"
                )
            )
        )
        val comp = StoreComparisonRepository.parseJsonComparison(product, json)
        assertTrue(comp.comparisonAvailable)
        assertTrue(comp.isDatasetComparison)
        assertFalse(comp.isLiveComparison)
        assertEquals("Amazon", comp.cheaperStore)
        assertEquals(166, comp.savings)
        assertEquals(11999, comp.lowestPrice)
        assertEquals("Scraped Dataset Price", comp.priceSource)
        assertEquals(true, comp.amazon.isCheapestNullable)
        assertEquals(false, comp.flipkart.isCheapestNullable)
    }

    @Test
    fun parseJsonComparison_flipkartCheaper_andTie_handledSafely() {
        val product = sampleProduct("amz_b0fvw9b8gq", "Motorola G06 Power")
        val flpCheaperJson = jsonObj(
            "status" to "success",
            "comparison_available" to true,
            "match_confidence" to "EXACT",
            "price_source" to "Scraped Dataset Price",
            "comparison" to jsonObj(
                "comparison_available" to true,
                "cheaper_store" to "Flipkart",
                "lowest_price" to 11999,
                "savings" to 451,
                "savings_formatted" to "₹451",
                "verdict" to "Flipkart is ₹451 cheaper"
            ),
            "stores" to jsonObj(
                "amazon" to jsonObj("available" to true, "status" to "available", "data_source" to "scraped_dataset", "price" to 12450, "is_cheapest" to false, "is_stale" to false, "freshness_status" to "recent", "last_synced_at" to "2026-12-11 09:00:00", "in_stock" to true, "match_confidence" to "EXACT", "buy_url" to "https://www.amazon.in/dp/B0FVW9B8GQ"),
                "flipkart" to jsonObj("available" to true, "status" to "available", "data_source" to "scraped_dataset", "price" to 11999, "is_cheapest" to true, "is_stale" to false, "freshness_status" to "recent", "last_synced_at" to "2026-12-11 09:00:00", "in_stock" to true, "match_confidence" to "EXACT", "buy_url" to "https://www.flipkart.com/p/itm123")
            )
        )
        val compFlp = StoreComparisonRepository.parseJsonComparison(product, flpCheaperJson)
        assertEquals("Flipkart", compFlp.cheaperStore)
        assertEquals(451, compFlp.savings)
        assertFalse(compFlp.isLiveComparison)

        val tieJson = jsonObj(
            "status" to "success",
            "comparison_available" to true,
            "match_confidence" to "EXACT",
            "price_source" to "Scraped Dataset Price",
            "comparison" to jsonObj(
                "comparison_available" to true,
                "cheaper_store" to "Tie",
                "lowest_price" to 12000,
                "savings" to 0,
                "savings_formatted" to "₹0",
                "verdict" to "Same price"
            ),
            "stores" to jsonObj(
                "amazon" to jsonObj("available" to true, "status" to "available", "data_source" to "scraped_dataset", "price" to 12000, "is_cheapest" to true, "is_stale" to false, "freshness_status" to "recent", "last_synced_at" to "2026-12-11 09:00:00", "in_stock" to true, "match_confidence" to "EXACT", "buy_url" to "https://www.amazon.in/dp/X"),
                "flipkart" to jsonObj("available" to true, "status" to "available", "data_source" to "scraped_dataset", "price" to 12000, "is_cheapest" to true, "is_stale" to false, "freshness_status" to "recent", "last_synced_at" to "2026-12-11 09:00:00", "in_stock" to true, "match_confidence" to "EXACT", "buy_url" to "https://www.flipkart.com/p/Y")
            )
        )
        val compTie = StoreComparisonRepository.parseJsonComparison(product, tieJson)
        assertEquals("Tie", compTie.cheaperStore)
        assertEquals(0, compTie.savings)
    }

    @Test
    fun parseJsonComparison_oneSided_bothUnavailable_nullPrices_andMalformedJson() {
        val product = sampleProduct()

        val oneSidedJson = jsonObj(
            "status" to "success",
            "comparison_available" to false,
            "stores" to jsonObj(
                "amazon" to jsonObj("available" to true, "data_source" to "scraped_dataset", "price" to 11999, "is_cheapest" to false, "buy_url" to "https://www.amazon.in/dp/X"),
                "flipkart" to jsonObj("available" to false, "data_source" to "scraped_dataset", "price" to null, "is_cheapest" to false, "buy_url" to null)
            )
        )
        val oneSided = StoreComparisonRepository.parseJsonComparison(product, oneSidedJson)
        assertFalse(oneSided.comparisonAvailable)
        assertFalse(oneSided.isDatasetComparison)
        assertTrue(oneSided.amazon.available)
        assertFalse(oneSided.flipkart.available)
        assertNull(oneSided.flipkart.rawPrice)
        assertEquals("Unavailable", oneSided.flipkart.formattedPrice)

        val bothUnavailableJson = jsonObj(
            "status" to "unavailable",
            "comparison_available" to false,
            "stores" to jsonObj(
                "amazon" to jsonObj("available" to false, "price" to null, "buy_url" to null),
                "flipkart" to jsonObj("available" to false, "price" to null, "buy_url" to null)
            )
        )
        val bothMissing = StoreComparisonRepository.parseJsonComparison(product, bothUnavailableJson)
        assertFalse(bothMissing.comparisonAvailable)
        assertFalse(bothMissing.amazon.available)
        assertFalse(bothMissing.flipkart.available)
        assertNull(bothMissing.cheaperStoreNullable)

        val malformed = StoreComparisonRepository.parseJsonComparison(product, jsonObj())
        assertFalse(malformed.comparisonAvailable)
        assertFalse(malformed.amazon.available)
        assertFalse(malformed.flipkart.available)
        assertFalse(malformed.isLiveComparison)
    }
}
