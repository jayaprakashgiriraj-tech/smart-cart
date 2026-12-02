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
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var comparison by remember(product) {
        mutableStateOf(StoreComparisonRepository.getStoreComparison(product))
    }

    LaunchedEffect(product) {
        comparison = StoreComparisonRepository.getLiveStoreComparison(product)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E6F5))
    ) {
        val amzLive = comparison.amazon.available &&
                (comparison.amazon.rawPrice ?: 0) > 0 &&
                !comparison.amazon.isStale &&
                (comparison.amazon.dataSource == "live_rapidapi" || comparison.amazon.dataSource == "live_amazon_paapi")

        val flpLive = comparison.flipkart.available &&
                (comparison.flipkart.rawPrice ?: 0) > 0 &&
                !comparison.flipkart.isStale &&
                comparison.flipkart.dataSource == "live_affiliate"

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header Row: Store Comparison Title & Live Sync Indicator (FIXED: Never squished)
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
                            text = "Amazon & Flipkart Price Matrix",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E2135),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Amazon · Flipkart",
                            fontSize = 11.sp,
                            color = Color(0xFF7A8398),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Authentic Dynamic Status Pill (Never wraps or squishes)
                val badge = when {
                    amzLive && flpLive -> StatusBadgeConfig("Live Sync", Color(0xFF00C853), Color(0xFFE8F7F2), Color(0xFFC8ECE0), Color(0xFF1A8068))
                    amzLive && !flpLive -> StatusBadgeConfig("Amazon Live", Color(0xFF00C853), Color(0xFFE8F7F2), Color(0xFFC8ECE0), Color(0xFF1A8068))
                    flpLive && !amzLive -> StatusBadgeConfig("Flipkart Live", Color(0xFF00C853), Color(0xFFE8F7F2), Color(0xFFC8ECE0), Color(0xFF1A8068))
                    comparison.amazon.isStale || comparison.flipkart.isStale -> StatusBadgeConfig("Outdated", Color(0xFFFFA000), Color(0xFFFFF8E7), Color(0xFFFFECB3), Color(0xFFD97706))
                    comparison.amazon.dataSource == "database_cache" || comparison.flipkart.dataSource == "database_cache" -> StatusBadgeConfig("Cached", Color(0xFF5050F0), Color(0xFFEEF0FF), Color(0xFFD8DCF8), Color(0xFF5050F0))
                    comparison.status == "offline" -> StatusBadgeConfig("Offline", Color(0xFF8A94A6), Color(0xFFF0F2FA), Color(0xFFE0E4F0), Color(0xFF5A6478))
                    comparison.status == "initial" -> StatusBadgeConfig("Checking...", Color(0xFF5050F0), Color(0xFFEEF0FF), Color(0xFFD8DCF8), Color(0xFF5050F0))
                    else -> StatusBadgeConfig("Direct Links", Color(0xFF5050F0), Color(0xFFEEF0FF), Color(0xFFD8DCF8), Color(0xFF5050F0))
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

            // Best Deal Banner (Strictly shown only when genuine live comparison verdict is available)
            val hasValidComparison = amzLive && flpLive &&
                    comparison.comparisonAvailable &&
                    comparison.isLiveComparison &&
                    !comparison.cheaperStoreNullable.isNullOrBlank() &&
                    comparison.cheaperStoreNullable != "None" &&
                    (comparison.savingsNullable ?: -1) >= 0 &&
                    (comparison.amazon.rawPrice ?: 0) > 0 &&
                    (comparison.flipkart.rawPrice ?: 0) > 0

            if (hasValidComparison) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFF3FBF7),
                    border = BorderStroke(1.dp, Color(0xFFCCEFE2))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFD4F3E6)),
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
                                text = "🔥 Best Deal on ${comparison.cheaperStoreNullable} · Save ${comparison.savingsFormatted}!",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF1A8068)
                            )
                            if (comparison.verdict.isNotBlank()) {
                                Text(
                                    text = comparison.verdict,
                                    fontSize = 11.sp,
                                    color = Color(0xFF3F8A74),
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }
                }
            } else {
                // Neutral Informational Card when live two-store verdict is not active
                val infoTitle = when {
                    amzLive && !flpLive -> "Amazon Live Price"
                    flpLive && !amzLive -> "Flipkart Live Price"
                    comparison.amazon.available && comparison.flipkart.available -> "Store Quotes for Reference"
                    comparison.status == "offline" -> "Offline Mode"
                    comparison.status == "initial" -> "Checking Store Prices..."
                    else -> "Amazon & Flipkart Prices"
                }

                val infoSubtitle = when {
                    amzLive && !flpLive -> "Displaying genuine Amazon pricing. Open Flipkart below to check current price."
                    flpLive && !amzLive -> "Displaying genuine Flipkart pricing. Open Amazon below to check current price."
                    comparison.status == "offline" -> "Open Amazon or Flipkart below to check current store pricing."
                    comparison.status == "initial" -> "Fetching latest Amazon & Flipkart quotes..."
                    comparison.verdict.contains("unavailable", ignoreCase = true) ->
                        "Open Amazon or Flipkart below to check current store pricing and offers."
                    comparison.verdict.isNotBlank() -> comparison.verdict
                    else -> "Open Amazon or Flipkart below to check current store pricing."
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
            }

            if (!hasValidComparison) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFF3F5FA),
                    border = BorderStroke(1.dp, Color(0xFFE2E6F0))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = Color(0xFF5050F0),
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Retailer websites display current live prices and bank deals. Tap to view official listings directly.",
                            fontSize = 10.5.sp,
                            color = Color(0xFF4B5565),
                            lineHeight = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = if (amzLive && flpLive && comparison.isLiveComparison) "Live Store Prices" else "Amazon & Flipkart",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E2135)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Amazon & Flipkart Store Cards (Vertical Comparison Layout)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                listOf(comparison.amazon, comparison.flipkart).forEach { store ->
                    val isLowestStore = hasValidComparison &&
                            store.isCheapest &&
                            store.available &&
                            store.isCheapestNullable == true &&
                            (store.rawPrice ?: 0) > 0

                    StoreDetailCard(
                        storeInfo = store,
                        isLowest = isLowestStore,
                        onBuyClick = {
                            StoreComparisonRepository.openStoreProduct(
                                context = context,
                                url = store.buyUrl,
                                packageName = store.appPackage,
                                productName = product.name
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            val hasAnyStorePrice = (comparison.amazon.available && (comparison.amazon.rawPrice ?: 0) > 0) ||
                    (comparison.flipkart.available && (comparison.flipkart.rawPrice ?: 0) > 0)

            if (hasAnyStorePrice) {
                Spacer(modifier = Modifier.height(14.dp))

                // Quick Price Comparison Bar
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFF7F8FD),
                    border = BorderStroke(1.dp, Color(0xFFE6EBF5)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(comparison.amazon, comparison.flipkart).forEach { s ->
                            val isCheapestStore = hasValidComparison &&
                                    s.isCheapest &&
                                    s.available &&
                                    s.isCheapestNullable == true &&
                                    (s.rawPrice ?: 0) > 0
                            val barPrice = if (s.available && s.rawPrice != null && s.rawPrice > 0) s.formattedPrice else "Check site"

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = s.shortName,
                                    fontSize = 10.sp,
                                    fontWeight = if (isCheapestStore) FontWeight.ExtraBold else FontWeight.Medium,
                                    color = if (isCheapestStore) Color(0xFF1A8068) else Color(0xFF7A8398)
                                )
                                Text(
                                    text = barPrice,
                                    fontSize = 11.sp,
                                    fontWeight = if (isCheapestStore) FontWeight.ExtraBold else if (s.available && (s.rawPrice ?: 0) > 0) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isCheapestStore) Color(0xFF1A8068) else if (s.available && (s.rawPrice ?: 0) > 0) Color(0xFF1E2135) else Color(0xFF7A8398)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StoreDetailCard(
    storeInfo: StorePriceInfo,
    isLowest: Boolean,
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

    val cardBg = if (isLowest) Color(0xFFF9FFFC) else if (!isStoreAvailable) Color(0xFFFAFAFC) else Color(0xFFFAFBFF)
    val cardBorder = if (isLowest) Color(0xFF70CFAC) else if (!isStoreAvailable) Color(0xFFE8EBF2) else Color(0xFFE4E8F5)

    Card(
        modifier = modifier.clickable { onBuyClick() },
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

                    if (isLowest) {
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
                    } else if (!isStoreAvailable) {
                        if (storeInfo.isExactMatch) {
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
                            text = "View Price",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF475569),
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
                isStoreAvailable -> if (storeInfo.delivery.isNotBlank() && storeInfo.delivery != "—") storeInfo.delivery else "Check delivery options on site"
                storeInfo.isVariantMismatch -> "Product variant differs on store · Current price shown on site"
                storeInfo.isExactMatch -> "Verified direct product page · Current price shown on site"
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
                !isStoreAvailable && storeInfo.isExactMatch && isAmazon -> "Check Amazon Price"
                !isStoreAvailable && storeInfo.isExactMatch && isFlipkart -> "Check Flipkart Price"
                !isStoreAvailable && storeInfo.isExactMatch -> "Check ${storeInfo.shortName} Price"
                !isStoreAvailable && storeInfo.isVariantMismatch -> "Check ${storeInfo.shortName} (Variant Differs)"
                !isStoreAvailable -> "Search on ${storeInfo.shortName}"
                isAmazon && hasApp -> "Open Amazon App"
                isAmazon -> "Buy on Amazon"
                isFlipkart && hasApp -> "Open Flipkart App"
                isFlipkart -> "Buy on Flipkart"
                else -> "Buy on ${storeInfo.shortName}"
            }

            val cardButtonBg = when {
                isStoreAvailable -> storeBrandColor
                storeInfo.isExactMatch && isAmazon -> Color(0xFFFF9900)
                storeInfo.isExactMatch && isFlipkart -> Color(0xFF2874F0)
                storeInfo.isExactMatch -> storeBrandColor
                storeInfo.isVariantMismatch -> Color(0xFFD97706)
                else -> Color(0xFF6B7280)
            }

            val cardButtonTextColor = when {
                (isStoreAvailable || storeInfo.isExactMatch) && isAmazon -> Color(0xFF111111)
                else -> Color.White
            }

            Button(
                onClick = onBuyClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = cardButtonBg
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
