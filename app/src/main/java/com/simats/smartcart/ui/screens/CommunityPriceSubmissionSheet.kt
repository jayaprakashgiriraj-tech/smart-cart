package com.simats.smartcart.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.smartcart.data.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityPriceSubmissionSheet(
    initialUrl: String? = null,
    initialProduct: Product? = null,
    onDismiss: () -> Unit,
    onSubmissionSuccess: ((CommunitySubmissionResult) -> Unit)? = null
) {
    val coroutineScope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current

    // URL input state
    var urlText by rememberSaveable {
        mutableStateOf(
            CommunityPriceSubmissionRepository.extractUrlFromText(initialUrl) ?: (initialUrl ?: "")
        )
    }

    // Parsed URL result
    var parsedUrl by remember(urlText) {
        mutableStateOf(CommunityPriceSubmissionRepository.parseRetailerUrl(urlText))
    }

    // Selected product state (identity persisted across recreation via product ID)
    var selectedProductId by rememberSaveable {
        mutableStateOf(initialProduct?.id)
    }

    var selectedProduct by remember(selectedProductId) {
        mutableStateOf(
            selectedProductId?.let { id -> ProductCatalog.getAllProducts().find { it.id == id } } ?: initialProduct
        )
    }

    // If an initial product wasn't provided, try auto-matching from the parsed URL
    LaunchedEffect(parsedUrl) {
        if (parsedUrl.isValid && selectedProduct == null) {
            val matched = CommunityPriceSubmissionRepository.matchCatalogProduct(parsedUrl)
            if (matched.isMatched && matched.product != null) {
                selectedProduct = matched.product
                selectedProductId = matched.product?.id
            }
        }
    }

    // Observed price input state (in INR)
    var observedPriceInput by rememberSaveable {
        mutableStateOf(
            selectedProduct?.numericPrice?.toString() ?: ""
        )
    }

    // In-stock state
    var inStock by rememberSaveable { mutableStateOf(true) }

    // Seller name input (optional)
    var sellerNameInput by rememberSaveable { mutableStateOf("") }

    // Product picker dropdown state
    var showProductPicker by rememberSaveable { mutableStateOf(false) }

    // Submission execution state (volatile to prevent locked disabled state upon recreation)
    var isSubmitting by remember { mutableStateOf(false) }
    var submissionResult by remember { mutableStateOf<CommunitySubmissionResult?>(null) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    val context = LocalContext.current

    // Amazon launch & state retention banner
    var hasLaunchedAmazon by rememberSaveable { mutableStateOf(false) }

    // Offer context fields
    var isPrimeOffer by rememberSaveable { mutableStateOf(false) }
    var couponText by rememberSaveable { mutableStateOf("") }
    var isVariantConfirmed by rememberSaveable { mutableStateOf(false) }

    // Mandatory user confirmation of personally observed price
    var isPriceConfirmed by rememberSaveable { mutableStateOf(false) }

    // Resolved Amazon URL for checking price
    val resolvedAmazonUrl = remember(selectedProduct, parsedUrl) {
        if (parsedUrl.isValid && parsedUrl.platform == "amazon") {
            parsedUrl.canonicalUrl ?: urlText
        } else if (selectedProduct != null) {
            CommunityPriceSubmissionRepository.resolveAmazonProductUrl(selectedProduct!!)
        } else {
            null
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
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
                            text = "Report Community Price",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E2135)
                        )
                        Text(
                            text = "Contribute observed retailer pricing to help shoppers",
                            fontSize = 11.sp,
                            color = Color(0xFF7A8398)
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close",
                        tint = Color(0xFF7A8398),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // SUCCESS / REPLAY / RESULT VIEW
            if (submissionResult != null) {
                val res = submissionResult!!
                val isReplay = res.isReplayed
                val isQuarantined = res.submissionStatus == "quarantined_anomaly"

                val cardBg = when {
                    isReplay -> Color(0xFFFFF8E6)
                    isQuarantined -> Color(0xFFF3F0FF)
                    else -> Color(0xFFE8F7F2)
                }
                val cardBorder = when {
                    isReplay -> Color(0xFFFFE6A0)
                    isQuarantined -> Color(0xFFDCD2FD)
                    else -> Color(0xFFC8ECE0)
                }
                val tintColor = when {
                    isReplay -> Color(0xFFB57500)
                    isQuarantined -> Color(0xFF6B46C1)
                    else -> Color(0xFF1A8068)
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    border = BorderStroke(1.dp, cardBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = if (isReplay) Icons.Outlined.History else Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = tintColor,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isReplay) "Already Recorded Recently" else "Observation Submitted!",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E2135)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = res.message,
                            fontSize = 12.sp,
                            color = Color(0xFF5A6275),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Provenance Badge: Explicit Community Badge (NEVER "Verified")
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, cardBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (res.isCorroborated) Icons.Outlined.DoneAll else Icons.Outlined.Group,
                                    contentDescription = null,
                                    tint = tintColor,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = res.provenanceBadgeLabel,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = tintColor
                                )
                            }
                        }

                        if (res.isCorroborated) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Corroborated by ${res.corroborationCount} independent community members.",
                                fontSize = 10.sp,
                                color = Color(0xFF1A8068),
                                fontWeight = FontWeight.Medium
                            )
                        }

                        if (isQuarantined) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Note: Submission has been flagged for anomaly review due to price variance from catalog baseline.",
                                fontSize = 10.sp,
                                color = Color(0xFF6B46C1),
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                onSubmissionSuccess?.invoke(res)
                                onDismiss()
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5050F0)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Done", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
                return@Column
            }

            // FORM VIEW

            // 1. Retailer Product Link Input
            Text(
                text = "Retailer Product Link",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1E2135)
            )
            Spacer(modifier = Modifier.height(4.dp))

            OutlinedTextField(
                value = urlText,
                onValueChange = { newText ->
                    urlText = CommunityPriceSubmissionRepository.extractUrlFromText(newText) ?: newText
                    errorMessage = null
                },
                placeholder = {
                    Text(
                        text = "Paste Amazon India or Flipkart URL...",
                        fontSize = 13.sp,
                        color = Color(0xFF9AA4B8)
                    )
                },
                trailingIcon = {
                    if (urlText.isNotBlank()) {
                        IconButton(onClick = { urlText = ""; selectedProduct = null; selectedProductId = null }) {
                            Icon(Icons.Outlined.Clear, contentDescription = "Clear", tint = Color(0xFF7A8398))
                        }
                    } else {
                        IconButton(onClick = {
                            val clipText = clipboardManager.getText()?.text
                            if (!clipText.isNullOrBlank()) {
                                urlText = CommunityPriceSubmissionRepository.extractUrlFromText(clipText) ?: clipText
                            }
                        }) {
                            Icon(Icons.Outlined.ContentPaste, contentDescription = "Paste", tint = Color(0xFF5050F0))
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF5050F0),
                    unfocusedBorderColor = Color(0xFFECEFF8)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // URL validation status feedback
            if (urlText.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                if (parsedUrl.isValid) {
                    val platformName = if (parsedUrl.platform == "amazon") "Amazon India" else "Flipkart"
                    val badgeColor = if (parsedUrl.platform == "amazon") Color(0xFFFFF3E0) else Color(0xFFE8F0FE)
                    val badgeBorder = if (parsedUrl.platform == "amazon") Color(0xFFFFD180) else Color(0xFFBFDBFE)
                    val badgeText = if (parsedUrl.platform == "amazon") Color(0xFFD35400) else Color(0xFF1976D2)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(badgeColor)
                            .border(BorderStroke(0.5.dp, badgeBorder), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = badgeText,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Valid $platformName Link · ID: ${parsedUrl.itemId}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = badgeText
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFFFF0EE))
                            .border(BorderStroke(0.5.dp, Color(0xFFFFD8CE)), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = null,
                            tint = Color(0xFFC8422A),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = parsedUrl.errorMessage ?: "Unsupported link format",
                            fontSize = 11.sp,
                            color = Color(0xFFC8422A)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2. Matched Product Selection Card
            Text(
                text = "Matched Catalog Product",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1E2135)
            )
            Spacer(modifier = Modifier.height(4.dp))

            if (selectedProduct != null) {
                val prod = selectedProduct!!
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFD)),
                    border = BorderStroke(1.dp, Color(0xFFECEFF8))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFEFF2FE)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = getProductCategoryIcon(prod),
                                contentDescription = prod.name,
                                tint = Color(0xFF5050F0),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = prod.name,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E2135),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${prod.brand} · Catalog reference: ${prod.price}",
                                fontSize = 11.sp,
                                color = Color(0xFF7A8398)
                            )
                        }

                        TextButton(onClick = { showProductPicker = true }) {
                            Text("Change", fontSize = 12.sp, color = Color(0xFF5050F0), fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            } else {
                OutlinedButton(
                    onClick = { showProductPicker = true },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFFD6DBFF)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF5050F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Select Matching Product from Catalog", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }

            // Check Price on Amazon Action Button
            if (selectedProduct != null) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        if (!resolvedAmazonUrl.isNullOrBlank()) {
                            hasLaunchedAmazon = true
                            StoreComparisonRepository.openAmazon(
                                context = context,
                                url = resolvedAmazonUrl,
                                productName = selectedProduct?.name
                            )
                        } else {
                            errorMessage = "Amazon listing URL not found for this catalog item. You can paste an Amazon link above."
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFFFF9900)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color(0xFFFFFBF5),
                        contentColor = Color(0xFFD35400)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Outlined.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = Color(0xFFFF9900)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Check Price on Amazon ↗",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFD35400)
                    )
                }

                if (hasLaunchedAmazon) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFFFF8E6))
                            .border(BorderStroke(1.dp, Color(0xFFFFE6A0)), RoundedCornerShape(10.dp))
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
                            text = "Viewing Amazon listing. Enter the price and offer details you saw below upon return.",
                            fontSize = 11.sp,
                            color = Color(0xFF8A5A00),
                            lineHeight = 15.sp
                        )
                    }
                }
            }

            // Product Picker Dropdown Menu
            if (showProductPicker) {
                AlertDialog(
                    onDismissRequest = { showProductPicker = false },
                    title = {
                        Text(
                            text = "Choose Catalog Product",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E2135)
                        )
                    },
                    text = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 350.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            ProductCatalog.getAllProducts().forEach { prod ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedProduct = prod
                                            selectedProductId = prod.id
                                            if (observedPriceInput.isBlank()) {
                                                observedPriceInput = prod.numericPrice.toString()
                                            }
                                            showProductPicker = false
                                        }
                                        .padding(vertical = 10.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = getProductCategoryIcon(prod),
                                        contentDescription = null,
                                        tint = Color(0xFF5050F0),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = prod.name,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF1E2135)
                                        )
                                        Text(
                                            text = "${prod.brand} · ${prod.price}",
                                            fontSize = 11.sp,
                                            color = Color(0xFF7A8398)
                                        )
                                    }
                                }
                                HorizontalDivider(color = Color(0xFFF0F2FA))
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showProductPicker = false }) {
                            Text("Cancel", color = Color(0xFF7A8398))
                        }
                    },
                    shape = RoundedCornerShape(20.dp),
                    containerColor = Color.White
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3. Observed Price Input
            Text(
                text = "Observed Price (in ₹)",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1E2135)
            )
            Spacer(modifier = Modifier.height(4.dp))

            OutlinedTextField(
                value = observedPriceInput,
                onValueChange = { newVal ->
                    val digits = newVal.filter { it.isDigit() }
                    if (digits.length <= 8) {
                        observedPriceInput = digits
                    }
                    errorMessage = null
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
                        text = "Enter the current price you saw",
                        fontSize = 13.sp,
                        color = Color(0xFF9AA4B8)
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF5050F0),
                    unfocusedBorderColor = Color(0xFFECEFF8)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 4. In-Stock Switch and Seller Name
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Item In Stock",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF1E2135)
                    )
                    Text(
                        text = "Was the item available to buy at this price?",
                        fontSize = 10.sp,
                        color = Color(0xFF7A8398)
                    )
                }
                Switch(
                    checked = inStock,
                    onCheckedChange = { inStock = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Color(0xFF5050F0)
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Optional Seller Name
            OutlinedTextField(
                value = sellerNameInput,
                onValueChange = { sellerNameInput = it },
                placeholder = {
                    Text(
                        text = "Seller Name (Optional, e.g. Appario Retail)",
                        fontSize = 12.sp,
                        color = Color(0xFF9AA4B8)
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF5050F0),
                    unfocusedBorderColor = Color(0xFFECEFF8)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Variant Confirmation Checkbox
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { isVariantConfirmed = !isVariantConfirmed }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = isVariantConfirmed,
                    onCheckedChange = { isVariantConfirmed = it },
                    colors = CheckboxDefaults.colors(checkedColor = Color(0xFF5050F0))
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "I confirmed this matches the exact product variant (model, color, storage)",
                    fontSize = 11.sp,
                    color = Color(0xFF1E2135),
                    lineHeight = 15.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Prime Offer Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { isPrimeOffer = !isPrimeOffer }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = isPrimeOffer,
                    onCheckedChange = { isPrimeOffer = it },
                    colors = CheckboxDefaults.colors(checkedColor = Color(0xFFFF9900))
                )
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(
                        text = "Prime Exclusive Price (offer requires Amazon Prime)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF1E2135)
                    )
                    Text(
                        text = "Check if this price is restricted to Prime members only",
                        fontSize = 10.sp,
                        color = Color(0xFF7A8398)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Coupon / Bank Discount Input
            OutlinedTextField(
                value = couponText,
                onValueChange = { couponText = it },
                placeholder = {
                    Text(
                        text = "Coupon / Bank Discount (e.g. ₹500 coupon, 10% HDFC card)",
                        fontSize = 12.sp,
                        color = Color(0xFF9AA4B8)
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF5050F0),
                    unfocusedBorderColor = Color(0xFFECEFF8)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Optional Prime & coupon details are sent with your report when server storage is enabled (Migration 005).",
                fontSize = 10.sp,
                color = Color(0xFF7A8398),
                modifier = Modifier.padding(start = 4.dp)
            )

            // Provenance Notice
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF7F8FC))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Shield,
                    contentDescription = null,
                    tint = Color(0xFF7A8398),
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Observations are tagged with Community Provenance. High corroboration unlocks community consensus badges.",
                    fontSize = 10.sp,
                    color = Color(0xFF7A8398),
                    lineHeight = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Mandatory User Disclaimer
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF9E6)),
                border = BorderStroke(1.dp, Color(0xFFFFE8A3))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = Color(0xFFB57500),
                        modifier = Modifier
                            .size(16.dp)
                            .padding(top = 1.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Prices on Amazon may vary by seller, delivery location, account, coupon, Prime eligibility, and time. Enter only the price you personally observed. This is a community report, not an official Amazon price.",
                        fontSize = 11.sp,
                        color = Color(0xFF6B4800),
                        lineHeight = 15.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Mandatory Confirmation Checkbox
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { isPriceConfirmed = !isPriceConfirmed }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = isPriceConfirmed,
                    onCheckedChange = { isPriceConfirmed = it },
                    colors = CheckboxDefaults.colors(checkedColor = Color(0xFF5050F0))
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "I confirm this is the price I personally observed on the retailer site.",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF1E2135),
                    lineHeight = 15.sp
                )
            }

            // Error Display (if any)
            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFFFF0EE))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ErrorOutline,
                        contentDescription = null,
                        tint = Color(0xFFC8422A),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = errorMessage!!,
                        fontSize = 11.sp,
                        color = Color(0xFFC8422A)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 5. Submit Button
            val canSubmit = parsedUrl.isValid &&
                    selectedProduct != null &&
                    observedPriceInput.toIntOrNull() != null &&
                    (observedPriceInput.toIntOrNull() ?: 0) >= 10 &&
                    isVariantConfirmed &&
                    isPriceConfirmed &&
                    !isSubmitting

            Button(
                onClick = {
                    val price = observedPriceInput.toIntOrNull() ?: 0
                    val prod = selectedProduct
                    if (prod == null) {
                        errorMessage = "Please select the matching catalog product."
                        return@Button
                    }
                    if (!parsedUrl.isValid) {
                        errorMessage = parsedUrl.errorMessage ?: "Please provide a valid retailer product link."
                        return@Button
                    }
                    if (price < 10 || price > 10_000_000) {
                        errorMessage = "Observed price must be between ₹10 and ₹1,00,00,000."
                        return@Button
                    }
                    if (!isVariantConfirmed) {
                        errorMessage = "Please confirm that this matches the exact product variant."
                        return@Button
                    }
                    if (!isPriceConfirmed) {
                        errorMessage = "Please confirm that you personally observed this price on the retailer site."
                        return@Button
                    }

                    isSubmitting = true
                    errorMessage = null

                    coroutineScope.launch {
                        val req = CommunitySubmissionRequest(
                            productId = prod.id,
                            url = parsedUrl.canonicalUrl ?: urlText,
                            observedPrice = price,
                            currency = "INR",
                            inStock = inStock,
                            sellerName = sellerNameInput.ifBlank { null },
                            isPrimeOffer = isPrimeOffer,
                            couponText = couponText.ifBlank { null },
                            isVariantConfirmed = isVariantConfirmed
                        )

                        val res = CommunityPriceSubmissionRepository.submitObservation(req)
                        isSubmitting = false

                        if (res.isSuccess) {
                            submissionResult = res
                        } else {
                            errorMessage = res.message
                        }
                    }
                },
                enabled = canSubmit,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF5050F0),
                    disabledContainerColor = Color(0xFFD6DBFF)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Submitting...", fontWeight = FontWeight.Bold, color = Color.White)
                } else {
                    Icon(
                        imageVector = Icons.Outlined.CloudUpload,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Submit Observed Price", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}
