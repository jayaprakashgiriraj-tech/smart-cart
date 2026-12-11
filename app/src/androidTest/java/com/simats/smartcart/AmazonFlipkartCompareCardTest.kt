package com.simats.smartcart

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.simats.smartcart.data.Product
import com.simats.smartcart.data.ProductStoreComparison
import com.simats.smartcart.data.StoreComparisonRepository
import com.simats.smartcart.data.StorePriceInfo
import com.simats.smartcart.ui.screens.AmazonFlipkartCompareCard
import org.junit.Rule
import org.junit.Test

class AmazonFlipkartCompareCardTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun successfulFetchUpdatesCardWithFreshRetailerPrices() {
        StoreComparisonRepository.clearCache()
        val product = Product(
            id = "ui_test_product",
            name = "Test Samsung Galaxy",
            brand = "Samsung",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹11,999",
            numericPrice = 11999
        )
        val amazon = freshStore(
            storeName = "Amazon India",
            shortName = "Amazon",
            price = 11995,
            isCheapest = true,
            appPackage = "com.amazon.mShop.android.shopping",
            accentColor = "#FF9900"
        )
        val flipkart = freshStore(
            storeName = "Flipkart",
            shortName = "Flipkart",
            price = 12495,
            isCheapest = false,
            appPackage = "com.flipkart.android",
            accentColor = "#2874F0"
        )
        val fetchedComparison = ProductStoreComparison(
            productId = product.id,
            productName = product.name,
            basePriceFormatted = "₹11,995",
            cheaperStore = "Amazon",
            savings = 500,
            savingsFormatted = "₹500",
            verdict = "Amazon is ₹500 cheaper.",
            amazon = amazon,
            flipkart = flipkart,
            comparisonAvailable = true,
            status = "success",
            cheaperStoreNullable = "Amazon",
            savingsNullable = 500,
            priceSource = "Scraped Dataset Price",
            isDatasetComparison = true,
            matchConfidence = "EXACT"
        )

        composeRule.setContent {
            AmazonFlipkartCompareCard(
                product = product,
                comparisonLoader = { fetchedComparison }
            )
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("₹11,995").assertIsDisplayed()
        composeRule.onNodeWithText("BEST PRICE · Amazon").assertIsDisplayed()
    }

    private fun freshStore(
        storeName: String,
        shortName: String,
        price: Int,
        isCheapest: Boolean,
        appPackage: String,
        accentColor: String
    ) = StorePriceInfo(
        storeName = storeName,
        shortName = shortName,
        productTitle = "Test Samsung Galaxy",
        price = price,
        formattedPrice = "₹${String.format("%,d", price)}",
        originalPrice = 0,
        formattedOriginalPrice = "—",
        discountPercent = "",
        isCheapest = isCheapest,
        rating = "—",
        ratingsCount = "",
        delivery = "In Stock",
        seller = "—",
        offer = "",
        buyUrl = "",
        appPackage = appPackage,
        accentColorHex = accentColor,
        available = true,
        dataSource = "scraped_dataset",
        isStale = false,
        rawPrice = price,
        isCheapestNullable = isCheapest,
        inStock = true,
        freshnessStatus = "recent",
        offerStatus = "available",
        matchConfidence = "EXACT"
    )
}
