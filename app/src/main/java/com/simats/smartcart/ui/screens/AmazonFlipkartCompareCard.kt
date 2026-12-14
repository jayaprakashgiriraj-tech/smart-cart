package com.simats.smartcart.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.CompareArrows
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.smartcart.data.Product
import com.simats.smartcart.data.ProductStoreComparison
import com.simats.smartcart.data.StoreComparisonRepository
import com.simats.smartcart.data.StorePriceInfo

private data class StatusBadgeConfig(
    val text: String,
    val dotColor: Color,
    val bgColor: Color,
    val borderColor: Color,
    val textColor: Color
)

@Composable
fun AmazonFlipkartCompareCard(
    product: Product,
    modifier: Modifier = Modifier,
    comparisonLoader: suspend (Product) -> ProductStoreComparison = {
        StoreComparisonRepository.getLiveStoreComparison(it)
    }
) {
    val context = LocalContext.current
    var comparison by remember(product.id) {
        mutableStateOf(StoreComparisonRepository.getStoreComparison(product))
    }

    LaunchedEffect(product.id) {
        comparison = comparisonLoader(product)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E6F5))
    ) {
        val amzAvailable = comparison.amazon.available && (comparison.amazon.rawPrice ?: 0) > 0
        val flpAvailable = comparison.flipkart.available && (comparison.flipkart.rawPrice ?: 0) > 0

        val amzLive = comparison.amazon.isCurrentPrice &&
                (comparison.amazon.dataSource == "live_rapidapi" || comparison.amazon.dataSource == "live_amazon_paapi")
        val flpLive = comparison.flipkart.isCurrentPrice &&
                comparison.flipkart.dataSource == "live_affiliate"

        val hasDatasetOffer = comparison.amazon.isDatasetOffer ||
                comparison.flipkart.isDatasetOffer ||
                comparison.priceSource == "Scraped Dataset Price"

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header Row: Store Comparison Title & Provenance Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFEEF0FF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.CompareArrows,
                            contentDescription = null,
                            tint = Color(0xFF5050F0),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        Text(
                            text = "Amazon vs Flipkart",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E2135),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = when {
                                hasDatasetOffer -> comparison.priceSource ?: "Scraped Dataset Price"
                                comparison.isLiveComparison -> "Live Marketplace Comparison"
                                else -> "Amazon India & Flipkart"
                            },
                            fontSize = 11.sp,
                            color = Color(0xFF7A8398),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                val badge = when {
                    comparison.isLiveComparison || (amzLive && flpLive) ->
                        StatusBadgeConfig("Live", Color(0xFF00C853), Color(0xFFE8F7F2), Color(0xFFC8ECE0), Color(0xFF1A8068))
                    comparison.amazon.isStale || comparison.flipkart.isStale ->
                        StatusBadgeConfig("Outdated", Color(0xFFFFA000), Color(0xFFFFF8E7), Color(0xFFFFECB3), Color(0xFFD97706))
                    hasDatasetOffer && (amzAvailable || flpAvailable) ->
                        StatusBadgeConfig("Scraped Dataset", Color(0xFF5050F0), Color(0xFFEEF0FF), Color(0xFFD8DCF8), Color(0xFF5050F0))
                    amzLive || flpLive ->
                        StatusBadgeConfig("Live", Color(0xFF00C853), Color(0xFFE8F7F2), Color(0xFFC8ECE0), Color(0xFF1A8068))
                    amzAvailable || flpAvailable ->
                        StatusBadgeConfig("Available", Color(0xFF5050F0), Color(0xFFEEF0FF), Color(0xFFD8DCF8), Color(0xFF5050F0))
                    comparison.status == "offline" ->
                        StatusBadgeConfig("Offline", Color(0xFF8A94A6), Color(0xFFF0F2FA), Color(0xFFE0E4F0), Color(0xFF5A6478))
                    comparison.status == "initial" ->
                        StatusBadgeConfig("Checking...", Color(0xFF5050F0), Color(0xFFEEF0FF), Color(0xFFD8DCF8), Color(0xFF5050F0))
                    else ->
                        StatusBadgeConfig("Unavailable", Color(0xFF8A94A6), Color(0xFFF0F2FA), Color(0xFFE0E4F0), Color(0xFF5A6478))
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = badge.bgColor,
                    border = BorderStroke(1.dp, badge.borderColor)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(badge.dotColor)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = badge.text,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = badge.textColor,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            val isExactMatchComparison = comparison.matchConfidence.equals("EXACT", ignoreCase = true)
            val amzInStock = amzAvailable && comparison.amazon.inStock
            val flpInStock = flpAvailable && comparison.flipkart.inStock
            val amzCurrent = comparison.amazon.isCurrentPrice
            val flpCurrent = comparison.flipkart.isCurrentPrice

            val isTie = comparison.comparisonAvailable &&
                    isExactMatchComparison &&
                    amzCurrent &&
                    flpCurrent &&
                    amzInStock &&
                    flpInStock &&
                    comparison.cheaperStore.equals("Tie", ignoreCase = true)

            val hasExclusiveWinner = comparison.comparisonAvailable &&
                    isExactMatchComparison &&
                    amzCurrent &&
                    flpCurrent &&
                    amzInStock &&
                    flpInStock &&
                    !isTie &&
                    (comparison.cheaperStore.equals("Amazon", ignoreCase = true) ||
                     comparison.cheaperStore.equals("Flipkart", ignoreCase = true))

            val isProbableMatch = amzAvailable && flpAvailable &&
                    comparison.matchConfidence.equals("PROBABLE", ignoreCase = true)
            val isVariantMismatch = comparison.matchConfidence.equals("VARIANT_MISMATCH", ignoreCase = true)

            // Comparison Summary Banner
            when {
                hasExclusiveWinner -> {
                    val pctText = comparison.savingsPercent?.takeIf { it > 0.0 }?.let { " (${it}%)" } ?: ""
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFE8F7F2),
                        border = BorderStroke(1.dp, Color(0xFFB7E4D4))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFD0EFE4)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.LocalOffer,
                                    contentDescription = null,
                                    tint = Color(0xFF1A8068),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "BEST PRICE · ${comparison.cheaperStore}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF1A8068)
                                )
                                Text(
                                    text = "Save ${comparison.savingsFormatted}$pctText compared to the higher store price.",
                                    fontSize = 11.sp,
                                    color = Color(0xFF235D4E),
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
                isTie -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFEEF0FF),
                        border = BorderStroke(1.dp, Color(0xFFD8DCF8))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = Color(0xFF5050F0),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Same Price on Both Stores",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E2135)
                                )
                                Text(
                                    text = "Both Amazon and Flipkart list ${comparison.lowestPrice?.let { com.simats.smartcart.data.ProductCatalog.formatIndianRupees(it) } ?: comparison.amazon.formattedPrice}.",
                                    fontSize = 11.sp,
                                    color = Color(0xFF5A6478),
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
                isProbableMatch -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFFFF8E7),
                        border = BorderStroke(1.dp, Color(0xFFFFECB3))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.WarningAmber,
                                contentDescription = null,
                                tint = Color(0xFFD97706),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Probable Match — Verify Variant",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFB45309)
                                )
                                Text(
                                    text = comparison.matchReason ?: "Some variant specs (RAM, storage, or colour) could not be confirmed across both stores.",
                                    fontSize = 11.sp,
                                    color = Color(0xFF92400E),
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
                isVariantMismatch -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFFFF8E7),
                        border = BorderStroke(1.dp, Color(0xFFFFECB3))
                    ) {
                        Text(
                            text = comparison.matchReason ?: "Retailer offer variant differs from the selected product. Prices are shown for reference only.",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            fontSize = 11.sp,
                            color = Color(0xFF92400E),
                            lineHeight = 15.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
                !amzAvailable && !flpAvailable -> {
                    val infoTitle = when (comparison.status) {
                        "offline" -> "Offline Mode"
                        "initial" -> "Checking Store Prices..."
                        else -> "Price comparison unavailable"
                    }
                    val infoSubtitle = when (comparison.status) {
                        "offline" -> comparison.message ?: "Could not reach backend comparison service."
                        "initial" -> "Fetching Amazon and Flipkart dataset prices..."
                        else -> comparison.message ?: "No Amazon or Flipkart dataset prices found for this product."
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFF7F8FD),
                        border = BorderStroke(1.dp, Color(0xFFE2E6F5))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFEEF0FF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = null,
                                    tint = Color(0xFF5050F0),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = infoTitle,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E2135)
                                )
                                Text(
                                    text = infoSubtitle,
                                    fontSize = 11.sp,
                                    color = Color(0xFF5A6478),
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            if (hasDatasetOffer && !comparison.datasetUpdatedAt.isNullOrBlank()) {
                val anyStale = comparison.amazon.isStale || comparison.flipkart.isStale
                val freshnessLabel = if (anyStale) "Older stored price (not live)" else "Recently synced stored price (not live)"
                Text(
                    text = "$freshnessLabel · DB updated: ${comparison.datasetUpdatedAt}",
                    fontSize = 10.sp,
                    color = if (anyStale) Color(0xFFB45309) else Color(0xFF7A8398),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            val amzIsLowest = hasExclusiveWinner &&
                    comparison.cheaperStore.equals("Amazon", ignoreCase = true) &&
                    comparison.amazon.isCheapestNullable == true
            val flpIsLowest = hasExclusiveWinner &&
                    comparison.cheaperStore.equals("Flipkart", ignoreCase = true) &&
                    comparison.flipkart.isCheapestNullable == true

            // Render both Amazon and Flipkart Store Cards
            StoreDetailCard(
                storeInfo = comparison.amazon,
                isLowest = amzIsLowest,
                isExactProductMatch = isExactMatchComparison,
                onBuyClick = {
                    if (amzAvailable && comparison.amazon.buyUrl.isNotBlank()) {
                        StoreComparisonRepository.openStoreProduct(
                            context = context,
                            url = comparison.amazon.buyUrl,
                            packageName = comparison.amazon.appPackage,
                            productName = product.name
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            StoreDetailCard(
                storeInfo = comparison.flipkart,
                isLowest = flpIsLowest,
                isExactProductMatch = isExactMatchComparison,
                onBuyClick = {
                    if (flpAvailable && comparison.flipkart.buyUrl.isNotBlank()) {
                        StoreComparisonRepository.openStoreProduct(
                            context = context,
                            url = comparison.flipkart.buyUrl,
                            packageName = comparison.flipkart.appPackage,
                            productName = product.name
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun StoreDetailCard(
    storeInfo: StorePriceInfo,
    isLowest: Boolean,
    isExactProductMatch: Boolean,
    onBuyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isAmazon = storeInfo.shortName == "Amazon"
    val isFlipkart = storeInfo.shortName == "Flipkart"

    val isStoreAvailable = storeInfo.available && storeInfo.rawPrice != null && storeInfo.rawPrice > 0

    val hasApp = remember(storeInfo.shortName) {
        when (storeInfo.shortName) {
            "Amazon" -> StoreComparisonRepository.getInstalledAmazonPackage(context) != null
            "Flipkart" -> StoreComparisonRepository.isFlipkartInstalled(context)
            else -> false
        }
    }

    val storeBrandColor = when (storeInfo.shortName) {
        "Amazon" -> Color(0xFFFF9900)
        else -> Color(0xFF2874F0) // Flipkart
    }

    val storePillBg = when (storeInfo.shortName) {
        "Amazon" -> Color(0xFF131921)
        else -> Color(0xFF2874F0)
    }

    val isStoreLive = isStoreAvailable &&
            !storeInfo.isStale &&
            ((storeInfo.shortName == "Amazon" && (storeInfo.dataSource == "live_rapidapi" || storeInfo.dataSource == "live_amazon_paapi")) ||
             (storeInfo.shortName == "Flipkart" && storeInfo.dataSource == "live_affiliate"))

    val isStoreDataset = isStoreAvailable && storeInfo.dataSource == "scraped_dataset"
    val canOpenRetailer = isStoreAvailable && storeInfo.urlValid && storeInfo.buyUrl.isNotBlank()

    val cardBg = if (isLowest) Color(0xFFF9FFFC) else if (!isStoreAvailable) Color(0xFFFAFAFC) else Color(0xFFFAFBFF)
    val cardBorder = if (isLowest) Color(0xFF70CFAC) else if (!isStoreAvailable) Color(0xFFE8EBF2) else Color(0xFFE4E8F5)

    Card(
        modifier = if (canOpenRetailer) modifier.clickable { onBuyClick() } else modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(if (isLowest) 1.5.dp else 1.dp, cardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Header Row: Store Pill + Status Pill on left, Price on right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Store Brand Badge
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(storePillBg)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = storeInfo.shortName,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false
                        )
                        if (hasApp && isStoreAvailable) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "⚡",
                                fontSize = 11.sp
                            )
                        }
                    }

                    if (isLowest && storeInfo.inStock) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFE6F7F0))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "LOWEST",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF1A8068),
                                letterSpacing = 0.5.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    } else if (isStoreAvailable && !storeInfo.inStock) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFFEE2E2))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "OUT OF STOCK",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB91C1C),
                                letterSpacing = 0.5.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    } else if (!isStoreAvailable) {
                        if (storeInfo.isExactMatch && isExactProductMatch) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFEEF0FF))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "DIRECT",
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF5050F0),
                                    letterSpacing = 0.5.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    } else if (storeInfo.isStale) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFFFF8E7))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "OUTDATED",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFD97706),
                                letterSpacing = 0.5.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    } else if (isStoreDataset) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFEEF0FF))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "DATASET",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF5050F0),
                                letterSpacing = 0.5.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    } else if (storeInfo.dataSource == "database_cache") {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFEEF0FF))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "CACHED",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF5050F0),
                                letterSpacing = 0.5.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    } else if (isStoreLive) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFE8F7F2))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "LIVE",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1A8068),
                                letterSpacing = 0.5.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                // Price & MRP cleanly aligned right
                Column(horizontalAlignment = Alignment.End) {
                    if (isStoreAvailable) {
                        Text(
                            text = storeInfo.formattedPrice,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isLowest) Color(0xFF1A8068) else Color(0xFF1E2135),
                            maxLines = 1,
                            softWrap = false
                        )
                        if (storeInfo.isStale) {
                            Text(
                                text = "Last known · not current",
                                fontSize = 9.sp,
                                color = Color(0xFFB45309),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        if ((storeInfo.originalPrice > (storeInfo.rawPrice ?: 0) && storeInfo.formattedOriginalPrice != "—" && storeInfo.formattedOriginalPrice.isNotBlank()) || storeInfo.discountPercent.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (storeInfo.originalPrice > (storeInfo.rawPrice ?: 0) && storeInfo.formattedOriginalPrice != "—" && storeInfo.formattedOriginalPrice.isNotBlank()) {
                                    Text(
                                        text = storeInfo.formattedOriginalPrice,
                                        fontSize = 10.sp,
                                        color = Color(0xFF9AA2B5),
                                        style = TextStyle(textDecoration = TextDecoration.LineThrough)
                                    )
                                }
                                if (storeInfo.discountPercent.isNotBlank()) {
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = storeInfo.discountPercent,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFD32F2F)
                                    )
                                }
                            }
                        }
                    } else {
                        Text(
                            text = "Price unavailable",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF8A94A6),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Store Product Title Variant
            Text(
                text = storeInfo.productTitle,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1E2135),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Rating & Review Count (shown only when genuine rating exists)
            if (isStoreAvailable && storeInfo.rating != "—" && storeInfo.rating.isNotBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Star,
                        contentDescription = null,
                        tint = Color(0xFFFFB800),
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "${storeInfo.rating}${if (storeInfo.ratingsCount.isNotBlank()) " (${storeInfo.ratingsCount})" else ""}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF5A647A)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            // Delivery Info
            val cardDelivery = when {
                storeInfo.isVariantMismatch || !isExactProductMatch -> "Variant not confirmed · price shown for reference only"
                isStoreAvailable -> if (storeInfo.delivery.isNotBlank() && storeInfo.delivery != "—") storeInfo.delivery else "Check delivery options on site"
                storeInfo.isExactMatch && isExactProductMatch -> "Verified direct product page · Current price shown on site"
                else -> "Check current price & offers on site"
            }

            Text(
                text = cardDelivery,
                fontSize = 10.sp,
                color = if (isStoreAvailable) Color(0xFF2C3E50) else Color(0xFF8A94A6),
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 13.sp
            )

            // Bank / Card Offer (Only show when genuine offer text exists)
            if (isStoreAvailable && storeInfo.offer.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFF1F3FB))
                        .padding(horizontal = 6.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = storeInfo.offer,
                        fontSize = 9.sp,
                        color = Color(0xFF4C556D),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Buy Action Button
            val buttonText = when {
                isStoreAvailable && (!storeInfo.urlValid || storeInfo.buyUrl.isBlank()) -> "Link Unavailable"
                !canOpenRetailer -> "Price Unavailable"
                isAmazon && hasApp -> "Open Amazon App"
                isAmazon -> "Buy on Amazon"
                isFlipkart && hasApp -> "Open Flipkart App"
                isFlipkart -> "Buy on Flipkart"
                else -> "Buy on ${storeInfo.shortName}"
            }

            val cardButtonBg = when {
                canOpenRetailer -> storeBrandColor
                else -> Color(0xFFE2E6F0)
            }

            val cardButtonTextColor = when {
                !canOpenRetailer -> Color(0xFF7A8398)
                isAmazon -> Color(0xFF111111)
                else -> Color.White
            }

            Button(
                onClick = onBuyClick,
                enabled = canOpenRetailer,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = cardButtonBg,
                    disabledContainerColor = cardButtonBg,
                    disabledContentColor = cardButtonTextColor
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = buttonText,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = cardButtonTextColor,
                        maxLines = 1,
                        softWrap = false
                    )
                    if (canOpenRetailer) {
                        Spacer(modifier = Modifier.width(5.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                            contentDescription = null,
                            tint = cardButtonTextColor,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AmazonFlipkartCompareSheet(
    product: Product,
    onDismiss: () -> Unit
) {
    val modalBottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = modalBottomSheetState,
        containerColor = Color.White,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Compare Stores",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1E2135)
                    )
                    Text(
                        text = product.name,
                        fontSize = 13.sp,
                        color = Color(0xFF7A8398)
                    )
                }

                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close",
                        tint = Color(0xFF7A8398)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            AmazonFlipkartCompareCard(product = product)

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5050F0))
            ) {
                Text(
                    text = "Close",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun rememberDatasetStoreComparison(product: Product): ProductStoreComparison {
    var comparison by remember(product.id) {
        mutableStateOf(StoreComparisonRepository.getStoreComparison(product))
    }
    LaunchedEffect(product.id) {
        if (comparison.status == "initial") {
            comparison = StoreComparisonRepository.getLiveStoreComparison(product)
        }
    }
    return comparison
}

@Composable
fun QuickStoreComparisonPill(
    product: Product,
    modifier: Modifier = Modifier
) {
    val storeComp = rememberDatasetStoreComparison(product)
    val amzOk = storeComp.amazon.available && (storeComp.amazon.rawPrice ?: 0) > 0
    val flpOk = storeComp.flipkart.available && (storeComp.flipkart.rawPrice ?: 0) > 0
    val amzText = when {
        storeComp.status == "initial" && !amzOk -> "..."
        amzOk -> storeComp.amazon.formattedPrice
        else -> "Unavailable"
    }
    val flpText = when {
        storeComp.status == "initial" && !flpOk -> "..."
        flpOk -> storeComp.flipkart.formattedPrice
        else -> "Unavailable"
    }
    val showSavings = storeComp.comparisonAvailable && storeComp.savings > 0
    val anyStale = (amzOk && storeComp.amazon.isStale) || (flpOk && storeComp.flipkart.isStale)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFFF3F5FC))
            .padding(horizontal = 6.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Amz $amzText",
                fontSize = 9.sp,
                fontWeight = if (storeComp.amazon.isCheapest && showSavings) FontWeight.Bold else FontWeight.Normal,
                color = if (storeComp.amazon.isCheapest && showSavings) Color(0xFF1A8068) else Color(0xFF5A6478),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(text = " · ", fontSize = 9.sp, color = Color(0xFF9AA4B8))
            Text(
                text = "Flp $flpText",
                fontSize = 9.sp,
                fontWeight = if (storeComp.flipkart.isCheapest && showSavings) FontWeight.Bold else FontWeight.Normal,
                color = if (storeComp.flipkart.isCheapest && showSavings) Color(0xFF1A8068) else Color(0xFF5A6478),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        when {
            showSavings -> Text(
                text = "Save ${storeComp.savingsFormatted}",
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A8068)
            )
            anyStale -> Text(
                text = "Outdated",
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFB45309)
            )
        }
    }
}
