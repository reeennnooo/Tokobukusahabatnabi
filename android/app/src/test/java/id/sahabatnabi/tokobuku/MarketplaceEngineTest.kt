package id.sahabatnabi.tokobuku

import id.sahabatnabi.tokobuku.data.CartItem
import id.sahabatnabi.tokobuku.data.CatalogFilterState
import id.sahabatnabi.tokobuku.data.CatalogSeed
import id.sahabatnabi.tokobuku.data.CuratorPrefs
import id.sahabatnabi.tokobuku.data.NegotiationResult
import id.sahabatnabi.tokobuku.data.PriceRangeFilter
import id.sahabatnabi.tokobuku.data.SortOption
import id.sahabatnabi.tokobuku.domain.MarketplaceEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MarketplaceEngineTest {

    @Test
    fun formatRupiah_formatsIndonesianThousands() {
        assertEquals("Rp 0", MarketplaceEngine.formatRupiah(0))
        assertEquals("Rp 68.000", MarketplaceEngine.formatRupiah(68_000))
        assertEquals("Rp 1.250.000", MarketplaceEngine.formatRupiah(1_250_000))
    }

    @Test
    fun getDiscountPct_computesAccurateSavings() {
        val laut = CatalogSeed.INITIAL_BOOKS.first { it.id == "bk-1" }
        assertEquals(41, MarketplaceEngine.getDiscountPct(laut))
    }

    @Test
    fun computeCartTotals_appliesBundleDiscountAndPromoAndFreeShipping() {
        val cart = listOf(
            CartItem(bookId = "bk-1", qty = 1), // 68,000
            CartItem(bookId = "bk-2", qty = 1)  // 98,000 -> subtotal 166,000 (>= 150,000 free reguler shipping)
        )
        val totals = MarketplaceEngine.computeCartTotals(
            books = CatalogSeed.INITIAL_BOOKS,
            cart = cart,
            shippingMethod = "reguler",
            appliedPromo = "AKSARA10"
        )
        assertEquals(166_000, totals.subtotal)
        assertEquals(2, totals.totalQty)
        assertEquals(8_300, totals.bundleDiscount) // 5% of 166,000
        assertEquals(15_770, totals.promoDiscount) // 10% of (166,000 - 8,300)
        assertEquals(0, totals.shippingCost)
        assertTrue(totals.qualifiesFreeShip)
        assertEquals(141_930, totals.grandTotal)
    }

    @Test
    fun computeCartTotals_ongkirFreeZeroesSamedayShipping() {
        val cart = listOf(CartItem(bookId = "bk-11", qty = 1)) // 54,000
        val totals = MarketplaceEngine.computeCartTotals(
            books = CatalogSeed.INITIAL_BOOKS,
            cart = cart,
            shippingMethod = "sameday",
            appliedPromo = "ONGKIRFREE"
        )
        assertEquals(0, totals.shippingCost)
        assertEquals(54_000, totals.grandTotal)
    }

    @Test
    fun evaluateNegotiation_handlesAcceptAndCounterOffer() {
        val laut = CatalogSeed.INITIAL_BOOKS.first { it.id == "bk-1" } // price 68k, minOffer 60k
        assertEquals(NegotiationResult.Accepted(62_000), MarketplaceEngine.evaluateNegotiation(laut, 62_000))
        assertEquals(NegotiationResult.CounterOffer(64_000), MarketplaceEngine.evaluateNegotiation(laut, 50_000))
        assertEquals(NegotiationResult.AlreadyAtOrAbovePrice, MarketplaceEngine.evaluateNegotiation(laut, 70_000))
    }

    @Test
    fun scoreBookForCurator_prioritizesMatchingMoodLengthAndBudget() {
        val prefs = CuratorPrefs(mood = "bisnis", length = "short", budget = "hemat")
        val zeroToOne = CatalogSeed.INITIAL_BOOKS.first { it.id == "bk-11" } // bisnis, 224 hal, 54k
        val cosmos = CatalogSeed.INITIAL_BOOKS.first { it.id == "bk-12" } // wawasan/sastra, 432 hal, 124k
        val s1 = MarketplaceEngine.scoreBookForCurator(zeroToOne, prefs)
        val s2 = MarketplaceEngine.scoreBookForCurator(cosmos, prefs)
        assertTrue(s1.score > s2.score)
        assertEquals(99, s1.score.coerceAtMost(99))
    }

    @Test
    fun filterAndSortBooks_filtersCategoryPriceAndSortsAscending() {
        val result = MarketplaceEngine.filterAndSortBooks(
            books = CatalogSeed.INITIAL_BOOKS,
            filter = CatalogFilterState(
                category = "Bisnis & Ekonomi",
                priceRange = PriceRangeFilter.UNDER_75,
                sort = SortOption.PRICE_ASC
            ),
            curator = null
        )
        assertEquals(2, result.size)
        assertEquals("bk-11", result[0].id)
        assertEquals("bk-5", result[1].id)
    }

    @Test
    fun lookupIsbnPreset_andSellEstimatorWork() {
        val found = MarketplaceEngine.lookupIsbnPreset("978-602-033-295-6")
        assertNotNull(found)
        assertEquals("Pulang", found?.title)
        assertNull(MarketplaceEngine.lookupIsbnPreset("0000000000000"))

        val est = MarketplaceEngine.estimateSellPrices(110_000, "Preloved Mulus", 72_000)
        assertEquals(72_000, est.suggestedPrice)
        assertEquals(69_840, est.netPayout)
    }
}
