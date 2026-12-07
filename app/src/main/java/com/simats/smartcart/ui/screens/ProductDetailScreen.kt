package com.simats.smartcart.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.smartcart.data.Product
import com.simats.smartcart.data.ProductCatalog
import com.simats.smartcart.data.WishlistRepository
import com.simats.smartcart.data.priceHistory
import com.simats.smartcart.network.AuthNetworkClient
import com.simats.smartcart.ui.components.ProductThumbnail
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

data class MatchProductDetail(
    val name: String,
    val brand: String = "",
    val category: String = "",
    val subcategory: String = "",
    val price: String,
    val rating: String,
    val recIndex: String,
    val categoryBadge: String,
    val categoryIcon: ImageVector,
    val decisionTag: String,
    val decisionTagBg: Color,
    val decisionTagText: Color,
    val spec1: String,
    val spec2: String,
    val spec3: String,
    val matchPercentage: String,
    val matchProgress: Float,
    val valueScore: String,
    val whyText: String,
    val needs: List<String> = emptyList()
)

val matchProductsList = listOf(
    MatchProductDetail(
        name = "JBL Tune 510BT",
        price = "₹2,372",
        rating = "4.1",
        recIndex = "Recommendation 1 of 3",
        categoryBadge = "BEST FOR ONLINE CLASSES",
        categoryIcon = Icons.Outlined.AutoAwesome,
        decisionTag = "BUY",
        decisionTagBg = Color(0xFFE6F5F0),
        decisionTagText = Color(0xFF1A8068),
        spec1 = "40 hours\nbattery",
        spec2 = "160 g\non-ear",
        spec3 = "Multi-point\nconnection",
        matchPercentage = "92%",
        matchProgress = 0.92f,
        valueScore = "8.6 /10",
        whyText = "Fits your budget, with a clear call mic and enough battery for a full week of classes."
    ),
    MatchProductDetail(
        name = "Soundcore H30i",
        price = "₹2,499",
        rating = "4.2",
        recIndex = "Recommendation 2 of 3",
        categoryBadge = "BATTERY LIFE PICK",
        categoryIcon = Icons.Outlined.BatteryChargingFull,
        decisionTag = "CONSIDER",
        decisionTagBg = Color(0xFFFFF7E6),
        decisionTagText = Color(0xFFB78103),
        spec1 = "70 hours\nbattery",
        spec2 = "183 g\non-ear",
        spec3 = "Multi-point\nconnection",
        matchPercentage = "88%",
        matchProgress = 0.88f,
        valueScore = "8.2 /10",
        whyText = "Best battery life here, but the mic is less consistent in noisy study spaces."
    ),
    MatchProductDetail(
        name = "boAt Rockerz 450",
        price = "₹1,499",
        rating = "4.1",
        recIndex = "Recommendation 3 of 3",
        categoryBadge = "BUDGET-FRIENDLY PICK",
        categoryIcon = Icons.Outlined.AccountBalanceWallet,
        decisionTag = "CONSIDER",
        decisionTagBg = Color(0xFFFFF7E6),
        decisionTagText = Color(0xFFB78103),
        spec1 = "15 hours\nbattery",
        spec2 = "168 g\non-ear",
        spec3 = "Single\nconnection",
        matchPercentage = "84%",
        matchProgress = 0.84f,
        valueScore = "7.6 /10",
        whyText = "Saves ₹1,301 from your budget; shorter battery life means charging more often."
    )
)

@Composable
fun ProductDetailScreen(
    productName: String = "JBL Tune 510BT",
    onBackClick: () -> Unit = {},
    onViewDetailsClick: (String) -> Unit = {},
    onCompareClick: (String, String) -> Unit = { _, _ -> }
) {
    var showCompareSheet by remember { mutableStateOf(false) }
    var retryTrigger by remember { mutableIntStateOf(0) }

    val decodedIdentifier = remember(productName) {
        try {
            java.net.URLDecoder.decode(productName, "UTF-8").trim()
        } catch (_: Exception) {
            productName.trim()
        }
    }

    var resolvedCatalogProduct by remember(decodedIdentifier) {
        mutableStateOf(ProductCatalog.findProductByIdOrName(decodedIdentifier))
    }
    var isLoadingProduct by remember(decodedIdentifier) {
        mutableStateOf(resolvedCatalogProduct == null && decodedIdentifier.isNotBlank())
    }
    var notFoundError by remember(decodedIdentifier) { mutableStateOf(decodedIdentifier.isBlank()) }
    var networkError by remember(decodedIdentifier) { mutableStateOf<String?>(null) }

    LaunchedEffect(decodedIdentifier, retryTrigger) {
        if (resolvedCatalogProduct != null || decodedIdentifier.isBlank()) {
            isLoadingProduct = false
            return@LaunchedEffect
        }
        isLoadingProduct = true
        notFoundError = false
        networkError = null

        val fetchResult = withContext(Dispatchers.IO) {
            var got404 = false
            for (baseUrl in AuthNetworkClient.CANDIDATE_URLS) {
                val endpoint = "$baseUrl/products/detail.php?id=${Uri.encode(decodedIdentifier)}"
                try {
                    val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 4000
                        readTimeout = 4000
                        requestMethod = "GET"
                    }
                    val code = conn.responseCode
                    if (code in 200..299) {
                        val body = BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
                        val json = JSONObject(body)
                        val prodObj = json.optJSONObject("product")
                        val mapped = if (json.optBoolean("success", false) && prodObj != null) {
                            ProductCatalog.fromBackendJson(prodObj)
                        } else null
                        if (mapped != null) {
                            ProductCatalog.registerDynamicProduct(mapped)
                            return@withContext Triple(mapped, false, null)
                        }
                    } else if (code == 404) {
                        got404 = true
                        break
                    }
                } catch (_: Exception) {
                    // try next host candidate
                }
            }
            if (got404) {
                Triple(null, true, null)
            } else {
                Triple(null, false, "Unable to load product details. Please check your connection.")
            }
        }

        resolvedCatalogProduct = fetchResult.first
        notFoundError = fetchResult.second
        networkError = fetchResult.third
        isLoadingProduct = false
    }

    if (resolvedCatalogProduct == null) {
        Scaffold(containerColor = Color(0xFFFAFBFF)) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (isLoadingProduct) {
                    CircularProgressIndicator(color = Color(0xFF5050F0))
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Loading product details...",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1E2135)
                    )
                } else {
                    Icon(
                        imageVector = if (notFoundError) Icons.Outlined.SearchOff else Icons.Outlined.WifiOff,
                        contentDescription = null,
                        tint = Color(0xFF5050F0),
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (notFoundError) "Product not found" else "Could not load product",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E2135)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = networkError ?: "No matching product was found for \"$decodedIdentifier\".",
                        fontSize = 13.sp,
                        color = Color(0xFF7A8398),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = onBackClick) {
                            Text("Go Back")
                        }
                        if (!notFoundError) {
                            Button(
                                onClick = { retryTrigger++ },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5050F0))
                            ) {
                                Text("Retry")
                            }
                        }
                    }
                }
            }
        }
        return
    }

    val activeCatalogProduct = resolvedCatalogProduct!!

    val currentProductDetail = remember(activeCatalogProduct) {
        val existing = matchProductsList.find { it.name.equals(activeCatalogProduct.name, ignoreCase = true) }
        if (existing != null) {
            existing.copy(price = activeCatalogProduct.price, rating = activeCatalogProduct.rating)
        } else {
            val icon = when (activeCatalogProduct.category) {
                "Mobiles" -> Icons.Outlined.Smartphone
                "Laptops" -> Icons.Outlined.Laptop
                "Audio" -> if (activeCatalogProduct.subcategory == "Speakers") Icons.Outlined.Speaker else Icons.Outlined.Headphones
                "Fashion" -> if (activeCatalogProduct.needs.contains("Watches")) Icons.Outlined.Watch else if (activeCatalogProduct.needs.contains("Accessories")) Icons.Outlined.ShoppingBag else Icons.Outlined.Checkroom
                "Home Appliances" -> Icons.Outlined.Kitchen
                else -> Icons.Outlined.AutoAwesome
            }
            val specParts = activeCatalogProduct.specs.split("·").map { it.trim() }.filter { it.isNotBlank() }
            val s1 = specParts.getOrNull(0) ?: activeCatalogProduct.category.ifBlank { "Product" }
            val s2 = specParts.getOrNull(1) ?: activeCatalogProduct.subcategory.ifBlank { "Details" }
            val s3 = specParts.getOrNull(2) ?: activeCatalogProduct.brand.ifBlank { "Verified" }
            MatchProductDetail(
                name = activeCatalogProduct.name,
                brand = activeCatalogProduct.brand,
                category = activeCatalogProduct.category,
                subcategory = activeCatalogProduct.subcategory,
                price = activeCatalogProduct.price,
                rating = activeCatalogProduct.rating,
                recIndex = "Product Details",
                categoryBadge = activeCatalogProduct.bestFor.uppercase(),
                categoryIcon = icon,
                decisionTag = "BUY",
                decisionTagBg = Color(0xFFE6F5F0),
                decisionTagText = Color(0xFF1A8068),
                spec1 = s1,
                spec2 = s2,
                spec3 = s3,
                matchPercentage = activeCatalogProduct.matchScore,
                matchProgress = (activeCatalogProduct.matchPercentage / 100f).coerceIn(0f, 1f),
                valueScore = "${activeCatalogProduct.valueScore} /10",
                whyText = activeCatalogProduct.recommendationSummary.ifBlank { activeCatalogProduct.description },
                needs = activeCatalogProduct.needs
            )
        }
    }

    var currentIndex by remember {
        val initial = matchProductsList.indexOfFirst { it.name.equals(activeCatalogProduct.name, ignoreCase = true) }
        mutableIntStateOf(if (initial >= 0) initial else 0)
    }

    val product = if (matchProductsList.any { it.name.equals(activeCatalogProduct.name, ignoreCase = true) }) {
        matchProductsList[currentIndex]
    } else {
        currentProductDetail
    }

    Scaffold(
        containerColor = Color(0xFFFAFBFF)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                            tint = Color(0xFF1E2135)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Your best matches",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF1E2135)
                        )
                        Text(
                            text = if (product.brand.isNotBlank()) "${product.brand} · ${product.subcategory}" else product.recIndex,
                            fontSize = 11.sp,
                            color = Color(0xFF7A8398)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    val isFav = WishlistRepository.isWishlisted(product.name)
                    IconButton(
                        onClick = { WishlistRepository.toggleWishlist(product.name) },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (isFav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Wishlist",
                            tint = if (isFav) Color(0xFFE53935) else Color(0xFF5050F0),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = { },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = "Filter",
                            tint = Color(0xFF5050F0),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Disclaimer Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFEEF0FF))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = Color(0xFF5050F0),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Illustrative data - not live retailer or review data",
                    fontSize = 11.sp,
                    color = Color(0xFF5050F0),
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Sub-header Description & Tags
            Text(
                text = if (product.brand.isNotBlank()) "${product.brand} ${product.subcategory} tailored to your priorities." else "Products that fit your priorities.",
                fontSize = 13.sp,
                color = Color(0xFF7A8398)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val tags = product.needs.ifEmpty { listOf(product.category.ifBlank { "Top match" }, product.subcategory.ifBlank { "Recommended" }, "Best match") }
                tags.take(3).forEachIndexed { idx, tagText ->
                    TagChip(text = tagText, isBestMatch = idx == 2 || tagText.contains("Match", ignoreCase = true))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main Product Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFECEFF8))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    // Badge Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f, fill = false),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = product.categoryIcon,
                                contentDescription = null,
                                tint = Color(0xFF5050F0),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = product.categoryBadge,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF5050F0),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Decision Tag Badge (BUY or CONSIDER)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(product.decisionTagBg)
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (product.decisionTag == "BUY") "✓ BUY" else "— CONSIDER",
                                color = product.decisionTagText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Large Image Box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFFF5F6FA)),
                        contentAlignment = Alignment.Center
                    ) {
                        val catalogImageUrl = ProductCatalog.findProductByNameOrNull(product.name)?.imageUrl
                        ProductThumbnail(
                            imageUrl = catalogImageUrl,
                            contentDescription = product.name,
                            fallbackIcon = product.categoryIcon,
                            modifier = Modifier.fillMaxSize(),
                            iconSize = 90.dp,
                            iconTint = Color(0xFF2A2A2A),
                            imagePadding = 12.dp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Product Name
                    Text(
                        text = product.name,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1E2135)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Price & Rating
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = product.price,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF1E2135)
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Star,
                                contentDescription = "Rating",
                                tint = Color(0xFFFFB800),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = product.rating,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E2135)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "sample rating",
                                fontSize = 11.sp,
                                color = Color(0xFF7A8398)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Lowest & Highest Price Sold Quick Strip
                    val priceHist = remember(activeCatalogProduct.id) {
                        activeCatalogProduct.priceHistory
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFF4F6FC))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF00C853))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Lowest: ${priceHist.lowestPriceFormatted}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1A8068)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "·", fontSize = 11.sp, color = Color(0xFF9AA4B8))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Peak: ${priceHist.highestPriceFormatted}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFC8422A)
                            )
                        }
                        Text(
                            text = "Sample price range",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF5050F0)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // LIVE AMAZON VS FLIPKART PRICE COMPARISON
                    AmazonFlipkartCompareCard(product = activeCatalogProduct)

                    Spacer(modifier = Modifier.height(16.dp))

                    // Feature Boxes
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FeatureBox(text = product.spec1, modifier = Modifier.weight(1f))
                        FeatureBox(text = product.spec2, modifier = Modifier.weight(1f))
                        FeatureBox(text = product.spec3, modifier = Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Match Progress & Value Score
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Your match",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF5050F0)
                                )
                                Text(
                                    text = product.matchPercentage,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF5050F0)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { product.matchProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape),
                                color = Color(0xFF5050F0),
                                trackColor = Color(0xFFEEF0FF)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = product.valueScore,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF5050F0)
                            )
                            Text(
                                text = "Value for money",
                                fontSize = 10.sp,
                                color = Color(0xFF7A8398)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Why it matches you
                    Text(
                        text = "Why it matches you",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E2135)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = product.whyText,
                        fontSize = 12.sp,
                        color = Color(0xFF7A8398),
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onViewDetailsClick(activeCatalogProduct.id) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5050F0)),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("View Details", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }

                        OutlinedButton(
                            onClick = { showCompareSheet = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color(0xFFE2E6F5)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF5050F0))
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Compare", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Footer Match Navigation (Previous / Next)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (currentIndex > 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { currentIndex-- }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Previous match",
                            tint = Color(0xFF5050F0),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Previous match",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF5050F0)
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                if (currentIndex < matchProductsList.size - 1) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { currentIndex++ }
                    ) {
                        Text(
                            text = "Next match",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF5050F0)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = "Next match",
                            tint = Color(0xFF5050F0),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable {
                            val rivalId = ProductCatalog.getSimilarProducts(activeCatalogProduct).firstOrNull()?.id ?: "mob_ip15"
                            onCompareClick(activeCatalogProduct.id, rivalId)
                        }
                    ) {
                        Text(
                            text = "Compare your shortlist",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF5050F0)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = "Compare shortlist",
                            tint = Color(0xFF5050F0),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        if (showCompareSheet) {
            CompareProductSheet(
                baseProduct = activeCatalogProduct,
                onSelectProduct = { chosen ->
                    showCompareSheet = false
                    onCompareClick(activeCatalogProduct.id, chosen.id)
                },
                onDismiss = { showCompareSheet = false }
            )
        }
    }
}

@Composable
private fun TagChip(text: String, isBestMatch: Boolean = false) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isBestMatch) Color.White else Color(0xFFEEF0FF),
        border = BorderStroke(
            1.dp,
            if (isBestMatch) Color(0xFFE2E6F5) else Color(0xFFEEF0FF)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isBestMatch) {
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    tint = Color(0xFF5050F0),
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = text,
                fontSize = 11.sp,
                color = if (isBestMatch) Color(0xFF1E2135) else Color(0xFF5050F0),
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun FeatureBox(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF7F8FC))
            .padding(vertical = 10.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            color = Color(0xFF1E2135),
            fontWeight = FontWeight.Medium,
            lineHeight = 14.sp
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ProductDetailScreenPreview() {
    ProductDetailScreen()
}
