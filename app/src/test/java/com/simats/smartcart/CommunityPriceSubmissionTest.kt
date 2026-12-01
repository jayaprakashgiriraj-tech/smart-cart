package com.simats.smartcart

import com.simats.smartcart.data.*
import org.junit.Assert.*
import org.junit.Test

class CommunityPriceSubmissionTest {

    @Test
    fun testExtractUrlFromSharedText_cleanUrl() {
        val raw = "https://www.amazon.in/dp/B0BY8MCQ9S"
        val extracted = CommunityPriceSubmissionRepository.extractUrlFromText(raw)
        assertEquals("https://www.amazon.in/dp/B0BY8MCQ9S", extracted)
    }

    @Test
    fun testExtractUrlFromSharedText_withPrefixAndSuffix() {
        val raw = "Look at this deal on Amazon! https://www.amazon.in/dp/B0BY8MCQ9S?ref=share. Check it out."
        val extracted = CommunityPriceSubmissionRepository.extractUrlFromText(raw)
        assertEquals("https://www.amazon.in/dp/B0BY8MCQ9S?ref=share", extracted)
    }

    @Test
    fun testExtractUrlFromSharedText_emptyOrNull() {
        assertNull(CommunityPriceSubmissionRepository.extractUrlFromText(null))
        assertNull(CommunityPriceSubmissionRepository.extractUrlFromText(""))
        assertNull(CommunityPriceSubmissionRepository.extractUrlFromText("No URL here at all"))
    }

    @Test
    fun testAmazonUrl_standardDp_extractsAsinAndCanonicalUrl() {
        val url = "https://www.amazon.in/dp/B0BY8MCQ9S"
        val parsed = CommunityPriceSubmissionRepository.parseRetailerUrl(url)

        assertTrue(parsed.isValid)
        assertEquals("amazon", parsed.platform)
        assertEquals("B0BY8MCQ9S", parsed.itemId)
        assertEquals("https://www.amazon.in/dp/B0BY8MCQ9S", parsed.canonicalUrl)
        assertNull(parsed.errorCode)
    }

    @Test
    fun testAmazonUrl_withSlugAndQueryParams_extractsCleanAsin() {
        val url = "https://www.amazon.in/Samsung-Galaxy-Phantom-Storage-Camera/dp/B0BY8MCQ9S?ref=sr_1_1&keywords=s23"
        val parsed = CommunityPriceSubmissionRepository.parseRetailerUrl(url)

        assertTrue(parsed.isValid)
        assertEquals("amazon", parsed.platform)
        assertEquals("B0BY8MCQ9S", parsed.itemId)
        assertEquals("https://www.amazon.in/dp/B0BY8MCQ9S", parsed.canonicalUrl)
    }

    @Test
    fun testAmazonUrl_gpProduct_format() {
        val url = "https://www.amazon.in/gp/product/B08QTYYNDN"
        val parsed = CommunityPriceSubmissionRepository.parseRetailerUrl(url)

        assertTrue(parsed.isValid)
        assertEquals("amazon", parsed.platform)
        assertEquals("B08QTYYNDN", parsed.itemId)
        assertEquals("https://www.amazon.in/dp/B08QTYYNDN", parsed.canonicalUrl)
    }

    @Test
    fun testAmazonUrl_foreignDomain_rejected() {
        val url = "https://www.amazon.com/dp/B0BY8MCQ9S"
        val parsed = CommunityPriceSubmissionRepository.parseRetailerUrl(url)

        assertFalse(parsed.isValid)
        assertEquals("FOREIGN_AMAZON_DOMAIN", parsed.errorCode)
        assertTrue(parsed.errorMessage?.contains("amazon.in") == true)
    }

    @Test
    fun testAmazonUrl_searchPage_rejected() {
        val url = "https://www.amazon.in/s?k=samsung+galaxy+s23"
        val parsed = CommunityPriceSubmissionRepository.parseRetailerUrl(url)

        assertFalse(parsed.isValid)
        assertEquals("INVALID_AMAZON_PRODUCT_URL", parsed.errorCode)
    }

    @Test
    fun testFlipkartUrl_standardProductPath_extractsPidAndCanonicalUrl() {
        val url = "https://www.flipkart.com/samsung-galaxy-s23-5g-phantom-black-128-gb/p/itm5b94ef418eb64"
        val parsed = CommunityPriceSubmissionRepository.parseRetailerUrl(url)

        assertTrue(parsed.isValid)
        assertEquals("flipkart", parsed.platform)
        assertEquals("itm5b94ef418eb64", parsed.itemId)
        assertEquals("https://www.flipkart.com/p/itm5b94ef418eb64", parsed.canonicalUrl)
    }

    @Test
    fun testFlipkartUrl_queryPid_extractsPid() {
        val url = "https://www.flipkart.com/item/p/itm12345678901234?pid=ACCF123456789012&marketplace=FLIPKART"
        val parsed = CommunityPriceSubmissionRepository.parseRetailerUrl(url)

        assertTrue(parsed.isValid)
        assertEquals("flipkart", parsed.platform)
        assertNotNull(parsed.itemId)
    }

    @Test
    fun testFlipkartUrl_searchPage_rejected() {
        val url = "https://www.flipkart.com/search?q=samsung+s23"
        val parsed = CommunityPriceSubmissionRepository.parseRetailerUrl(url)

        assertFalse(parsed.isValid)
        assertEquals("INVALID_FLIPKART_PRODUCT_URL", parsed.errorCode)
    }

    @Test
    fun testShortener_amznto_rejected() {
        val url = "https://amzn.to/3xyz123"
        val parsed = CommunityPriceSubmissionRepository.parseRetailerUrl(url)

        assertFalse(parsed.isValid)
        assertEquals("SHORTENED_URL_FORBIDDEN", parsed.errorCode)
        assertTrue(parsed.errorMessage?.contains("Shortened URLs") == true)
    }

    @Test
    fun testShortener_fkrtit_rejected() {
        val url = "https://fkrt.it/xyz456"
        val parsed = CommunityPriceSubmissionRepository.parseRetailerUrl(url)

        assertFalse(parsed.isValid)
        assertEquals("SHORTENED_URL_FORBIDDEN", parsed.errorCode)
    }

    @Test
    fun testShortener_bitly_rejected() {
        val url = "https://bit.ly/deal123"
        val parsed = CommunityPriceSubmissionRepository.parseRetailerUrl(url)

        assertFalse(parsed.isValid)
        assertEquals("SHORTENED_URL_FORBIDDEN", parsed.errorCode)
    }

    @Test
    fun testUnsupportedDomain_rejected() {
        val url = "https://www.ebay.com/itm/123456789012"
        val parsed = CommunityPriceSubmissionRepository.parseRetailerUrl(url)

        assertFalse(parsed.isValid)
        assertEquals("UNSUPPORTED_RETAILER_DOMAIN", parsed.errorCode)
    }

    @Test
    fun testMatchCatalogProduct_amazonAsin_matchesS23() {
        val url = "https://www.amazon.in/dp/B0BY8MCQ9S"
        val parsed = CommunityPriceSubmissionRepository.parseRetailerUrl(url)
        val matched = CommunityPriceSubmissionRepository.matchCatalogProduct(parsed)

        assertTrue("Should match Samsung Galaxy S23 from catalog", matched.isMatched)
        assertNotNull(matched.product)
        assertEquals("mob_s23", matched.product?.id)
        assertEquals("Samsung Galaxy S23", matched.product?.name)
        assertEquals(49999, matched.referencePrice)
    }

    @Test
    fun testMatchCatalogProduct_flipkartPid_matchesS23() {
        val url = "https://www.flipkart.com/samsung-galaxy-s23-5g-phantom-black-128-gb/p/itm5b94ef418eb64"
        val parsed = CommunityPriceSubmissionRepository.parseRetailerUrl(url)
        val matched = CommunityPriceSubmissionRepository.matchCatalogProduct(parsed)

        assertTrue("Should match Samsung Galaxy S23 from Flipkart PID", matched.isMatched)
        assertNotNull(matched.product)
        assertEquals("mob_s23", matched.product?.id)
        assertEquals(51999, matched.referencePrice)
    }

    @Test
    fun testMatchCatalogProduct_unknownAsin_returnsUnmatched() {
        val url = "https://www.amazon.in/dp/B000000000"
        val parsed = CommunityPriceSubmissionRepository.parseRetailerUrl(url)
        val matched = CommunityPriceSubmissionRepository.matchCatalogProduct(parsed)

        assertFalse(matched.isMatched)
        assertNull(matched.product)
    }

    @Test
    fun testProvenanceBadge_unverified_labelsAsCommunityReported() {
        val result = CommunitySubmissionResult(
            isSuccess = true,
            message = "Observation submitted",
            verificationStatus = "unverified",
            isCorroborated = false,
            submissionStatus = "accepted"
        )

        assertEquals("Community Reported", result.provenanceBadgeLabel)
    }

    @Test
    fun testProvenanceBadge_corroborated_labelsAsCorroboratedByCommunity() {
        val result = CommunitySubmissionResult(
            isSuccess = true,
            message = "Observation submitted and corroborated",
            verificationStatus = "corroborated",
            corroborationCount = 2,
            isCorroborated = true,
            submissionStatus = "accepted"
        )

        assertEquals("Corroborated by Community", result.provenanceBadgeLabel)
    }

    @Test
    fun testProvenanceBadge_quarantinedAnomaly_labelsAsUnderReview() {
        val result = CommunitySubmissionResult(
            isSuccess = true,
            message = "Observation quarantined for anomaly review",
            verificationStatus = "unverified",
            isCorroborated = false,
            submissionStatus = "quarantined_anomaly"
        )

        assertEquals("Community Reported (Under Review)", result.provenanceBadgeLabel)
    }

    @Test
    fun testProvenanceBadge_neverContainsVerifiedOrOfficial() {
        val cases = listOf(
            CommunitySubmissionResult(isSuccess = true, message = "", verificationStatus = "unverified", isCorroborated = false, submissionStatus = "accepted"),
            CommunitySubmissionResult(isSuccess = true, message = "", verificationStatus = "corroborated", isCorroborated = true, submissionStatus = "accepted"),
            CommunitySubmissionResult(isSuccess = true, message = "", verificationStatus = "unverified", isCorroborated = false, submissionStatus = "quarantined_anomaly")
        )

        for (res in cases) {
            val label = res.provenanceBadgeLabel
            assertFalse("Badge label '$label' must NEVER contain 'Verified'", label.contains("Verified", ignoreCase = true))
            assertFalse("Badge label '$label' must NEVER contain 'Official'", label.contains("Official", ignoreCase = true))
            assertFalse("Badge label '$label' must NEVER contain 'Live Retailer Price'", label.contains("Live Retailer Price", ignoreCase = true))
        }
    }

    @Test
    fun testResolveAmazonProductUrl_knownProduct_returnsDirectUrl() {
        val amzUrl = CommunityPriceSubmissionRepository.resolveAmazonProductUrl("mob_s23")
        assertNotNull(amzUrl)
        assertEquals("https://www.amazon.in/dp/B0BY8MCQ9S", amzUrl)
    }

    @Test
    fun testResolveAmazonProductUrl_unknownProduct_returnsNull() {
        val amzUrl = CommunityPriceSubmissionRepository.resolveAmazonProductUrl("unknown_product_999")
        assertNull(amzUrl)
    }

    @Test
    fun testCommunitySubmissionRequest_contextFields() {
        val reqDefault = CommunitySubmissionRequest(
            productId = "mob_s23",
            url = "https://www.amazon.in/dp/B0BY8MCQ9S",
            observedPrice = 49999
        )
        assertFalse(reqDefault.isPrimeOffer)
        assertNull(reqDefault.couponText)
        assertFalse(reqDefault.isVariantConfirmed)

        val reqCustom = CommunitySubmissionRequest(
            productId = "mob_s23",
            url = "https://www.amazon.in/dp/B0BY8MCQ9S",
            observedPrice = 48999,
            isPrimeOffer = true,
            couponText = "₹1000 coupon applied",
            isVariantConfirmed = true
        )
        assertTrue(reqCustom.isPrimeOffer)
        assertEquals("₹1000 coupon applied", reqCustom.couponText)
        assertTrue(reqCustom.isVariantConfirmed)
    }

    @Test
    fun testResolveProvenanceStatus_communityReported() {
        val now = 1700000000000L
        val recentDate = "2023-11-14 20:00:00"
        val badge = CommunityPriceSubmissionRepository.resolveProvenanceStatus(
            observationSource = "user_submission",
            verificationStatus = "unverified",
            submissionStatus = "accepted",
            corroborationCount = 1,
            observedAt = recentDate,
            nowEpochMs = now
        )

        assertEquals(CommunityProvenanceStatus.COMMUNITY_REPORTED, badge.status)
        assertEquals("Community Reported", badge.displayLabel)
        assertTrue(badge.isCommunity)
        assertFalse(badge.isStale)
    }

    @Test
    fun testResolveProvenanceStatus_corroboratedByCommunity() {
        val now = 1700000000000L
        val recentDate = "2023-11-14 20:00:00"
        val badge = CommunityPriceSubmissionRepository.resolveProvenanceStatus(
            observationSource = "user_submission",
            verificationStatus = "corroborated",
            submissionStatus = "accepted",
            corroborationCount = 3,
            observedAt = recentDate,
            nowEpochMs = now
        )

        assertEquals(CommunityProvenanceStatus.CORROBORATED_BY_COMMUNITY, badge.status)
        assertEquals("Corroborated by Community", badge.displayLabel)
        assertTrue(badge.isCommunity)
        assertEquals(3, badge.corroborationCount)
    }

    @Test
    fun testResolveProvenanceStatus_underReviewQuarantined() {
        val now = 1700000000000L
        val badge = CommunityPriceSubmissionRepository.resolveProvenanceStatus(
            observationSource = "user_submission",
            verificationStatus = "unverified",
            submissionStatus = "quarantined_anomaly",
            corroborationCount = 1,
            observedAt = "2023-11-14 20:00:00",
            nowEpochMs = now
        )

        assertEquals(CommunityProvenanceStatus.UNDER_REVIEW, badge.status)
        assertEquals("Under Review", badge.displayLabel)
        assertTrue(badge.isCommunity)
    }

    @Test
    fun testResolveProvenanceStatus_underReviewFlagged() {
        val now = 1700000000000L
        val badge = CommunityPriceSubmissionRepository.resolveProvenanceStatus(
            observationSource = "user_submission",
            verificationStatus = "flagged_anomaly",
            submissionStatus = "accepted",
            corroborationCount = 1,
            observedAt = "2023-11-14 20:00:00",
            nowEpochMs = now
        )

        assertEquals(CommunityProvenanceStatus.UNDER_REVIEW, badge.status)
        assertEquals("Under Review", badge.displayLabel)
    }

    @Test
    fun testResolveProvenanceStatus_staleReportOlderThan7Days() {
        val now = 1700000000000L
        val tenDaysAgoStr = "2023-11-04 22:13:20"

        val badge = CommunityPriceSubmissionRepository.resolveProvenanceStatus(
            observationSource = "user_submission",
            verificationStatus = "unverified",
            submissionStatus = "accepted",
            corroborationCount = 1,
            observedAt = tenDaysAgoStr,
            nowEpochMs = now
        )

        assertEquals(CommunityProvenanceStatus.STALE_REPORT, badge.status)
        assertEquals("Stale Report", badge.displayLabel)
        assertTrue(badge.isStale)
    }

    @Test
    fun testResolveProvenanceStatus_missingMetadata_returnsStatusUnavailable() {
        val badge = CommunityPriceSubmissionRepository.resolveProvenanceStatus(
            observationSource = null,
            verificationStatus = null,
            submissionStatus = null,
            corroborationCount = null,
            observedAt = null
        )

        assertEquals(CommunityProvenanceStatus.STATUS_UNAVAILABLE, badge.status)
        assertEquals("Community status unavailable", badge.displayLabel)
        assertFalse(badge.isCommunity)
    }

    @Test
    fun testResolveObservationBadge_withPricePoint() {
        val pt = PricePoint(
            label = "14 Nov",
            platform = "amazon",
            price = 49999,
            formattedPrice = "₹49,999",
            observationSource = "user_submission",
            verificationStatus = "corroborated",
            corroborationCount = 4
        )
        val badge = CommunityPriceSubmissionRepository.resolveObservationBadge(pt)
        assertEquals(CommunityProvenanceStatus.CORROBORATED_BY_COMMUNITY, badge.status)
        assertEquals(4, badge.corroborationCount)
    }

    @Test
    fun testProvenanceBadgeLabels_strictCompliance_neverClaimOfficialOrLive() {
        val allBadges = listOf(
            CommunityProvenanceStatus.NO_COMMUNITY_REPORTS,
            CommunityProvenanceStatus.COMMUNITY_REPORTED,
            CommunityProvenanceStatus.CORROBORATED_BY_COMMUNITY,
            CommunityProvenanceStatus.UNDER_REVIEW,
            CommunityProvenanceStatus.STALE_REPORT,
            CommunityProvenanceStatus.LEGACY_RECORD,
            CommunityProvenanceStatus.RETAILER_FEED,
            CommunityProvenanceStatus.STATUS_UNAVAILABLE
        )

        for (status in allBadges) {
            val label = status.displayLabel
            assertFalse("Display label '$label' must not claim 'Live Amazon Price'", label.contains("Live Amazon Price", ignoreCase = true))
            assertFalse("Display label '$label' must not claim 'Official Amazon Price'", label.contains("Official Amazon Price", ignoreCase = true))
            assertFalse("Display label '$label' must not claim 'Verified Retailer Price'", label.contains("Verified Retailer Price", ignoreCase = true))
            assertFalse("Display label '$label' must not contain 'Verified'", label.contains("Verified", ignoreCase = true))
        }
    }

    @Test
    fun testResolveProvenanceStatus_retailerApiVerified_returnsRetailerFeedWithoutVerifiedWord() {
        val badge = CommunityPriceSubmissionRepository.resolveProvenanceStatus(
            observationSource = "retailer_api",
            verificationStatus = "verified",
            submissionStatus = "accepted",
            corroborationCount = 1,
            observedAt = "2026-11-30 10:00:00"
        )

        assertEquals(CommunityProvenanceStatus.RETAILER_FEED, badge.status)
        assertEquals("Retailer Feed", badge.displayLabel)
        assertFalse(badge.isCommunity)
        assertFalse("displayLabel must not contain 'Verified'", badge.displayLabel.contains("Verified", ignoreCase = true))
    }

    @Test
    fun testResolveProvenanceStatus_retailerApiUnverified_neverInfersVerifiedRetailer() {
        val badge = CommunityPriceSubmissionRepository.resolveProvenanceStatus(
            observationSource = "retailer_api",
            verificationStatus = "unverified",
            submissionStatus = null,
            corroborationCount = 1,
            observedAt = "2026-11-30 10:00:00"
        )

        assertEquals(CommunityProvenanceStatus.STATUS_UNAVAILABLE, badge.status)
        assertEquals("Community status unavailable", badge.displayLabel)
        assertFalse(badge.isCommunity)
    }

    @Test
    fun testResolveProvenanceStatus_legacyImportUnverified_neverClassifiedAsCommunityReported() {
        val badge = CommunityPriceSubmissionRepository.resolveProvenanceStatus(
            observationSource = "legacy_import",
            verificationStatus = "unverified",
            submissionStatus = null,
            corroborationCount = 1,
            observedAt = "2026-11-30 10:00:00"
        )

        assertEquals(CommunityProvenanceStatus.LEGACY_RECORD, badge.status)
        assertEquals("Legacy Import", badge.displayLabel)
        assertFalse(badge.isCommunity)
        assertNotEquals("Community Reported", badge.displayLabel)
        assertFalse(badge.displayLabel.contains("Verified", ignoreCase = true))
    }

    @Test
    fun testResolveProvenanceStatus_missingSource_returnsStatusUnavailable() {
        val badge = CommunityPriceSubmissionRepository.resolveProvenanceStatus(
            observationSource = null,
            verificationStatus = "unverified",
            submissionStatus = null,
            corroborationCount = 1,
            observedAt = "2026-11-30 10:00:00"
        )

        assertEquals(CommunityProvenanceStatus.STATUS_UNAVAILABLE, badge.status)
        assertEquals("Community status unavailable", badge.displayLabel)
        assertFalse(badge.isCommunity)
    }

    @Test
    fun testResolveProvenanceStatus_missingVerificationStatus_returnsStatusUnavailable() {
        val badge = CommunityPriceSubmissionRepository.resolveProvenanceStatus(
            observationSource = "user_submission",
            verificationStatus = null,
            submissionStatus = null,
            corroborationCount = 1,
            observedAt = "2026-11-30 10:00:00"
        )

        assertEquals(CommunityProvenanceStatus.STATUS_UNAVAILABLE, badge.status)
        assertEquals("Community status unavailable", badge.displayLabel)
        assertFalse(badge.isCommunity)
    }

    @Test
    fun testParseSubmissionResponse_rootLevelCorroboratedResponse_notDowngraded() {
        val req = CommunitySubmissionRequest(
            productId = "mob_s23",
            url = "https://www.amazon.in/dp/B0BY8MCQ9S",
            observedPrice = 49999,
            isPrimeOffer = true,
            couponText = "₹500 coupon"
        )

        val rootJsonMap = mapOf<String, Any?>(
            "status" to "success",
            "success" to true,
            "submission_id" to 105L,
            "observation_id" to 42L,
            "product_id" to "mob_s23",
            "platform" to "amazon",
            "observed_price" to 49999,
            "verification_status" to "corroborated",
            "corroboration_count" to 3,
            "is_corroborated" to true,
            "submission_status" to "accepted",
            "offer_context_persisted" to true,
            "message" to "Price observation corroborated by multiple independent users."
        )

        val result = CommunityPriceSubmissionRepository.parseSubmissionResponseMap(req, rootJsonMap)
        assertTrue(result.isSuccess)
        assertEquals(105L, result.submissionId)
        assertEquals(42L, result.observationId)
        assertEquals("corroborated", result.verificationStatus)
        assertEquals(3, result.corroborationCount)
        assertTrue(result.isCorroborated)
        assertEquals("accepted", result.submissionStatus)
        assertTrue(result.offerContextPersisted)
        assertEquals("Corroborated by Community", result.provenanceBadgeLabel)
    }

    @Test
    fun testParseSubmissionResponse_rootLevelQuarantinedResponse_preservedAndDoesNotInventVerification() {
        val req = CommunitySubmissionRequest(
            productId = "mob_s23",
            url = "https://www.amazon.in/dp/B0BY8MCQ9S",
            observedPrice = 10000
        )

        val rootJsonMap = mapOf<String, Any?>(
            "status" to "success",
            "success" to true,
            "submission_id" to 106L,
            "observation_id" to null,
            "product_id" to "mob_s23",
            "platform" to "amazon",
            "observed_price" to 10000,
            "submission_status" to "quarantined_anomaly",
            "offer_context_persisted" to false,
            "message" to "Observation recorded for review."
        )

        val result = CommunityPriceSubmissionRepository.parseSubmissionResponseMap(req, rootJsonMap)
        assertTrue(result.isSuccess)
        assertEquals(106L, result.submissionId)
        assertNull(result.observationId)
        assertNull(result.verificationStatus)
        assertFalse(result.isCorroborated)
        assertEquals("quarantined_anomaly", result.submissionStatus)
        assertFalse(result.offerContextPersisted)
        assertEquals("Community Reported (Under Review)", result.provenanceBadgeLabel)
    }

    @Test
    fun testParseSubmissionResponse_errorCodesHandled() {
        val req = CommunitySubmissionRequest(
            productId = "mob_s23",
            url = "https://www.amazon.in/dp/B0BY8MCQ9S",
            observedPrice = 49999
        )

        val schemaErr = CommunityPriceSubmissionRepository.parseSubmissionResponseMap(
            req,
            mapOf("status" to "error", "success" to false, "error_code" to "OFFER_CONTEXT_SCHEMA_UNAVAILABLE")
        )
        assertFalse(schemaErr.isSuccess)
        assertEquals("OFFER_CONTEXT_SCHEMA_UNAVAILABLE", schemaErr.errorCode)
        assertTrue(schemaErr.message.contains("Migration 005"))

        val boolErr = CommunityPriceSubmissionRepository.parseSubmissionResponseMap(
            req,
            mapOf("status" to "error", "success" to false, "error_code" to "INVALID_BOOLEAN_VALUE", "message" to "Field 'in_stock' must be a valid boolean.")
        )
        assertFalse(boolErr.isSuccess)
        assertEquals("INVALID_BOOLEAN_VALUE", boolErr.errorCode)
    }

    @Test
    fun testBuildSubmissionPayloadMap_includesOfferContextWithoutProtectedFields() {
        val req = CommunitySubmissionRequest(
            productId = "mob_s23",
            url = "https://www.amazon.in/dp/B0BY8MCQ9S",
            observedPrice = 49999,
            inStock = false,
            sellerName = "Appario Retail",
            isPrimeOffer = true,
            couponText = "  ₹500 Bank Offer  "
        )

        val payload = CommunityPriceSubmissionRepository.buildSubmissionPayloadMap(req)
        assertEquals("mob_s23", payload["product_id"])
        assertEquals(false, payload["in_stock"])
        assertEquals(true, payload["is_prime_offer"])
        assertEquals("₹500 Bank Offer", payload["coupon_discount_text"])
        assertFalse(payload.containsKey("user_id"))
        assertFalse(payload.containsKey("verification_status"))
        assertFalse(payload.containsKey("corroboration_count"))
        assertFalse(payload.containsKey("alert_eligible"))
    }

    @Test
    fun testResolveObservationBadge_missingMetadataPricePoint_resolvesStatusUnavailable() {
        val pt = PricePoint(
            label = "30 Nov",
            platform = "amazon",
            price = 49999,
            formattedPrice = "₹49,999",
            observationSource = null,
            verificationStatus = null,
            corroborationCount = null
        )
        val badge = CommunityPriceSubmissionRepository.resolveObservationBadge(pt)
        assertEquals(CommunityProvenanceStatus.STATUS_UNAVAILABLE, badge.status)
        assertEquals("Community status unavailable", badge.displayLabel)
        assertFalse(badge.isCommunity)
    }
}
