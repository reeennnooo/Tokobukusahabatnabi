package id.sahabatnabi.tokobuku.domain

import id.sahabatnabi.tokobuku.data.Book
import id.sahabatnabi.tokobuku.data.CartItem
import id.sahabatnabi.tokobuku.data.CartTotals
import id.sahabatnabi.tokobuku.data.CatalogFilterState
import id.sahabatnabi.tokobuku.data.CatalogSeed
import id.sahabatnabi.tokobuku.data.CuratorMatch
import id.sahabatnabi.tokobuku.data.CuratorPrefs
import id.sahabatnabi.tokobuku.data.EnrichedCartItem
import id.sahabatnabi.tokobuku.data.IsbnPreset
import id.sahabatnabi.tokobuku.data.NegotiationResult
import id.sahabatnabi.tokobuku.data.PriceRangeFilter
import id.sahabatnabi.tokobuku.data.SellPriceEstimate
import id.sahabatnabi.tokobuku.data.SortOption
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

object MarketplaceEngine {

    fun formatRupiah(amount: Int): String {
        val negative = amount < 0
        val digits = kotlin.math.abs(amount).toString()
        val sb = StringBuilder()
        for (i in digits.indices) {
            if (i > 0 && (digits.length - i) % 3 == 0) {
                sb.append('.')
            }
            sb.append(digits[i])
        }
        return if (negative) "-Rp $sb" else "Rp $sb"
    }

    fun getDiscountPct(book: Book): Int {
        if (book.retailPrice <= 0 || book.retailPrice <= book.price) return 0
        return (((book.retailPrice - book.price).toDouble() / book.retailPrice.toDouble()) * 100.0).roundToInt()
    }

    fun scoreBookForCurator(book: Book, prefs: CuratorPrefs): CuratorMatch {
        var score = 58
        val reasons = mutableListOf<String>()

        if (book.moods.contains(prefs.mood)) {
            score += 24
            val moodReason = when (prefs.mood) {
                "sastra" -> "Sesuai selera cerita mendalam"
                "growth" -> "Pas untuk upgrade kebiasaan"
                "bisnis" -> "Relevan untuk karier & strategi"
                "wawasan" -> "Kaya wawasan & ilmu baru"
                else -> "Sesuai tujuan baca"
            }
            reasons.add(moodReason)
        }

        val len = if (book.pages > 0) book.pages else 300
        val lenMatch = (prefs.length == "short" && len < 300) ||
            (prefs.length == "medium" && len in 300..450) ||
            (prefs.length == "long" && len > 450)
        if (lenMatch) {
            score += 10
            reasons.add("Tebal pas ($len hal)")
        }

        val budgetMatch = (prefs.budget == "hemat" && book.price <= 85_000) ||
            (prefs.budget == "menengah" && book.price <= 140_000) ||
            prefs.budget == "bebas"
        if (budgetMatch) {
            score += 8
            reasons.add("Masuk anggaran")
        } else {
            score -= 10
        }

        return CuratorMatch(
            score = min(99, max(55, score)),
            reason = reasons.firstOrNull() ?: "Rating pembaca tinggi"
        )
    }

    fun filterAndSortBooks(
        books: List<Book>,
        filter: CatalogFilterState,
        curator: CuratorPrefs?
    ): List<Book> {
        val q = filter.search.trim().lowercase()
        val filtered = books.filter { book ->
            if (filter.category != "Semua" && book.category != filter.category) return@filter false
            if (filter.condition != "all" && book.condition != filter.condition) return@filter false
            if (filter.discountOnly && getDiscountPct(book) < 30) return@filter false
            if (filter.negoOnly && !book.negotiable) return@filter false
            when (filter.priceRange) {
                PriceRangeFilter.ALL -> Unit
                PriceRangeFilter.UNDER_75 -> if (book.price >= 75_000) return@filter false
                PriceRangeFilter.FROM_75_TO_130 -> if (book.price < 75_000 || book.price > 130_000) return@filter false
                PriceRangeFilter.OVER_130 -> if (book.price <= 130_000) return@filter false
            }
            if (q.isNotEmpty()) {
                val hay = "${book.title} ${book.author} ${book.isbn} ${book.category} ${book.city} ${book.seller}".lowercase()
                if (!hay.contains(q)) return@filter false
            }
            true
        }

        return if (curator != null) {
            filtered.sortedByDescending { scoreBookForCurator(it, curator).score }
        } else {
            when (filter.sort) {
                SortOption.PRICE_ASC -> filtered.sortedBy { it.price }
                SortOption.PRICE_DESC -> filtered.sortedByDescending { it.price }
                SortOption.RATING_DESC -> filtered.sortedByDescending { it.rating }
                SortOption.NEWEST -> filtered.sortedByDescending { it.createdAt }
                SortOption.FEATURED -> filtered.sortedByDescending { it.reviewsCount }
            }
        }
    }

    fun computeCartTotals(
        books: List<Book>,
        cart: List<CartItem>,
        shippingMethod: String,
        appliedPromo: String?
    ): CartTotals {
        val bookById = books.associateBy { it.id }
        var subtotal = 0
        var totalQty = 0
        val enriched = mutableListOf<EnrichedCartItem>()

        for (item in cart) {
            val book = bookById[item.bookId] ?: continue
            val unitPrice = item.customPrice ?: book.price
            subtotal += unitPrice * item.qty
            totalQty += item.qty
            enriched.add(
                EnrichedCartItem(
                    book = book,
                    qty = item.qty,
                    unitPrice = unitPrice,
                    isDealPrice = item.customPrice != null
                )
            )
        }

        val bundleDiscount = if (totalQty >= 2) (subtotal * 0.05).roundToInt() else 0

        val shippingBase = when (shippingMethod) {
            "sameday" -> 28_000
            "pickup" -> 0
            else -> 16_000
        }
        val qualifiesFreeShip = subtotal >= CatalogSeed.FREE_SHIPPING_THRESHOLD
        var shippingCost = if (qualifiesFreeShip && shippingMethod == "reguler") 0 else shippingBase

        var promoDiscount = 0
        val promo = appliedPromo?.trim()?.uppercase()?.let { CatalogSeed.PROMO_CODES[it] }
        if (promo != null) {
            if (promo.isPercent) {
                promoDiscount = ((subtotal - bundleDiscount) * (promo.value / 100.0)).roundToInt()
            } else {
                shippingCost = 0
            }
        }

        val grandTotal = max(0, subtotal - bundleDiscount - promoDiscount + shippingCost)
        return CartTotals(
            items = enriched,
            subtotal = subtotal,
            totalQty = totalQty,
            bundleDiscount = bundleDiscount,
            promoDiscount = promoDiscount,
            shippingCost = shippingCost,
            grandTotal = grandTotal,
            qualifiesFreeShip = qualifiesFreeShip
        )
    }

    fun evaluateNegotiation(book: Book, offer: Int): NegotiationResult {
        if (offer <= 0) return NegotiationResult.Invalid
        if (offer >= book.price) return NegotiationResult.AlreadyAtOrAbovePrice

        val floor = book.minOffer ?: (book.price * 0.85).roundToInt()
        return if (offer >= floor) {
            NegotiationResult.Accepted(offer)
        } else {
            val midpoint = ((floor + book.price) / 2.0)
            val roundedCounter = ((midpoint / 1000.0).roundToInt() * 1000).coerceAtLeast(1000)
            NegotiationResult.CounterOffer(roundedCounter)
        }
    }

    fun estimateSellPrices(retailPrice: Int, condition: String, sellPrice: Int): SellPriceEstimate {
        val ratio = when (condition) {
            "Baru Segel" -> 0.92
            "Langka / Kolektor" -> 1.15
            else -> 0.65
        }
        val safeRetail = if (retailPrice > 0) retailPrice else 100_000
        val suggested = ((safeRetail * ratio) / 1000.0).roundToInt() * 1000
        val safeSell = max(0, sellPrice)
        val net = (safeSell * 0.97).roundToInt()
        return SellPriceEstimate(suggestedPrice = suggested, netPayout = net)
    }

    fun lookupIsbnPreset(rawIsbn: String): IsbnPreset? {
        val clean = rawIsbn.filter { it.isDigit() }
        return CatalogSeed.ISBN_PRESETS.firstOrNull { it.isbn == clean }
    }
}
