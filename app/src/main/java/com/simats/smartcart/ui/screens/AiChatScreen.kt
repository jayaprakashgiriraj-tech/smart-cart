package com.simats.smartcart.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.smartcart.data.Product
import com.simats.smartcart.network.AiChatTurn
import com.simats.smartcart.network.AiNetworkClient
import com.simats.smartcart.network.AiParsedFilters
import com.simats.smartcart.network.AiProductStorePrices
import com.simats.smartcart.network.AiStoredPlatformPrice
import com.simats.smartcart.ui.components.ProductThumbnail
import com.simats.smartcart.ui.components.productFallbackIcon
import kotlinx.coroutines.launch

data class ChatUiMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val aiSource: String? = null,
    val products: List<Product> = emptyList(),
    val originalQuery: String? = null,
    val parsedFilters: AiParsedFilters? = null,
    val totalCount: Int = products.size,
    val hasMore: Boolean = false,
    val nextPage: Int? = null,
    val isLoadingMore: Boolean = false,
    val isEmptyDiscovery: Boolean = false,
    val isError: Boolean = false,
    val storePricesByProductId: Map<String, AiProductStorePrices> = emptyMap()
)

internal fun isShoppingDiscoveryQuery(raw: String): Boolean {
    val q = raw.trim().lowercase()
    if (q.isBlank()) return false

    val hasCompareWord = q.contains("compare ") || q.contains(" vs ") || q.contains("difference between")
    if (hasCompareWord) return false

    val hasPriceSignal = Regex("""(?:under|below|less than|within|above|over|between|budget|₹|\brs\.?|\d+\s*k\b)""").containsMatchIn(q)
    val hasDiscoveryVerb = Regex("""\b(?:need|want|find|show|search|recommend|suggest|looking for|buy|get me|all available|best|top|cheapest)\b""").containsMatchIn(q)
    val hasCatalogEntity = Regex("""\b(?:mobile|mobiles|phone|phones|smartphone|smartphones|laptop|laptops|headphone|headphones|headset|headsets|earphone|earphones|earbud|earbuds|speaker|speakers|neckband|soundbar|watch|watches|tv|fridge|tablet|samsung|apple|iphone|vivo|oppo|realme|redmi|xiaomi|oneplus|motorola|moto|poco|iqoo|nothing|google|jbl|boat|sony|zebronics|noise|ptron|boult|goboult|skullcandy|jabra|lava|dell|hp|lenovo|asus|acer|msi|primebook|narzo|5g|ram)\b""").containsMatchIn(q)
    val wordCount = q.split(Regex("""\s+""")).count { it.isNotBlank() }
    val isConversationalQuestion = Regex("""^(?:what|why|how|when|where|who|can you|could you|tell me|explain|is it|should i)\b""").containsMatchIn(q)

    return hasPriceSignal || (hasDiscoveryVerb && hasCatalogEntity) || (hasCatalogEntity && wordCount <= 4 && !isConversationalQuestion)
}

internal fun formatInterpretedFiltersSummary(filters: AiParsedFilters?): String {
    if (filters == null) return ""
    val parts = mutableListOf<String>()
    filters.brand?.takeIf { it.isNotBlank() }?.let { parts.add("Brand: $it") }
    filters.category?.takeIf { it.isNotBlank() }?.let { parts.add("Category: $it") }
    if (filters.minPrice != null && filters.maxPrice != null) {
        parts.add("Budget: ₹${filters.minPrice}–₹${filters.maxPrice}")
    } else if (filters.maxPrice != null) {
        parts.add("Max: ₹${filters.maxPrice}")
    } else if (filters.minPrice != null) {
        parts.add("Min: ₹${filters.minPrice}")
    }
    if (filters.keywords.isNotEmpty()) {
        parts.add("Keywords: ${filters.keywords.joinToString(", ")}")
    }
    return parts.joinToString(" · ")
}

@Composable
fun AiChatScreen(
    onBackClick: () -> Unit = {},
    onProductClick: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var inputText by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }
    val messages = remember { mutableStateListOf<ChatUiMessage>() }

    fun runDiscoveryQuery(clean: String, appendUserMessage: Boolean = true) {
        if (clean.isBlank() || isSending) return
        if (appendUserMessage) {
            inputText = ""
            messages.add(ChatUiMessage(id = "u_${messages.size}", isUser = true, text = clean))
        }
        isSending = true

        scope.launch {
            val res = AiNetworkClient.searchProducts(
                query = clean,
                page = 1,
                pageSize = 25
            )
            if (res != null && res.success) {
                val filterLine = formatInterpretedFiltersSummary(res.parsedFilters)
                val summaryPrefix = res.parsedFilters?.summary?.takeIf { it.isNotBlank() }
                    ?: "Interpreted your shopping request"
                val replyText = if (res.totalCount == 0 || res.products.isEmpty()) {
                    buildString {
                        append("No matching products found in the verified catalog.")
                        if (filterLine.isNotBlank()) append("\nFilters: $filterLine")
                    }
                } else {
                    buildString {
                        append("$summaryPrefix\nFound ${res.totalCount} matching products (showing ${res.products.size} of ${res.totalCount}).")
                        if (filterLine.isNotBlank()) append("\n$filterLine")
                    }
                }

                messages.add(
                    ChatUiMessage(
                        id = "a_${messages.size}",
                        isUser = false,
                        text = replyText,
                        aiSource = res.aiSource,
                        products = res.products,
                        originalQuery = clean,
                        parsedFilters = res.parsedFilters,
                        totalCount = res.totalCount,
                        hasMore = res.hasMore,
                        nextPage = res.nextPage,
                        isEmptyDiscovery = res.products.isEmpty(),
                        storePricesByProductId = res.storePricesByProductId
                    )
                )
            } else {
                messages.add(
                    ChatUiMessage(
                        id = "a_${messages.size}",
                        isUser = false,
                        text = "Unable to reach SmartCart backend to search the catalog. Please check your connection and retry.",
                        aiSource = "error",
                        originalQuery = clean,
                        isError = true
                    )
                )
            }
            isSending = false
        }
    }

    fun loadMoreForMessage(msgId: String) {
        val idx = messages.indexOfFirst { it.id == msgId }
        if (idx < 0) return
        val current = messages[idx]
        val nextPage = current.nextPage ?: return
        if (current.isLoadingMore || !current.hasMore) return

        messages[idx] = current.copy(isLoadingMore = true)
        scope.launch {
            val res = AiNetworkClient.searchProducts(
                query = current.originalQuery.orEmpty(),
                page = nextPage,
                pageSize = 25,
                reuseFilters = current.parsedFilters
            )
            val latestIdx = messages.indexOfFirst { it.id == msgId }
            if (latestIdx < 0) return@launch
            val latest = messages[latestIdx]
            if (res != null && res.success) {
                val existingIds = latest.products.map { it.id }.toHashSet()
                val mergedProducts = latest.products + res.products.filter { existingIds.add(it.id) }
                val mergedStores = latest.storePricesByProductId + res.storePricesByProductId
                val filterLine = formatInterpretedFiltersSummary(latest.parsedFilters ?: res.parsedFilters)
                val summaryPrefix = (latest.parsedFilters ?: res.parsedFilters)?.summary?.takeIf { it.isNotBlank() }
                    ?: "Interpreted your shopping request"
                val updatedText = buildString {
                    append("$summaryPrefix\nFound ${res.totalCount} matching products (showing ${mergedProducts.size} of ${res.totalCount}).")
                    if (filterLine.isNotBlank()) append("\n$filterLine")
                }
                messages[latestIdx] = latest.copy(
                    text = updatedText,
                    products = mergedProducts,
                    totalCount = res.totalCount,
                    hasMore = res.hasMore,
                    nextPage = res.nextPage,
                    isLoadingMore = false,
                    storePricesByProductId = mergedStores
                )
            } else {
                messages[latestIdx] = latest.copy(isLoadingMore = false)
            }
        }
    }

    fun sendMessage(raw: String) {
        val clean = raw.trim()
        if (clean.isBlank() || isSending) return

        if (isShoppingDiscoveryQuery(clean)) {
            runDiscoveryQuery(clean, appendUserMessage = true)
            return
        }

        inputText = ""
        messages.add(ChatUiMessage(id = "u_${messages.size}", isUser = true, text = clean))
        isSending = true

        val history = messages.dropLast(1).takeLast(4).map {
            AiChatTurn(role = if (it.isUser) "user" else "assistant", text = it.text)
        }

        scope.launch {
            val res = AiNetworkClient.chat(clean, history)
            if (res != null && res.success) {
                messages.add(
                    ChatUiMessage(
                        id = "a_${messages.size}",
                        isUser = false,
                        text = res.reply,
                        aiSource = res.aiSource,
                        products = res.products
                    )
                )
            } else {
                messages.add(
                    ChatUiMessage(
                        id = "a_${messages.size}",
                        isUser = false,
                        text = "Unable to reach SmartCart AI backend. Please verify your connection and retry.",
                        aiSource = "error",
                        originalQuery = clean,
                        isError = true
                    )
                )
            }
            isSending = false
        }
    }

    Scaffold(
        containerColor = Color(0xFFFAFBFF),
        topBar = {
            Surface(color = Color.White, shadowElevation = 1.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBackClick, modifier = Modifier.size(36.dp)) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Back",
                                tint = Color(0xFF1E2135)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "AI Shopping Chat",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF1E2135)
                            )
                            Text(
                                text = "Grounded in SmartCart catalog",
                                fontSize = 11.sp,
                                color = Color(0xFF7A8398)
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFF5050F0),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        },
        bottomBar = {
            Surface(color = Color.White, tonalElevation = 6.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { if (it.length <= 500) inputText = it },
                        placeholder = {
                            Text("Ask about phones, laptops, specs...", fontSize = 13.sp, color = Color(0xFFA0A7B8))
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { sendMessage(inputText) }),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = { sendMessage(inputText) },
                        enabled = inputText.isNotBlank() && !isSending,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (inputText.isNotBlank() && !isSending) Color(0xFF5050F0) else Color(0xFFE2E6F5))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Send,
                            contentDescription = "Send",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))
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
                    text = "Answers use verified catalog & stored dataset prices only",
                    fontSize = 11.sp,
                    color = Color(0xFF5050F0),
                    fontWeight = FontWeight.Medium
                )
            }

            if (messages.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFF5050F0),
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Ask me anything about our catalog",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E2135)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Try: \"Recommend 5G phones under ₹20,000\"",
                            fontSize = 12.sp,
                            color = Color(0xFF7A8398)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 12.dp)
                ) {
                    items(messages, key = { it.id }) { msg ->
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = if (msg.isUser) Alignment.End else Alignment.Start
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (msg.isUser) Color(0xFF5050F0) else Color.White,
                                border = if (msg.isUser) null else BorderStroke(1.dp, Color(0xFFECEFF8)),
                                modifier = Modifier.widthIn(max = 310.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    if (!msg.isUser && msg.aiSource != null) {
                                        Text(
                                            text = when (msg.aiSource) {
                                                "gemini" -> "GEMINI AI"
                                                "fallback" -> "CATALOG FALLBACK"
                                                "cached_filters" -> "CATALOG SEARCH"
                                                "error" -> "CONNECTION ERROR"
                                                else -> "OFFLINE FALLBACK"
                                            },
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (msg.isError) Color(0xFFD32F2F) else Color(0xFF5050F0)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                    }
                                    Text(
                                        text = msg.text,
                                        fontSize = 13.sp,
                                        color = if (msg.isUser) Color.White else Color(0xFF1E2135),
                                        lineHeight = 18.sp
                                    )
                                    if (msg.isError && !msg.originalQuery.isNullOrBlank()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        OutlinedButton(
                                            onClick = {
                                                val retryQuery = msg.originalQuery
                                                if (isShoppingDiscoveryQuery(retryQuery)) {
                                                    runDiscoveryQuery(retryQuery, appendUserMessage = false)
                                                } else {
                                                    sendMessage(retryQuery)
                                                }
                                            },
                                            enabled = !isSending,
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Refresh,
                                                contentDescription = "Retry",
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Retry", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }

                            if (!msg.isUser && msg.products.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                msg.products.forEach { prod ->
                                    val stores = msg.storePricesByProductId[prod.id]
                                    DiscoveryProductCard(
                                        product = prod,
                                        storePrices = stores,
                                        onProductClick = { onProductClick(prod.id) },
                                        onOpenStoreUrl = { url ->
                                            try {
                                                context.startActivity(
                                                    Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                    }
                                                )
                                            } catch (_: Exception) {
                                            }
                                        }
                                    )
                                }

                                if (msg.hasMore && msg.nextPage != null) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    val remaining = (msg.totalCount - msg.products.size).coerceAtLeast(0)
                                    OutlinedButton(
                                        onClick = { loadMoreForMessage(msg.id) },
                                        enabled = !msg.isLoadingMore,
                                        modifier = Modifier.widthIn(max = 310.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, Color(0xFF5050F0))
                                    ) {
                                        if (msg.isLoadingMore) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(14.dp),
                                                strokeWidth = 2.dp,
                                                color = Color(0xFF5050F0)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Loading more...", fontSize = 12.sp, color = Color(0xFF5050F0))
                                        } else {
                                            Text(
                                                text = if (remaining > 0) "Load More ($remaining remaining)" else "Load More",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF5050F0)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (isSending) {
                        item {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(4.dp)) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color(0xFF5050F0))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Thinking...", fontSize = 12.sp, color = Color(0xFF7A8398))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiscoveryProductCard(
    product: Product,
    storePrices: AiProductStorePrices?,
    onProductClick: () -> Unit,
    onOpenStoreUrl: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .widthIn(max = 310.dp)
            .padding(vertical = 4.dp)
            .clickable { onProductClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFD8DEF5))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(54.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFF6F7FC)
                ) {
                    ProductThumbnail(
                        imageUrl = product.imageUrl,
                        contentDescription = product.name,
                        fallbackIcon = productFallbackIcon(product),
                        modifier = Modifier.fillMaxSize(),
                        iconSize = 24.dp,
                        imagePadding = 4.dp
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.name,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E2135),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${product.brand} · ★ ${product.rating} · ${product.stockStatus}",
                        fontSize = 10.sp,
                        color = Color(0xFF7A8398),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Catalog price: ${product.price}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF5050F0)
                    )
                }
            }

            if (storePrices != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFF6F7FC))
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    StorePriceLine(
                        storeLabel = "Amazon",
                        priceInfo = storePrices.amazon,
                        onOpenUrl = onOpenStoreUrl
                    )
                    StorePriceLine(
                        storeLabel = "Flipkart",
                        priceInfo = storePrices.flipkart,
                        onOpenUrl = onOpenStoreUrl
                    )
                }
            }
        }
    }
}

@Composable
private fun StorePriceLine(
    storeLabel: String,
    priceInfo: AiStoredPlatformPrice?,
    onOpenUrl: (String) -> Unit
) {
    val isAvailable = priceInfo != null && priceInfo.available
    val valueText = when {
        !isAvailable -> "Unavailable"
        !priceInfo!!.inStock -> "${priceInfo.priceFormatted} (Out of stock · Stored)"
        priceInfo.isStale -> "${priceInfo.priceFormatted} (Stale dataset)"
        else -> "${priceInfo.priceFormatted} (Stored dataset)"
    }
    val validUrl = priceInfo?.productUrl?.takeIf {
        it.startsWith("http://", ignoreCase = true) || it.startsWith("https://", ignoreCase = true)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$storeLabel: $valueText",
            fontSize = 10.sp,
            fontWeight = if (isAvailable) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isAvailable) Color(0xFF1E2135) else Color(0xFF8C94A6),
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (isAvailable && validUrl != null) {
            Spacer(modifier = Modifier.width(6.dp))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { onOpenUrl(validUrl) }
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "View",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF5050F0)
                )
                Spacer(modifier = Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                    contentDescription = "Open $storeLabel",
                    tint = Color(0xFF5050F0),
                    modifier = Modifier.size(11.dp)
                )
            }
        }
    }
}
