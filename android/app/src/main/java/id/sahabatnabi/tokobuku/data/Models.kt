package id.sahabatnabi.tokobuku.data

import kotlinx.serialization.Serializable

@Serializable
data class CoverPalette(
    val id: String,
    val bgHex: String,
    val accentHex: String,
    val inkHex: String,
    val motif: String
)

@Serializable
data class BookReview(
    val user: String,
    val rating: Int,
    val text: String,
    val date: String
)

@Serializable
data class Book(
    val id: String,
    val title: String,
    val author: String,
    val category: String,
    val condition: String,
    val price: Int,
    val retailPrice: Int,
    val rating: Double = 5.0,
    val reviewsCount: Int = 1,
    val pages: Int = 300,
    val year: Int = 2024,
    val publisher: String = "Pustaka Aksara",
    val isbn: String = "",
    val language: String = "Indonesia",
    val city: String = "Jakarta Selatan",
    val seller: String = "Pustaka Sahabat Nabi",
    val sellerType: String = "Pustaka / Toko Buku",
    val sellerPhone: String = "",
    val ownerUserId: String? = null,
    val sellerRating: Double = 5.0,
    val negotiable: Boolean = false,
    val minOffer: Int? = null,
    val stock: Int = 1,
    val paletteId: String = "ocean",
    val moods: List<String> = listOf("sastra"),
    val conditionNotes: List<String> = emptyList(),
    val synopsis: String = "",
    val excerpt: String = "",
    val reviews: List<BookReview> = emptyList(),
    val isUserListing: Boolean = false,
    val createdAt: Long = 0L
)

@Serializable
data class CartItem(
    val bookId: String,
    val qty: Int,
    val customPrice: Int? = null
)

@Serializable
data class OrderItem(
    val title: String,
    val qty: Int,
    val price: Int
)

@Serializable
data class Order(
    val id: String,
    val date: String,
    val buyerName: String,
    val address: String,
    val payment: String,
    val shipping: String,
    val status: String,
    val total: Int,
    val items: List<OrderItem>
)

@Serializable
data class SellerUser(
    val id: String,
    val name: String,
    val sellerType: String,
    val email: String,
    val phone: String = "",
    val city: String = "Jakarta",
    val password: String,
    val joinedAt: String
)

@Serializable
data class PersistedMarketplaceState(
    val books: List<Book>,
    val cart: List<CartItem> = emptyList(),
    val wishlist: List<String> = emptyList(),
    val orders: List<Order> = emptyList(),
    val users: List<SellerUser> = emptyList(),
    val currentUserId: String? = null
)

data class IsbnPreset(
    val isbn: String,
    val title: String,
    val author: String,
    val category: String,
    val pages: Int,
    val retailPrice: Int,
    val synopsis: String,
    val paletteId: String
)

data class PromoCode(
    val code: String,
    val isPercent: Boolean,
    val value: Int,
    val label: String
)

data class CuratorPrefs(
    val mood: String = "sastra",
    val length: String = "medium",
    val budget: String = "menengah"
)

data class CuratorMatch(
    val score: Int,
    val reason: String
)

enum class PriceRangeFilter(val label: String) {
    ALL("Semua Harga"),
    UNDER_75("< Rp 75rb"),
    FROM_75_TO_130("Rp 75rb – 130rb"),
    OVER_130("> Rp 130rb")
}

enum class SortOption(val label: String) {
    FEATURED("Terpopuler"),
    PRICE_ASC("Termurah"),
    PRICE_DESC("Tertinggi"),
    RATING_DESC("Rating Tertinggi"),
    NEWEST("Terbaru")
}

data class CatalogFilterState(
    val search: String = "",
    val category: String = "Semua",
    val condition: String = "all",
    val discountOnly: Boolean = false,
    val negoOnly: Boolean = false,
    val priceRange: PriceRangeFilter = PriceRangeFilter.ALL,
    val sort: SortOption = SortOption.FEATURED
)

data class EnrichedCartItem(
    val book: Book,
    val qty: Int,
    val unitPrice: Int,
    val isDealPrice: Boolean
)

data class CartTotals(
    val items: List<EnrichedCartItem>,
    val subtotal: Int,
    val totalQty: Int,
    val bundleDiscount: Int,
    val promoDiscount: Int,
    val shippingCost: Int,
    val grandTotal: Int,
    val qualifiesFreeShip: Boolean
)

sealed interface NegotiationResult {
    data object Invalid : NegotiationResult
    data object AlreadyAtOrAbovePrice : NegotiationResult
    data class Accepted(val dealPrice: Int) : NegotiationResult
    data class CounterOffer(val counterPrice: Int) : NegotiationResult
}

data class SellPriceEstimate(
    val suggestedPrice: Int,
    val netPayout: Int
)
