package com.simats.smartcart.data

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
            needs = listOf("Mobiles", "Camera", "Flagship")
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
            needs = listOf("Mobiles", "Camera", "iOS")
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
            needs = listOf("Mobiles", "Fast charging", "Gaming")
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
            needs = listOf("Mobiles", "Under ₹25,000", "Camera")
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
            needs = listOf("Mobiles", "Under ₹25,000")
        ),
        Product(
            id = "mob_s25_ultra",
            name = "Samsung Galaxy S25 Ultra 5G",
            brand = "Samsung",
            category = "Mobiles",
            subcategory = "Smartphones",
            price = "₹1,14,999",
            numericPrice = 114999,
            rating = "4.5",
            reviewCount = 5000,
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
            reviewCount = 391,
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
            reviewCount = 999,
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
            reviewCount = 3000,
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
            rating = "4.3",
            reviewCount = 18,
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
            reviewCount = 121,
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
            needs = listOf("Laptops", "Long battery", "Study", "Work")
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
            needs = listOf("Laptops", "Business", "Work")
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
            needs = listOf("Laptops", "Gaming")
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
            needs = listOf("Laptops", "Student", "Study")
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
            needs = listOf("Laptops", "Student")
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
            needs = listOf("Clear calls", "Under ₹3,000", "Work-from-home")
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
            needs = listOf("Audio", "Headsets", "Long battery", "Under ₹3,000", "Work-from-home")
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
            needs = listOf("Audio", "Headsets", "Under ₹3,000", "Travel audio")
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
            needs = listOf("Audio", "Speakers", "Under ₹3,000", "Travel audio")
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
            needs = listOf("Audio", "Headsets", "Clear calls", "Long battery", "Work-from-home")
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
            needs = listOf("Audio", "Headsets", "Travel audio", "Under ₹3,000")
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
            needs = listOf("Fashion", "Men", "Watches & Accessories", "Watches")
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
            needs = listOf("Fashion", "Women", "Dress", "Casual")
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
            needs = listOf("Fashion", "Boys", "Dress", "Winter")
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
            needs = listOf("Fashion", "Girls", "Dress", "Party")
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
            needs = listOf("Home Appliances", "Air Purifier")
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
            needs = listOf("Home Appliances", "Washing Machine")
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
            needs = listOf("Home Appliances", "Kitchen")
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
            needs = listOf("Home Appliances", "Refrigerator")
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

    fun findProductByNameOrNull(name: String): Product? {
        val clean = try {
            java.net.URLDecoder.decode(name, "UTF-8")
        } catch (e: Exception) {
            name
        }.trim()
        if (clean.isBlank()) return null
        return products.find { it.name.equals(clean, ignoreCase = true) }
            ?: products.find { it.name.contains(clean, ignoreCase = true) || clean.contains(it.name, ignoreCase = true) }
    }

    fun getProductByName(name: String): Product {
        return findProductByNameOrNull(name) ?: products.first()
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
