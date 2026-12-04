package com.simats.smartcart.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Kitchen
import androidx.compose.material.icons.outlined.Laptop
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Speaker
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material.icons.outlined.Watch
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.simats.smartcart.data.Product

fun productFallbackIcon(product: Product): ImageVector {
    return when (product.category) {
        "Mobiles" -> Icons.Outlined.Smartphone
        "Laptops" -> Icons.Outlined.Laptop
        "Audio" -> if (product.subcategory == "Speakers") Icons.Outlined.Speaker else Icons.Outlined.Headphones
        "Fashion" -> when {
            product.needs.contains("Watches") -> Icons.Outlined.Watch
            product.needs.contains("Accessories") -> Icons.Outlined.ShoppingBag
            else -> Icons.Outlined.Checkroom
        }
        "Home Appliances" -> if (product.subcategory == "Televisions") Icons.Outlined.Tv else Icons.Outlined.Kitchen
        else -> Icons.Outlined.ShoppingBag
    }
}

@Composable
fun ProductThumbnail(
    imageUrl: String?,
    contentDescription: String,
    fallbackIcon: ImageVector,
    modifier: Modifier = Modifier,
    iconSize: Dp = 36.dp,
    iconTint: Color = Color(0xFF5050F0),
    imagePadding: Dp = 6.dp,
    contentScale: ContentScale = ContentScale.Fit
) {
    val cleanUrl = imageUrl?.trim().orEmpty()
    if (cleanUrl.isBlank()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Icon(
                imageVector = fallbackIcon,
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier.size(iconSize)
            )
        }
    } else {
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(cleanUrl)
                .crossfade(true)
                .build(),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier.padding(imagePadding),
            loading = {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = fallbackIcon,
                        contentDescription = contentDescription,
                        tint = iconTint.copy(alpha = 0.45f),
                        modifier = Modifier.size(iconSize)
                    )
                }
            },
            error = {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = fallbackIcon,
                        contentDescription = contentDescription,
                        tint = iconTint,
                        modifier = Modifier.size(iconSize)
                    )
                }
            }
        )
    }
}
