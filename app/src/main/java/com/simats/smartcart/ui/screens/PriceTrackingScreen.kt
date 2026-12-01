package com.simats.smartcart.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.smartcart.data.CommunityPriceSubmissionRepository
import com.simats.smartcart.data.CommunityProvenanceStatus
import com.simats.smartcart.data.PricePoint
import com.simats.smartcart.data.PriceTrackingRepository
import com.simats.smartcart.data.Product
import com.simats.smartcart.data.ProductCatalog
import com.simats.smartcart.data.ProductPriceHistory
import kotlinx.coroutines.launch

@Composable
fun PriceTrackingScreen(
    productName: String = "JBL Tune 510BT",
    currentPrice: String = "",
    sampleDate: String = "",
    onBackClick: () -> Unit = {},
    onSaveTargetPriceClick: () -> Unit = {}
) {
    val product = remember(productName) {
        ProductCatalog.getProductByName(productName)
    }

    var selectedPlatform by remember { mutableStateOf("all") }
    var refreshTrigger by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(false) }

    var history by remember(product, selectedPlatform) {
        mutableStateOf(PriceTrackingRepository.getCachedOrLocal(product, selectedPlatform))
    }

    LaunchedEffect(product, selectedPlatform, refreshTrigger) {
        isLoading = true
        val live = PriceTrackingRepository.getLivePriceHistory(
            product = product,
            platform = selectedPlatform,
            forceRefresh = refreshTrigger > 0
        )
        history = live
        isLoading = false
    }

    val coroutineScope = rememberCoroutineScope()

    var notifyTargetPrice by remember { mutableStateOf(true) }
    var targetPriceText by remember(history, product) {
        mutableStateOf(
            PriceTrackingRepository.getSavedTargetPrice(product.id)
                ?: if (history.suggestedTargetPriceFormatted != "—") history.suggestedTargetPriceFormatted else product.price
        )
    }
    var isSavedToastShown by remember { mutableStateOf(false) }
    var showEditPriceDialog by remember { mutableStateOf(false) }
    var customPriceInput by remember { mutableStateOf("") }
    var showCommunitySubmissionSheet by remember { mutableStateOf(false) }

    LaunchedEffect(product.id) {
        val remoteAlert = PriceTrackingRepository.fetchTargetPriceRemote(product.id)
        if (remoteAlert != null && remoteAlert.targetPriceFormatted != null) {
            targetPriceText = remoteAlert.targetPriceFormatted
            notifyTargetPrice = remoteAlert.isActive
        }
    }

    val productIcon = remember(product) {
        getProductCategoryIcon(product)
    }

    Scaffold(
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                tonalElevation = 8.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Button(
                        onClick = {
                            val cleanNumber = targetPriceText.replace("₹", "").replace(",", "").trim().toIntOrNull() ?: 0
                            if (cleanNumber > 0) {
                                coroutineScope.launch {
                                    val res = PriceTrackingRepository.saveTargetPriceRemote(product.id, cleanNumber)
                                    if (res.isSuccess) {
                                        isSavedToastShown = true
                                        PriceTrackingRepository.saveTargetPrice(product.id, targetPriceText)
                                        onSaveTargetPriceClick()
                                    }
                                }
                            } else {
                                isSavedToastShown = true
                                PriceTrackingRepository.saveTargetPrice(product.id, targetPriceText)
                                onSaveTargetPriceClick()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5050F0))
                    ) {
                        Icon(
                            imageVector = if (isSavedToastShown) Icons.Outlined.Check else Icons.Outlined.Notifications,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isSavedToastShown) "Target price alert saved! ($targetPriceText)" else "Save target price alert",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        },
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
                            text = "Price Tracking",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF1E2135)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (history.isError) Color(0xFFC8422A) else Color(0xFF00C853))
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (history.isError) "Offline mode" else "Live real-time market tracking",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (history.isError) Color(0xFFC8422A) else Color(0xFF00C853)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = { refreshTrigger++ },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "Refresh",
                        tint = Color(0xFF5050F0),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Real-time Live Status Banner
            val bannerBg = if (history.isError) Color(0xFFFFF0EE) else Color(0xFFE8F7F2)
            val bannerBorder = if (history.isError) Color(0xFFFFD8CE) else Color(0xFFC8ECE0)
            val bannerTint = if (history.isError) Color(0xFFC8422A) else Color(0xFF1A8068)
            val bannerIcon = if (history.isError) Icons.Outlined.CloudOff else Icons.Outlined.CheckCircle

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(bannerBg)
                    .border(BorderStroke(1.dp, bannerBorder), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = bannerIcon,
                    contentDescription = null,
                    tint = bannerTint,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (history.isError) {
                        "Connection offline · ${history.lastUpdatedText}"
                    } else {
                        "Live store sync: Amazon, Flipkart & Croma · ${history.lastUpdatedText}"
                    },
                    fontSize = 11.sp,
                    color = bannerTint,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Product Summary Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFECEFF8))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFF5F6FA)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = productIcon,
                            contentDescription = product.name,
                            tint = Color(0xFF2A2A2A),
                            modifier = Modifier.size(40.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = product.name,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E2135)
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = "${product.brand} · ${product.getComparisonCategoryLabel()}",
                            fontSize = 11.sp,
                            color = Color(0xFF7A8398)
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = history.currentPriceFormatted,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF1E2135)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Live price today",
                                fontSize = 11.sp,
                                color = Color(0xFF00C853),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 3.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // LOWEST PRICE SOLD & HIGHEST PRICE SOLD STAT CARDS
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Lowest Price Sold Card
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F7F2)),
                    border = BorderStroke(1.dp, Color(0xFFC8ECE0))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFCEEAD6)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ArrowDownward,
                                    contentDescription = null,
                                    tint = Color(0xFF1A8068),
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "LOWEST SOLD",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF1A8068),
                                letterSpacing = 0.5.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = history.lowestPriceFormatted,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF1A8068)
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = if (history.lowestPriceDate != "—") "Sold on ${history.lowestPriceDate}" else "Awaiting observations",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF1A8068)
                        )

                        Text(
                            text = if (history.recordCount > 0) "Recorded marketplace low" else "No observations yet",
                            fontSize = 10.sp,
                            color = Color(0xFF4A9E88)
                        )
                    }
                }

                // Highest Price Sold Card
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF2EE)),
                    border = BorderStroke(1.dp, Color(0xFFFFD8CE))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFFFD8D0)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ArrowUpward,
                                    contentDescription = null,
                                    tint = Color(0xFFC8422A),
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "HIGHEST SOLD",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFC8422A),
                                letterSpacing = 0.5.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = history.highestPriceFormatted,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFC8422A)
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = if (history.highestPriceDate != "—") "Sold on ${history.highestPriceDate}" else "Awaiting observations",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFC8422A)
                        )

                        Text(
                            text = if (history.recordCount > 0) "Recorded marketplace peak" else "No observations yet",
                            fontSize = 10.sp,
                            color = Color(0xFFB06050)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Peak Discount / Drop Opportunity Callout
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF3F4FD))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.LocalOffer,
                    contentDescription = null,
                    tint = Color(0xFF5050F0),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                val calloutText = if (history.highestPriceFormatted != "—" && history.savingsPercent > 0) {
                    "Current price is ${history.savingsFromPeakFormatted} (${history.savingsPercent}%) lower than the highest recorded peak price."
                } else {
                    "Live price tracking active · Peak savings will compute automatically as daily observations are recorded."
                }
                Text(
                    text = calloutText,
                    fontSize = 11.sp,
                    color = Color(0xFF5050F0),
                    fontWeight = FontWeight.Medium,
                    lineHeight = 15.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // LIVE AMAZON VS FLIPKART PRICE COMPARISON
            AmazonFlipkartCompareCard(product = product)

            Spacer(modifier = Modifier.height(16.dp))

            // Price History Graph Card (with Platform Selection Tabs and Observation List)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFECEFF8))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    // Header row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Market Price History",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E2135)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (isLoading) Color(0xFFFFB300) else Color(0xFF00C853))
                            )
                        }

                        if (isLoading) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(12.dp),
                                    color = Color(0xFF5050F0),
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Syncing...",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF5050F0)
                                )
                            }
                        } else {
                            Text(
                                text = "Observed Prices",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF5050F0)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Platform Filter Selector (All, Amazon, Flipkart)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "all" to "All Stores",
                            "amazon" to "Amazon",
                            "flipkart" to "Flipkart"
                        ).forEach { (pKey, pLabel) ->
                            val isSelected = selectedPlatform == pKey
                            Surface(
                                onClick = {
                                    if (selectedPlatform != pKey) {
                                        selectedPlatform = pKey
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) Color(0xFF5050F0) else Color(0xFFF2F4FF),
                                border = BorderStroke(1.dp, if (isSelected) Color(0xFF5050F0) else Color(0xFFE2E6F5)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 7.dp, horizontal = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = pLabel,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else Color(0xFF5050F0),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Legend indicators for High, Low and Current (when records exist)
                    if (history.pricePoints.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (history.highestPriceFormatted != "—") {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color(0xFFC8422A))
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "High: ${history.highestPriceFormatted}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFFC8422A)
                                    )
                                }
                            }

                            if (history.lowestPriceFormatted != "—") {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color(0xFF1A8068))
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Low: ${history.lowestPriceFormatted}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF1A8068)
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFF5050F0))
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Current: ${history.currentPriceFormatted}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF5050F0)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    // Insufficient History Warning (1 or 2 observations recorded)
                    if (history.historyStatus == "insufficient_history" && history.recordCount in 1..2) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFFFF8E6))
                                .border(BorderStroke(1.dp, Color(0xFFFFE6A0)), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = Color(0xFFB57500),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Initial tracking active (${history.recordCount} observation${if (history.recordCount > 1) "s" else ""}). 3+ daily observations needed to chart full price trend.",
                                fontSize = 11.sp,
                                color = Color(0xFF8A5A00),
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    // Line Graph Canvas / Empty State
                    PriceHistoryGraph(
                        history = history,
                        selectedPlatform = selectedPlatform,
                        isLoading = isLoading,
                        onRetryClick = { refreshTrigger++ },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Observed prices · Community reports and historical records",
                        fontSize = 10.sp,
                        color = Color(0xFF9AA4B8)
                    )

                    // Lowest Recorded Banner (if available)
                    if (history.lowestPriceFormatted != "—" && history.lowestPriceDate != "—") {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFE8F7F2))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFCEEAD6)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ArrowDownward,
                                    contentDescription = null,
                                    tint = Color(0xFF1A8068),
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column {
                                Text(
                                    text = "Lowest recorded price sold: ${history.lowestPriceFormatted}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1A8068)
                                )
                                Text(
                                    text = "${history.lowestPriceDate} · Save ${history.savingsFromPeakFormatted} from launch peak",
                                    fontSize = 10.sp,
                                    color = Color(0xFF1A8068)
                                )
                            }
                        }
                    }

                    // Recorded Observations List
                    if (history.pricePoints.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Recorded Observations (${history.pricePoints.size})",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E2135)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            history.pricePoints.reversed().take(5).forEach { pt ->
                                ObservationItemRow(pt = pt)
                            }
                        }
                    } else {
                        // Empty State: Display "No community price reports"
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFF9FAFD))
                                .border(BorderStroke(1.dp, Color(0xFFECEFF8)), RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Group,
                                contentDescription = null,
                                tint = Color(0xFF7A8398),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "No community price reports",
                                fontSize = 11.sp,
                                color = Color(0xFF7A8398),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Your Target Price Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFECEFF8))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp)
                        ) {
                            Text(
                                text = "Your target price alert",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E2135)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Instant alert when price hits or drops below this",
                                fontSize = 11.sp,
                                color = Color(0xFF7A8398),
                                lineHeight = 15.sp
                            )
                        }

                        Surface(
                            onClick = {
                                customPriceInput = targetPriceText.replace("₹", "").replace(",", "").trim()
                                showEditPriceDialog = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF2F4FF),
                            border = BorderStroke(1.dp, Color(0xFFD6DBFF))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = targetPriceText,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF5050F0),
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = "Edit Price",
                                    tint = Color(0xFF5050F0),
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Quick percentage threshold chips
                    Text(
                        text = "Quick thresholds:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF7A8398)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val lowChip = if (history.lowestPriceFormatted != "—") history.lowestPriceFormatted else product.price
                        val minus5 = ProductCatalog.formatIndianRupees((history.currentPrice * 0.95).toInt())
                        val minus10 = ProductCatalog.formatIndianRupees((history.currentPrice * 0.90).toInt())

                        TargetPriceChip(
                            label = "Lowest ($lowChip)",
                            isSelected = targetPriceText == lowChip,
                            onClick = {
                                targetPriceText = lowChip
                                isSavedToastShown = false
                            },
                            modifier = Modifier.weight(1f)
                        )
                        TargetPriceChip(
                            label = "-5% ($minus5)",
                            isSelected = targetPriceText == minus5,
                            onClick = {
                                targetPriceText = minus5
                                isSavedToastShown = false
                            },
                            modifier = Modifier.weight(1f)
                        )
                        TargetPriceChip(
                            label = "-10% ($minus10)",
                            isSelected = targetPriceText == minus10,
                            onClick = {
                                targetPriceText = minus10
                                isSavedToastShown = false
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Notify me at or below target",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF1E2135)
                        )

                        Switch(
                            checked = notifyTargetPrice,
                            onCheckedChange = { isChecked ->
                                notifyTargetPrice = isChecked
                                if (!isChecked) {
                                    coroutineScope.launch {
                                        PriceTrackingRepository.removeTargetPriceRemote(product.id)
                                    }
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFF5050F0)
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Forecast & Trend Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF2F4FF)),
                border = BorderStroke(1.dp, Color(0xFFE2E6F5))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFF5050F0),
                        modifier = Modifier
                            .size(18.dp)
                            .padding(top = 2.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    val forecastText = if (history.estimatedNextWeekMinFormatted != "—") {
                        "Price trend forecast: ${history.estimatedNextWeekMinFormatted}–${history.estimatedNextWeekMaxFormatted} expected range over upcoming days based on real-time market patterns for ${product.name}."
                    } else {
                        "Price trend forecast: Tracking live price changes to generate accurate market pattern forecasts for ${product.name}."
                    }
                    Text(
                        text = forecastText,
                        fontSize = 11.sp,
                        color = Color(0xFF5050F0),
                        lineHeight = 15.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Community Price Contribution Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFECEFF8))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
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
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEFF2FE)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Group,
                                    contentDescription = null,
                                    tint = Color(0xFF5050F0),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Seen a different price?",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E2135)
                                )
                                Text(
                                    text = "Share or paste Amazon / Flipkart link",
                                    fontSize = 11.sp,
                                    color = Color(0xFF7A8398)
                                )
                            }
                        }

                        Button(
                            onClick = { showCommunitySubmissionSheet = true },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5050F0)),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text("Report Price", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF7F8FC))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Shield,
                            contentDescription = null,
                            tint = Color(0xFF7A8398),
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Community submissions are attributed with voluntary provenance and subject to corroboration.",
                            fontSize = 10.sp,
                            color = Color(0xFF7A8398),
                            lineHeight = 13.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        if (showEditPriceDialog) {
            AlertDialog(
                onDismissRequest = { showEditPriceDialog = false },
                title = {
                    Text(
                        text = "Set Custom Target Price",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E2135)
                    )
                },
                text = {
                    Column {
                        Text(
                            text = "Current price is ${history.currentPriceFormatted}. Enter your desired alert price in ₹.",
                            fontSize = 12.sp,
                            color = Color(0xFF7A8398),
                            lineHeight = 16.sp
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        OutlinedTextField(
                            value = customPriceInput,
                            onValueChange = { newVal ->
                                val digitsOnly = newVal.filter { it.isDigit() }
                                if (digitsOnly.length <= 8) {
                                    customPriceInput = digitsOnly
                                }
                            },
                            prefix = {
                                Text(
                                    text = "₹",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF5050F0)
                                )
                            },
                            placeholder = {
                                Text(
                                    text = "e.g. 2500",
                                    fontSize = 14.sp,
                                    color = Color(0xFFB0B8C8)
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF5050F0),
                                unfocusedBorderColor = Color(0xFFECEFF8)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val num = customPriceInput.toIntOrNull()
                            if (num != null && num > 0) {
                                targetPriceText = ProductCatalog.formatIndianRupees(num)
                                isSavedToastShown = false
                            }
                            showEditPriceDialog = false
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5050F0))
                    ) {
                        Text("Set Target", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEditPriceDialog = false }) {
                        Text("Cancel", color = Color(0xFF7A8398))
                    }
                },
                containerColor = Color.White,
                shape = RoundedCornerShape(20.dp)
            )
        }

        if (showCommunitySubmissionSheet) {
            CommunityPriceSubmissionSheet(
                initialProduct = product,
                onDismiss = { showCommunitySubmissionSheet = false },
                onSubmissionSuccess = {
                    refreshTrigger++
                }
            )
        }
    }
}

@Composable
private fun ObservationItemRow(pt: PricePoint) {
    val isAmazon = pt.platform.equals("amazon", ignoreCase = true)
    val platformBg = if (isAmazon) Color(0xFFFFF3E0) else Color(0xFFE8F0FE)
    val platformBorder = if (isAmazon) Color(0xFFFFD180) else Color(0xFFBFDBFE)
    val platformText = if (isAmazon) Color(0xFFD35400) else Color(0xFF1976D2)
    val platformName = if (isAmazon) "Amazon" else if (pt.platform.equals("flipkart", ignoreCase = true)) "Flipkart" else pt.platform.replaceFirstChar { it.uppercase() }

    val badge = CommunityPriceSubmissionRepository.resolveObservationBadge(pt)

    val badgeBg = when (badge.status) {
        CommunityProvenanceStatus.CORROBORATED_BY_COMMUNITY -> Color(0xFFE8F7F2)
        CommunityProvenanceStatus.COMMUNITY_REPORTED -> Color(0xFFEEF2FF)
        CommunityProvenanceStatus.UNDER_REVIEW -> Color(0xFFF3F0FF)
        CommunityProvenanceStatus.STALE_REPORT -> Color(0xFFFFF8E6)
        CommunityProvenanceStatus.RETAILER_FEED -> Color(0xFFE8F4FD)
        CommunityProvenanceStatus.LEGACY_RECORD -> Color(0xFFF2F4F8)
        CommunityProvenanceStatus.STATUS_UNAVAILABLE -> Color(0xFFF2F4F8)
        CommunityProvenanceStatus.NO_COMMUNITY_REPORTS -> Color(0xFFF2F4F8)
    }
    val badgeBorder = when (badge.status) {
        CommunityProvenanceStatus.CORROBORATED_BY_COMMUNITY -> Color(0xFFC8ECE0)
        CommunityProvenanceStatus.COMMUNITY_REPORTED -> Color(0xFFD6DBFF)
        CommunityProvenanceStatus.UNDER_REVIEW -> Color(0xFFDCD2FD)
        CommunityProvenanceStatus.STALE_REPORT -> Color(0xFFFFE6A0)
        CommunityProvenanceStatus.RETAILER_FEED -> Color(0xFFBFDBFE)
        CommunityProvenanceStatus.LEGACY_RECORD -> Color(0xFFE2E6EE)
        CommunityProvenanceStatus.STATUS_UNAVAILABLE -> Color(0xFFE2E6EE)
        CommunityProvenanceStatus.NO_COMMUNITY_REPORTS -> Color(0xFFE2E6EE)
    }
    val badgeColor = when (badge.status) {
        CommunityProvenanceStatus.CORROBORATED_BY_COMMUNITY -> Color(0xFF1A8068)
        CommunityProvenanceStatus.COMMUNITY_REPORTED -> Color(0xFF5050F0)
        CommunityProvenanceStatus.UNDER_REVIEW -> Color(0xFF6B46C1)
        CommunityProvenanceStatus.STALE_REPORT -> Color(0xFFB57500)
        CommunityProvenanceStatus.RETAILER_FEED -> Color(0xFF1976D2)
        CommunityProvenanceStatus.LEGACY_RECORD -> Color(0xFF647087)
        CommunityProvenanceStatus.STATUS_UNAVAILABLE -> Color(0xFF7A8398)
        CommunityProvenanceStatus.NO_COMMUNITY_REPORTS -> Color(0xFF7A8398)
    }
    val badgeIcon = when (badge.status) {
        CommunityProvenanceStatus.CORROBORATED_BY_COMMUNITY -> Icons.Outlined.DoneAll
        CommunityProvenanceStatus.COMMUNITY_REPORTED -> Icons.Outlined.Group
        CommunityProvenanceStatus.UNDER_REVIEW -> Icons.Outlined.Shield
        CommunityProvenanceStatus.STALE_REPORT -> Icons.Outlined.History
        CommunityProvenanceStatus.RETAILER_FEED -> Icons.Outlined.Storefront
        CommunityProvenanceStatus.LEGACY_RECORD -> Icons.Outlined.Inventory2
        CommunityProvenanceStatus.STATUS_UNAVAILABLE -> Icons.Outlined.HelpOutline
        CommunityProvenanceStatus.NO_COMMUNITY_REPORTS -> Icons.Outlined.HelpOutline
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF9FAFD))
            .border(BorderStroke(1.dp, Color(0xFFEEF1F8)), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(platformBg)
                        .border(BorderStroke(0.5.dp, platformBorder), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = platformName,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = platformText
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                if (pt.isLowest) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFE8F7F2))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Lowest",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1A8068)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                } else if (pt.isHighest) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFFFF0EE))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Peak",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFC8422A)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                }

                val timestampText = pt.observedAt ?: pt.recordedDate ?: pt.label
                Text(
                    text = timestampText,
                    fontSize = 11.sp,
                    color = Color(0xFF7A8398),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Community Provenance / Source Badge (Rendered accurately for all non-empty states)
            if (badge.status != CommunityProvenanceStatus.NO_COMMUNITY_REPORTS) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(badgeBg)
                            .border(BorderStroke(0.5.dp, badgeBorder), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = badgeIcon,
                                contentDescription = null,
                                tint = badgeColor,
                                modifier = Modifier.size(10.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = badge.displayLabel,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = badgeColor
                            )
                        }
                    }

                    if (badge.status == CommunityProvenanceStatus.CORROBORATED_BY_COMMUNITY && pt.corroborationCount != null && pt.corroborationCount > 1) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "(${pt.corroborationCount} shoppers)",
                            fontSize = 9.sp,
                            color = Color(0xFF1A8068),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            if (!pt.sellerName.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Seller: ${pt.sellerName}",
                    fontSize = 10.sp,
                    color = Color(0xFF9AA4B8)
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = pt.formattedPrice,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E2135)
            )
            if (!pt.inStock) {
                Text(
                    text = "Out of Stock",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFC8422A)
                )
            } else {
                Text(
                    text = "In Stock",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF1A8068)
                )
            }
        }
    }
}

@Composable
private fun TargetPriceChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) Color(0xFF5050F0) else Color(0xFFF2F4FF))
            .clickable { onClick() }
            .padding(vertical = 8.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) Color.White else Color(0xFF5050F0),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun PriceHistoryGraph(
    history: ProductPriceHistory,
    selectedPlatform: String = "all",
    isLoading: Boolean = false,
    onRetryClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (isLoading && history.pricePoints.isEmpty()) {
        Box(
            modifier = modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(28.dp),
                    color = Color(0xFF5050F0),
                    strokeWidth = 2.5.dp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Fetching verified price observations...",
                    fontSize = 11.sp,
                    color = Color(0xFF7A8398)
                )
            }
        }
        return
    }

    if (history.isError && history.pricePoints.isEmpty()) {
        Box(
            modifier = modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.CloudOff,
                    contentDescription = null,
                    tint = Color(0xFFC8422A),
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Unable to connect to server",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E2135)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Could not retrieve price history records.",
                    fontSize = 11.sp,
                    color = Color(0xFF7A8398),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onRetryClick,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, Color(0xFF5050F0)),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text("Retry", fontSize = 11.sp, color = Color(0xFF5050F0), fontWeight = FontWeight.Bold)
                }
            }
        }
        return
    }

    if (history.pricePoints.isEmpty()) {
        Box(
            modifier = modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFF0F2FA)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Timeline,
                        contentDescription = null,
                        tint = Color(0xFF8B92AB),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                val emptyTitle = when (selectedPlatform) {
                    "amazon" -> "No Amazon price history yet"
                    "flipkart" -> "No Flipkart price history yet"
                    else -> "No price history recorded yet"
                }
                Text(
                    text = emptyTitle,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E2135)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Daily price tracking runs automatically. Observations will appear here once recorded.",
                    fontSize = 11.sp,
                    color = Color(0xFF7A8398),
                    lineHeight = 15.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFE8F7F2))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Shield,
                        contentDescription = null,
                        tint = Color(0xFF1A8068),
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Authentic observations only · Zero synthetic points",
                        fontSize = 10.sp,
                        color = Color(0xFF1A8068),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
        return
    }

    Box(modifier = modifier) {
        val rawMin = history.pricePoints.minOfOrNull { it.price } ?: history.lowestPrice
        val rawMax = history.pricePoints.maxOfOrNull { it.price } ?: history.highestPrice
        val minPrice = rawMin.toFloat()
        val maxPrice = rawMax.toFloat()
        val priceDiff = maxPrice - minPrice
        val hasPriceRange = priceDiff > 0f
        val midPrice = if (hasPriceRange) (rawMax + rawMin) / 2 else rawMin

        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val leftMargin = 68.dp.toPx()
            val rightMargin = 20.dp.toPx()
            val topMargin = 16.dp.toPx()
            val bottomMargin = 24.dp.toPx()

            val graphWidth = width - leftMargin - rightMargin
            val graphHeight = height - topMargin - bottomMargin

            val dashPathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)

            // Top line (corresponds to Highest Price Sold)
            drawLine(
                color = Color(0xFFECEFF8),
                start = Offset(leftMargin, topMargin),
                end = Offset(width - rightMargin, topMargin),
                strokeWidth = 1.dp.toPx(),
                pathEffect = dashPathEffect
            )

            // Mid line (corresponds to Midpoint Price)
            val midY = topMargin + graphHeight * 0.5f
            drawLine(
                color = Color(0xFFECEFF8),
                start = Offset(leftMargin, midY),
                end = Offset(width - rightMargin, midY),
                strokeWidth = 1.dp.toPx(),
                pathEffect = dashPathEffect
            )

            // Bottom line (corresponds to Lowest Price Sold)
            val bottomY = topMargin + graphHeight
            drawLine(
                color = Color(0xFFECEFF8),
                start = Offset(leftMargin, bottomY),
                end = Offset(width - rightMargin, bottomY),
                strokeWidth = 1.dp.toPx(),
                pathEffect = dashPathEffect
            )

            // Calculate points accurately and safely
            val pointsCount = history.pricePoints.size
            val points = history.pricePoints.mapIndexed { index, pt ->
                val normX = when {
                    pointsCount <= 1 -> 0.5f
                    else -> (index.toFloat() / (pointsCount - 1)).coerceIn(0f, 1f)
                }
                val normY = when {
                    !hasPriceRange -> 0.5f
                    else -> ((pt.price.toFloat() - minPrice) / priceDiff).coerceIn(0f, 1f)
                }

                val rawX = leftMargin + graphWidth * normX
                val rawY = topMargin + graphHeight * (1f - normY)
                val safeX = if (rawX.isNaN() || rawX.isInfinite()) leftMargin + graphWidth * 0.5f else rawX
                val safeY = if (rawY.isNaN() || rawY.isInfinite()) midY else rawY
                Offset(safeX, safeY)
            }

            // Draw connecting lines and area only when 2 or more points exist
            if (points.size >= 2) {
                val fillPath = Path()
                fillPath.moveTo(points.first().x, points.first().y)

                if (points.size == 2) {
                    fillPath.lineTo(points[1].x, points[1].y)
                } else {
                    for (i in 0 until points.size - 1) {
                        val p0 = points[i]
                        val p1 = points[i + 1]
                        val controlX1 = p0.x + (p1.x - p0.x) / 2f
                        val controlY1 = p0.y
                        val controlX2 = p0.x + (p1.x - p0.x) / 2f
                        val controlY2 = p1.y
                        fillPath.cubicTo(controlX1, controlY1, controlX2, controlY2, p1.x, p1.y)
                    }
                }

                fillPath.lineTo(points.last().x, bottomY)
                fillPath.lineTo(points.first().x, bottomY)
                fillPath.close()

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0x355050F0), Color(0x025050F0)),
                        startY = topMargin,
                        endY = bottomY
                    )
                )

                // Draw curve / straight line
                val linePath = Path()
                linePath.moveTo(points.first().x, points.first().y)

                if (points.size == 2) {
                    linePath.lineTo(points[1].x, points[1].y)
                } else {
                    for (i in 0 until points.size - 1) {
                        val p0 = points[i]
                        val p1 = points[i + 1]
                        val controlX1 = p0.x + (p1.x - p0.x) / 2f
                        val controlY1 = p0.y
                        val controlX2 = p0.x + (p1.x - p0.x) / 2f
                        val controlY2 = p1.y
                        linePath.cubicTo(controlX1, controlY1, controlX2, controlY2, p1.x, p1.y)
                    }
                }

                drawPath(
                    path = linePath,
                    color = Color(0xFF5050F0),
                    style = Stroke(width = 2.8.dp.toPx())
                )
            }

            // Draw observation markers (dots)
            points.forEachIndexed { idx, point ->
                val pt = history.pricePoints[idx]
                when {
                    pointsCount == 1 -> {
                        // Single genuine observation: centered prominent blue marker
                        drawCircle(
                            color = Color(0x335050F0),
                            radius = 8.dp.toPx(),
                            center = point
                        )
                        drawCircle(
                            color = Color(0xFF5050F0),
                            radius = 5.dp.toPx(),
                            center = point
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 2.5.dp.toPx(),
                            center = point
                        )
                    }
                    pt.isHighest && hasPriceRange -> {
                        // Highest point: coral halo & dot
                        drawCircle(
                            color = Color(0x33C8422A),
                            radius = 7.dp.toPx(),
                            center = point
                        )
                        drawCircle(
                            color = Color(0xFFC8422A),
                            radius = 4.5.dp.toPx(),
                            center = point
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 2.dp.toPx(),
                            center = point
                        )
                    }
                    pt.isLowest && hasPriceRange -> {
                        // Lowest point: emerald halo & dot
                        drawCircle(
                            color = Color(0x331A8068),
                            radius = 7.dp.toPx(),
                            center = point
                        )
                        drawCircle(
                            color = Color(0xFF1A8068),
                            radius = 4.5.dp.toPx(),
                            center = point
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 2.dp.toPx(),
                            center = point
                        )
                    }
                    idx == points.size - 1 -> {
                        // Latest observation today: active blue halo & dot
                        drawCircle(
                            color = Color(0x335050F0),
                            radius = 6.dp.toPx(),
                            center = point
                        )
                        drawCircle(
                            color = Color(0xFF5050F0),
                            radius = 4.dp.toPx(),
                            center = point
                        )
                    }
                    else -> {
                        drawCircle(
                            color = Color(0xFF8B92AB),
                            radius = 2.5.dp.toPx(),
                            center = point
                        )
                    }
                }
            }
        }

        // Overlay Axis Text Labels matching highest, mid, and lowest prices
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(66.dp)
                .padding(bottom = 22.dp, top = 8.dp),
            verticalArrangement = if (hasPriceRange) Arrangement.SpaceBetween else Arrangement.Center
        ) {
            if (hasPriceRange) {
                Text(
                    text = if (history.highestPriceFormatted != "—") history.highestPriceFormatted else ProductCatalog.formatIndianRupees(rawMax),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFC8422A)
                )
                Text(
                    text = ProductCatalog.formatIndianRupees(midPrice),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF9AA4B8)
                )
                Text(
                    text = if (history.lowestPriceFormatted != "—") history.lowestPriceFormatted else ProductCatalog.formatIndianRupees(rawMin),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A8068)
                )
            } else {
                val displayPrice = history.pricePoints.firstOrNull()?.formattedPrice ?: history.currentPriceFormatted
                Text(
                    text = displayPrice,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF5050F0)
                )
            }
        }

        // Real-time dynamic date labels along X-axis
        if (history.pricePoints.size == 1) {
            val pt = history.pricePoints.first()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(start = 68.dp, end = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = pt.label,
                    fontSize = 10.sp,
                    color = Color(0xFF5050F0),
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            val labelIndices: List<Int> = when (history.pricePoints.size) {
                2 -> listOf(0, 1)
                3 -> listOf(0, 1, 2)
                4 -> listOf(0, 1, 2, 3)
                else -> {
                    val lastIdx = history.pricePoints.size - 1
                    listOf(0, lastIdx / 3, (2 * lastIdx) / 3, lastIdx).distinct()
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(start = 68.dp, end = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                labelIndices.forEachIndexed { idx, itemIdx ->
                    val pt = history.pricePoints[itemIdx]
                    val isLast = (idx == labelIndices.size - 1)
                    Text(
                        text = pt.label,
                        fontSize = 10.sp,
                        color = if (isLast) Color(0xFF5050F0) else Color(0xFF9AA4B8),
                        fontWeight = if (isLast) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PriceTrackingScreenPreview() {
    PriceTrackingScreen()
}
