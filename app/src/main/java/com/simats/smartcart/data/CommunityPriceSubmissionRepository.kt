package com.simats.smartcart.data

import com.simats.smartcart.network.AuthNetworkClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URI
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.regex.Pattern

enum class CommunityProvenanceStatus(val displayLabel: String) {
    NO_COMMUNITY_REPORTS("No community price reports"),
    COMMUNITY_REPORTED("Community Reported"),
    CORROBORATED_BY_COMMUNITY("Corroborated by Community"),
    UNDER_REVIEW("Under Review"),
    STALE_REPORT("Stale Report"),
    LEGACY_RECORD("Legacy Import"),
    RETAILER_FEED("Retailer Feed"),
    STATUS_UNAVAILABLE("Community status unavailable")
}

data class ResolvedProvenanceBadge(
    val status: CommunityProvenanceStatus,
    val displayLabel: String,
    val isCommunity: Boolean,
    val isStale: Boolean = false,
    val corroborationCount: Int = 1,
    val explanation: String
)

data class ParsedRetailerUrl(
    val isValid: Boolean,
    val platform: String? = null,
    val itemId: String? = null,
    val canonicalUrl: String? = null,
    val originalUrl: String = "",
    val errorCode: String? = null,
    val errorMessage: String? = null
)

data class MatchedProductResult(
    val isMatched: Boolean,
    val product: Product? = null,
    val platform: String? = null,
    val platformItemId: String? = null,
    val canonicalUrl: String? = null,
    val referencePrice: Int? = null,
    val referencePriceFormatted: String? = null,
    val matchSource: String? = null
)

data class CommunitySubmissionRequest(
    val productId: String,
    val url: String,
    val observedPrice: Int,
    val currency: String = "INR",
    val inStock: Boolean = true,
    val sellerName: String? = null,
    val isPrimeOffer: Boolean = false,
    val couponText: String? = null,
    val isVariantConfirmed: Boolean = false
)

data class CommunitySubmissionResult(
    val isSuccess: Boolean,
    val httpCode: Int = 200,
    val message: String,
    val isReplayed: Boolean = false,
    val submissionId: Long? = null,
    val observationId: Long? = null,
    val productId: String? = null,
    val platform: String? = null,
    val observedPrice: Int? = null,
    val canonicalUrl: String? = null,
    val verificationStatus: String? = null,
    val corroborationCount: Int = 1,
    val isCorroborated: Boolean = false,
    val submissionStatus: String? = null,
    val offerContextPersisted: Boolean = false,
    val errorCode: String? = null
) {
    /**
     * Strict community provenance badge label.
     * Guaranteed compliance: NEVER displays "Verified", "Live Retailer Price", or "Official Price".
     */
    val provenanceBadgeLabel: String
        get() = when {
            submissionStatus == "quarantined_anomaly" -> "Community Reported (Under Review)"
            isCorroborated || verificationStatus == "corroborated" -> "Corroborated by Community"
            else -> "Community Reported"
        }
}

object CommunityPriceSubmissionRepository {

    const val STALE_THRESHOLD_MS = 7 * 24 * 60 * 60 * 1000L // 7 days

    private val URL_REGEX = Pattern.compile("https?://[a-zA-Z0-9.\\-_]+(?:/[^\\s]*)?", Pattern.CASE_INSENSITIVE)

    private val SHORTENER_HOSTS = setOf(
        "amzn.to", "amzn.in", "fkrt.it", "bit.ly", "tinyurl.com",
        "t.co", "goo.gl", "cutt.ly", "is.gd", "buff.ly", "ow.ly"
    )

    private val AMAZON_ASIN_REGEX = Pattern.compile(
        "/(?:dp|d|gp/product|(?:[a-zA-Z0-9\\-_%]+/)?dp)/([B0-9][A-Z0-9]{9})(?:[/?#]|$)",
        Pattern.CASE_INSENSITIVE
    )

    private val FLIPKART_PID_REGEX = Pattern.compile(
        "/(?:[a-zA-Z0-9\\-_%]+/)?p/([a-zA-Z0-9]{16}|itm[a-zA-Z0-9]{13,17})(?:[/?#]|$)",
        Pattern.CASE_INSENSITIVE
    )

    private val FLIPKART_QUERY_PID_REGEX = Pattern.compile(
        "[?&]pid=([a-zA-Z0-9]{16})(?:&|$)",
        Pattern.CASE_INSENSITIVE
    )

    /**
     * Extracts first valid HTTP/HTTPS URL from any shared text string.
     * Useful when users share from Amazon/Flipkart app with title or message text included.
     */
    fun extractUrlFromText(text: String?): String? {
        if (text.isNullOrBlank()) return null
        val matcher = URL_REGEX.matcher(text.trim())
        if (matcher.find()) {
            var url = matcher.group(0) ?: return null
            // Strip any trailing punctuation that might adhere to the URL in prose
            url = url.trimEnd('.', ',', ';', ')', ']', '}', '>', '"', '\'')
            return url
        }
        return null
    }

    /**
     * Strictly validates a retailer URL against allowed domains and patterns.
     * Rejects shortened URLs, foreign Amazon domains, search pages, and malformed links.
     */
    fun parseRetailerUrl(rawUrl: String?): ParsedRetailerUrl {
        val trimmed = rawUrl?.trim() ?: ""
        if (trimmed.isEmpty()) {
            return ParsedRetailerUrl(
                isValid = false,
                originalUrl = trimmed,
                errorCode = "EMPTY_URL",
                errorMessage = "Please enter or paste a product link."
            )
        }

        val uri = try {
            URI(trimmed)
        } catch (_: Exception) {
            return ParsedRetailerUrl(
                isValid = false,
                originalUrl = trimmed,
                errorCode = "INVALID_URL_SYNTAX",
                errorMessage = "The link format is invalid. Please provide a full URL starting with https://."
            )
        }

        val scheme = uri.scheme?.lowercase()
        if (scheme != "http" && scheme != "https") {
            return ParsedRetailerUrl(
                isValid = false,
                originalUrl = trimmed,
                errorCode = "INVALID_SCHEME",
                errorMessage = "URL must start with http:// or https://."
            )
        }

        val host = uri.host?.lowercase() ?: ""
        if (host.isEmpty()) {
            return ParsedRetailerUrl(
                isValid = false,
                originalUrl = trimmed,
                errorCode = "MISSING_HOST",
                errorMessage = "Invalid link: website domain could not be identified."
            )
        }

        // 1. Shortener rejection check
        if (SHORTENER_HOSTS.contains(host)) {
            return ParsedRetailerUrl(
                isValid = false,
                originalUrl = trimmed,
                errorCode = "SHORTENED_URL_FORBIDDEN",
                errorMessage = "Shortened URLs (e.g. $host) cannot be verified. Please share or paste the full product page link."
            )
        }

        // 2. Foreign Amazon check (e.g. amazon.com, amazon.co.uk)
        if (host.endsWith("amazon.com") || host.contains("amazon.co") || host.contains("amazon.de")) {
            return ParsedRetailerUrl(
                isValid = false,
                originalUrl = trimmed,
                errorCode = "FOREIGN_AMAZON_DOMAIN",
                errorMessage = "Only Amazon India (amazon.in) links are supported. International Amazon domains are not tracked."
            )
        }

        // 3. Amazon India check
        if (host == "amazon.in" || host == "www.amazon.in") {
            val path = uri.rawPath ?: ""
            val matcher = AMAZON_ASIN_REGEX.matcher(path)
            if (matcher.find()) {
                val asin = matcher.group(1)?.uppercase() ?: ""
                return ParsedRetailerUrl(
                    isValid = true,
                    platform = "amazon",
                    itemId = asin,
                    canonicalUrl = "https://www.amazon.in/dp/$asin",
                    originalUrl = trimmed
                )
            }
            return ParsedRetailerUrl(
                isValid = false,
                platform = "amazon",
                originalUrl = trimmed,
                errorCode = "INVALID_AMAZON_PRODUCT_URL",
                errorMessage = "Please provide a direct Amazon product link containing an ASIN (e.g. amazon.in/dp/B0CHX1W1XY)."
            )
        }

        // 4. Flipkart check (flipkart.com, www.flipkart.com, dl.flipkart.com)
        if (host == "flipkart.com" || host == "www.flipkart.com" || host == "dl.flipkart.com") {
            val path = uri.rawPath ?: ""
            val matcher = FLIPKART_PID_REGEX.matcher(path)
            if (matcher.find()) {
                val pid = matcher.group(1) ?: ""
                return ParsedRetailerUrl(
                    isValid = true,
                    platform = "flipkart",
                    itemId = pid,
                    canonicalUrl = "https://www.flipkart.com/p/$pid",
                    originalUrl = trimmed
                )
            }
            // Also check query param `pid=...`
            val query = uri.rawQuery ?: ""
            val queryMatcher = FLIPKART_QUERY_PID_REGEX.matcher(query)
            if (queryMatcher.find()) {
                val pid = queryMatcher.group(1) ?: ""
                return ParsedRetailerUrl(
                    isValid = true,
                    platform = "flipkart",
                    itemId = pid,
                    canonicalUrl = "https://www.flipkart.com/p/$pid",
                    originalUrl = trimmed
                )
            }
            return ParsedRetailerUrl(
                isValid = false,
                platform = "flipkart",
                originalUrl = trimmed,
                errorCode = "INVALID_FLIPKART_PRODUCT_URL",
                errorMessage = "Please provide a direct Flipkart product link containing a product ID (e.g. flipkart.com/p/itm...)."
            )
        }

        return ParsedRetailerUrl(
            isValid = false,
            originalUrl = trimmed,
            errorCode = "UNSUPPORTED_RETAILER_DOMAIN",
            errorMessage = "Only direct product links from Amazon India (amazon.in) and Flipkart (flipkart.com) are supported."
        )
    }

    /**
     * Matches a parsed retailer URL against the local catalog of tracked products.
     */
    fun matchCatalogProduct(parsedUrl: ParsedRetailerUrl): MatchedProductResult {
        if (!parsedUrl.isValid || parsedUrl.itemId.isNullOrBlank()) {
            return MatchedProductResult(isMatched = false)
        }

        val platform = parsedUrl.platform ?: return MatchedProductResult(isMatched = false)
        val itemId = parsedUrl.itemId

        // Search through REAL_STORE_CATALOG for direct ASIN or PID matches
        for ((productId, entry) in StoreComparisonRepository.REAL_STORE_CATALOG) {
            val matched = if (platform == "amazon") {
                entry.amazonUrl.contains(itemId, ignoreCase = true)
            } else {
                entry.flipkartUrl.contains(itemId, ignoreCase = true)
            }

            if (matched) {
                val product = ProductCatalog.findProductByNameOrNull(productId)
                    ?: ProductCatalog.findProductById(productId)
                    ?: ProductCatalog.products.firstOrNull { it.id.equals(productId, ignoreCase = true) }

                if (product != null) {
                    val refPrice = if (platform == "amazon") entry.amazonPrice else entry.flipkartPrice
                    return MatchedProductResult(
                        isMatched = true,
                        product = product,
                        platform = platform,
                        platformItemId = itemId,
                        canonicalUrl = parsedUrl.canonicalUrl,
                        referencePrice = refPrice,
                        referencePriceFormatted = ProductCatalog.formatIndianRupees(refPrice),
                        matchSource = "store_catalog"
                    )
                }
            }
        }

        // Secondary fallback: search products list by id or name substring
        for (product in ProductCatalog.getAllProducts()) {
            if (product.id.equals(itemId, ignoreCase = true)) {
                return MatchedProductResult(
                    isMatched = true,
                    product = product,
                    platform = platform,
                    platformItemId = itemId,
                    canonicalUrl = parsedUrl.canonicalUrl,
                    referencePrice = product.numericPrice,
                    referencePriceFormatted = product.price,
                    matchSource = "product_catalog_id"
                )
            }
        }

        return MatchedProductResult(
            isMatched = false,
            platform = platform,
            platformItemId = itemId,
            canonicalUrl = parsedUrl.canonicalUrl
        )
    }

    /**
     * Helper to find product by ID in ProductCatalog.
     */
    private fun ProductCatalog.findProductById(id: String): Product? {
        return products.firstOrNull { it.id.equals(id, ignoreCase = true) }
    }

    /**
     * Submits an authenticated community price observation to the backend.
     */
    suspend fun submitObservation(request: CommunitySubmissionRequest): CommunitySubmissionResult {
        return withContext(Dispatchers.IO) {
            // 1. Authentication check
            if (!SecureTokenStorage.hasValidToken()) {
                return@withContext CommunitySubmissionResult(
                    isSuccess = false,
                    httpCode = 401,
                    errorCode = "AUTH_REQUIRED",
                    message = "Please sign in to Smart Cart AI to submit price observations."
                )
            }

            // 2. Client-side price bounds check
            if (request.observedPrice < 10 || request.observedPrice > 10_000_000) {
                return@withContext CommunitySubmissionResult(
                    isSuccess = false,
                    httpCode = 422,
                    errorCode = "PRICE_OUT_OF_BOUNDS",
                    message = "Observed price must be between ₹10 and ₹1,00,00,000."
                )
            }

            // 3. Construct JSON payload (including optional Prime/coupon context)
            val payload = buildSubmissionPayload(request)

            // 4. POST to authenticated endpoint
            val responseJson = AuthNetworkClient.authenticatedPost("price_tracking/submit_observation.php", payload)

            return@withContext parseSubmissionResponse(request, responseJson)
        }
    }

    /**
     * Constructs the JSON submission payload sent to price_tracking/submit_observation.php.
     * Never sends client-supplied user_id, verification_status, corroboration_count, or alert eligibility.
     */
    fun buildSubmissionPayload(request: CommunitySubmissionRequest): JSONObject {
        return JSONObject().apply {
            buildSubmissionPayloadMap(request).forEach { (k, v) ->
                put(k, v)
            }
        }
    }

    /**
     * Pure-Kotlin submission payload map builder (single source of truth, JVM unit-testable).
     * Never sends client-supplied user_id, verification_status, corroboration_count, or alert eligibility.
     */
    fun buildSubmissionPayloadMap(request: CommunitySubmissionRequest): Map<String, Any> {
        val map = linkedMapOf<String, Any>(
            "product_id" to request.productId.trim(),
            "url" to request.url.trim(),
            "observed_price" to request.observedPrice,
            "currency" to request.currency,
            "in_stock" to request.inStock
        )
        if (!request.sellerName.isNullOrBlank()) {
            map["seller_name"] = request.sellerName.trim()
        }
        if (request.isPrimeOffer) {
            map["is_prime_offer"] = true
        }
        val cleanCoupon = request.couponText?.trim()?.take(255)
        if (!cleanCoupon.isNullOrEmpty()) {
            map["coupon_discount_text"] = cleanCoupon
        }
        return map
    }

    private fun jsonObjectToMap(obj: JSONObject): Map<String, Any?> {
        val map = linkedMapOf<String, Any?>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val value = obj.opt(key)
            map[key] = when {
                value == null || value === JSONObject.NULL -> null
                value is JSONObject -> jsonObjectToMap(value)
                else -> value
            }
        }
        return map
    }

    /**
     * Parses backend submit_observation.php JSON response.
     * Reads directly from the JSON root (actual PHP contract) with optional "data" envelope fallback.
     * Never invents verification_status or downgrades corroborated/quarantined responses to defaults.
     */
    fun parseSubmissionResponse(
        request: CommunitySubmissionRequest,
        responseJson: JSONObject?
    ): CommunitySubmissionResult {
        if (responseJson == null) {
            return parseSubmissionResponseMap(request, null)
        }
        return parseSubmissionResponseMap(request, jsonObjectToMap(responseJson))
    }

    /**
     * Pure-Kotlin backend response parser (single source of truth for root & envelope responses).
     */
    @Suppress("UNCHECKED_CAST")
    fun parseSubmissionResponseMap(
        request: CommunitySubmissionRequest,
        responseMap: Map<String, Any?>?
    ): CommunitySubmissionResult {
        if (responseMap == null) {
            return CommunitySubmissionResult(
                isSuccess = false,
                httpCode = 503,
                errorCode = "NETWORK_ERROR",
                message = "Unable to connect to Smart Cart backend. Please verify your connection."
            )
        }

        val status = responseMap["status"]?.toString() ?: ""
        val message = responseMap["message"]?.toString() ?: ""
        val successFlag = (responseMap["success"] as? Boolean) == true
        val isSuccess = status.equals("success", ignoreCase = true) || successFlag

        if (isSuccess) {
            val isReplayed = (responseMap["replayed"] as? Boolean) == true
            // PHP endpoint returns fields at root; support optional nested "data" wrapper as fallback
            val nestedData = responseMap["data"] as? Map<String, Any?>
            val dataMap = nestedData ?: responseMap

            val rawSubId = (dataMap["submission_id"] as? Number)?.toLong() ?: 0L
            val rawObsId = (dataMap["observation_id"] as? Number)?.toLong() ?: 0L
            val productId = dataMap["product_id"]?.toString()?.ifBlank { null } ?: request.productId
            val platform = dataMap["platform"]?.toString()?.ifBlank { null }
            val observedPrice = (dataMap["observed_price"] as? Number)?.toInt() ?: request.observedPrice
            val canonicalUrl = dataMap["canonical_url"]?.toString()?.ifBlank { null } ?: request.url

            val verificationStatus = dataMap["verification_status"]?.toString()?.trim()?.ifBlank { null }
            val corroborationCount = (dataMap["corroboration_count"] as? Number)?.toInt() ?: 1
            val isCorroborated = ((dataMap["is_corroborated"] as? Boolean) == true) ||
                    (verificationStatus == "corroborated")
            val submissionStatus = dataMap["submission_status"]?.toString()?.trim()?.ifBlank { null }
            val offerContextPersisted = (dataMap["offer_context_persisted"] as? Boolean) == true

            return CommunitySubmissionResult(
                isSuccess = true,
                httpCode = if (isReplayed) 200 else 201,
                message = if (isReplayed) {
                    message.ifBlank { "Observation already recorded recently." }
                } else {
                    message.ifBlank { "Price observation submitted successfully." }
                },
                isReplayed = isReplayed,
                submissionId = if (rawSubId > 0L) rawSubId else null,
                observationId = if (rawObsId > 0L) rawObsId else null,
                productId = productId,
                platform = platform,
                observedPrice = observedPrice,
                canonicalUrl = canonicalUrl,
                verificationStatus = verificationStatus,
                corroborationCount = corroborationCount,
                isCorroborated = isCorroborated,
                submissionStatus = submissionStatus,
                offerContextPersisted = offerContextPersisted
            )
        } else {
            val errorCode = responseMap["error_code"]?.toString()?.ifBlank { null } ?: "SUBMISSION_FAILED"
            val friendlyMessage = when (errorCode) {
                "RATE_LIMIT_EXCEEDED" -> "Hourly limit reached (maximum 5 submissions per hour). Please try again later."
                "AUTH_REQUIRED" -> "Session expired or invalid. Please sign in again."
                "SHORTENED_URL_FORBIDDEN" -> "Shortened links are forbidden. Please use the direct product link."
                "PRICE_OUT_OF_BOUNDS" -> "Observed price must be between ₹10 and ₹1,00,00,000."
                "PRODUCT_NOT_FOUND" -> "This product was not found in the Smart Cart catalog."
                "UNSUPPORTED_RETAILER_DOMAIN" -> "Only direct links from Amazon India and Flipkart are supported."
                "OFFER_CONTEXT_SCHEMA_UNAVAILABLE" -> "Prime/coupon storage is pending database Migration 005 on the server."
                "INVALID_BOOLEAN_VALUE", "INVALID_COUPON_TEXT", "COUPON_TEXT_TOO_LONG" ->
                    message.ifBlank { "Invalid submission field format ($errorCode)." }
                else -> message.ifBlank { "Submission failed ($errorCode)." }
            }

            return CommunitySubmissionResult(
                isSuccess = false,
                httpCode = 422,
                errorCode = errorCode,
                message = friendlyMessage
            )
        }
    }

    /**
     * Resolves the exact direct Amazon India product URL for a catalog product.
     * Checks StoreComparisonRepository.REAL_STORE_CATALOG for direct links.
     */
    fun resolveAmazonProductUrl(productId: String): String? {
        val entry = StoreComparisonRepository.REAL_STORE_CATALOG[productId]
        if (entry != null && entry.amazonUrl.isNotBlank()) {
            val parsed = parseRetailerUrl(entry.amazonUrl)
            if (parsed.isValid && parsed.canonicalUrl != null) {
                return parsed.canonicalUrl
            }
            return entry.amazonUrl
        }
        return null
    }

    fun resolveAmazonProductUrl(product: Product): String? {
        return resolveAmazonProductUrl(product.id)
    }

    /**
     * Resolves observation provenance according to Section 5 & 6 display rules:
     * - No community reports
     * - Community Reported
     * - Corroborated by Community
     * - Under Review
     * - Stale Report (>7 days old)
     * - Community status unavailable (if provenance metadata is missing)
     */
    fun resolveProvenanceStatus(
        observationSource: String?,
        verificationStatus: String?,
        corroborationCount: Int?,
        submissionStatus: String?,
        observedAt: String?,
        nowEpochMs: Long = System.currentTimeMillis()
    ): ResolvedProvenanceBadge {
        val normSource = observationSource?.trim()?.lowercase()?.ifBlank { null }
        val normVerification = verificationStatus?.trim()?.lowercase()?.ifBlank { null }
        val normSubmission = submissionStatus?.trim()?.lowercase()?.ifBlank { null }

        // 1. Missing source or verification metadata check: never infer community or retailer status
        if (normSource == null || normVerification == null) {
            return ResolvedProvenanceBadge(
                status = CommunityProvenanceStatus.STATUS_UNAVAILABLE,
                displayLabel = CommunityProvenanceStatus.STATUS_UNAVAILABLE.displayLabel,
                isCommunity = false,
                isStale = false,
                corroborationCount = 1,
                explanation = "Observation source or verification metadata is missing from server."
            )
        }

        // 2. Legacy import records must never be labeled as Community Reported or Verified
        if (normSource == "legacy_import") {
            return ResolvedProvenanceBadge(
                status = CommunityProvenanceStatus.LEGACY_RECORD,
                displayLabel = CommunityProvenanceStatus.LEGACY_RECORD.displayLabel,
                isCommunity = false,
                isStale = false,
                corroborationCount = 1,
                explanation = "Historical record imported prior to user provenance tracking."
            )
        }

        // 3. Authorized retailer API feed: only marked Retailer Feed when explicitly verified
        if (normSource == "retailer_api") {
            return if (normVerification == "verified") {
                ResolvedProvenanceBadge(
                    status = CommunityProvenanceStatus.RETAILER_FEED,
                    displayLabel = CommunityProvenanceStatus.RETAILER_FEED.displayLabel,
                    isCommunity = false,
                    isStale = false,
                    corroborationCount = 1,
                    explanation = "Authorized retailer feed observation."
                )
            } else {
                ResolvedProvenanceBadge(
                    status = CommunityProvenanceStatus.STATUS_UNAVAILABLE,
                    displayLabel = CommunityProvenanceStatus.STATUS_UNAVAILABLE.displayLabel,
                    isCommunity = false,
                    isStale = false,
                    corroborationCount = 1,
                    explanation = "Retailer observation lacks verified status."
                )
            }
        }

        // 4. Community classification strictly requires explicit user_submission source
        if (normSource != "user_submission") {
            return ResolvedProvenanceBadge(
                status = CommunityProvenanceStatus.STATUS_UNAVAILABLE,
                displayLabel = CommunityProvenanceStatus.STATUS_UNAVAILABLE.displayLabel,
                isCommunity = false,
                isStale = false,
                corroborationCount = 1,
                explanation = "Observation source is not a community submission."
            )
        }

        // 5. Under Review (quarantined anomaly, flagged anomaly, or rejected)
        if (normSubmission == "quarantined_anomaly" || normVerification == "flagged_anomaly" || normVerification == "rejected") {
            return ResolvedProvenanceBadge(
                status = CommunityProvenanceStatus.UNDER_REVIEW,
                displayLabel = CommunityProvenanceStatus.UNDER_REVIEW.displayLabel,
                isCommunity = true,
                isStale = false,
                corroborationCount = corroborationCount ?: 1,
                explanation = "Observation flagged for anomaly review due to price variance."
            )
        }

        // 6. Stale Report check (older than 7 days)
        val observationTimeMs = parseTimestampToEpochMs(observedAt)
        val isStale = (observationTimeMs != null) && (nowEpochMs - observationTimeMs > STALE_THRESHOLD_MS)

        if (isStale) {
            return ResolvedProvenanceBadge(
                status = CommunityProvenanceStatus.STALE_REPORT,
                displayLabel = CommunityProvenanceStatus.STALE_REPORT.displayLabel,
                isCommunity = true,
                isStale = true,
                corroborationCount = corroborationCount ?: 1,
                explanation = "Observation was recorded more than 7 days ago."
            )
        }

        // 7. Corroborated by Community (status corroborated or distinct users >= 2)
        val effectiveCorroboration = corroborationCount ?: 1
        if (normVerification == "corroborated" || effectiveCorroboration >= 2) {
            return ResolvedProvenanceBadge(
                status = CommunityProvenanceStatus.CORROBORATED_BY_COMMUNITY,
                displayLabel = CommunityProvenanceStatus.CORROBORATED_BY_COMMUNITY.displayLabel,
                isCommunity = true,
                isStale = false,
                corroborationCount = effectiveCorroboration,
                explanation = "Corroborated by multiple distinct community members."
            )
        }

        // 8. Single unverified community submission
        if (normVerification == "unverified") {
            return ResolvedProvenanceBadge(
                status = CommunityProvenanceStatus.COMMUNITY_REPORTED,
                displayLabel = CommunityProvenanceStatus.COMMUNITY_REPORTED.displayLabel,
                isCommunity = true,
                isStale = false,
                corroborationCount = 1,
                explanation = "Voluntarily reported by an authenticated community member."
            )
        }

        // Fail-closed for unexpected verification status on user_submission
        return ResolvedProvenanceBadge(
            status = CommunityProvenanceStatus.STATUS_UNAVAILABLE,
            displayLabel = CommunityProvenanceStatus.STATUS_UNAVAILABLE.displayLabel,
            isCommunity = false,
            isStale = false,
            corroborationCount = 1,
            explanation = "Unrecognized community verification status."
        )
    }

    /**
     * Helper to resolve badge directly from a PricePoint object.
     */
    fun resolveObservationBadge(
        point: PricePoint,
        nowEpochMs: Long = System.currentTimeMillis()
    ): ResolvedProvenanceBadge {
        return resolveProvenanceStatus(
            observationSource = point.observationSource,
            verificationStatus = point.verificationStatus,
            corroborationCount = point.corroborationCount,
            submissionStatus = point.submissionStatus,
            observedAt = point.observedAt ?: point.recordedDate,
            nowEpochMs = nowEpochMs
        )
    }

    /**
     * Parses standard MySQL/ISO timestamp strings to epoch milliseconds using IST (Asia/Kolkata).
     */
    fun parseTimestampToEpochMs(timestamp: String?): Long? {
        if (timestamp.isNullOrBlank()) return null
        val trimmed = timestamp.trim()
        val formatsWithZone = listOf(
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss'Z'"
        )
        for (pattern in formatsWithZone) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.US)
                sdf.isLenient = false
                if (pattern.endsWith("'Z'")) {
                    sdf.timeZone = TimeZone.getTimeZone("UTC")
                }
                val date = sdf.parse(trimmed)
                if (date != null) return date.time
            } catch (_: Exception) {}
        }

        val istFormats = listOf(
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd'T'HH:mm:ss",
            "yyyy-MM-dd"
        )
        val istZone = TimeZone.getTimeZone("Asia/Kolkata")
        for (pattern in istFormats) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.US)
                sdf.isLenient = false
                sdf.timeZone = istZone
                val date = sdf.parse(trimmed)
                if (date != null) return date.time
            } catch (_: Exception) {}
        }
        return null
    }
}
