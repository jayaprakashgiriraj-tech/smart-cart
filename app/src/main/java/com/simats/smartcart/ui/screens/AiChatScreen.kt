package com.simats.smartcart.ui.screens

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
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.smartcart.ai.SmartCartAiEngine
import com.simats.smartcart.data.Product
import com.simats.smartcart.network.AiChatTurn
import com.simats.smartcart.network.AiNetworkClient
import kotlinx.coroutines.launch

data class ChatUiMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val aiSource: String? = null,
    val products: List<Product> = emptyList()
)

@Composable
fun AiChatScreen(
    onBackClick: () -> Unit = {},
    onProductClick: (String) -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    var inputText by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }
    val messages = remember { mutableStateListOf<ChatUiMessage>() }

    fun sendMessage(raw: String) {
        val clean = raw.trim()
        if (clean.isBlank() || isSending) return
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
                // Offline local fallback via SmartCartAiEngine
                val local = SmartCartAiEngine.search(query = clean, pageSize = 3)
                val localProds = local.results.map { it.product }
                val fallbackReply = if (localProds.isEmpty()) {
                    "Offline mode: no matching products found in the local catalog."
                } else {
                    "Offline fallback matches: " + localProds.joinToString(", ") { "${it.name} (${it.price})" }
                }
                messages.add(
                    ChatUiMessage(
                        id = "a_${messages.size}",
                        isUser = false,
                        text = fallbackReply,
                        aiSource = "offline",
                        products = localProds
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
                                                else -> "OFFLINE FALLBACK"
                                            },
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFF5050F0)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                    }
                                    Text(
                                        text = msg.text,
                                        fontSize = 13.sp,
                                        color = if (msg.isUser) Color.White else Color(0xFF1E2135),
                                        lineHeight = 18.sp
                                    )
                                }
                            }

                            if (!msg.isUser && msg.products.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                msg.products.forEach { prod ->
                                    Card(
                                        modifier = Modifier
                                            .widthIn(max = 310.dp)
                                            .padding(vertical = 3.dp)
                                            .clickable { onProductClick(prod.id) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        border = BorderStroke(1.dp, Color(0xFFD8DEF5))
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = prod.name,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF1E2135),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${prod.brand} · ★ ${prod.rating}",
                                                    fontSize = 10.sp,
                                                    color = Color(0xFF7A8398)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = prod.price,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.ExtraBold,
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
