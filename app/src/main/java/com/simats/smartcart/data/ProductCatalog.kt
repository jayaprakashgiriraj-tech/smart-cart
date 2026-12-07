package com.simats.smartcart.data

import org.json.JSONObject
import java.util.concurrent.ConcurrentHashMap

data class Product(
    val id: String,
    val name: String,
    val brand: String,
    val category: String, // "Mobiles", "Laptops", "Audio", "Fashion", "Home Appliances"
    val subcategory: String,
    val price: String,
    val numericPrice: Int,
    val rating: String = "4.2",
    val reviewCount: Int = 150,
    val stockQuantity: Int = 10,
    val description: String = "",
    val specs: String = "",
    val battery: String = "N/A",
    val callMic: String = "N/A",
    val weight: String = "N/A",
    val multipoint: String = "N/A",
    val activeNC: String = "N/A",
    val appEQ: String = "N/A",
    val warranty: String = "1 year",
    val valueScore: Double = 8.5,
    val matchScore: String = "90% match",
    val matchPercentage: Int = 90,
    val bestFor: String = "General use",
    val recommendationSummary: String = "Great value and features for your budget.",
    val needs: List<String> = emptyList(),
    val imageUrl: String = ""
) {
    val isAvailable: Boolean
        get() = stockQuantity > 0

    val stockStatus: String
        get() = if (isAvailable) "In Stock" else "Unavailable"

    val isSpeaker: Boolean
        get() = subcategory.contains("Speaker", ignoreCase = true) ||
                name.contains("Speaker", ignoreCase = true) ||
                needs.any { it.equals("Speakers", ignoreCase = true) }

    val isHeadset: Boolean
        get() = (category.equals("Audio", ignoreCase = true) && !isSpeaker) ||
                subcategory.contains("Headset", ignoreCase = true) ||
                subcategory.contains("Headphone", ignoreCase = true) ||
                needs.any { it.equals("Headsets", ignoreCase = true) }

    fun getComparisonCategoryLabel(): String {
        return when {
            isSpeaker -> "Speakers"
            isHeadset -> "Headphones & Headsets"
            category.equals("Home Appliances", ignoreCase = true) -> subcategory.ifBlank { category }
            category.equals("Fashion", ignoreCase = true) -> subcategory.ifBlank { category }
            else -> subcategory.ifBlank { category }
        }
    }
}

data class PricePoint(
    val label: String,
    val price: Int,
    val formattedPrice: String,
    val isHighest: Boolean = false,
    val isLowest: Boolean = false,
    val platform: String = "all",
    val observedAt: String? = null,
    val recordedDate: String? = null,
    val originalPrice: Int? = null,
    val discountPercent: Int? = null,
    val inStock: Boolean = true,
    val stockStatus: String = "in_stock",
    val sellerName: String? = null,
    val productUrl: String? = null,
    val platformItemId: String? = null,
    val observationSource: String? = null,
    val verificationStatus: String? = null,
    val corroborationCount: Int? = null,
    val submissionStatus: String? = null
)

data class ProductPriceHistory(
    val productId: String,
    val productName: String,
    val currentPrice: Int,
    val currentPriceFormatted: String,
    val highestPrice: Int,
    val highestPriceFormatted: String,
    val highestPriceDate: String,
    val lowestPrice: Int,
    val lowestPriceFormatted: String,
    val lowestPriceDate: String,
    val savingsFromPeak: Int,
    val savingsFromPeakFormatted: String,
    val savingsPercent: Int,
    val pricePoints: List<PricePoint>,
    val minGraphBound: Int,
    val maxGraphBound: Int,
    val suggestedTargetPrice: Int,
    val suggestedTargetPriceFormatted: String,
    val estimatedNextWeekMinFormatted: String = "—",
    val estimatedNextWeekMaxFormatted: String = "—",
    val isLiveSynced: Boolean = false,
    val lastUpdatedText: String = "No historical price observations recorded yet",
    val platform: String = "all",
    val historyStatus: String = if (pricePoints.isEmpty()) "no_history" else if (pricePoints.size < 3) "insufficient_history" else "available",
    val recordCount: Int = pricePoints.size,
    val earliestObservation: String? = null,
    val latestObservation: String? = null,
    val isError: Boolean = false,
    val errorMessage: String? = null
)

val Product.priceHistory: ProductPriceHistory
    get() = ProductCatalog.getProductPriceHistory(this)

object ProductCatalog {

    private val dynamicProductsById = ConcurrentHashMap<String, Product>()
    private val staticProductIds: Set<String> by lazy { products.map { it.id }.toSet() }

    val products = listOf(
        // ==================== MOBILES ====================
        Product(
            id = "mob_s23",
            name = "Samsung Galaxy S23",
            brand = "Samsung",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹49,999",
            numericPrice = 49999,
            rating = "4.6",
            reviewCount = 520,
            stockQuantity = 12,
            description = "Compact Android flagship with Snapdragon 8 Gen 2 processor, Dynamic AMOLED 2X 120Hz display, and 50MP triple rear camera system.",
            specs = "8GB RAM · 256GB Storage · 5G",
            matchScore = "95% match",
            matchPercentage = 95,
            valueScore = 9.2,
            bestFor = "Compact flagship performance & cameras",
            recommendationSummary = "Top Android pick under ₹50k with premium build, dynamic 120Hz display, and pro cameras.",
            needs = listOf("Mobiles", "Camera", "Flagship"),
            imageUrl = "https://rukminim2.flixcart.com/image/300/300/xif0q/mobile/y/8/i/-original-imah4zp7fgtezhsz.jpeg"
        ),
        Product(
            id = "mob_ip15",
            name = "Apple iPhone 15",
            brand = "Apple",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹69,999",
            numericPrice = 69999,
            rating = "4.6",
            reviewCount = 9420,
            stockQuantity = 8,
            description = "Featuring Dynamic Island, 48MP Main camera with 2x Telephoto, USB-C connectivity, and durable color-infused glass design.",
            specs = "A16 Bionic · 128GB Storage · 5G",
            matchScore = "94% match",
            matchPercentage = 94,
            valueScore = 9.0,
            bestFor = "iOS ecosystem & video recording",
            recommendationSummary = "Premier smartphone for video creators, seamless iOS performance, and all-day battery.",
            needs = listOf("Mobiles", "Camera", "iOS"),
            imageUrl = "https://m.media-amazon.com/images/I/41Dp9N3HeDL._AC_UL320_.jpg"
        ),
        Product(
            id = "mob_op12r",
            name = "OnePlus 12R",
            brand = "OnePlus",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹39,999",
            numericPrice = 39999,
            rating = "4.5",
            reviewCount = 340,
            stockQuantity = 15,
            description = "Powered by Snapdragon 8 Gen 2, 5500mAh massive battery, 100W SUPERVOOC charging, and 120Hz ProXDR display.",
            specs = "16GB RAM · 256GB Storage · 100W Fast Charge",
            matchScore = "91% match",
            matchPercentage = 91,
            valueScore = 9.1,
            bestFor = "100W Fast charging & gaming speed",
            recommendationSummary = "Ideal for power users who want rapid charging and high FPS gaming at mid-tier pricing.",
            needs = listOf("Mobiles", "Fast charging", "Gaming"),
            imageUrl = "https://rukminim2.flixcart.com/image/300/300/xif0q/mobile/m/i/u/12r-cph2585-oneplus-original-imah9zk5nnfqyurm.jpeg"
        ),
        Product(
            id = "mob_redmi13p",
            name = "Redmi Note 13 Pro",
            brand = "Xiaomi",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹21,999",
            numericPrice = 21999,
            rating = "4.3",
            reviewCount = 610,
            stockQuantity = 20,
            description = "200MP OIS camera, 1.5K 120Hz AMOLED display, Snapdragon 7s Gen 2 chip, and 67W Turbo Charge.",
            specs = "8GB RAM · 128GB Storage · 200MP Camera",
            matchScore = "88% match",
            matchPercentage = 88,
            valueScore = 8.7,
            bestFor = "Budget high resolution camera",
            recommendationSummary = "Best value under ₹25k for detailed photography and sharp 1.5K display.",
            needs = listOf("Mobiles", "Under ₹25,000", "Camera"),
            imageUrl = "https://i03.appmifile.com/789_item_in/04/07/2024/291d6375bb3ce600675227b27a29ac3c.png"
        ),
        Product(
            id = "mob_realme12p",
            name = "Realme 12 Pro 5G",
            brand = "Realme",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹23,999",
            numericPrice = 23999,
            rating = "4.2",
            reviewCount = 280,
            stockQuantity = 0, // OUT OF STOCK TEST CASE
            description = "Submariner-inspired luxury design with Sony IMX882 OIS camera and 67W charging.",
            specs = "8GB RAM · 256GB Storage · Curved AMOLED",
            matchScore = "86% match",
            matchPercentage = 86,
            valueScore = 8.4,
            bestFor = "Curved display & premium back finish",
            recommendationSummary = "Stylish design with telephoto portrait lens.",
            needs = listOf("Mobiles", "Under ₹25,000"),
            imageUrl = "https://image01.realme.net/general/20240124/1706090119052114bfef609af442296ad087399229aae.png"
        ),
        Product(
            id = "mob_s25_ultra",
            name = "Samsung Galaxy S25 Ultra 5G",
            brand = "Samsung",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹1,04,999",
            numericPrice = 104999,
            rating = "4.5",
            reviewCount = 5100,
            stockQuantity = 10,
            description = "Samsung Galaxy S25 Ultra 5G AI Smartphone (Titanium Black, 12GB RAM, 256GB Storage), 200MP Camera, 5000mAh Battery, QHD+ Dynamic AMOLED 2X, Galaxy AI, S Pen Included.",
            specs = "12GB RAM · 256GB Storage · 200MP Camera · 5G",
            battery = "5000 mAh",
            matchScore = "94% match",
            matchPercentage = 94,
            valueScore = 9.2,
            bestFor = "Flagship camera & S Pen productivity",
            recommendationSummary = "Top-tier flagship smartphone with 200MP camera, QHD+ Dynamic AMOLED 2X, and S Pen.",
            needs = listOf("Mobiles", "Pro Camera", "Flagship 5G", "Long battery"),
            imageUrl = "https://m.media-amazon.com/images/I/71HReMsMPrL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_oneplus_15r",
            name = "OnePlus 15R",
            brand = "OnePlus",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹66,999",
            numericPrice = 66999,
            rating = "4.4",
            reviewCount = 394,
            stockQuantity = 10,
            description = "OnePlus 15R (16GB RAM, 512GB Storage, Charcoal Black) with Snapdragon 8 Gen 5, 7400mAh Battery, 165Hz Display, IP68/IP69 protection, and 4K 120fps Video.",
            specs = "16GB RAM · 512GB Storage · Snapdragon 8 Gen 5 · 165Hz",
            battery = "7400 mAh",
            matchScore = "92% match",
            matchPercentage = 92,
            valueScore = 9.1,
            bestFor = "Flagship gaming & 7400mAh battery",
            recommendationSummary = "Massive 7400mAh battery paired with 16GB/512GB specs and 165Hz display.",
            needs = listOf("Mobiles", "Flagship 5G", "Long battery", "Gaming"),
            imageUrl = "https://m.media-amazon.com/images/I/61AsNTuJ6mL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_redmi_15c",
            name = "Redmi 15C 5G Prime Edition",
            brand = "Xiaomi",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹18,999",
            numericPrice = 18999,
            rating = "4.0",
            reviewCount = 1500,
            stockQuantity = 15,
            description = "Redmi 15C 5G Prime Edition (Midnight Black, 6GB + 128GB) with 6000mAh Battery, 17.53cm 120Hz Display, MediaTek Dimensity 6300, 33W Fast Charging, and 50MP AI Dual Camera.",
            specs = "6GB RAM · 128GB Storage · Dimensity 6300 · 5G",
            battery = "6000 mAh",
            matchScore = "87% match",
            matchPercentage = 87,
            valueScore = 8.4,
            bestFor = "Large display & 6000mAh battery under ₹20k",
            recommendationSummary = "Big 120Hz display and 6000mAh battery with 33W fast charging.",
            needs = listOf("Mobiles", "Under ₹25,000", "Long battery"),
            imageUrl = "https://m.media-amazon.com/images/I/71ZhqpWm9oL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_realme_narzo80l",
            name = "realme NARZO 80 Lite 4G",
            brand = "Realme",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹12,999",
            numericPrice = 12999,
            rating = "4.1",
            reviewCount = 2400,
            stockQuantity = 15,
            description = "realme NARZO 80 Lite 4G (Obsidian Black, 4GB+64GB) with 6300mAh Battery, 7.94mm Slim Design, 300% Ultra Volume, and Pulse Light.",
            specs = "4GB RAM · 64GB Storage · 6300mAh Battery · 4G",
            battery = "6300 mAh",
            matchScore = "85% match",
            matchPercentage = 85,
            valueScore = 8.3,
            bestFor = "Slim budget phone with 6300mAh battery",
            recommendationSummary = "Budget daily driver with long 6300mAh battery life.",
            needs = listOf("Mobiles", "Under ₹25,000", "Long battery"),
            imageUrl = "https://m.media-amazon.com/images/I/81oxfhHd5XL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_iphone_16",
            name = "Apple iPhone 16 (128 GB)",
            brand = "Apple",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹76,990",
            numericPrice = 76990,
            rating = "4.5",
            reviewCount = 3000,
            stockQuantity = 10,
            description = "Apple iPhone 16 128 GB (Ultramarine): 5G Mobile Phone with Camera Control, A18 Chip, and extended battery life.",
            specs = "A18 Chip · 128GB Storage · Camera Control · 5G",
            battery = "All-Day",
            matchScore = "94% match",
            matchPercentage = 94,
            valueScore = 9.1,
            bestFor = "iOS performance, A18 chip & Camera Control",
            recommendationSummary = "Current-gen iPhone with A18 chip, Camera Control button, and strong video quality.",
            needs = listOf("Mobiles", "Pro Camera", "Flagship 5G", "iOS"),
            imageUrl = "https://m.media-amazon.com/images/I/712SuRmHG4L._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_oneplus_15",
            name = "OnePlus 15",
            brand = "OnePlus",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹85,999",
            numericPrice = 85999,
            rating = "4.6",
            reviewCount = 1000,
            stockQuantity = 10,
            description = "OnePlus 15 (12GB+256GB, Sand Storm) with Snapdragon 8 Elite Gen 5, 7300mAh Battery, 165Hz Display, and Triple 50MP Camera with 4K 120fps Dolby Vision.",
            specs = "12GB RAM · 256GB Storage · Snapdragon 8 Elite Gen 5 · 165Hz",
            battery = "7300 mAh",
            matchScore = "95% match",
            matchPercentage = 95,
            valueScore = 9.3,
            bestFor = "Flagship speed, gaming & triple 50MP cameras",
            recommendationSummary = "Top flagship performance with 7300mAh battery and triple 50MP 4K Dolby Vision cameras.",
            needs = listOf("Mobiles", "Pro Camera", "Flagship 5G", "Long battery", "Gaming"),
            imageUrl = "https://m.media-amazon.com/images/I/616kkUbRg4L._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_samsung_m07",
            name = "Samsung Galaxy M07",
            brand = "Samsung",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹11,999",
            numericPrice = 11999,
            rating = "4.1",
            reviewCount = 3100,
            stockQuantity = 15,
            description = "Samsung Galaxy M07 Mobile (Black, 4GB RAM, 64GB Storage) with MediaTek Helio G99, IP54 rating, 50MP Camera, 7.6mm slim body, 5000mAh Battery, 25W Fast Charging, and 6 Gen OS Upgrades.",
            specs = "4GB RAM · 64GB Storage · Helio G99 · 50MP Camera",
            battery = "5000 mAh",
            matchScore = "86% match",
            matchPercentage = 86,
            valueScore = 8.4,
            bestFor = "Budget Samsung phone with 6 Gen OS upgrades",
            recommendationSummary = "Slim entry-level Samsung smartphone with 50MP camera and long OS support.",
            needs = listOf("Mobiles", "Under ₹25,000", "Long battery"),
            imageUrl = "https://m.media-amazon.com/images/I/610lbucItmL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_realme_c71",
            name = "realme C71 4G",
            brand = "Realme",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹13,499",
            numericPrice = 13499,
            rating = "4.2",
            reviewCount = 16900,
            stockQuantity = 15,
            description = "realme C71 4G Smartphone (Black, 4GB RAM, 64GB Storage).",
            specs = "4GB RAM · 64GB Storage · 4G Smartphone",
            matchScore = "84% match",
            matchPercentage = 84,
            valueScore = 8.2,
            bestFor = "Popular entry-level smartphone",
            recommendationSummary = "Well-reviewed budget 4G smartphone for everyday calls and apps.",
            needs = listOf("Mobiles", "Under ₹25,000"),
            imageUrl = "https://m.media-amazon.com/images/I/61poC8L0VAL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_redmi_note17",
            name = "Redmi Note 17 5G",
            brand = "Xiaomi",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹30,999",
            numericPrice = 30999,
            rating = "3.4",
            reviewCount = 182,
            stockQuantity = 12,
            description = "Redmi Note 17 5G (Dark Night, 6GB RAM, 128GB ROM) with 8000mAh Battery, 45W Fast Charging, 6.99-inch AMOLED, Snapdragon 4 Gen 4, 50MP Dual AI Camera, and IP65.",
            specs = "6GB RAM · 128GB Storage · Snapdragon 4 Gen 4 · 8000mAh",
            battery = "8000 mAh",
            matchScore = "82% match",
            matchPercentage = 82,
            valueScore = 8.0,
            bestFor = "Extreme 8000mAh battery capacity",
            recommendationSummary = "Huge 8000mAh battery and AMOLED screen in the upper-midrange bracket.",
            needs = listOf("Mobiles", "Long battery"),
            imageUrl = "https://m.media-amazon.com/images/I/71+lHkqArKL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_karbonn_rebel",
            name = "Karbonn Rebel",
            brand = "Karbonn",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹11,999",
            numericPrice = 11999,
            rating = "4.4",
            reviewCount = 20,
            stockQuantity = 10,
            description = "Karbonn Rebel (Champagne, 4GB+128GB Storage) with 7000mAh Battery, 50MP AI Camera, 6.75-inch HD+ Display, Octa-Core Processor, 18W Fast Charging, and IP64 rating.",
            specs = "4GB RAM · 128GB Storage · 7000mAh Battery · 50MP AI Camera",
            battery = "7000 mAh",
            matchScore = "84% match",
            matchPercentage = 84,
            valueScore = 8.3,
            bestFor = "128GB storage & 7000mAh battery on a budget",
            recommendationSummary = "Generous 128GB storage and 7000mAh battery with charger included.",
            needs = listOf("Mobiles", "Under ₹25,000", "Long battery"),
            imageUrl = "https://m.media-amazon.com/images/I/81h0pweA8LL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_moto_gmax",
            name = "Motorola g max 5G",
            brand = "Motorola",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹22,099",
            numericPrice = 22099,
            rating = "4.0",
            reviewCount = 9,
            stockQuantity = 12,
            description = "Motorola g max 5G (Pantone Stargazer Grey, 6GB RAM, 128GB) with Snapdragon 6s Gen 4, 6.72-inch FHD+ Display, 7000mAh Battery, 50MP+8MP Rear, 32MP Front, and 33W Charger.",
            specs = "6GB RAM · 128GB Storage · Snapdragon 6s Gen 4 · 7000mAh",
            battery = "7000 mAh",
            matchScore = "87% match",
            matchPercentage = 87,
            valueScore = 8.5,
            bestFor = "Clean Android + 7000mAh battery under ₹25k",
            recommendationSummary = "Balanced midrange 5G phone with 7000mAh battery and 32MP selfie camera.",
            needs = listOf("Mobiles", "Under ₹25,000", "Long battery"),
            imageUrl = "https://m.media-amazon.com/images/I/71naiWkGu0L._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_acer_superzx",
            name = "acer Super ZX 5G",
            brand = "Acer",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹16,949",
            numericPrice = 16949,
            rating = "3.4",
            reviewCount = 800,
            stockQuantity = 12,
            description = "acer Super ZX 5G (Carbon Black, 6GB RAM, 128GB) with FHD+ 6.8-inch 120Hz Display, Sony 64MP AI Triple Camera, and 5000mAh Battery.",
            specs = "6GB RAM · 128GB Storage · Sony 64MP Camera · 120Hz",
            battery = "5000 mAh",
            matchScore = "82% match",
            matchPercentage = 82,
            valueScore = 8.0,
            bestFor = "FHD+ 120Hz display & Sony 64MP camera under ₹20k",
            recommendationSummary = "Large 6.8-inch 120Hz FHD+ screen and Sony 64MP main sensor.",
            needs = listOf("Mobiles", "Under ₹25,000", "Long battery"),
            imageUrl = "https://m.media-amazon.com/images/I/514rF5FWrsL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_samsung_a07",
            name = "Samsung Galaxy A07 LTE",
            brand = "Samsung",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹12,525",
            numericPrice = 12525,
            rating = "4.1",
            reviewCount = 123,
            stockQuantity = 15,
            description = "Samsung Galaxy A07 LTE (Green, 4GB RAM, 64GB Storage) with 50MP Dual Camera, 6.7-inch 90Hz HD+ Display, MediaTek Helio G99, IP54, and 6 Gen OS Upgrades.",
            specs = "4GB RAM · 64GB Storage · Helio G99 · 90Hz Display",
            matchScore = "85% match",
            matchPercentage = 85,
            valueScore = 8.3,
            bestFor = "Budget Samsung reliability & OS upgrades",
            recommendationSummary = "Solid entry Samsung smartphone with IP54 protection and long software support.",
            needs = listOf("Mobiles", "Under ₹25,000"),
            imageUrl = "https://m.media-amazon.com/images/I/515RYBy9f3L._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_moto_g37power",
            name = "Motorola g37 Power 5G",
            brand = "Motorola",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹21,447",
            numericPrice = 21447,
            rating = "3.6",
            reviewCount = 73,
            stockQuantity = 12,
            description = "Motorola g37 Power 5G (Pantone Capri Cyan, 8GB RAM, 128GB Storage) with MediaTek Dimensity 6400, 50MP AI Camera, 6.66-inch Display, and 7000mAh Battery.",
            specs = "8GB RAM · 128GB Storage · Dimensity 6400 · 7000mAh",
            battery = "7000 mAh",
            matchScore = "84% match",
            matchPercentage = 84,
            valueScore = 8.3,
            bestFor = "8GB RAM + 7000mAh battery under ₹25k",
            recommendationSummary = "Pairs 8GB RAM with a 7000mAh battery for extended usage.",
            needs = listOf("Mobiles", "Under ₹25,000", "Long battery"),
            imageUrl = "https://m.media-amazon.com/images/I/616w8n-rFzL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_infinix_note_edge",
            name = "Infinix Note Edge 5G",
            brand = "Infinix",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹24,199",
            numericPrice = 24199,
            rating = "4.0",
            reviewCount = 1,
            stockQuantity = 10,
            description = "Infinix Note Edge (Lunar Titanium, 8GB RAM, 128GB Storage) with 50MP Camera, 6.78-inch FHD+ 120Hz AMOLED Display, Dimensity 7100, and 6500mAh Battery.",
            specs = "8GB RAM · 128GB Storage · Dimensity 7100 · 120Hz AMOLED",
            battery = "6500 mAh",
            matchScore = "86% match",
            matchPercentage = 86,
            valueScore = 8.4,
            bestFor = "120Hz AMOLED & 6500mAh battery under ₹25k",
            recommendationSummary = "AMOLED 120Hz display with Dimensity 7100 and 6500mAh battery.",
            needs = listOf("Mobiles", "Under ₹25,000", "Long battery"),
            imageUrl = "https://m.media-amazon.com/images/I/613bVuixXRL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_lava_bold_n4l",
            name = "Lava Bold N4 Lite",
            brand = "Lava",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹8,299",
            numericPrice = 8299,
            rating = "3.6",
            reviewCount = 216,
            stockQuantity = 20,
            description = "Lava Bold N4 Lite (Ghost Silver, 3GB RAM, 32GB Storage) with 6.56-inch qHD Display, 8MP Rear Camera, 5000mAh Battery, Fingerprint Reader, and Free Service @ Home.",
            specs = "3GB RAM · 32GB Storage · 5000mAh Battery",
            battery = "5000 mAh",
            matchScore = "80% match",
            matchPercentage = 80,
            valueScore = 7.9,
            bestFor = "Ultra-budget smartphone under ₹10k",
            recommendationSummary = "Entry smartphone with 5000mAh battery, fingerprint unlock, and home service.",
            needs = listOf("Mobiles", "Under ₹25,000", "Long battery"),
            imageUrl = "https://m.media-amazon.com/images/I/61D9CLCf5KL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_iqoo_z10l",
            name = "iQOO Z10 Lite 5G",
            brand = "iQOO",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹18,999",
            numericPrice = 18999,
            rating = "4.0",
            reviewCount = 2200,
            stockQuantity = 15,
            description = "iQOO Z10 Lite 5G (Titanium Blue, 4GB RAM, 128GB Storage) with Dimensity 6300 5G, 50MP Sony AI Camera, 6000mAh Battery, IP64, and Military Grade Shock Resistance.",
            specs = "4GB RAM · 128GB Storage · Dimensity 6300 · 6000mAh",
            battery = "6000 mAh",
            matchScore = "87% match",
            matchPercentage = 87,
            valueScore = 8.5,
            bestFor = "Rugged 5G phone with 6000mAh battery & Sony camera",
            recommendationSummary = "Durable IP64 build with 6000mAh battery and 50MP Sony sensor.",
            needs = listOf("Mobiles", "Under ₹25,000", "Long battery"),
            imageUrl = "https://m.media-amazon.com/images/I/613RKG4NCgL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_oneplus_n6l",
            name = "OnePlus N6 Lite 4G",
            brand = "OnePlus",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹16,999",
            numericPrice = 16999,
            rating = "3.4",
            reviewCount = 270,
            stockQuantity = 12,
            description = "OnePlus N6 Lite 4G (Neo Green, 4GB+64GB) with 7000mAh Battery, 120Hz Display, and Military-Grade Durability.",
            specs = "4GB RAM · 64GB Storage · 7000mAh Battery · 120Hz",
            battery = "7000 mAh",
            matchScore = "82% match",
            matchPercentage = 82,
            valueScore = 8.1,
            bestFor = "7000mAh endurance & 120Hz display under ₹20k",
            recommendationSummary = "Long-lasting 7000mAh OnePlus phone with smooth 120Hz display.",
            needs = listOf("Mobiles", "Under ₹25,000", "Long battery"),
            imageUrl = "https://m.media-amazon.com/images/I/617nkwrqtRL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_lava_bold_n2l",
            name = "Lava Bold N2 Lite",
            brand = "Lava",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹9,299",
            numericPrice = 9299,
            rating = "3.7",
            reviewCount = 418,
            stockQuantity = 20,
            description = "Lava Bold N2 Lite (Nilgiri Blue, 3GB RAM, 64GB Storage) with 6.75-inch HD+ Display, 13MP AI Dual Rear Camera, 5000mAh Battery, Face Unlock, and Fingerprint Reader.",
            specs = "3GB RAM · 64GB Storage · 13MP Dual Camera · 5000mAh",
            battery = "5000 mAh",
            matchScore = "81% match",
            matchPercentage = 81,
            valueScore = 8.0,
            bestFor = "64GB storage under ₹10k",
            recommendationSummary = "Affordable phone under ₹10,000 with 64GB storage and 5000mAh battery.",
            needs = listOf("Mobiles", "Under ₹25,000", "Long battery"),
            imageUrl = "https://m.media-amazon.com/images/I/51i+M2TS4YL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_tecno_popx",
            name = "Tecno POP X 5G",
            brand = "Tecno",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹17,999",
            numericPrice = 17999,
            rating = "3.8",
            reviewCount = 224,
            stockQuantity = 15,
            description = "Tecno POP X 5G (Ripple Green, 6GB+128GB) with 6500mAh Battery + 45W Fast Charger, IP64, MIL-STD 810H protection, 120Hz Display, and 50MP Camera.",
            specs = "6GB RAM · 128GB Storage · 6500mAh · 45W Charging",
            battery = "6500 mAh",
            matchScore = "84% match",
            matchPercentage = 84,
            valueScore = 8.3,
            bestFor = "5G speed, 45W charger & rugged build",
            recommendationSummary = "Includes 6500mAh battery with 45W fast charging and 120Hz screen.",
            needs = listOf("Mobiles", "Under ₹25,000", "Long battery"),
            imageUrl = "https://m.media-amazon.com/images/I/61atDI4JmDL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_redmi_a7pro",
            name = "REDMI A7 Pro 4G",
            brand = "Xiaomi",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹12,850",
            numericPrice = 12850,
            rating = "3.5",
            reviewCount = 249,
            stockQuantity = 15,
            description = "REDMI A7 Pro 4G (Black, 4GB RAM, 64GB Storage) with slim profile, 6300mAh Battery, 17.53cm 120Hz Display, and charger included.",
            specs = "4GB RAM · 64GB Storage · 6300mAh · 120Hz Display",
            battery = "6300 mAh",
            matchScore = "83% match",
            matchPercentage = 83,
            valueScore = 8.1,
            bestFor = "Large 120Hz screen & 6300mAh battery under ₹15k",
            recommendationSummary = "Slim 120Hz budget smartphone with 6300mAh battery and in-box charger.",
            needs = listOf("Mobiles", "Under ₹25,000", "Long battery"),
            imageUrl = "https://m.media-amazon.com/images/I/81ddi09Y88L._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_oneplus_ce6l",
            name = "OnePlus Nord CE6 Lite",
            brand = "OnePlus",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹32,999",
            numericPrice = 32999,
            rating = "4.3",
            reviewCount = 1600,
            stockQuantity = 12,
            description = "OnePlus Nord CE6 Lite (Hyper Black, 8GB+128GB) with Dimensity 7400 Apex Processor, 7000mAh Battery, 144Hz Refresh Rate, and 50MP Main Camera with 4K Video.",
            specs = "8GB RAM · 128GB Storage · Dimensity 7400 · 144Hz",
            battery = "7000 mAh",
            matchScore = "90% match",
            matchPercentage = 90,
            valueScore = 8.8,
            bestFor = "144Hz gaming display & 7000mAh battery",
            recommendationSummary = "Smooth 144Hz refresh rate, Dimensity 7400 chip, and 7000mAh battery.",
            needs = listOf("Mobiles", "Long battery", "Gaming"),
            imageUrl = "https://m.media-amazon.com/images/I/61T18EfkX0L._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_oppo_reno16",
            name = "OPPO Reno16 5G",
            brand = "OPPO",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹72,999",
            numericPrice = 72999,
            rating = "4.5",
            reviewCount = 157,
            stockQuantity = 10,
            description = "OPPO Reno16 5G Smartphone (White, 8GB RAM, 256GB Storage) with No Cost EMI.",
            specs = "8GB RAM · 256GB Storage · 5G",
            matchScore = "91% match",
            matchPercentage = 91,
            valueScore = 8.9,
            bestFor = "Flagship design & portrait camera",
            recommendationSummary = "Premium OPPO Reno16 5G smartphone with 8GB RAM and 256GB storage.",
            needs = listOf("Mobiles", "Pro Camera", "Flagship 5G"),
            imageUrl = "https://m.media-amazon.com/images/I/61J13nvBG3L._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_iphone_17e",
            name = "Apple iPhone 17e (256 GB)",
            brand = "Apple",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹74,990",
            numericPrice = 74990,
            rating = "4.3",
            reviewCount = 257,
            stockQuantity = 12,
            description = "Apple iPhone 17e 256 GB (White) with 6.1-inch Super Retina XDR Display, A19 Chip, All-Day Battery Life, and 48MP Fusion Camera.",
            specs = "A19 Chip · 256GB Storage · 48MP Fusion Camera · 5G",
            battery = "All-Day",
            matchScore = "90% match",
            matchPercentage = 90,
            valueScore = 8.8,
            bestFor = "256GB starting storage with A19 chip on iOS",
            recommendationSummary = "A19 performance and 48MP Fusion camera with 256GB base storage.",
            needs = listOf("Mobiles", "Pro Camera", "Flagship 5G", "iOS"),
            imageUrl = "https://m.media-amazon.com/images/I/61FSUAh5yHL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_iphone_17_promax",
            name = "Apple iPhone 17 Pro Max (256 GB)",
            brand = "Apple",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹1,40,900",
            numericPrice = 140900,
            rating = "4.7",
            reviewCount = 755,
            stockQuantity = 8,
            description = "Apple iPhone 17 Pro Max 256 GB (Silver) with 6.9-inch ProMotion Display, A19 Pro Chip, Pro Fusion Camera System, and Center Stage Front Camera.",
            specs = "A19 Pro · 256GB Storage · 6.9-inch ProMotion · Pro Fusion Camera",
            battery = "All-Day Pro",
            matchScore = "95% match",
            matchPercentage = 95,
            valueScore = 9.4,
            bestFor = "Maximum iPhone battery life & Pro camera flagship",
            recommendationSummary = "Top Apple flagship with 6.9-inch ProMotion screen, A19 Pro chip, and best iPhone battery.",
            needs = listOf("Mobiles", "Pro Camera", "Flagship 5G", "Long battery", "iOS"),
            imageUrl = "https://m.media-amazon.com/images/I/616-Eh2FbPL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_iphone_17_pro",
            name = "Apple iPhone 17 Pro (256 GB)",
            brand = "Apple",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹1,26,990",
            numericPrice = 126990,
            rating = "4.6",
            reviewCount = 819,
            stockQuantity = 10,
            description = "Apple iPhone 17 Pro 256 GB (Cosmic Orange) with 6.3-inch 120Hz ProMotion Display, A19 Pro Chip, Pro Fusion Camera System, and Center Stage Front Camera.",
            specs = "A19 Pro · 256GB Storage · 120Hz ProMotion · Pro Fusion Camera",
            battery = "All-Day Pro",
            matchScore = "94% match",
            matchPercentage = 94,
            valueScore = 9.3,
            bestFor = "Compact Pro iPhone with A19 Pro & 120Hz display",
            recommendationSummary = "Pro-grade A19 Pro performance and Pro Fusion cameras in a 6.3-inch chassis.",
            needs = listOf("Mobiles", "Pro Camera", "Flagship 5G", "Long battery", "iOS"),
            imageUrl = "https://m.media-amazon.com/images/I/71JGCn1z1TL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_iphone_17",
            name = "Apple iPhone 17 (512 GB)",
            brand = "Apple",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹1,19,990",
            numericPrice = 119990,
            rating = "4.7",
            reviewCount = 866,
            stockQuantity = 10,
            description = "Apple iPhone 17 512 GB (White) with 6.3-inch ProMotion Display, A19 Chip, Center Stage Front Camera, and All-Day Battery Life.",
            specs = "A19 Chip · 512GB Storage · ProMotion Display · 5G",
            battery = "All-Day",
            matchScore = "93% match",
            matchPercentage = 93,
            valueScore = 9.2,
            bestFor = "512GB storage & ProMotion on standard iPhone 17",
            recommendationSummary = "High-capacity 512GB iPhone 17 with smooth ProMotion display and A19 chip.",
            needs = listOf("Mobiles", "Pro Camera", "Flagship 5G", "iOS"),
            imageUrl = "https://m.media-amazon.com/images/I/61NBcHAmCpL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_iphone_18_pro",
            name = "Apple iPhone 18 Pro (1 TB)",
            brand = "Apple",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹2,29,990",
            numericPrice = 229990,
            rating = "4.8",
            reviewCount = 96,
            stockQuantity = 5,
            description = "Apple iPhone 18 Pro (1 TB, Burgundy) flagship smartphone with ultra-high storage capacity and pro imaging.",
            specs = "1TB Storage · Pro Flagship · 5G",
            battery = "All-Day Pro",
            matchScore = "91% match",
            matchPercentage = 91,
            valueScore = 9.0,
            bestFor = "1TB creator storage & ultra-flagship tier",
            recommendationSummary = "Top-rated 4.8★ 1TB Pro iPhone built for creators needing massive onboard storage.",
            needs = listOf("Mobiles", "Pro Camera", "Flagship 5G", "iOS"),
            imageUrl = "https://m.media-amazon.com/images/I/71PvCbPVCEL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_iphone_16e",
            name = "Apple iPhone 16e (128 GB)",
            brand = "Apple",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹69,900",
            numericPrice = 69900,
            rating = "4.5",
            reviewCount = 1400,
            stockQuantity = 12,
            description = "Apple iPhone 16e 128 GB (Black) built for Apple Intelligence with A18 Chip, supersized battery life, 48MP Fusion Camera, and 6.1-inch Super Retina XDR Display.",
            specs = "A18 Chip · 128GB Storage · 48MP Fusion Camera · 5G",
            battery = "All-Day",
            matchScore = "91% match",
            matchPercentage = 91,
            valueScore = 8.9,
            bestFor = "Accessible Apple Intelligence & A18 value",
            recommendationSummary = "Great entry into Apple Intelligence with A18 chip, 48MP camera, and strong battery life.",
            needs = listOf("Mobiles", "Pro Camera", "Flagship 5G", "Long battery", "iOS"),
            imageUrl = "https://m.media-amazon.com/images/I/61FMZ9rSZUL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_vivo_v80",
            name = "vivo V80 5G",
            brand = "vivo",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹62,999",
            numericPrice = 62999,
            rating = "4.2",
            reviewCount = 151,
            stockQuantity = 10,
            description = "vivo V80 5G (Horizon Blue, 8GB RAM, 128GB Storage) smartphone with 5G connectivity and No Cost EMI options.",
            specs = "8GB RAM · 128GB Storage · 5G",
            matchScore = "86% match",
            matchPercentage = 86,
            valueScore = 8.4,
            bestFor = "Slim portrait-focused 5G smartphone",
            recommendationSummary = "Sleek Horizon Blue vivo V80 5G with 8GB RAM and 128GB storage.",
            needs = listOf("Mobiles", "Pro Camera", "Flagship 5G"),
            imageUrl = "https://m.media-amazon.com/images/I/71lV5kog6gL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_vivo_x300_fe",
            name = "vivo X300 FE 5G",
            brand = "vivo",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹94,999",
            numericPrice = 94999,
            rating = "4.6",
            reviewCount = 247,
            stockQuantity = 8,
            description = "vivo X300 FE 5G (Lilac Purple, 12GB RAM, 256GB Storage) flagship 5G smartphone.",
            specs = "12GB RAM · 256GB Storage · 5G",
            matchScore = "91% match",
            matchPercentage = 91,
            valueScore = 8.9,
            bestFor = "Flagship camera & 12GB/256GB performance",
            recommendationSummary = "High-rated 4.6★ vivo X300 FE 5G flagship with 12GB RAM and 256GB storage.",
            needs = listOf("Mobiles", "Pro Camera", "Flagship 5G"),
            imageUrl = "https://m.media-amazon.com/images/I/71p7b0Xb2kL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_samsung_zfold7",
            name = "Samsung Galaxy Z Fold7 5G",
            brand = "Samsung",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹1,28,999",
            numericPrice = 128999,
            rating = "4.4",
            reviewCount = 302,
            stockQuantity = 8,
            description = "Samsung Galaxy Z Fold7 5G (Blue Shadow, 12GB RAM, 256GB Storage) with Galaxy AI, 200MP Camera, Snapdragon 8 Elite, and Google Gemini.",
            specs = "12GB RAM · 256GB Storage · Snapdragon 8 Elite · 200MP Camera",
            matchScore = "92% match",
            matchPercentage = 92,
            valueScore = 9.1,
            bestFor = "Foldable multitasking, Galaxy AI & 200MP camera",
            recommendationSummary = "Ultra-sleek foldable with Snapdragon 8 Elite, 200MP sensor, and Galaxy AI.",
            needs = listOf("Mobiles", "Pro Camera", "Flagship 5G", "Gaming"),
            imageUrl = "https://m.media-amazon.com/images/I/619Z1QHCy-L._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_pixel_10a",
            name = "Google Pixel 10a 5G",
            brand = "Google",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹54,975",
            numericPrice = 54975,
            rating = "4.4",
            reviewCount = 252,
            stockQuantity = 10,
            description = "Google Pixel 10a 5G (Fog, 8GB RAM, 256GB Storage) with clean Pixel Android experience and computational photography.",
            specs = "8GB RAM · 256GB Storage · 5G",
            matchScore = "89% match",
            matchPercentage = 89,
            valueScore = 8.7,
            bestFor = "Clean Google Android & Pixel camera experience",
            recommendationSummary = "Generous 256GB storage Pixel phone with Google AI features and reliable cameras.",
            needs = listOf("Mobiles", "Pro Camera", "Flagship 5G"),
            imageUrl = "https://m.media-amazon.com/images/I/41rjOIqU5pL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_iphone_duo",
            name = "Apple iPhone Duo (256 GB)",
            brand = "Apple",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹2,99,900",
            numericPrice = 299900,
            rating = "2.3",
            reviewCount = 12,
            stockQuantity = 5,
            description = "Apple iPhone Duo (256 GB, Night Sky) dual-form-factor iOS flagship.",
            specs = "256GB Storage · Night Sky · iOS",
            matchScore = "68% match",
            matchPercentage = 68,
            valueScore = 6.4,
            bestFor = "Ultra-premium dual-screen iOS collectors",
            recommendationSummary = "Niche ultra-luxury tier at ₹2,99,900 with low initial rating (2.3★).",
            needs = listOf("Mobiles", "Flagship 5G", "iOS"),
            imageUrl = "https://m.media-amazon.com/images/I/71X01GGUfOL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_samsung_s26_plus",
            name = "Samsung Galaxy S26 Plus 5G",
            brand = "Samsung",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹99,999",
            numericPrice = 99999,
            rating = "4.4",
            reviewCount = 47,
            stockQuantity = 10,
            description = "Samsung Galaxy S26 Plus 5G (Black, 12GB RAM, 512GB Storage) AI Phone with Photo Assist, Creative Studio, 50MP Camera, 4900mAh Battery, and Super Fast Wireless Charging.",
            specs = "12GB RAM · 512GB Storage · 50MP Camera · 4900mAh",
            battery = "4900 mAh",
            matchScore = "91% match",
            matchPercentage = 91,
            valueScore = 9.0,
            bestFor = "512GB Samsung AI flagship with Creative Studio",
            recommendationSummary = "Spacious 512GB storage, 12GB RAM, 4900mAh battery, and Galaxy AI tools.",
            needs = listOf("Mobiles", "Pro Camera", "Flagship 5G"),
            imageUrl = "https://m.media-amazon.com/images/I/71rz2HuQ4LL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_nothing_phone_4b",
            name = "Nothing Phone (4b) 5G",
            brand = "Nothing",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹37,999",
            numericPrice = 37999,
            rating = "4.6",
            reviewCount = 3,
            stockQuantity = 12,
            description = "Nothing Phone (4b) 5G (White, 8GB RAM, 256GB Storage) with 6.77-inch FHD+ AMOLED Display, Snapdragon 6 Gen 4, 50MP+8MP Dual Rear Camera, 16MP Front Camera, and 6000mAh Battery.",
            specs = "8GB RAM · 256GB Storage · Snapdragon 6 Gen 4 · 6000mAh",
            battery = "6000 mAh",
            matchScore = "89% match",
            matchPercentage = 89,
            valueScore = 8.8,
            bestFor = "Clean Nothing OS, 256GB storage & 6000mAh battery",
            recommendationSummary = "Balanced upper-midrange 5G phone with AMOLED display, dual cameras, and 6000mAh battery.",
            needs = listOf("Mobiles", "Pro Camera", "Long battery"),
            imageUrl = "https://m.media-amazon.com/images/I/610SAJzD3fL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_samsung_m17_4gb",
            name = "Samsung Galaxy M17 5G (4GB / 128GB)",
            brand = "Samsung",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹17,999",
            numericPrice = 17999,
            rating = "3.9",
            reviewCount = 1100,
            stockQuantity = 15,
            description = "Samsung Galaxy M17 5G Mobile (Sapphire Black, 4GB RAM, 128GB Storage) with 50MP OIS Triple Camera, Super AMOLED Display, Gorilla Glass Victus, 6 Gen OS Upgrades, and Knox Security.",
            specs = "4GB RAM · 128GB Storage · 50MP OIS Triple Camera · Super AMOLED",
            matchScore = "86% match",
            matchPercentage = 86,
            valueScore = 8.4,
            bestFor = "Super AMOLED & 50MP OIS camera under ₹20k",
            recommendationSummary = "Affordable 5G Samsung phone with Gorilla Glass Victus, Super AMOLED screen, and OIS triple camera.",
            needs = listOf("Mobiles", "Pro Camera", "Under ₹25,000"),
            imageUrl = "https://m.media-amazon.com/images/I/716DAvqFEKL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_redmi_turbo5",
            name = "Redmi Turbo 5 (8GB / 256GB)",
            brand = "Xiaomi",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹43,999",
            numericPrice = 43999,
            rating = "4.0",
            reviewCount = 1300,
            stockQuantity = 12,
            description = "Redmi Turbo 5 (Asphalt Black, 8GB + 256GB) with Dimensity 8500 Ultra, 7540mAh Battery, 100W HyperCharge, 6.59-inch 120Hz AMOLED, and 50MP Sony OIS Camera.",
            specs = "8GB RAM · 256GB Storage · Dimensity 8500 Ultra · 7540mAh",
            battery = "7540 mAh",
            matchScore = "91% match",
            matchPercentage = 91,
            valueScore = 9.0,
            bestFor = "7540mAh battery, 100W charging & Dimensity 8500 Ultra",
            recommendationSummary = "Performance-focused Redmi Turbo 5 with 7540mAh battery, 100W charging, and 120Hz AMOLED.",
            needs = listOf("Mobiles", "Long battery", "Gaming", "Pro Camera"),
            imageUrl = "https://m.media-amazon.com/images/I/71bLajf7zqL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_samsung_f07",
            name = "Samsung Galaxy F07",
            brand = "Samsung",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹11,995",
            numericPrice = 11995,
            rating = "4.0",
            reviewCount = 804,
            stockQuantity = 15,
            description = "Samsung Galaxy F07 (Green, 4GB RAM, 64GB Storage) entry-level smartphone.",
            specs = "4GB RAM · 64GB Storage",
            matchScore = "84% match",
            matchPercentage = 84,
            valueScore = 8.2,
            bestFor = "Budget Samsung daily driver under ₹12k",
            recommendationSummary = "Popular entry-level Samsung F-series phone at an accessible price point.",
            needs = listOf("Mobiles", "Under ₹25,000"),
            imageUrl = "https://m.media-amazon.com/images/I/71g-NwxcDqL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_samsung_m17_6gb",
            name = "Samsung Galaxy M17 5G (6GB / 128GB)",
            brand = "Samsung",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹25,499",
            numericPrice = 25499,
            rating = "4.1",
            reviewCount = 1300,
            stockQuantity = 15,
            description = "Samsung Galaxy M17 5G Mobile (Sapphire Black, 6GB RAM, 128GB Storage) with 50MP OIS Triple Camera, Super AMOLED Display, Gorilla Glass Victus, 6 Gen OS Upgrades, and Knox Security.",
            specs = "6GB RAM · 128GB Storage · 50MP OIS Triple Camera · Super AMOLED",
            matchScore = "87% match",
            matchPercentage = 87,
            valueScore = 8.5,
            bestFor = "6GB RAM multitasking with Super AMOLED & OIS camera",
            recommendationSummary = "Higher-memory 6GB Galaxy M17 5G with OIS camera, Super AMOLED, and 6 Gen OS upgrades.",
            needs = listOf("Mobiles", "Pro Camera"),
            imageUrl = "https://m.media-amazon.com/images/I/71MxWZJHrWL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_oppo_reno16_12gb",
            name = "OPPO Reno16 5G (12GB / 256GB)",
            brand = "OPPO",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹79,999",
            numericPrice = 79999,
            rating = "4.0",
            reviewCount = 48,
            stockQuantity = 8,
            description = "OPPO Reno16 5G (Violet, 12GB+256GB) with 6.32-inch 120Hz AMOLED, 6500mAh Battery, 80W Fast Charging, Triple 50MP Camera, Snapdragon 7 Gen 4, and IP69K rating.",
            specs = "12GB RAM · 256GB Storage · Snapdragon 7 Gen 4 · 6500mAh",
            battery = "6500 mAh",
            matchScore = "89% match",
            matchPercentage = 89,
            valueScore = 8.7,
            bestFor = "12GB RAM, 6500mAh battery & IP69K durability",
            recommendationSummary = "Higher-RAM 12GB Reno16 variant with 6500mAh battery, 80W fast charging, and triple 50MP cameras.",
            needs = listOf("Mobiles", "Pro Camera", "Flagship 5G", "Long battery"),
            imageUrl = "https://m.media-amazon.com/images/I/61yvXl9D3kL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_samsung_a56",
            name = "Samsung Galaxy A56 5G",
            brand = "Samsung",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹41,999",
            numericPrice = 41999,
            rating = "4.4",
            reviewCount = 1700,
            stockQuantity = 12,
            description = "Samsung Galaxy A56 5G (Awesome Midnight Blue, 8GB, 128GB) with 50MP Triple Camera, AI Editing, 4nm Processor, Super AMOLED, 5000mAh Battery, Gorilla Glass Victus+, and Knox Security.",
            specs = "8GB RAM · 128GB Storage · 4nm Processor · 5000mAh",
            battery = "5000 mAh",
            matchScore = "91% match",
            matchPercentage = 91,
            valueScore = 8.9,
            bestFor = "Upper-midrange Samsung with 50MP camera & Victus+",
            recommendationSummary = "Highly rated Samsung A-series 5G phone with 4nm efficiency, sAMOLED display, and AI editing.",
            needs = listOf("Mobiles", "Pro Camera", "Long battery"),
            imageUrl = "https://m.media-amazon.com/images/I/71huGP+5FkL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_samsung_s25fe",
            name = "Samsung Galaxy S25 FE 5G",
            brand = "Samsung",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹46,699",
            numericPrice = 46699,
            rating = "4.5",
            reviewCount = 576,
            stockQuantity = 10,
            description = "Samsung Galaxy S25 FE 5G with Galaxy AI (JetBlack, 8GB RAM, 128GB Storage), 12MP Front Camera, ProVisual Engine, and long battery life.",
            specs = "8GB RAM · 128GB Storage · Galaxy AI · ProVisual Engine",
            battery = "All-Day",
            matchScore = "92% match",
            matchPercentage = 92,
            valueScore = 9.1,
            bestFor = "Flagship Galaxy AI features under ₹50k",
            recommendationSummary = "Strong 4.5★ Fan Edition flagship value with ProVisual Engine and Galaxy AI.",
            needs = listOf("Mobiles", "Pro Camera", "Flagship 5G"),
            imageUrl = "https://m.media-amazon.com/images/I/4143cMel2GL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_samsung_m17e",
            name = "Samsung Galaxy M17e 5G",
            brand = "Samsung",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹20,499",
            numericPrice = 20499,
            rating = "3.9",
            reviewCount = 1600,
            stockQuantity = 15,
            description = "Samsung Galaxy M17e 5G (Vibe Violet, 4GB RAM, 128GB Storage) with 6000mAh Battery, 120Hz Refresh Rate, IP54, 6 Gen OS Upgrades, and 50MP Dual Camera.",
            specs = "4GB RAM · 128GB Storage · 6000mAh · 120Hz",
            battery = "6000 mAh",
            matchScore = "86% match",
            matchPercentage = 86,
            valueScore = 8.4,
            bestFor = "6000mAh Samsung battery & 120Hz display under ₹25k",
            recommendationSummary = "Long-lasting 6000mAh M-series phone with 120Hz screen and 6 Gen OS updates.",
            needs = listOf("Mobiles", "Under ₹25,000", "Long battery"),
            imageUrl = "https://m.media-amazon.com/images/I/71tjjLg7qmL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_samsung_f70e_4gb",
            name = "Samsung Galaxy F70e 5G (4GB / 128GB)",
            brand = "Samsung",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹15,851",
            numericPrice = 15851,
            rating = "3.8",
            reviewCount = 292,
            stockQuantity = 15,
            description = "Samsung Galaxy F70e 5G (Limelight Green, 4GB RAM, 128GB Storage) with 6000mAh Battery, Dimensity 6300, and 6.74-inch PLS LCD Display.",
            specs = "4GB RAM · 128GB Storage · Dimensity 6300 · 6000mAh",
            battery = "6000 mAh",
            matchScore = "85% match",
            matchPercentage = 85,
            valueScore = 8.3,
            bestFor = "Budget 5G Samsung with 6000mAh battery",
            recommendationSummary = "Affordable 5G Samsung smartphone with Dimensity 6300 and 6000mAh battery.",
            needs = listOf("Mobiles", "Under ₹25,000", "Long battery"),
            imageUrl = "https://m.media-amazon.com/images/I/61OcW66kbDL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_samsung_f70e_6gb",
            name = "Samsung Galaxy F70e 5G (6GB / 128GB)",
            brand = "Samsung",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹18,919",
            numericPrice = 18919,
            rating = "3.9",
            reviewCount = 216,
            stockQuantity = 15,
            description = "Samsung Galaxy F70e 5G (Spotlight Blue, 6GB RAM, 128GB Storage) with 6000mAh Battery, Dimensity 6300, and 6.74-inch PLS LCD Display.",
            specs = "6GB RAM · 128GB Storage · Dimensity 6300 · 6000mAh",
            battery = "6000 mAh",
            matchScore = "86% match",
            matchPercentage = 86,
            valueScore = 8.4,
            bestFor = "6GB RAM 5G Samsung with 6000mAh battery under ₹20k",
            recommendationSummary = "Balanced 6GB/128GB 5G option with large 6000mAh battery.",
            needs = listOf("Mobiles", "Under ₹25,000", "Long battery"),
            imageUrl = "https://m.media-amazon.com/images/I/81h7H0YyfLL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_samsung_f36",
            name = "Samsung Galaxy F36 5G",
            brand = "Samsung",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹24,145",
            numericPrice = 24145,
            rating = "3.8",
            reviewCount = 98,
            stockQuantity = 12,
            description = "Samsung Galaxy F36 5G (Black, 8GB RAM, 128GB Storage) with 50MP OIS Triple Rear Camera + 8MP Ultra Wide, Exynos 1380 Processor, and 5000mAh Battery.",
            specs = "8GB RAM · 128GB Storage · Exynos 1380 · 50MP OIS",
            battery = "5000 mAh",
            matchScore = "86% match",
            matchPercentage = 86,
            valueScore = 8.4,
            bestFor = "8GB RAM & OIS triple camera under ₹25k",
            recommendationSummary = "Midrange F-series phone with 8GB RAM, Exynos 1380, and 50MP OIS triple camera.",
            needs = listOf("Mobiles", "Under ₹25,000", "Pro Camera", "Long battery"),
            imageUrl = "https://m.media-amazon.com/images/I/514Tw0G1F7L._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_samsung_a17_6gb",
            name = "Samsung Galaxy A17 5G (6GB / 128GB)",
            brand = "Samsung",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹24,599",
            numericPrice = 24599,
            rating = "4.2",
            reviewCount = 38,
            stockQuantity = 12,
            description = "Samsung Galaxy A17 5G (Blue, 6GB RAM, 128GB Storage) with 50MP No Shake OIS Camera, Gemini Live, Circle to Search, Super AMOLED, and Gorilla Glass Victus.",
            specs = "6GB RAM · 128GB Storage · 50MP OIS · Super AMOLED",
            matchScore = "88% match",
            matchPercentage = 88,
            valueScore = 8.6,
            bestFor = "Super AMOLED, Circle to Search & OIS under ₹25k",
            recommendationSummary = "Slim 7.5mm Galaxy A17 5G with Gorilla Glass Victus, 50MP OIS camera, and Gemini AI tools.",
            needs = listOf("Mobiles", "Under ₹25,000", "Pro Camera"),
            imageUrl = "https://m.media-amazon.com/images/I/51+-bSt56jL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_samsung_a17_8gb",
            name = "Samsung Galaxy A17 5G (8GB / 128GB)",
            brand = "Samsung",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹25,990",
            numericPrice = 25990,
            rating = "4.5",
            reviewCount = 15,
            stockQuantity = 10,
            description = "Samsung Galaxy A17 5G (Black, 8GB RAM, 128GB Storage) with 50MP No Shake OIS Camera, Gemini Live, Circle to Search, Super AMOLED, and Gorilla Glass Victus.",
            specs = "8GB RAM · 128GB Storage · 50MP OIS · Super AMOLED",
            matchScore = "89% match",
            matchPercentage = 89,
            valueScore = 8.7,
            bestFor = "8GB RAM A-series phone with Super AMOLED & OIS",
            recommendationSummary = "Highly rated 4.5★ 8GB variant of the slim Galaxy A17 5G with Gorilla Glass Victus.",
            needs = listOf("Mobiles", "Pro Camera"),
            imageUrl = "https://m.media-amazon.com/images/I/41uOmZv3oyL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_lava_bold_n4pro",
            name = "Lava Bold N4 Pro 5G",
            brand = "Lava",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹14,999",
            numericPrice = 14999,
            rating = "3.8",
            reviewCount = 457,
            stockQuantity = 15,
            description = "Lava Bold N4 Pro 5G (Monaco Blue, 6GB RAM, 128GB Storage) with 50MP AI Rear Camera, 6000mAh Battery, 18W Fast Charge, IP64, Clean Android 16, and Free Service @ Home.",
            specs = "6GB RAM · 128GB Storage · 6000mAh Battery · Clean Android 16",
            battery = "6000 mAh",
            matchScore = "86% match",
            matchPercentage = 86,
            valueScore = 8.4,
            bestFor = "6GB RAM, 6000mAh & clean Android 16 under ₹15k",
            recommendationSummary = "Affordable Indian 5G phone with 6000mAh battery, clean Android 16, and home service.",
            needs = listOf("Mobiles", "Under ₹25,000", "Long battery"),
            imageUrl = "https://m.media-amazon.com/images/I/612hhpHubsL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_samsung_f70_pro",
            name = "Samsung Galaxy F70 Pro 5G",
            brand = "Samsung",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹25,898",
            numericPrice = 25898,
            rating = "3.6",
            reviewCount = 70,
            stockQuantity = 12,
            description = "Samsung Galaxy F70 Pro 5G (Alpha Black, 6GB RAM, 128GB Storage) 5G smartphone.",
            specs = "6GB RAM · 128GB Storage · 5G",
            matchScore = "84% match",
            matchPercentage = 84,
            valueScore = 8.2,
            bestFor = "5G Samsung midrange performance",
            recommendationSummary = "Midrange F-series Pro 5G device with 6GB RAM and 128GB storage at 45% off MRP.",
            needs = listOf("Mobiles"),
            imageUrl = "https://m.media-amazon.com/images/I/51+8RQYZFtL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_samsung_a36",
            name = "Samsung Galaxy A36 5G",
            brand = "Samsung",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹26,999",
            numericPrice = 26999,
            rating = "3.9",
            reviewCount = 83,
            stockQuantity = 12,
            description = "Samsung Galaxy A36 5G (Dark Green, 8GB RAM, 128GB Storage) with Snapdragon 6 Gen 3, 50MP+8MP AI Dual Camera, 12MP Front Camera, and 6.7-inch FHD+ 120Hz Super AMOLED Display.",
            specs = "8GB RAM · 128GB Storage · Snapdragon 6 Gen 3 · 120Hz sAMOLED",
            matchScore = "87% match",
            matchPercentage = 87,
            valueScore = 8.5,
            bestFor = "Snapdragon 6 Gen 3 & 120Hz Super AMOLED",
            recommendationSummary = "Well-rounded A-series 5G phone with 120Hz Super AMOLED screen and Snapdragon 6 Gen 3.",
            needs = listOf("Mobiles", "Pro Camera"),
            imageUrl = "https://m.media-amazon.com/images/I/41MU2M0VNIL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_samsung_f06",
            name = "Samsung Galaxy F06 5G",
            brand = "Samsung",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹16,399",
            numericPrice = 16399,
            rating = "4.0",
            reviewCount = 1200,
            stockQuantity = 15,
            description = "Samsung Galaxy F06 5G (Bahama Blue, 4GB RAM, 128GB Storage) budget 5G smartphone.",
            specs = "4GB RAM · 128GB Storage · 5G",
            matchScore = "85% match",
            matchPercentage = 85,
            valueScore = 8.3,
            bestFor = "128GB 5G Samsung phone under ₹17k",
            recommendationSummary = "Popular 4.0★ budget 5G Samsung smartphone with 128GB storage.",
            needs = listOf("Mobiles", "Under ₹25,000"),
            imageUrl = "https://m.media-amazon.com/images/I/419elQRZNFL._AC_UY436_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_samsung_a06_5g",
            name = "Samsung Galaxy A06 5G",
            brand = "Samsung",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹15,393",
            numericPrice = 15393,
            rating = "3.9",
            reviewCount = 148,
            stockQuantity = 15,
            description = "Samsung Galaxy A06 5G (Light Gray, 4GB RAM, 64GB ROM) with 6.7-inch 90Hz Display, 50MP Dual Camera, Dimensity 6300, 5000mAh Battery, and One UI 7.0.",
            specs = "4GB RAM · 64GB Storage · Dimensity 6300 · One UI 7.0",
            battery = "5000 mAh",
            matchScore = "85% match",
            matchPercentage = 85,
            valueScore = 8.3,
            bestFor = "Entry Samsung 5G with One UI 7.0 & 5000mAh",
            recommendationSummary = "5G-enabled Galaxy A06 with Dimensity 6300, 90Hz display, and One UI 7.0.",
            needs = listOf("Mobiles", "Under ₹25,000", "Long battery"),
            imageUrl = "https://m.media-amazon.com/images/I/512xw+yw+8L._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_samsung_a07_5g",
            name = "Samsung Galaxy A07 5G",
            brand = "Samsung",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹20,780",
            numericPrice = 20780,
            rating = "3.9",
            reviewCount = 25,
            stockQuantity = 12,
            description = "Samsung Galaxy A07 5G (Black, 6GB RAM, 128GB Storage) with 6.7-inch HD+ 120Hz Display, Dimensity 6300, 50MP+2MP Camera, and 6000mAh Battery.",
            specs = "6GB RAM · 128GB Storage · Dimensity 6300 · 6000mAh",
            battery = "6000 mAh",
            matchScore = "86% match",
            matchPercentage = 86,
            valueScore = 8.4,
            bestFor = "6GB RAM, 120Hz & 6000mAh Samsung 5G under ₹21k",
            recommendationSummary = "Upgraded 5G version of Galaxy A07 with 6GB RAM, 120Hz display, and 6000mAh battery.",
            needs = listOf("Mobiles", "Under ₹25,000", "Long battery"),
            imageUrl = "https://m.media-amazon.com/images/I/719qvGlJJ2L._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_samsung_a06",
            name = "Samsung Galaxy A06",
            brand = "Samsung",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹13,499",
            numericPrice = 13499,
            rating = "3.8",
            reviewCount = 212,
            stockQuantity = 10,
            description = "Samsung Galaxy A06 (Black, 4GB RAM, 64GB Storage) with 50MP Main Camera, Helio G85, 5000mAh Battery, and Knox Vault security.",
            specs = "4GB RAM · 64GB Storage · Helio G85 · 5000mAh",
            battery = "5000 mAh",
            matchScore = "83% match",
            matchPercentage = 83,
            valueScore = 8.1,
            bestFor = "Entry Samsung 4G phone with Knox Vault under ₹14k",
            recommendationSummary = "Budget Samsung Galaxy A06 with 50MP main camera, Knox Vault, and 5000mAh battery.",
            needs = listOf("Mobiles", "Under ₹25,000", "Long battery"),
            imageUrl = "https://m.media-amazon.com/images/I/71dV6k9W8ZL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_s25_ultra_512gb",
            name = "Samsung Galaxy S25 Ultra 5G (512 GB)",
            brand = "Samsung",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹1,24,999",
            numericPrice = 124999,
            rating = "4.5",
            reviewCount = 5100,
            stockQuantity = 8,
            description = "Samsung Galaxy S25 Ultra 5G AI Smartphone (Titanium Silverblue, 12GB RAM, 512GB Storage), 200MP Camera, 5000mAh Battery, QHD+ Dynamic AMOLED 2X, Galaxy AI, and S Pen Included.",
            specs = "12GB RAM · 512GB Storage · 200MP Camera · S Pen",
            battery = "5000 mAh",
            matchScore = "95% match",
            matchPercentage = 95,
            valueScore = 9.3,
            bestFor = "512GB flagship storage, 200MP camera & S Pen",
            recommendationSummary = "High-capacity 512GB Titanium Silverblue S25 Ultra with Galaxy AI and S Pen.",
            needs = listOf("Mobiles", "Pro Camera", "Flagship 5G", "Long battery"),
            imageUrl = "https://m.media-amazon.com/images/I/71AlmDfE-WL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_s23_ultra",
            name = "Samsung Galaxy S23 Ultra 5G",
            brand = "Samsung",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹79,999",
            numericPrice = 79999,
            rating = "4.5",
            reviewCount = 5000,
            stockQuantity = 8,
            description = "Samsung Galaxy S23 Ultra 5G AI Smartphone (Phantom Black, 12GB RAM, 256GB Storage) at 50% off MRP.",
            specs = "12GB RAM · 256GB Storage · Ultra Flagship · 5G",
            battery = "5000 mAh",
            matchScore = "93% match",
            matchPercentage = 93,
            valueScore = 9.1,
            bestFor = "S-Pen Ultra flagship value at 50% off MRP",
            recommendationSummary = "Proven 4.5★ Galaxy S23 Ultra 5G with 5000+ reviews and steep flagship discount.",
            needs = listOf("Mobiles", "Pro Camera", "Flagship 5G", "Long battery"),
            imageUrl = "https://m.media-amazon.com/images/I/71goZuIha-L._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_samsung_s24fe",
            name = "Samsung Galaxy S24 FE 5G",
            brand = "Samsung",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹49,999",
            numericPrice = 49999,
            rating = "4.4",
            reviewCount = 2000,
            stockQuantity = 10,
            description = "Samsung Galaxy S24 FE 5G AI Smartphone (Graphite, 8GB RAM, 128GB Storage) with Galaxy AI.",
            specs = "8GB RAM · 128GB Storage · Galaxy AI · 5G",
            battery = "All-Day",
            matchScore = "90% match",
            matchPercentage = 90,
            valueScore = 8.9,
            bestFor = "Proven Galaxy S-series Fan Edition under ₹50k",
            recommendationSummary = "Well-reviewed Galaxy S24 FE 5G with 2000+ ratings and Galaxy AI features.",
            needs = listOf("Mobiles", "Pro Camera", "Flagship 5G"),
            imageUrl = "https://m.media-amazon.com/images/I/71eUNTW+nJL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_vivo_t5_lite_64",
            name = "vivo T5 Lite 5G (4GB / 64GB)",
            brand = "vivo",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹17,650",
            numericPrice = 17650,
            rating = "5.0",
            reviewCount = 1,
            stockQuantity = 12,
            description = "vivo T5 Lite 44W 5G (Twilight Shadow, 4GB+64GB) with 6.74-inch LCD Display and 44W fast charging.",
            specs = "4GB RAM · 64GB Storage · 6.74-inch Display · 44W Charging",
            matchScore = "85% match",
            matchPercentage = 85,
            valueScore = 8.3,
            bestFor = "Entry vivo 5G with 44W fast charging under ₹18k",
            recommendationSummary = "Affordable vivo 5G phone with 44W charging and large 6.74-inch display.",
            needs = listOf("Mobiles", "Under ₹25,000"),
            imageUrl = "https://m.media-amazon.com/images/I/612qmLOgkAL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_vivo_t4_lite_128",
            name = "vivo T4 Lite 5G (4GB / 128GB)",
            brand = "vivo",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹19,900",
            numericPrice = 19900,
            rating = "4.0",
            reviewCount = 629,
            stockQuantity = 15,
            description = "vivo T4 Lite 5G (Prism Blue, 4GB RAM, 128GB Storage) reliable 5G budget smartphone.",
            specs = "4GB RAM · 128GB Storage · 5G",
            matchScore = "86% match",
            matchPercentage = 86,
            valueScore = 8.4,
            bestFor = "128GB storage vivo 5G under ₹20k",
            recommendationSummary = "Popular 4.0★ vivo T4 Lite 5G with 629 customer reviews and 128GB storage.",
            needs = listOf("Mobiles", "Under ₹25,000"),
            imageUrl = "https://m.media-amazon.com/images/I/71ev6cjxXOL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_vivo_t5x_256",
            name = "vivo T5x 5G (8GB / 256GB)",
            brand = "vivo",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹34,999",
            numericPrice = 34999,
            rating = "4.7",
            reviewCount = 7,
            stockQuantity = 10,
            description = "vivo T5x 5G (Satin Silver, 8GB RAM, 256GB Storage) with MediaTek Dimensity 7400-Turbo, 50MP+2MP Dual Rear Camera, 32MP Front Camera, 6.76-inch 120Hz Display, and 7200mAh Battery with 44W FlashCharge.",
            specs = "8GB RAM · 256GB Storage · Dimensity 7400-Turbo · 7200mAh",
            battery = "7200 mAh",
            matchScore = "92% match",
            matchPercentage = 92,
            valueScore = 9.0,
            bestFor = "7200mAh battery, 256GB storage & 32MP selfie",
            recommendationSummary = "Top T5x 5G configuration pairing 8GB/256GB with Dimensity 7400-Turbo and 7200mAh battery.",
            needs = listOf("Mobiles", "Long battery", "Gaming", "Pro Camera"),
            imageUrl = "https://m.media-amazon.com/images/I/611h73Y+HhL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_vivo_t5x_6gb",
            name = "vivo T5x 5G (6GB / 128GB)",
            brand = "vivo",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹27,698",
            numericPrice = 27698,
            rating = "4.0",
            reviewCount = 322,
            stockQuantity = 15,
            description = "vivo T5x 5G (Cyber Green, 6GB RAM, 128GB Storage) with 50MP AI Dual Camera, 32MP Selfie, 6.76-inch FHD+ Display, 7200mAh Battery, and Dimensity 7400-Turbo.",
            specs = "6GB RAM · 128GB Storage · Dimensity 7400-Turbo · 7200mAh",
            battery = "7200 mAh",
            matchScore = "89% match",
            matchPercentage = 89,
            valueScore = 8.7,
            bestFor = "7200mAh endurance & Dimensity 7400-Turbo under ₹28k",
            recommendationSummary = "Well-reviewed 7200mAh vivo 5G all-rounder with 32MP selfie camera and fast charging.",
            needs = listOf("Mobiles", "Long battery", "Gaming"),
            imageUrl = "https://m.media-amazon.com/images/I/71uPWQoOysL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_redmi_note17_8gb",
            name = "Redmi Note 17 5G (8GB / 128GB)",
            brand = "Xiaomi",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹33,999",
            numericPrice = 33999,
            rating = "3.2",
            reviewCount = 68,
            stockQuantity = 10,
            description = "Redmi Note 17 5G (Arctic Blue, 8GB RAM, 128GB ROM) with 8000mAh Battery + 45W Fast Charging, 6.99-inch 120Hz TrueColour AMOLED, Snapdragon 4 Gen 4, 50MP Dual AI Camera, and IP65.",
            specs = "8GB RAM · 128GB Storage · Snapdragon 4 Gen 4 · 8000mAh",
            battery = "8000 mAh",
            matchScore = "82% match",
            matchPercentage = 82,
            valueScore = 8.0,
            bestFor = "8GB RAM & massive 8000mAh AMOLED battery",
            recommendationSummary = "Higher 8GB RAM tier of the 8000mAh Redmi Note 17 5G with 120Hz AMOLED screen.",
            needs = listOf("Mobiles", "Long battery"),
            imageUrl = "https://m.media-amazon.com/images/I/71lDewypCzL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_vivo_t5_lite_4_128",
            name = "vivo T5 Lite 5G (4GB / 128GB)",
            brand = "vivo",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹20,247",
            numericPrice = 20247,
            rating = "3.7",
            reviewCount = 13,
            stockQuantity = 15,
            description = "vivo T5 Lite 44W 5G (Wave Blue, 4GB RAM, 128GB Storage) with Dimensity 6300, 50MP Rear Camera, 6.74-inch 120Hz Display, 6500mAh Battery, and Origin OS 6.0.",
            specs = "4GB RAM · 128GB Storage · Dimensity 6300 · 6500mAh",
            battery = "6500 mAh",
            matchScore = "85% match",
            matchPercentage = 85,
            valueScore = 8.4,
            bestFor = "6500mAh battery & 120Hz display near ₹20k",
            recommendationSummary = "Balanced 128GB T5 Lite 5G with 6500mAh battery and 44W charging.",
            needs = listOf("Mobiles", "Under ₹25,000", "Long battery"),
            imageUrl = "https://m.media-amazon.com/images/I/61oDOlc175L._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_iqoo_z11_lite",
            name = "iQOO Z11 Lite 5G",
            brand = "iQOO",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹17,499",
            numericPrice = 17499,
            rating = "4.1",
            reviewCount = 300,
            stockQuantity = 15,
            description = "iQOO Z11 Lite 44W 5G (Midnight Blue, 4GB RAM, 64GB Storage) fast-charging 5G smartphone.",
            specs = "4GB RAM · 64GB Storage · 44W Charging · 5G",
            matchScore = "86% match",
            matchPercentage = 86,
            valueScore = 8.4,
            bestFor = "44W fast charging iQOO 5G under ₹18k",
            recommendationSummary = "High-demand iQOO Z11 Lite 5G with 44% discount off MRP and 4.1★ rating.",
            needs = listOf("Mobiles", "Under ₹25,000"),
            imageUrl = "https://m.media-amazon.com/images/I/51XJr6CKc8L._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_vivo_t5_lite_6_128",
            name = "vivo T5 Lite 5G (6GB / 128GB)",
            brand = "vivo",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹23,898",
            numericPrice = 23898,
            rating = "3.8",
            reviewCount = 22,
            stockQuantity = 12,
            description = "vivo T5 Lite 44W 5G (Twilight Shadow, 6GB RAM, 128GB Storage) with MediaTek Dimensity 6300 5G, 50MP AI Dual Rear Camera, 6.74-inch Display, and 6500mAh Battery.",
            specs = "6GB RAM · 128GB Storage · Dimensity 6300 · 6500mAh",
            battery = "6500 mAh",
            matchScore = "85% match",
            matchPercentage = 85,
            valueScore = 8.3,
            bestFor = "6GB RAM & 6500mAh vivo 5G under ₹25k",
            recommendationSummary = "Stepped-up 6GB RAM T5 Lite 5G for smoother multitasking and 6500mAh battery life.",
            needs = listOf("Mobiles", "Under ₹25,000", "Long battery"),
            imageUrl = "https://m.media-amazon.com/images/I/61WFEvBahAL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_vivo_t5x_8_128",
            name = "vivo T5x 5G (8GB / 128GB)",
            brand = "vivo",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹28,799",
            numericPrice = 28799,
            rating = "4.2",
            reviewCount = 307,
            stockQuantity = 12,
            description = "vivo T5x 5G (Cyber Green, 8GB RAM, 128GB Storage) with 7200mAh Battery, 50MP Dual Camera, 32MP Selfie Camera, 6.76-inch FHD+ 120Hz Display, and Dimensity 7400 Turbo.",
            specs = "8GB RAM · 128GB Storage · Dimensity 7400-Turbo · 7200mAh",
            battery = "7200 mAh",
            matchScore = "90% match",
            matchPercentage = 90,
            valueScore = 8.8,
            bestFor = "8GB RAM, 120Hz & 7200mAh under ₹30k",
            recommendationSummary = "Sweet-spot 8GB/128GB T5x 5G combining 7200mAh battery with smooth 120Hz display.",
            needs = listOf("Mobiles", "Long battery", "Gaming"),
            imageUrl = "https://m.media-amazon.com/images/I/71uPWQoOysL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_vivo_t4_lite_64",
            name = "vivo T4 Lite 5G (4GB / 64GB)",
            brand = "vivo",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹16,849",
            numericPrice = 16849,
            rating = "3.3",
            reviewCount = 10,
            stockQuantity = 15,
            description = "vivo T4 Lite 5G (Titanium Gold, 4GB RAM, 64GB Storage) with 6.74-inch 90Hz HD+ LCD, Dimensity 6300, 50MP Dual AI Camera, 6000mAh Battery, and IP64 rating.",
            specs = "4GB RAM · 64GB Storage · Dimensity 6300 · 6000mAh",
            battery = "6000 mAh",
            matchScore = "83% match",
            matchPercentage = 83,
            valueScore = 8.1,
            bestFor = "6000mAh IP64 budget 5G phone under ₹17k",
            recommendationSummary = "Entry 64GB T4 Lite 5G with 6000mAh battery and IP64 dust/water protection.",
            needs = listOf("Mobiles", "Under ₹25,000", "Long battery"),
            imageUrl = "https://m.media-amazon.com/images/I/61Q3bofTtHL._AC_UY654_FMwebp_QL65_.jpg"
        ),
        Product(
            id = "mob_redmi_15c_4gb",
            name = "Redmi 15C 5G Prime Edition (4GB / 128GB)",
            brand = "Xiaomi",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹15,999",
            numericPrice = 15999,
            rating = "3.4",
            reviewCount = 1000,
            stockQuantity = 15,
            description = "Redmi 15C 5G Prime Edition (Dusk Purple, 4GB + 128GB) with 6000mAh Battery, 17.53cm 120Hz Display, Dimensity 6300, 33W Fast Charging, and 50MP AI Dual Camera.",
            specs = "4GB RAM · 128GB Storage · Dimensity 6300 · 6000mAh",
            battery = "6000 mAh",
            matchScore = "84% match",
            matchPercentage = 84,
            valueScore = 8.2,
            bestFor = "120Hz display & 6000mAh battery under ₹16k",
            recommendationSummary = "More affordable 4GB/128GB tier of the big-screen Redmi 15C 5G Prime Edition.",
            needs = listOf("Mobiles", "Under ₹25,000", "Long battery"),
            imageUrl = "https://m.media-amazon.com/images/I/711q7oij2qL._AC_UY654_FMwebp_QL65_.jpg"
        ),

        // ==================== LAPTOPS ====================
        Product(
            id = "lap_macm2",
            name = "Apple MacBook Air M2",
            brand = "Apple",
            category = "Laptops",
            subcategory = "Thin-and-light laptops",
            price = "₹89,900",
            numericPrice = 89900,
            rating = "4.8",
            reviewCount = 740,
            stockQuantity = 10,
            description = "Incredibly thin fanless laptop with Apple M2 chip, 13.6-inch Liquid Retina display, and up to 18 hours of battery life.",
            specs = "M2 Chip · 8GB RAM · 256GB SSD · 18h Battery",
            matchScore = "96% match",
            matchPercentage = 96,
            valueScore = 9.4,
            bestFor = "All-day productivity & fanless silent laptop",
            recommendationSummary = "Top recommendation for college and work due to silent, super-fast M2 chip and 18h battery.",
            needs = listOf("Laptops", "Long battery", "Study", "Work"),
            imageUrl = "https://www.apple.com/newsroom/images/2024/03/apple-unveils-the-new-13-and-15-inch-macbook-air-with-the-powerful-m3-chip/article/Apple-MacBook-Air-2-up-front-240304_big.jpg.large_2x.jpg"
        ),
        Product(
            id = "lap_dellxps",
            name = "Dell XPS 13",
            brand = "Dell",
            category = "Laptops",
            subcategory = "Business laptops",
            price = "₹94,990",
            numericPrice = 94990,
            rating = "4.6",
            reviewCount = 210,
            stockQuantity = 5,
            description = "Precision-crafted machined aluminum chassis, 13.4-inch InfinityEdge display, 13th Gen Intel Core i7 processor.",
            specs = "Core i7 · 16GB RAM · 512GB SSD · Windows 11",
            matchScore = "91% match",
            matchPercentage = 91,
            valueScore = 8.9,
            bestFor = "Windows premium ultra-portable",
            recommendationSummary = "Ultralight business laptop with edge-to-edge screen and premium typing comfort.",
            needs = listOf("Laptops", "Business", "Work"),
            imageUrl = "https://rukminim2.flixcart.com/image/312/312/xif0q/computer/s/a/0/-original-imaha48fyrzb8mhu.jpeg?q=70"
        ),
        Product(
            id = "lap_asusrog",
            name = "Asus ROG Strix G16",
            brand = "ASUS",
            category = "Laptops",
            subcategory = "Gaming laptops",
            price = "₹1,12,990",
            numericPrice = 112990,
            rating = "4.7",
            reviewCount = 310,
            stockQuantity = 7,
            description = "Intel Core i7-13650HX, Nvidia GeForce RTX 4060 8GB VRAM, ROG Intelligent Cooling, 165Hz ROG Nebula display.",
            specs = "Core i7 · RTX 4060 · 16GB RAM · 1TB SSD",
            matchScore = "93% match",
            matchPercentage = 93,
            valueScore = 9.0,
            bestFor = "High FPS Gaming & 3D rendering",
            recommendationSummary = "Powerhouse gaming laptop capable of ultra graphics gaming, video editing, and 3D work.",
            needs = listOf("Laptops", "Gaming"),
            imageUrl = "https://m.media-amazon.com/images/I/61uZWdaGnbL.jpg"
        ),
        Product(
            id = "lap_hppavilion",
            name = "HP Pavilion 14",
            brand = "HP",
            category = "Laptops",
            subcategory = "Student laptops",
            price = "₹52,990",
            numericPrice = 52990,
            rating = "4.3",
            reviewCount = 450,
            stockQuantity = 14,
            description = "13th Gen Intel Core i5 processor, 14-inch Full HD IPS Anti-glare display, audio by B&O, aluminum cover.",
            specs = "Core i5 · 16GB RAM · 512GB SSD · Backlit KB",
            matchScore = "87% match",
            matchPercentage = 87,
            valueScore = 8.6,
            bestFor = "Student study & home office under ₹55k",
            recommendationSummary = "Balanced student laptop with 16GB RAM for multitasking and fast NVMe storage.",
            needs = listOf("Laptops", "Student", "Study"),
            imageUrl = "https://m.media-amazon.com/images/I/91tHk9HhjBL.jpg"
        ),
        Product(
            id = "lap_lenovoidea",
            name = "Lenovo IdeaPad Slim 3",
            brand = "Lenovo",
            category = "Laptops",
            subcategory = "Student laptops",
            price = "₹38,990",
            numericPrice = 38990,
            rating = "4.2",
            reviewCount = 180,
            stockQuantity = 0, // OUT OF STOCK TEST CASE
            description = "12th Gen Intel Core i3, 8GB RAM, 512GB SSD, 15.6-inch FHD screen.",
            specs = "Core i3 · 8GB RAM · 512GB SSD",
            matchScore = "82% match",
            matchPercentage = 82,
            valueScore = 8.2,
            bestFor = "Entry budget laptop",
            recommendationSummary = "Affordable budget laptop for online classes and document work.",
            needs = listOf("Laptops", "Student"),
            imageUrl = "https://rukminim2.flixcart.com/image/300/300/xif0q/computer/o/c/g/-original-imahpbygbqzjb8az.jpeg"
        ),

        // ==================== AUDIO ====================
        Product(
            id = "jbl_510bt",
            name = "JBL Tune 510BT",
            brand = "JBL",
            category = "Audio",
            subcategory = "Headsets",
            price = "₹2,372",
            numericPrice = 2372,
            rating = "4.1",
            reviewCount = 26500,
            stockQuantity = 25,
            description = "Wireless on-ear headphones with JBL Pure Bass sound, 40 hours battery life, Bluetooth 5.0, hands-free call controls.",
            specs = "40 hours battery · On-Ear · Hands-free mic",
            battery = "40 hours",
            callMic = "Clear indoors",
            weight = "160 g",
            multipoint = "Yes",
            activeNC = "No",
            appEQ = "No",
            warranty = "1 year",
            valueScore = 8.6,
            matchScore = "92% match",
            matchPercentage = 92,
            bestFor = "Clear calls + lighter fit",
            recommendationSummary = "Lighter weight and clearer indoor calls make it a top pick for classes.",
            needs = listOf("Clear calls", "Under ₹3,000", "Work-from-home"),
            imageUrl = "https://m.media-amazon.com/images/I/715ZVRDE8NL._AC_.jpg"
        ),
        Product(
            id = "soundcore_h30i",
            name = "Soundcore H30i",
            brand = "Soundcore",
            category = "Audio",
            subcategory = "Headsets",
            price = "₹2,499",
            numericPrice = 2499,
            rating = "4.2",
            reviewCount = 430,
            stockQuantity = 18,
            description = "Foldable wireless headphones with 70 hours playtime, 40mm drivers, customized EQ via Soundcore app.",
            specs = "70 hours battery · App EQ · Foldable",
            battery = "70 hours",
            callMic = "Mixed in noise",
            weight = "183 g",
            multipoint = "Yes",
            activeNC = "No",
            appEQ = "Yes",
            warranty = "1 year",
            valueScore = 8.2,
            matchScore = "88% match",
            matchPercentage = 88,
            bestFor = "Battery + app EQ",
            recommendationSummary = "Extra long 70-hour battery life and custom app EQ at a lower budget.",
            needs = listOf("Audio", "Headsets", "Long battery", "Under ₹3,000", "Work-from-home"),
            imageUrl = "https://m.media-amazon.com/images/I/71y9B19C5LL._AC_.jpg"
        ),
        Product(
            id = "boat_450",
            name = "boAt Rockerz 450",
            brand = "boAt",
            category = "Audio",
            subcategory = "Headsets",
            price = "₹1,499",
            numericPrice = 1499,
            rating = "4.1",
            reviewCount = 1250,
            stockQuantity = 30,
            description = "40mm dynamic drivers, padded ear cushions, integrated controls, up to 15 hours playback.",
            specs = "15 hours battery · On-Ear · HD Sound",
            battery = "15 hours",
            callMic = "Basic mic",
            weight = "168 g",
            multipoint = "No",
            activeNC = "No",
            appEQ = "No",
            warranty = "1 year",
            valueScore = 8.0,
            matchScore = "84% match",
            matchPercentage = 84,
            bestFor = "Lower spend & budget value",
            recommendationSummary = "Unbeatable entry-level price for daily casual listening.",
            needs = listOf("Audio", "Headsets", "Under ₹3,000", "Travel audio"),
            imageUrl = "https://rukminim2.flixcart.com/image/300/300/xif0q/headphone/q/m/x/-original-imahqcny6umkqf8h.jpeg"
        ),
        Product(
            id = "boat_stone_350",
            name = "boAt Stone 350 Speaker",
            brand = "boAt",
            category = "Audio",
            subcategory = "Speakers",
            price = "₹1,299",
            numericPrice = 1299,
            rating = "4.2",
            reviewCount = 670,
            stockQuantity = 15,
            description = "10W stereo sound, IPX7 splash resistance, TWS feature to pair 2 speakers together.",
            specs = "10W RMS · IPX7 Water Resistant · 12h Battery",
            battery = "12 hours",
            callMic = "Inbuilt mic",
            weight = "210 g",
            valueScore = 8.1,
            matchScore = "85% match",
            matchPercentage = 85,
            bestFor = "Portable room speaker",
            recommendationSummary = "Loud, punchy bass for small rooms and outdoor gatherings.",
            needs = listOf("Audio", "Speakers", "Under ₹3,000", "Travel audio"),
            imageUrl = "https://rukminim2.flixcart.com/image/300/300/xif0q/speaker/m/k/f/-enriched-transparent-original-imahez5ggh4a2sh4.png"
        ),
        Product(
            id = "jbl_flip_6",
            name = "JBL Flip 6 Bluetooth Speaker",
            brand = "JBL",
            category = "Audio",
            subcategory = "Speakers",
            price = "₹9,999",
            numericPrice = 9999,
            rating = "4.6",
            reviewCount = 540,
            stockQuantity = 10,
            description = "2-way speaker system engineered for loud, crystal clear, powerful sound. IP67 waterproof and dustproof with 12 hours playtime.",
            specs = "20W RMS · IP67 Waterproof · 12h Playtime",
            battery = "12 hours",
            weight = "550 g",
            valueScore = 9.0,
            matchScore = "92% match",
            matchPercentage = 92,
            bestFor = "Outdoor parties & waterproof portability",
            recommendationSummary = "High power punchy bass and rugged waterproof build for outdoor adventures.",
            needs = listOf("Audio", "Speakers", "Bluetooth")
        ),
        Product(
            id = "sony_ch520",
            name = "Sony WH-CH520",
            brand = "Sony",
            category = "Audio",
            subcategory = "Headsets",
            price = "₹4,490",
            numericPrice = 4490,
            rating = "4.4",
            reviewCount = 820,
            stockQuantity = 12,
            description = "DSEE sound enhancement, 50 hours battery life, multipoint connection, hands-free calling with beamforming mic.",
            specs = "50 hours battery · DSEE · App Connect",
            battery = "50 hours",
            callMic = "HD voice mic",
            weight = "147 g",
            multipoint = "Yes",
            activeNC = "No",
            appEQ = "Yes",
            warranty = "1 year",
            valueScore = 8.8,
            matchScore = "90% match",
            matchPercentage = 90,
            bestFor = "Premium comfort & Sony sound",
            recommendationSummary = "Ultra-lightweight design with Sony Headphones Connect app customization.",
            needs = listOf("Audio", "Headsets", "Clear calls", "Long battery", "Work-from-home"),
            imageUrl = "https://sony.scene7.com/is/image/sonyglobalsolutions/wh-ch520_Primary_image?\$S7Product\$&fmt=png-alpha"
        ),
        Product(
            id = "realme_buds3",
            name = "Realme Buds Wireless 3",
            brand = "Realme",
            category = "Audio",
            subcategory = "Headsets",
            price = "₹1,699",
            numericPrice = 1699,
            rating = "4.0",
            reviewCount = 310,
            stockQuantity = 22,
            description = "30dB Active Noise Cancellation, 13.6mm Bass Boost Driver, 360-degree spatial audio, 40 hours total battery.",
            specs = "30dB ANC · 40 hours battery · 13.6mm driver",
            battery = "40 hours",
            callMic = "ENC mic",
            weight = "30 g",
            multipoint = "Yes",
            activeNC = "30dB ANC",
            appEQ = "Yes",
            warranty = "1 year",
            valueScore = 8.4,
            matchScore = "82% match",
            matchPercentage = 82,
            bestFor = "Active Noise Cancellation",
            recommendationSummary = "Incredible active noise cancellation for commuters at budget prices.",
            needs = listOf("Audio", "Headsets", "Travel audio", "Under ₹3,000"),
            imageUrl = "https://cdn.jiostore.online/v2/jmd-asp/jdprod/wrkr/products/pictures/item/free/original/realme/494249648/0/PBanycrJCg-bdc42d6c-8a3d-49eb-80f7-3569bb979e27.jpeg"
        ),

        // ==================== FASHION ====================
        // ----- MEN: DRESSES -----
        Product(
            id = "fas_men_shirt",
            name = "Allen Solly Men's Cotton Formal Shirt",
            brand = "Allen Solly",
            category = "Fashion",
            subcategory = "Men",
            price = "₹1,899",
            numericPrice = 1899,
            rating = "4.5",
            reviewCount = 420,
            stockQuantity = 18,
            description = "Premium 100% breathable cotton formal shirt with a cutaway collar and slim tailored fit for office and smart occasions.",
            specs = "100% Cotton · Slim Fit · Formal Shirt",
            matchScore = "94% match",
            matchPercentage = 94,
            valueScore = 9.1,
            bestFor = "Office wear & formal occasions for Men",
            recommendationSummary = "Crisp breathable cotton fabric with tailored structure for all-day comfort.",
            needs = listOf("Fashion", "Men", "Dress", "Formal")
        ),
        Product(
            id = "fas_men_jeans",
            name = "Levi's Men's 511 Slim Fit Stretch Jeans",
            brand = "Levi's",
            category = "Fashion",
            subcategory = "Men",
            price = "₹2,899",
            numericPrice = 2899,
            rating = "4.6",
            reviewCount = 760,
            stockQuantity = 15,
            description = "Modern slim-fitting jeans with room to move. Crafted from premium stretch denim with signature arcuate back pocket stitching.",
            specs = "99% Cotton, 1% Elastane · Slim Fit · 5-Pocket",
            matchScore = "93% match",
            matchPercentage = 93,
            valueScore = 9.0,
            bestFor = "Everyday casual style & durability for Men",
            recommendationSummary = "Iconic stretch denim that holds shape while providing flexible movement.",
            needs = listOf("Fashion", "Men", "Dress", "Casual")
        ),
        Product(
            id = "fas_men_kurta",
            name = "Manyavar Men's Silk Blend Kurta Set",
            brand = "Manyavar",
            category = "Fashion",
            subcategory = "Men",
            price = "₹3,999",
            numericPrice = 3999,
            rating = "4.7",
            reviewCount = 310,
            stockQuantity = 10,
            description = "Exquisite jacquard woven silk blend ethnic kurta paired with a matching churidar, featuring a mandarin collar and refined buttons.",
            specs = "Jacquard Silk Blend · Regular Fit · Includes Churidar",
            matchScore = "91% match",
            matchPercentage = 91,
            valueScore = 8.9,
            bestFor = "Festive celebrations & weddings for Men",
            recommendationSummary = "Royal ethnic styling with rich sheen and breathable inner lining.",
            needs = listOf("Fashion", "Men", "Dress", "Ethnic")
        ),

        // ----- MEN: WATCHES & ACCESSORIES -----
        Product(
            id = "fas_fossil_watch",
            name = "Fossil Grant Chronograph Leather Watch",
            brand = "Fossil",
            category = "Fashion",
            subcategory = "Men",
            price = "₹8,495",
            numericPrice = 8495,
            rating = "4.6",
            reviewCount = 530,
            stockQuantity = 6,
            description = "Genuine brown leather strap, stainless steel case, Roman numeral markers, stopwatch chronograph, 50m water resistance.",
            specs = "Chronograph Quartz · 44mm Case · Leather Strap",
            matchScore = "95% match",
            matchPercentage = 95,
            valueScore = 9.2,
            bestFor = "Classic leather analog wristwear for Men",
            recommendationSummary = "Timeless chronograph aesthetic with durable genuine leather band.",
            needs = listOf("Fashion", "Men", "Watches & Accessories", "Watches"),
            imageUrl = "https://m.media-amazon.com/images/I/71EkzrwiU6L._AC_UL320_.jpg"
        ),
        Product(
            id = "fas_titan_men_watch",
            name = "Titan Neo Men's Analog Quartz Watch",
            brand = "Titan",
            category = "Fashion",
            subcategory = "Men",
            price = "₹3,595",
            numericPrice = 3595,
            rating = "4.5",
            reviewCount = 610,
            stockQuantity = 14,
            description = "Midnight blue dial with stainless steel mesh strap, scratch-resistant mineral glass, and reliable quartz movement.",
            specs = "Stainless Steel Mesh · 50m Water Resistant · Quartz",
            matchScore = "92% match",
            matchPercentage = 92,
            valueScore = 9.0,
            bestFor = "Sleek modern business wristwear for Men",
            recommendationSummary = "Elegant minimalist blue dial suited for office and dinner wear.",
            needs = listOf("Fashion", "Men", "Watches & Accessories", "Watches")
        ),
        Product(
            id = "fas_men_belt_wallet",
            name = "Tommy Hilfiger Reversible Leather Belt & Wallet Set",
            brand = "Tommy Hilfiger",
            category = "Fashion",
            subcategory = "Men",
            price = "₹2,499",
            numericPrice = 2499,
            rating = "4.4",
            reviewCount = 380,
            stockQuantity = 12,
            description = "100% genuine top-grain leather reversible belt (Black/Brown) accompanied by an RFID-protected bifold leather wallet in a gift box.",
            specs = "100% Genuine Leather · Reversible Buckle · RFID Wallet",
            matchScore = "90% match",
            matchPercentage = 90,
            valueScore = 8.8,
            bestFor = "Essential daily leather accessories for Men",
            recommendationSummary = "2-in-1 reversible belt with matching RFID security wallet.",
            needs = listOf("Fashion", "Men", "Watches & Accessories", "Accessories")
        ),

        // ----- WOMEN: DRESSES -----
        Product(
            id = "fas_zara_dress",
            name = "Zara Women's Floral Summer Midi Dress",
            brand = "Zara",
            category = "Fashion",
            subcategory = "Women",
            price = "₹2,290",
            numericPrice = 2290,
            rating = "4.5",
            reviewCount = 410,
            stockQuantity = 16,
            description = "Flowy midi dress with vibrant botanical floral print, V-neckline, and comfortable elasticated waist fit.",
            specs = "Lightweight Viscose · Breathable · Women Dress",
            matchScore = "94% match",
            matchPercentage = 94,
            valueScore = 9.0,
            bestFor = "Breathable summer elegance for Women",
            recommendationSummary = "Flowy, elegant floral print dress ideal for sunny outings and events.",
            needs = listOf("Fashion", "Women", "Dress", "Casual"),
            imageUrl = "https://m.media-amazon.com/images/I/71fJKbCU4xL._AC_UL320_.jpg"
        ),
        Product(
            id = "fas_biba_anarkali",
            name = "BIBA Women's Embroidered Anarkali Kurta Set",
            brand = "BIBA",
            category = "Fashion",
            subcategory = "Women",
            price = "₹3,299",
            numericPrice = 3299,
            rating = "4.7",
            reviewCount = 520,
            stockQuantity = 12,
            description = "Pure cotton floral embroidered Anarkali silhouette with matching churidar and crushed printed dupatta with golden gota work.",
            specs = "100% Cotton · Anarkali Fit · Dupatta Included",
            matchScore = "95% match",
            matchPercentage = 95,
            valueScore = 9.2,
            bestFor = "Festive events & wedding guest attire for Women",
            recommendationSummary = "Intricate floral embroidery with lightweight breathable pure cotton fabric.",
            needs = listOf("Fashion", "Women", "Dress", "Ethnic")
        ),
        Product(
            id = "fas_women_jeans",
            name = "Levi's Women's 721 High Rise Skinny Jeans",
            brand = "Levi's",
            category = "Fashion",
            subcategory = "Women",
            price = "₹2,699",
            numericPrice = 2699,
            rating = "4.4",
            reviewCount = 480,
            stockQuantity = 14,
            description = "Flattering high-rise waist with Levi's Sculpt Hyperstretch fabric that hugs your curves without losing shape.",
            specs = "High Rise · Hyperstretch Fabric · Ankle Length",
            matchScore = "91% match",
            matchPercentage = 91,
            valueScore = 8.8,
            bestFor = "Figure-flattering denim wear for Women",
            recommendationSummary = "Sculpting denim with maximum stretch recovery and comfortable waistband.",
            needs = listOf("Fashion", "Women", "Dress", "Casual")
        ),

        // ----- WOMEN: WATCHES & ACCESSORIES -----
        Product(
            id = "fas_titan_raga",
            name = "Titan Raga Viva Rose Gold Analog Watch",
            brand = "Titan",
            category = "Fashion",
            subcategory = "Women",
            price = "₹4,995",
            numericPrice = 4995,
            rating = "4.7",
            reviewCount = 680,
            stockQuantity = 9,
            description = "Mother of Pearl dial adorned with genuine Swarovski crystals, paired with a jewelry clasp rose gold plated metal strap.",
            specs = "Mother of Pearl Dial · Rose Gold · Swarovski Crystals",
            matchScore = "96% match",
            matchPercentage = 96,
            valueScore = 9.3,
            bestFor = "Jewelry inspired luxury watch for Women",
            recommendationSummary = "Dazzling crystal embellishments on pearl dial for formal & party looks.",
            needs = listOf("Fashion", "Women", "Watches & Accessories", "Watches")
        ),
        Product(
            id = "fas_mk_watch",
            name = "Michael Kors Parker Glitz Chronograph Watch",
            brand = "Michael Kors",
            category = "Fashion",
            subcategory = "Women",
            price = "₹12,995",
            numericPrice = 12995,
            rating = "4.8",
            reviewCount = 310,
            stockQuantity = 5,
            description = "Two-tone stainless steel with pavé crystal bezel, three sub-dials, date window, and water resistance up to 100 meters.",
            specs = "39mm Case · Pave Crystal Bezel · 100m Water Resistant",
            matchScore = "93% match",
            matchPercentage = 93,
            valueScore = 8.9,
            bestFor = "Designer luxury statement watch for Women",
            recommendationSummary = "Iconic Michael Kors glitz styling in polished two-tone links.",
            needs = listOf("Fashion", "Women", "Watches & Accessories", "Watches")
        ),
        Product(
            id = "fas_lavie_tote",
            name = "Lavie Women's Structured Tote Bag & Sunglasses Set",
            brand = "Lavie",
            category = "Fashion",
            subcategory = "Women",
            price = "₹2,199",
            numericPrice = 2199,
            rating = "4.3",
            reviewCount = 290,
            stockQuantity = 11,
            description = "Textured faux-leather tote handbag with multiple zip pockets, bundled with UV400 oversized gradient polarized sunglasses.",
            specs = "Dual Handle Tote · UV400 Protection · Water Resistant",
            matchScore = "89% match",
            matchPercentage = 89,
            valueScore = 8.7,
            bestFor = "Spacious daily work bag & eye protection for Women",
            recommendationSummary = "Spacious laptop-friendly tote with matching stylish UV sunglasses.",
            needs = listOf("Fashion", "Women", "Watches & Accessories", "Accessories")
        ),

        // ----- BOYS: DRESSES -----
        Product(
            id = "fas_boys_polo",
            name = "U.S. Polo Assn. Boys Polo T-Shirt & Shorts Set",
            brand = "U.S. Polo Assn.",
            category = "Fashion",
            subcategory = "Boys",
            price = "₹1,499",
            numericPrice = 1499,
            rating = "4.5",
            reviewCount = 260,
            stockQuantity = 20,
            description = "Pure breathable pique cotton polo shirt featuring iconic logo embroidery, coupled with elasticated drawstring chino shorts.",
            specs = "100% Pique Cotton · Elastic Drawstring · Ages 4-12",
            matchScore = "93% match",
            matchPercentage = 93,
            valueScore = 9.1,
            bestFor = "Comfortable playtime & outings for Boys",
            recommendationSummary = "Soft bio-washed cotton that withstands active outdoor play and frequent washing.",
            needs = listOf("Fashion", "Boys", "Dress", "Casual")
        ),
        Product(
            id = "fas_hm_hoodie",
            name = "H&M Boys Printed Fleece Pullover Hoodie",
            brand = "H&M",
            category = "Fashion",
            subcategory = "Boys",
            price = "₹1,199",
            numericPrice = 1199,
            rating = "4.3",
            reviewCount = 180,
            stockQuantity = 20,
            description = "Soft fleece sweatshirt hoodie with graphic chest print, kangaroo front pocket, and ribbed hem.",
            specs = "Soft Brushed Fleece · Boys 6-14 Yrs",
            matchScore = "88% match",
            matchPercentage = 88,
            valueScore = 8.5,
            bestFor = "Cozy daily warmth for Boys",
            recommendationSummary = "Ribbed cuffs and soft fleece lining keep active boys comfortable all day.",
            needs = listOf("Fashion", "Boys", "Dress", "Winter"),
            imageUrl = "https://image.hm.com/assets/hm/e7/95/e795813ab04c28e47ddbc8930362b2ddadc8b749.jpg"
        ),
        Product(
            id = "fas_boys_kurta",
            name = "Hopscotch Boys Festive Cotton Kurta Pajama Set",
            brand = "Hopscotch",
            category = "Fashion",
            subcategory = "Boys",
            price = "₹1,299",
            numericPrice = 1299,
            rating = "4.4",
            reviewCount = 190,
            stockQuantity = 15,
            description = "Traditional printed cotton ethnic kurta with contrast placket and soft elasticized cotton pajama pants.",
            specs = "100% Soft Cotton · Mandarin Collar · Ages 3-10",
            matchScore = "90% match",
            matchPercentage = 90,
            valueScore = 8.8,
            bestFor = "Festivals, Diwali & family celebrations for Boys",
            recommendationSummary = "Skin-friendly pure cotton tailored for kids' delicate skin.",
            needs = listOf("Fashion", "Boys", "Dress", "Ethnic")
        ),

        // ----- BOYS: WATCHES & ACCESSORIES -----
        Product(
            id = "fas_fastrack_boys",
            name = "Fastrack Kids Digital Sports Watch for Boys",
            brand = "Fastrack",
            category = "Fashion",
            subcategory = "Boys",
            price = "₹995",
            numericPrice = 995,
            rating = "4.4",
            reviewCount = 340,
            stockQuantity = 18,
            description = "Rugged digital sports watch with stopwatch, daily alarm, vibrant EL backlight, and 30m water-resistant silicone casing.",
            specs = "Digital Display · 30m Water Resistant · Alarm & Stopwatch",
            matchScore = "92% match",
            matchPercentage = 92,
            valueScore = 9.1,
            bestFor = "School sports & everyday timekeeping for Boys",
            recommendationSummary = "Shock-resistant body with night backlight for active boys.",
            needs = listOf("Fashion", "Boys", "Watches & Accessories", "Watches")
        ),
        Product(
            id = "fas_wildcraft_boys",
            name = "Wildcraft Kids Adventure School Backpack & Cap",
            brand = "Wildcraft",
            category = "Fashion",
            subcategory = "Boys",
            price = "₹1,299",
            numericPrice = 1299,
            rating = "4.5",
            reviewCount = 410,
            stockQuantity = 16,
            description = "Ergonomic 3-compartment lightweight backpack with padded shoulder straps, reflective safety strips, and matching baseball cap.",
            specs = "28L Capacity · Rain Protected · Padded Straps",
            matchScore = "91% match",
            matchPercentage = 91,
            valueScore = 8.9,
            bestFor = "School, tuition & weekend trips for Boys",
            recommendationSummary = "Back-support padding and heavy-duty water-repellent fabric.",
            needs = listOf("Fashion", "Boys", "Watches & Accessories", "Accessories")
        ),

        // ----- GIRLS: DRESSES -----
        Product(
            id = "fas_max_frock",
            name = "Max Girls Satin Party Flare Frock",
            brand = "Max",
            category = "Fashion",
            subcategory = "Girls",
            price = "₹999",
            numericPrice = 999,
            rating = "4.3",
            reviewCount = 150,
            stockQuantity = 14,
            description = "A-line party frock with glossy satin finish, ribbon belt tie, and skin-friendly cotton lining.",
            specs = "Satin Finish · Girls 4-12 Yrs · Concealed Zipper",
            matchScore = "92% match",
            matchPercentage = 92,
            valueScore = 8.9,
            bestFor = "Birthday parties & festive celebrations for Girls",
            recommendationSummary = "Soft interior lining and vibrant satin flare for birthdays and family functions.",
            needs = listOf("Fashion", "Girls", "Dress", "Party"),
            imageUrl = "https://rukminim2.flixcart.com/image/612/612/xif0q/kids-dress/q/w/f/3-4-years-rollarpeq17-miss-chief-original-imahpzy56qyqjwhq.jpeg?q=70"
        ),
        Product(
            id = "fas_girls_floral_dress",
            name = "Mothercare Girls Floral Cotton Tiered Sundress",
            brand = "Mothercare",
            category = "Fashion",
            subcategory = "Girls",
            price = "₹899",
            numericPrice = 899,
            rating = "4.5",
            reviewCount = 220,
            stockQuantity = 18,
            description = "Charming ditsy floral printed tiered sundress made from ultra-soft certified organic cotton with flutter cap sleeves.",
            specs = "100% Organic Cotton · Flutter Sleeves · Ages 2-8",
            matchScore = "94% match",
            matchPercentage = 94,
            valueScore = 9.2,
            bestFor = "Daily casual comfort & summer outings for Girls",
            recommendationSummary = "Lightweight airy cotton that prevents irritation in warm weather.",
            needs = listOf("Fashion", "Girls", "Dress", "Casual")
        ),
        Product(
            id = "fas_girls_lehenga",
            name = "Biba Girls Festive Embroidered Lehenga Choli Set",
            brand = "BIBA",
            category = "Fashion",
            subcategory = "Girls",
            price = "₹2,499",
            numericPrice = 2499,
            rating = "4.6",
            reviewCount = 175,
            stockQuantity = 8,
            description = "Bright festive flared lehenga skirt with gold sequin embroidery, coordinated choli top, and sheer net dupatta with border trim.",
            specs = "Embroidered Net Flare · Soft Cotton Lining · Ages 5-12",
            matchScore = "93% match",
            matchPercentage = 93,
            valueScore = 8.8,
            bestFor = "Weddings, festivals & family gatherings for Girls",
            recommendationSummary = "Dazzling sequin embroidery with comfortable soft cotton base.",
            needs = listOf("Fashion", "Girls", "Dress", "Ethnic")
        ),

        // ----- GIRLS: WATCHES & ACCESSORIES -----
        Product(
            id = "fas_zoop_girls",
            name = "Zoop by Titan Pink Digital Watch for Girls",
            brand = "Titan",
            category = "Fashion",
            subcategory = "Girls",
            price = "₹895",
            numericPrice = 895,
            rating = "4.6",
            reviewCount = 390,
            stockQuantity = 17,
            description = "Cute butterfly-themed digital watch featuring a shock-resistant casing, multi-color backlight, and soft skin-safe silicone strap.",
            specs = "Digital Display · Shock Resistant · Water Resistant 30m",
            matchScore = "94% match",
            matchPercentage = 94,
            valueScore = 9.3,
            bestFor = "First watch & time learning for Girls",
            recommendationSummary = "Playful butterfly accents with durable scratch-resistant glass.",
            needs = listOf("Fashion", "Girls", "Watches & Accessories", "Watches")
        ),
        Product(
            id = "fas_disney_girls",
            name = "Disney Princess Glitter Sling Bag & Hair Accessories Set",
            brand = "Disney",
            category = "Fashion",
            subcategory = "Girls",
            price = "₹799",
            numericPrice = 799,
            rating = "4.4",
            reviewCount = 280,
            stockQuantity = 15,
            description = "Sparkling holographic crossbody sling bag featuring Disney Princess graphics, bundled with matching satin hair bows and hair clips.",
            specs = "Glitter Crossbody Bag + 6-Piece Hair Bow & Clip Set",
            matchScore = "90% match",
            matchPercentage = 90,
            valueScore = 8.7,
            bestFor = "Cute styling & party dress-up for Girls",
            recommendationSummary = "Delightful sparkle sling bag with matching hair accessories.",
            needs = listOf("Fashion", "Girls", "Watches & Accessories", "Accessories")
        ),

        // ==================== HOME APPLIANCES ====================
        Product(
            id = "app_dyson_purifier",
            name = "Dyson Air Purifier Cool",
            brand = "Dyson",
            category = "Home Appliances",
            subcategory = "Air Purifiers",
            price = "₹32,900",
            numericPrice = 32900,
            rating = "4.7",
            reviewCount = 380,
            stockQuantity = 8,
            description = "Fully sealed HEPA H13 filtration system captures 99.95% of pollutants as small as 0.1 microns.",
            specs = "HEPA H13 Filter · Air Multiplier · Oscillates 350°",
            matchScore = "95% match",
            matchPercentage = 95,
            valueScore = 9.1,
            bestFor = "Allergen removal & cooling airflow",
            recommendationSummary = "Senses and captures 99.95% of ultrafine particles and allergens automatically.",
            needs = listOf("Home Appliances", "Air Purifier"),
            imageUrl = "https://m.media-amazon.com/images/I/612drvsNKKL._AC_.jpg"
        ),
        Product(
            id = "app_lg_washing",
            name = "LG 8kg Front Load Washing Machine",
            brand = "LG",
            category = "Home Appliances",
            subcategory = "Washing Machines",
            price = "₹34,990",
            numericPrice = 34990,
            rating = "4.6",
            reviewCount = 710,
            stockQuantity = 10,
            description = "AI Direct Drive detects fabric weight and softness, Steam wash removes 99.9% virus and allergens.",
            specs = "AI Direct Drive · Steam Wash · 5 Star Inverter",
            matchScore = "93% match",
            matchPercentage = 93,
            valueScore = 9.0,
            bestFor = "Fabric protection & 5-star energy saving",
            recommendationSummary = "AI Direct Drive detects weight and fabric softness to optimize wash patterns.",
            needs = listOf("Home Appliances", "Washing Machine"),
            imageUrl = "https://m.media-amazon.com/images/I/81iSxTSYQ2L.jpg"
        ),
        Product(
            id = "app_philips_airfryer",
            name = "Philips Digital Air Fryer",
            brand = "Philips",
            category = "Home Appliances",
            subcategory = "Kitchen Appliances",
            price = "₹8,999",
            numericPrice = 8999,
            rating = "4.5",
            reviewCount = 1100,
            stockQuantity = 22,
            description = "Rapid Air Technology cooks food with 90% less oil, 4.1L capacity, touch screen with 7 presets.",
            specs = "Rapid Air Tech · 4.1L Capacity · 1400W",
            matchScore = "91% match",
            matchPercentage = 91,
            valueScore = 8.8,
            bestFor = "Oil-free healthy cooking",
            recommendationSummary = "Fries with up to 90% less fat while maintaining crispy outer texture.",
            needs = listOf("Home Appliances", "Kitchen"),
            imageUrl = "https://m.media-amazon.com/images/I/71xQYVG4f+S._AC_.jpg"
        ),
        Product(
            id = "app_samsung_fridge",
            name = "Samsung 253L Double Door Refrigerator",
            brand = "Samsung",
            category = "Home Appliances",
            subcategory = "Refrigerators",
            price = "₹24,990",
            numericPrice = 24990,
            rating = "4.4",
            reviewCount = 890,
            stockQuantity = 15,
            description = "Digital Inverter compressor automatically adjusts speed in response to cooling demand, Frost Free.",
            specs = "3 Star Inverter · 253L Capacity · Frost Free",
            matchScore = "89% match",
            matchPercentage = 89,
            valueScore = 8.6,
            bestFor = "Long lasting food freshness & silent cooling",
            recommendationSummary = "Digital Inverter compressor uses less energy and automatically adjusts speed.",
            needs = listOf("Home Appliances", "Refrigerator"),
            imageUrl = "https://cdn.jiostore.online/v2/jmd-asp/jdprod/wrkr/products/pictures/item/free/original/samsung/492864847/0/aZ_CPqhW9u-HsrrHqXqit-Samsung-RT28T3523S8-HL-Refrigerator-492864847-i-1-1200Wx1200H.jpeg"
        ),
        Product(
            id = "app_mi_tv",
            name = "Xiaomi Smart TV 43 Inch 4K",
            brand = "Xiaomi",
            category = "Home Appliances",
            subcategory = "Televisions",
            price = "₹22,999",
            numericPrice = 22999,
            rating = "4.3",
            reviewCount = 950,
            stockQuantity = 0, // OUT OF STOCK TEST CASE
            description = "4K Ultra HD display, Dolby Vision, 30W speaker sound with Dolby Audio, Google TV interface.",
            specs = "4K UHD · Dolby Vision · Google TV · 30W Audio",
            matchScore = "87% match",
            matchPercentage = 87,
            valueScore = 8.5,
            bestFor = "Budget 4K Smart TV",
            recommendationSummary = "Crisp 4K resolution with Google TV built-in.",
            needs = listOf("Home Appliances", "Televisions")
        )
    )

    fun getProductsByCategory(category: String, subcategory: String? = null): List<Product> {
        val catFiltered = products.filter { it.category.equals(category, ignoreCase = true) }
        return if (subcategory != null && subcategory != "All") {
            catFiltered.filter { it.subcategory.equals(subcategory, ignoreCase = true) }
        } else {
            catFiltered
        }
    }

    fun searchProducts(
        query: String,
        categoryFilter: String? = null,
        maxPriceFilter: Int? = null,
        sortBy: String = "Popularity"
    ): List<Product> {
        val rawQ = query.trim().lowercase()
        if (rawQ.isEmpty()) {
            val list = if (categoryFilter.isNullOrBlank() || categoryFilter == "All") {
                products
            } else {
                products.filter {
                    it.category.equals(categoryFilter, ignoreCase = true) ||
                            it.subcategory.equals(categoryFilter, ignoreCase = true) ||
                            it.needs.any { n -> n.equals(categoryFilter, ignoreCase = true) }
                }
            }
            return if (maxPriceFilter != null) list.filter { it.numericPrice <= maxPriceFilter } else list
        }

        // Detect budget hints in the query, e.g. "under 25000", "under 3000", "under 25k", "under 3k", "under 50k"
        var budgetInQuery: Int? = null
        val underRegex = Regex("(?:under|below|<|less than)\\s*(?:₹|rs\\.?)?\\s*(\\d+)(k)?")
        val match = underRegex.find(rawQ)
        if (match != null) {
            val num = match.groupValues[1].toIntOrNull() ?: 0
            val isK = match.groupValues.getOrNull(2) == "k"
            budgetInQuery = if (isK) num * 1000 else num
        }
        val effectiveMaxPrice = maxPriceFilter ?: budgetInQuery

        // Common stopwords to exclude from term matching
        val stopWords = setOf("a", "an", "the", "and", "or", "in", "on", "at", "to", "for", "with", "by", "of", "from", "show", "give", "find", "recommend", "best", "good", "great", "nice", "top", "under", "below", "need", "i", "want", "please", "me", "products", "product", "item", "items")
        val cleanTerms = rawQ
            .replace(Regex("[^a-zA-Z0-9₹ ]"), " ")
            .split(" ")
            .map { it.trim() }
            .filter { it.length >= 2 && !stopWords.contains(it) }

        data class ScoredProduct(val product: Product, val score: Int)

        val scored = products.mapNotNull { product ->
            val pName = product.name.lowercase()
            val pBrand = product.brand.lowercase()
            val isDirectNameOrBrandMatch = pName.contains(rawQ) || pBrand.contains(rawQ) ||
                    cleanTerms.any { term -> pName.contains(term) || pBrand.contains(term) }

            // Category check: filter by category unless query specifically searched for this product/brand name
            if (!categoryFilter.isNullOrBlank() && categoryFilter != "All") {
                val inCat = product.category.equals(categoryFilter, ignoreCase = true) ||
                        product.subcategory.equals(categoryFilter, ignoreCase = true) ||
                        product.needs.any { it.equals(categoryFilter, ignoreCase = true) }
                if (!inCat && !isDirectNameOrBrandMatch) return@mapNotNull null
            }

            // Price filter check: don't exclude direct name/brand matches (e.g. "iphone") by leftover slider unless query explicitly had a budget (e.g. "under 25k")
            if (effectiveMaxPrice != null && effectiveMaxPrice > 0 && product.numericPrice > effectiveMaxPrice) {
                if (budgetInQuery != null || !isDirectNameOrBrandMatch) {
                    return@mapNotNull null
                }
            }

            val pCat = product.category.lowercase()
            val pSubcat = product.subcategory.lowercase()
            val pSpecs = product.specs.lowercase()
            val pBestFor = product.bestFor.lowercase()
            val pDesc = product.description.lowercase()
            val pSummary = product.recommendationSummary.lowercase()
            val pNeeds = product.needs.map { it.lowercase() }

            var score = 0

            // 1. Exact phrase matches in Name, Brand, Category, Needs
            if (pName.contains(rawQ)) score += 120
            if (pBrand.contains(rawQ)) score += 100
            if (pCat.contains(rawQ)) score += 90
            if (pSubcat.contains(rawQ)) score += 80
            if (pBestFor.contains(rawQ)) score += 60
            if (pSpecs.contains(rawQ)) score += 50
            if (pNeeds.any { it.contains(rawQ) || rawQ.contains(it) }) score += 70

            // Budget match
            if (budgetInQuery != null && product.numericPrice <= budgetInQuery) {
                score += 50
            }

            // 2. Keyword/Term matches (usage, specifications, needs)
            for (term in cleanTerms) {
                if (pName.contains(term)) score += 40
                if (pBrand.contains(term)) score += 35
                if (pCat.contains(term)) score += 30
                if (pSubcat.contains(term)) score += 25
                if (pNeeds.any { it.contains(term) }) score += 30
                if (pBestFor.contains(term)) score += 25
                if (pSpecs.contains(term)) score += 20
                if (pDesc.contains(term)) score += 10
                if (pSummary.contains(term)) score += 10
            }

            // 3. Domain usage & intent synonyms:
            // "online classes" / "study" / "college" -> clear calls, headphones, laptops
            if ((rawQ.contains("online class") || rawQ.contains("study") || rawQ.contains("college") || rawQ.contains("classes")) &&
                (pNeeds.any { it.contains("study") || it.contains("class") || it.contains("call") || it.contains("student") } || pBestFor.contains("class") || pBestFor.contains("study"))) {
                score += 50
            }
            // "gaming" -> high performance, RTX, fast charge, Snapdragon
            if (rawQ.contains("gaming") && (pNeeds.contains("gaming") || pSpecs.contains("rtx") || pSpecs.contains("120hz") || pBestFor.contains("gaming"))) {
                score += 50
            }
            // "camera" / "photos" / "video" -> cameras, MP, lenses
            if ((rawQ.contains("camera") || rawQ.contains("photo") || rawQ.contains("video")) &&
                (pSpecs.contains("camera") || pSpecs.contains("mp") || pNeeds.contains("camera") || pBestFor.contains("camera"))) {
                score += 50
            }
            // "battery" / "long battery"
            if (rawQ.contains("battery") && (product.battery != "N/A" || pSpecs.contains("battery") || pNeeds.contains("battery") || pNeeds.contains("long battery"))) {
                score += 50
            }
            // "calls" / "clear calls" / "mic"
            if ((rawQ.contains("call") || rawQ.contains("mic")) && (pNeeds.contains("clear calls") || pSpecs.contains("mic") || pBestFor.contains("call"))) {
                score += 50
            }
            // "dress" / "clothing" / "wear" -> clothing items
            if ((rawQ.contains("dress") || rawQ.contains("cloth") || rawQ.contains("wear") || rawQ.contains("frock") || rawQ.contains("kurta") || rawQ.contains("shirt") || rawQ.contains("jeans") || rawQ.contains("hoodie")) &&
                pNeeds.contains("dress")) {
                score += 50
            }
            // "watch" / "watches" -> watches
            if (rawQ.contains("watch") && (pNeeds.contains("watches") || pSubcat.contains("watch") || pSpecs.contains("watch") || pSpecs.contains("chronograph"))) {
                score += 60
            }
            // "accessories" / "bag" / "sunglasses" / "belt" / "wallet"
            if ((rawQ.contains("accessor") || rawQ.contains("bag") || rawQ.contains("sunglass") || rawQ.contains("belt") || rawQ.contains("wallet")) &&
                (pNeeds.contains("accessories") || pNeeds.contains("watches & accessories") || pSubcat.contains("accessories"))) {
                score += 50
            }
            // "speaker" / "speakers" / "sound"
            if ((rawQ.contains("speaker") || rawQ.contains("audio") || rawQ.contains("sound")) &&
                (pSubcat.contains("speaker") || pNeeds.contains("speakers") || pCat == "audio")) {
                score += 40
            }
            // "men" / "mens" / "boys" / "women" / "womens" / "girls"
            if ((rawQ.contains("men") || rawQ.contains("man")) && (pSubcat == "men" || pNeeds.contains("men"))) score += 40
            if (rawQ.contains("women") && (pSubcat == "women" || pNeeds.contains("women"))) score += 40
            if ((rawQ.contains("boy") || rawQ.contains("boys")) && (pSubcat == "boys" || pNeeds.contains("boys"))) score += 40
            if ((rawQ.contains("girl") || rawQ.contains("girls")) && (pSubcat == "girls" || pNeeds.contains("girls"))) score += 40
            // "kitchen" / "cooking" / "appliance" / "fridge" / "washing machine" / "tv"
            if ((rawQ.contains("kitchen") || rawQ.contains("cook") || rawQ.contains("fry") || rawQ.contains("fridge") || rawQ.contains("wash") || rawQ.contains("clean") || rawQ.contains("appliance") || rawQ.contains("tv")) &&
                pCat == "home appliances") {
                score += 45
            }

            if (score > 0) {
                ScoredProduct(product, score + product.matchPercentage)
            } else {
                null
            }
        }

        val sorted = when (sortBy) {
            "Price: Low to High" -> scored.sortedBy { it.product.numericPrice }.map { it.product }
            "Price: High to Low" -> scored.sortedByDescending { it.product.numericPrice }.map { it.product }
            "Rating" -> scored.sortedByDescending { it.product.rating.toFloatOrNull() ?: 0f }.map { it.product }
            else -> scored.sortedByDescending { it.score }.map { it.product }
        }

        return sorted
    }

    fun registerDynamicProduct(product: Product) {
        val cleanId = product.id.trim()
        if (cleanId.isBlank() || cleanId in staticProductIds) return
        dynamicProductsById.putIfAbsent(cleanId, product)
    }

    fun registerDynamicProducts(items: List<Product>) {
        items.forEach { registerDynamicProduct(it) }
    }

    fun getDynamicProducts(): List<Product> {
        return dynamicProductsById.values.toList()
    }

    fun findProductByIdOrNull(id: String): Product? {
        val clean = try {
            java.net.URLDecoder.decode(id, "UTF-8")
        } catch (e: Exception) {
            id
        }.trim()
        if (clean.isBlank()) return null
        return products.find { it.id == clean } ?: dynamicProductsById[clean]
    }

    fun findProductByNameOrNull(name: String): Product? {
        val clean = try {
            java.net.URLDecoder.decode(name, "UTF-8")
        } catch (e: Exception) {
            name
        }.trim()
        if (clean.isBlank()) return null
        return products.find { it.name.equals(clean, ignoreCase = true) }
            ?: products.find { it.name.contains(clean, ignoreCase = true) || clean.contains(it.name, ignoreCase = true) }
            ?: dynamicProductsById.values.find { it.name.equals(clean, ignoreCase = true) }
    }

    fun findProductByIdOrName(identifier: String): Product? {
        val clean = try {
            java.net.URLDecoder.decode(identifier, "UTF-8")
        } catch (e: Exception) {
            identifier
        }.trim()
        if (clean.isBlank()) return null
        // 1. Exact static product ID
        products.find { it.id == clean }?.let { return it }
        // 2. Exact dynamic product ID
        dynamicProductsById[clean]?.let { return it }
        // 3. Static product name (exact, then existing contains fallback)
        products.find { it.name.equals(clean, ignoreCase = true) }?.let { return it }
        products.find { it.name.contains(clean, ignoreCase = true) || clean.contains(it.name, ignoreCase = true) }?.let { return it }
        // 4. Exact dynamic product name
        return dynamicProductsById.values.find { it.name.equals(clean, ignoreCase = true) }
    }

    fun fromBackendJson(json: JSONObject): Product? {
        val id = json.optString("id", "").trim()
        val name = json.optString("name", "").trim()
        if (id.isBlank() || name.isBlank()) return null

        val numericPrice = json.optInt("numeric_price", 0).coerceAtLeast(0)
        val rawPriceText = json.optString("price_text", "").trim()
        val priceText = if (rawPriceText.isNotBlank()) {
            rawPriceText
        } else if (numericPrice > 0) {
            formatIndianRupees(numericPrice)
        } else {
            "Price unavailable"
        }

        val needsList = mutableListOf<String>()
        val needsArr = json.optJSONArray("needs")
        if (needsArr != null) {
            for (i in 0 until needsArr.length()) {
                val tag = needsArr.optString(i, "").trim()
                if (tag.isNotBlank()) needsList.add(tag)
            }
        }

        return Product(
            id = id,
            name = name,
            brand = json.optString("brand", "").trim(),
            category = json.optString("category_name", "").trim(),
            subcategory = json.optString("subcategory", "").trim(),
            price = priceText,
            numericPrice = numericPrice,
            rating = json.optString("rating", "").trim().ifBlank { "—" },
            reviewCount = json.optInt("review_count", 0),
            stockQuantity = json.optInt("stock_quantity", 0),
            description = json.optString("description", "").trim(),
            specs = json.optString("specs", "").trim(),
            battery = json.optString("battery", "N/A").trim().ifBlank { "N/A" },
            callMic = json.optString("call_mic", "N/A").trim().ifBlank { "N/A" },
            weight = json.optString("weight", "N/A").trim().ifBlank { "N/A" },
            multipoint = json.optString("multipoint", "N/A").trim().ifBlank { "N/A" },
            activeNC = json.optString("active_nc", "N/A").trim().ifBlank { "N/A" },
            appEQ = json.optString("app_eq", "N/A").trim().ifBlank { "N/A" },
            warranty = json.optString("warranty", "1 year").trim().ifBlank { "1 year" },
            valueScore = json.optDouble("value_score", 0.0).takeIf { !it.isNaN() } ?: 0.0,
            matchScore = json.optString("match_score_text", "").trim().ifBlank { "Dataset item" },
            matchPercentage = json.optInt("match_percentage", 0),
            bestFor = json.optString("best_for", "").trim().ifBlank { "General use" },
            recommendationSummary = json.optString("recommendation_summary", "").trim(),
            needs = needsList,
            imageUrl = json.optString("image_url", "").trim()
        )
    }

    fun getProductByName(name: String): Product {
        return findProductByIdOrName(name) ?: products.first()
    }

    fun isSameComparisonScope(p1: Product, p2: Product): Boolean {
        if (!p1.category.equals(p2.category, ignoreCase = true)) {
            return false
        }
        if (p1.category.equals("Audio", ignoreCase = true)) {
            // Audio products: Headsets and Headphones compare ONLY with other Headsets/Headphones.
            // Speakers compare ONLY with other Speakers.
            if (p1.isSpeaker || p2.isSpeaker) {
                return p1.isSpeaker && p2.isSpeaker
            }
            if (p1.isHeadset || p2.isHeadset) {
                return p1.isHeadset && p2.isHeadset
            }
            return p1.subcategory.equals(p2.subcategory, ignoreCase = true)
        }
        if (p1.category.equals("Home Appliances", ignoreCase = true)) {
            return p1.subcategory.equals(p2.subcategory, ignoreCase = true)
        }
        if (p1.category.equals("Fashion", ignoreCase = true)) {
            val p1IsWatch = p1.needs.any { it.contains("Watch", ignoreCase = true) || it.contains("Accessory", ignoreCase = true) }
            val p2IsWatch = p2.needs.any { it.contains("Watch", ignoreCase = true) || it.contains("Accessory", ignoreCase = true) }
            if (p1IsWatch || p2IsWatch) return p1IsWatch == p2IsWatch
            return p1.subcategory.equals(p2.subcategory, ignoreCase = true)
        }
        return true
    }

    fun getComparableProducts(product: Product): List<Product> {
        return products.filter { candidate ->
            candidate.id != product.id && isSameComparisonScope(product, candidate)
        }
    }

    fun getSimilarProducts(product: Product): List<Product> {
        return getComparableProducts(product)
    }

    fun getFashionProducts(group: String = "All", type: String = "All"): List<Product> {
        val fashionList = products.filter { it.category.equals("Fashion", ignoreCase = true) }
        val groupFiltered = if (group == "All") {
            fashionList
        } else {
            fashionList.filter { it.subcategory.equals(group, ignoreCase = true) }
        }
        return if (type == "All") {
            groupFiltered
        } else if (type == "Dress") {
            groupFiltered.filter { it.needs.contains("Dress") }
        } else if (type.contains("Watch") || type.contains("Accessory")) {
            groupFiltered.filter {
                it.needs.contains("Watches & Accessories") ||
                        it.needs.contains("Watches") ||
                        it.needs.contains("Accessories")
            }
        } else {
            groupFiltered
        }
    }

    fun formatIndianRupees(amount: Int): String {
        val formatter = java.text.NumberFormat.getIntegerInstance(java.util.Locale("en", "IN"))
        return "₹" + formatter.format(amount)
    }

    fun getProductPriceHistory(product: Product): ProductPriceHistory {
        val base = product.numericPrice
        return ProductPriceHistory(
            productId = product.id,
            productName = product.name,
            currentPrice = base,
            currentPriceFormatted = product.price,
            highestPrice = base,
            highestPriceFormatted = "—",
            highestPriceDate = "—",
            lowestPrice = base,
            lowestPriceFormatted = "—",
            lowestPriceDate = "—",
            savingsFromPeak = 0,
            savingsFromPeakFormatted = "₹0",
            savingsPercent = 0,
            pricePoints = emptyList(),
            minGraphBound = base,
            maxGraphBound = base,
            suggestedTargetPrice = base,
            suggestedTargetPriceFormatted = product.price,
            estimatedNextWeekMinFormatted = "—",
            estimatedNextWeekMaxFormatted = "—",
            isLiveSynced = false,
            lastUpdatedText = "No historical price observations recorded yet"
        )
    }

    fun getAllProducts(): List<Product> {
        return products
    }
}
