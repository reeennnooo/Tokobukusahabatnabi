package id.sahabatnabi.tokobuku.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import id.sahabatnabi.tokobuku.data.Book
import id.sahabatnabi.tokobuku.data.BookReview
import id.sahabatnabi.tokobuku.data.CartItem
import id.sahabatnabi.tokobuku.data.CatalogFilterState
import id.sahabatnabi.tokobuku.data.CatalogSeed
import id.sahabatnabi.tokobuku.data.CuratorPrefs
import id.sahabatnabi.tokobuku.data.Order
import id.sahabatnabi.tokobuku.data.OrderItem
import id.sahabatnabi.tokobuku.data.PersistedMarketplaceState
import id.sahabatnabi.tokobuku.data.PriceRangeFilter
import id.sahabatnabi.tokobuku.data.SellerUser
import id.sahabatnabi.tokobuku.data.SortOption
import id.sahabatnabi.tokobuku.data.MarketplaceStorage
import id.sahabatnabi.tokobuku.domain.MarketplaceEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

enum class MainTab(val label: String) {
    CATALOG("Katalog"),
    CURATOR("Kurator"),
    SELL("Jual"),
    SHELF("Rak Saya"),
    ACCOUNT("Akun")
}

enum class DetailTab(val label: String) {
    OVERVIEW("Ringkasan"),
    EXCERPT("Intip Bab 1"),
    REVIEWS("Ulasan")
}

enum class CartStep {
    ITEMS,
    CHECKOUT,
    SUCCESS
}

enum class ShelfTab(val label: String) {
    WISHLIST("Wishlist"),
    LISTINGS("Lapak Saya"),
    ORDERS("Pesanan")
}

enum class AdminTab(val label: String) {
    BOOKS("Kelola Buku"),
    SELLERS("Penjual"),
    ORDERS("Pesanan")
}

data class SnackbarNotice(
    val id: Long = System.currentTimeMillis(),
    val message: String,
    val isError: Boolean = false
)

data class MarketplaceUiState(
    val books: List<Book> = CatalogSeed.INITIAL_BOOKS,
    val cart: List<CartItem> = emptyList(),
    val wishlist: List<String> = CatalogSeed.INITIAL_WISHLIST,
    val orders: List<Order> = emptyList(),
    val users: List<SellerUser> = CatalogSeed.DEFAULT_USERS,
    val currentUserId: String? = null,
    val activeTab: MainTab = MainTab.CATALOG,
    val filter: CatalogFilterState = CatalogFilterState(),
    val curator: CuratorPrefs? = null,
    val draftCurator: CuratorPrefs = CuratorPrefs(),
    val activeDetailBookId: String? = null,
    val detailTab: DetailTab = DetailTab.OVERVIEW,
    val excerptFontSizeSp: Int = 15,
    val showCartOverlay: Boolean = false,
    val cartStep: CartStep = CartStep.ITEMS,
    val appliedPromo: String? = null,
    val shippingMethod: String = "reguler",
    val paymentMethod: String = "QRIS Instan",
    val lastOrder: Order? = null,
    val shelfTab: ShelfTab = ShelfTab.WISHLIST,
    val showAdminOverlay: Boolean = false,
    val adminAuthenticated: Boolean = false,
    val adminTab: AdminTab = AdminTab.BOOKS,
    val adminSearch: String = "",
    val adminEditingBookId: String? = null,
    val adminFormOpen: Boolean = false,
    val authPendingSell: Boolean = false,
    val notice: SnackbarNotice? = null
) {
    val currentUser: SellerUser?
        get() = users.firstOrNull { it.id == currentUserId }

    val totalCartItems: Int
        get() = cart.sumOf { it.qty }
}

class MarketplaceViewModel(application: Application) : AndroidViewModel(application) {
    private val storage = MarketplaceStorage(application.applicationContext)

    private val _uiState = MutableStateFlow(loadInitialUiState())
    val uiState: StateFlow<MarketplaceUiState> = _uiState.asStateFlow()

    private fun loadInitialUiState(): MarketplaceUiState {
        val saved = storage.load()
        return MarketplaceUiState(
            books = saved.books,
            cart = saved.cart,
            wishlist = saved.wishlist,
            orders = saved.orders,
            users = saved.users,
            currentUserId = saved.currentUserId
        )
    }

    private fun persist(state: MarketplaceUiState) {
        storage.save(
            PersistedMarketplaceState(
                books = state.books,
                cart = state.cart,
                wishlist = state.wishlist,
                orders = state.orders,
                users = state.users,
                currentUserId = state.currentUserId
            )
        )
    }

    private fun notify(message: String, isError: Boolean = false) {
        _uiState.update {
            it.copy(notice = SnackbarNotice(System.nanoTime(), message, isError))
        }
    }

    fun showMessage(message: String, isError: Boolean = false) {
        notify(message, isError)
    }

    fun clearNotice() {
        _uiState.update { it.copy(notice = null) }
    }

    // --- Navigation ---
    fun selectTab(tab: MainTab) {
        _uiState.update {
            it.copy(
                activeTab = tab,
                authPendingSell = if (tab != MainTab.ACCOUNT) false else it.authPendingSell
            )
        }
    }

    fun openSellFlow() {
        val user = _uiState.value.currentUser
        if (user == null) {
            _uiState.update {
                it.copy(activeTab = MainTab.ACCOUNT, authPendingSell = true)
            }
            notify("Daftar atau masuk akun penjual terlebih dahulu untuk menayangkan buku.")
        } else {
            _uiState.update { it.copy(activeTab = MainTab.SELL, authPendingSell = false) }
        }
    }

    fun openShelfTab(tab: ShelfTab) {
        _uiState.update {
            it.copy(
                activeTab = MainTab.SHELF,
                shelfTab = tab,
                showCartOverlay = false,
                activeDetailBookId = null
            )
        }
    }

    // --- Catalog Filters ---
    fun updateSearch(query: String) {
        _uiState.update { it.copy(filter = it.filter.copy(search = query)) }
    }

    fun selectCategory(category: String) {
        _uiState.update { it.copy(filter = it.filter.copy(category = category)) }
    }

    fun selectCondition(condition: String) {
        _uiState.update { it.copy(filter = it.filter.copy(condition = condition)) }
    }

    fun toggleDiscountOnly() {
        _uiState.update { it.copy(filter = it.filter.copy(discountOnly = !it.filter.discountOnly)) }
    }

    fun toggleNegoOnly() {
        _uiState.update { it.copy(filter = it.filter.copy(negoOnly = !it.filter.negoOnly)) }
    }

    fun selectPriceRange(range: PriceRangeFilter) {
        _uiState.update { it.copy(filter = it.filter.copy(priceRange = range)) }
    }

    fun selectSort(sort: SortOption) {
        _uiState.update { it.copy(filter = it.filter.copy(sort = sort), curator = null) }
    }

    fun resetAllFilters() {
        _uiState.update {
            it.copy(
                filter = CatalogFilterState(),
                curator = null
            )
        }
    }

    // --- Curator ---
    fun updateDraftCurator(mood: String? = null, length: String? = null, budget: String? = null) {
        _uiState.update {
            it.copy(
                draftCurator = it.draftCurator.copy(
                    mood = mood ?: it.draftCurator.mood,
                    length = length ?: it.draftCurator.length,
                    budget = budget ?: it.draftCurator.budget
                )
            )
        }
    }

    fun applyCurator() {
        _uiState.update {
            it.copy(
                curator = it.draftCurator,
                activeTab = MainTab.CATALOG
            )
        }
        notify("Kurator Pintar menampilkan buku paling cocok untukmu!")
    }

    fun clearCurator() {
        _uiState.update { it.copy(curator = null) }
    }

    // --- Wishlist ---
    fun toggleWishlist(bookId: String) {
        var added = false
        _uiState.update { state ->
            val next = state.wishlist.toMutableList()
            if (next.contains(bookId)) {
                next.remove(bookId)
                added = false
            } else {
                next.add(bookId)
                added = true
            }
            state.copy(wishlist = next).also(::persist)
        }
        notify(if (added) "Disimpan ke Wishlist" else "Dihapus dari Wishlist")
    }

    // --- Book Detail ---
    fun openBookDetail(bookId: String, initialTab: DetailTab = DetailTab.OVERVIEW) {
        _uiState.update {
            it.copy(
                activeDetailBookId = bookId,
                detailTab = initialTab
            )
        }
    }

    fun closeBookDetail() {
        _uiState.update { it.copy(activeDetailBookId = null) }
    }

    fun selectDetailTab(tab: DetailTab) {
        _uiState.update { it.copy(detailTab = tab) }
    }

    fun adjustExcerptFontSize(delta: Int) {
        _uiState.update {
            it.copy(excerptFontSizeSp = (it.excerptFontSizeSp + delta).coerceIn(13, 20))
        }
    }

    fun addBookReview(bookId: String, userName: String, rating: Int, text: String) {
        val cleanName = userName.trim()
        val cleanText = text.trim()
        if (cleanName.isEmpty() || cleanText.isEmpty()) return

        _uiState.update { state ->
            val updatedBooks = state.books.map { book ->
                if (book.id != bookId) book
                else {
                    val newReviews = listOf(BookReview(cleanName, rating.coerceIn(1, 5), cleanText, "Baru saja")) + book.reviews
                    book.copy(
                        reviews = newReviews,
                        reviewsCount = book.reviewsCount + 1
                    )
                }
            }
            state.copy(books = updatedBooks).also(::persist)
        }
        notify("Ulasan berhasil ditambahkan!")
    }

    // --- Cart & Checkout ---
    fun addToCart(bookId: String, customPrice: Int? = null, openCartAfter: Boolean = false) {
        val book = _uiState.value.books.firstOrNull { it.id == bookId } ?: return
        if (book.stock <= 0) {
            notify("Maaf, stok \"${book.title}\" sedang habis.", isError = true)
            return
        }
        _uiState.update { state ->
            val nextCart = state.cart.toMutableList()
            val idx = nextCart.indexOfFirst { it.bookId == bookId }
            if (idx >= 0) {
                val existing = nextCart[idx]
                nextCart[idx] = existing.copy(
                    qty = min(book.stock.coerceAtLeast(1), existing.qty + 1),
                    customPrice = customPrice ?: existing.customPrice
                )
            } else {
                nextCart.add(CartItem(bookId = bookId, qty = 1, customPrice = customPrice))
            }
            state.copy(
                cart = nextCart,
                showCartOverlay = if (openCartAfter) true else state.showCartOverlay,
                cartStep = if (openCartAfter) CartStep.ITEMS else state.cartStep,
                activeDetailBookId = if (openCartAfter) null else state.activeDetailBookId
            ).also(::persist)
        }
        notify("\"${book.title}\" masuk ke keranjang")
    }

    fun updateCartQty(bookId: String, delta: Int) {
        _uiState.update { state ->
            val book = state.books.firstOrNull { it.id == bookId }
            val maxStock = (book?.stock ?: 10).coerceAtLeast(1)
            val nextCart = state.cart.mapNotNull { item ->
                if (item.bookId != bookId) item
                else {
                    val nextQty = (item.qty + delta).coerceAtMost(maxStock)
                    if (nextQty <= 0) null else item.copy(qty = nextQty)
                }
            }
            state.copy(cart = nextCart).also(::persist)
        }
    }

    fun openCart() {
        _uiState.update { it.copy(showCartOverlay = true, cartStep = CartStep.ITEMS) }
    }

    fun closeCart() {
        _uiState.update { it.copy(showCartOverlay = false) }
    }

    fun setCartStep(step: CartStep) {
        _uiState.update { it.copy(cartStep = step) }
    }

    fun applyPromoCode(rawCode: String) {
        val code = rawCode.trim().uppercase()
        if (code.isEmpty()) {
            _uiState.update { it.copy(appliedPromo = null) }
            return
        }
        if (!CatalogSeed.PROMO_CODES.containsKey(code)) {
            notify("Kode tidak valid. Coba AKSARA10 atau ONGKIRFREE", isError = true)
            return
        }
        _uiState.update { it.copy(appliedPromo = code) }
        notify("Promo $code berhasil diterapkan!")
    }

    fun selectShippingMethod(method: String) {
        _uiState.update { it.copy(shippingMethod = method) }
    }

    fun selectPaymentMethod(method: String) {
        _uiState.update { it.copy(paymentMethod = method) }
    }

    fun completeCheckout(buyerName: String, address: String) {
        val state = _uiState.value
        val totals = MarketplaceEngine.computeCartTotals(
            books = state.books,
            cart = state.cart,
            shippingMethod = state.shippingMethod,
            appliedPromo = state.appliedPromo
        )
        if (totals.items.isEmpty()) return

        val cleanName = buyerName.trim().ifEmpty { "Pembeli Aksara" }
        val cleanAddress = address.trim().ifEmpty { "Indonesia" }
        val orderId = "AKS-${Random.nextInt(100000, 999999)}"
        val dateStr = formatTodayId()

        val order = Order(
            id = orderId,
            date = dateStr,
            buyerName = cleanName,
            address = cleanAddress,
            payment = state.paymentMethod,
            shipping = state.shippingMethod,
            status = "Dikemas Penjual",
            total = totals.grandTotal,
            items = totals.items.map { OrderItem(it.book.title, it.qty, it.unitPrice) }
        )

        _uiState.update { cur ->
            val updatedBooks = cur.books.map { book ->
                val orderedQty = cur.cart.firstOrNull { it.bookId == book.id }?.qty ?: 0
                if (orderedQty > 0) book.copy(stock = (book.stock - orderedQty).coerceAtLeast(0))
                else book
            }
            cur.copy(
                books = updatedBooks,
                orders = listOf(order) + cur.orders,
                lastOrder = order,
                cart = emptyList(),
                appliedPromo = null,
                cartStep = CartStep.SUCCESS
            ).also(::persist)
        }
        notify("Pesanan $orderId berhasil dibuat!")
    }

    // --- Sell Book ---
    fun publishBookListing(
        sellerName: String,
        sellerType: String,
        title: String,
        author: String,
        category: String,
        publisher: String,
        city: String,
        pages: Int,
        year: Int,
        stock: Int,
        condition: String,
        retailPrice: Int,
        price: Int,
        negotiable: Boolean,
        isbn: String,
        synopsis: String,
        paletteId: String
    ) {
        val user = _uiState.value.currentUser
        val cleanTitle = title.trim()
        val cleanAuthor = author.trim()
        if (cleanTitle.isEmpty() || cleanAuthor.isEmpty()) {
            notify("Judul buku dan penulis wajib diisi.", isError = true)
            return
        }
        val cleanSeller = sellerName.trim().ifEmpty { user?.name ?: "Lapak Anda" }
        val cleanCity = city.trim().ifEmpty { user?.city ?: "Jakarta" }
        val cleanPublisher = publisher.trim().ifEmpty { "Koleksi Penjual Aksara" }
        val cleanIsbn = isbn.trim().ifEmpty { "978602${Random.nextInt(1000000, 9999999)}" }
        val cleanSynopsis = synopsis.trim().ifEmpty {
            "Buku $cleanTitle karya $cleanAuthor dalam kondisi ${condition.lowercase()}, siap dikirim dengan kemasan aman."
        }
        val safePrice = price.coerceAtLeast(1000)
        val safeRetail = retailPrice.coerceAtLeast(safePrice)

        val newBook = Book(
            id = "usr-${System.currentTimeMillis()}",
            title = cleanTitle,
            author = cleanAuthor,
            category = category,
            condition = condition,
            price = safePrice,
            retailPrice = safeRetail,
            rating = 5.0,
            reviewsCount = 1,
            pages = pages.coerceIn(20, 3000),
            year = year.coerceIn(1900, 2035),
            publisher = cleanPublisher,
            isbn = cleanIsbn,
            language = "Indonesia",
            city = cleanCity,
            seller = cleanSeller,
            sellerType = sellerType,
            sellerPhone = user?.phone ?: "",
            ownerUserId = user?.id,
            sellerRating = 5.0,
            negotiable = negotiable,
            minOffer = ((safePrice * 0.88) / 1000.0).roundToInt() * 1000,
            stock = stock.coerceAtLeast(1),
            paletteId = paletteId,
            moods = listOf("sastra", "growth"),
            conditionNotes = listOf(
                "Kondisi: $condition",
                "Dijual oleh $cleanSeller ($sellerType)",
                "Siap kirim dari $cleanCity"
            ),
            synopsis = cleanSynopsis,
            excerpt = cleanSynopsis,
            reviews = emptyList(),
            isUserListing = true,
            createdAt = System.currentTimeMillis()
        )

        _uiState.update { state ->
            state.copy(
                books = listOf(newBook) + state.books,
                filter = CatalogFilterState(sort = SortOption.NEWEST),
                curator = null,
                activeTab = MainTab.CATALOG
            ).also(::persist)
        }
        notify("\"$cleanTitle\" atas nama $cleanSeller tayang di katalog!")
    }

    fun deleteUserListing(bookId: String) {
        val target = _uiState.value.books.firstOrNull { it.id == bookId }
        _uiState.update { state ->
            state.copy(
                books = state.books.filterNot { it.id == bookId },
                cart = state.cart.filterNot { it.bookId == bookId },
                wishlist = state.wishlist.filterNot { it == bookId }
            ).also(::persist)
        }
        notify("\"${target?.title ?: "Buku"}\" ditarik dari lapak")
    }

    // --- User / Seller Auth ---
    fun registerSeller(
        name: String,
        sellerType: String,
        email: String,
        phone: String,
        city: String,
        password: String
    ): Boolean {
        val cleanName = name.trim()
        val cleanEmail = email.trim().lowercase()
        val cleanCity = city.trim().ifEmpty { "Jakarta" }
        if (cleanName.isEmpty() || cleanEmail.isEmpty() || password.length < 4) {
            notify("Lengkapi nama, email/username, dan kata sandi min. 4 karakter.", isError = true)
            return false
        }
        if (_uiState.value.users.any { it.email.equals(cleanEmail, ignoreCase = true) }) {
            notify("Email/username sudah terdaftar. Silakan masuk di tab Masuk.", isError = true)
            return false
        }

        val newUser = SellerUser(
            id = "usr-${System.currentTimeMillis()}",
            name = cleanName,
            sellerType = sellerType,
            email = cleanEmail,
            phone = phone.trim(),
            city = cleanCity,
            password = password,
            joinedAt = formatTodayId()
        )

        val goSell = _uiState.value.authPendingSell
        _uiState.update { state ->
            state.copy(
                users = listOf(newUser) + state.users,
                currentUserId = newUser.id,
                authPendingSell = false,
                activeTab = if (goSell) MainTab.SELL else state.activeTab
            ).also(::persist)
        }
        notify("Selamat datang, ${newUser.name}! Akun penjual aktif.")
        return true
    }

    fun loginSeller(identifier: String, password: String): Boolean {
        val cleanId = identifier.trim().lowercase()
        val found = _uiState.value.users.firstOrNull {
            (it.email.lowercase() == cleanId || it.name.lowercase() == cleanId) && it.password == password
        }
        if (found == null) {
            notify("Email/nama atau kata sandi tidak cocok.", isError = true)
            return false
        }
        val goSell = _uiState.value.authPendingSell
        _uiState.update { state ->
            state.copy(
                currentUserId = found.id,
                authPendingSell = false,
                activeTab = if (goSell) MainTab.SELL else state.activeTab
            ).also(::persist)
        }
        notify("Berhasil masuk sebagai ${found.name}")
        return true
    }

    fun quickSwitchUser(userId: String) {
        val found = _uiState.value.users.firstOrNull { it.id == userId } ?: return
        val goSell = _uiState.value.authPendingSell
        _uiState.update { state ->
            state.copy(
                currentUserId = found.id,
                authPendingSell = false,
                activeTab = if (goSell) MainTab.SELL else state.activeTab
            ).also(::persist)
        }
        notify("Masuk sebagai ${found.name}")
    }

    fun logoutSeller() {
        _uiState.update { state ->
            state.copy(currentUserId = null).also(::persist)
        }
        notify("Anda telah keluar dari akun penjual")
    }

    // --- Admin Panel ---
    fun openAdminPanel(tab: AdminTab = AdminTab.BOOKS) {
        _uiState.update { it.copy(showAdminOverlay = true, adminTab = tab) }
    }

    fun closeAdminPanel() {
        _uiState.update { it.copy(showAdminOverlay = false) }
    }

    fun selectAdminTab(tab: AdminTab) {
        _uiState.update { it.copy(adminTab = tab) }
    }

    fun updateAdminSearch(query: String) {
        _uiState.update { it.copy(adminSearch = query) }
    }

    fun loginAdminWithPin(pin: String) {
        if (pin.trim() != CatalogSeed.ADMIN_PIN) {
            notify("PIN Admin salah. Gunakan PIN default: admin123", isError = true)
            return
        }
        _uiState.update { it.copy(adminAuthenticated = true) }
        notify("Berhasil masuk Panel Admin")
    }

    fun quickAdminLogin() {
        _uiState.update { it.copy(adminAuthenticated = true) }
        notify("Masuk Panel Admin berhasil")
    }

    fun logoutAdmin() {
        _uiState.update {
            it.copy(
                adminAuthenticated = false,
                adminFormOpen = false,
                adminEditingBookId = null
            )
        }
        notify("Panel Admin dikunci")
    }

    fun adminOpenAddForm() {
        _uiState.update { it.copy(adminFormOpen = true, adminEditingBookId = null) }
    }

    fun adminOpenEditForm(bookId: String) {
        _uiState.update { it.copy(adminFormOpen = true, adminEditingBookId = bookId) }
    }

    fun adminCloseBookForm() {
        _uiState.update { it.copy(adminFormOpen = false, adminEditingBookId = null) }
    }

    fun adminAdjustStock(bookId: String, delta: Int) {
        _uiState.update { state ->
            val updated = state.books.map { book ->
                if (book.id == bookId) book.copy(stock = (book.stock + delta).coerceAtLeast(0))
                else book
            }
            state.copy(books = updated).also(::persist)
        }
    }

    fun adminSaveBook(
        editingId: String?,
        title: String,
        author: String,
        category: String,
        publisher: String,
        year: Int,
        pages: Int,
        isbn: String,
        seller: String,
        sellerType: String,
        city: String,
        condition: String,
        price: Int,
        retailPrice: Int,
        stock: Int,
        negotiable: Boolean,
        synopsis: String,
        paletteId: String
    ) {
        val cleanTitle = title.trim()
        val cleanAuthor = author.trim()
        if (cleanTitle.isEmpty() || cleanAuthor.isEmpty()) {
            notify("Judul dan penulis wajib diisi.", isError = true)
            return
        }
        val cleanSeller = seller.trim().ifEmpty { "Aksara Official Store" }
        val cleanCity = city.trim().ifEmpty { "Jakarta Selatan" }
        val cleanPublisher = publisher.trim().ifEmpty { "Pustaka Aksara" }
        val cleanIsbn = isbn.trim().ifEmpty { "978602${Random.nextInt(1000000, 9999999)}" }
        val cleanSynopsis = synopsis.trim().ifEmpty {
            "Buku $cleanTitle karya $cleanAuthor, kondisi ${condition.lowercase()}."
        }
        val safePrice = price.coerceAtLeast(1000)
        val safeRetail = retailPrice.coerceAtLeast(safePrice)

        _uiState.update { state ->
            val nextBooks = if (editingId != null) {
                state.books.map { existing ->
                    if (existing.id != editingId) existing
                    else existing.copy(
                        title = cleanTitle,
                        author = cleanAuthor,
                        category = category,
                        publisher = cleanPublisher,
                        year = year,
                        pages = pages,
                        isbn = cleanIsbn,
                        seller = cleanSeller,
                        sellerType = sellerType,
                        city = cleanCity,
                        condition = condition,
                        price = safePrice,
                        retailPrice = safeRetail,
                        stock = stock.coerceAtLeast(0),
                        negotiable = negotiable,
                        synopsis = cleanSynopsis,
                        paletteId = paletteId
                    )
                }
            } else {
                val created = Book(
                    id = "adm-${System.currentTimeMillis()}",
                    title = cleanTitle,
                    author = cleanAuthor,
                    category = category,
                    condition = condition,
                    price = safePrice,
                    retailPrice = safeRetail,
                    rating = 5.0,
                    reviewsCount = 1,
                    pages = pages,
                    year = year,
                    publisher = cleanPublisher,
                    isbn = cleanIsbn,
                    language = "Indonesia",
                    city = cleanCity,
                    seller = cleanSeller,
                    sellerType = sellerType,
                    sellerRating = 5.0,
                    negotiable = negotiable,
                    minOffer = ((safePrice * 0.88) / 1000.0).roundToInt() * 1000,
                    stock = stock.coerceAtLeast(0),
                    paletteId = paletteId,
                    moods = listOf("sastra", "wawasan"),
                    conditionNotes = listOf(
                        "Kondisi: $condition",
                        "Ditambahkan melalui Panel Admin",
                        "Siap kirim dari $cleanCity"
                    ),
                    synopsis = cleanSynopsis,
                    excerpt = cleanSynopsis,
                    reviews = emptyList(),
                    createdAt = System.currentTimeMillis()
                )
                listOf(created) + state.books
            }
            state.copy(
                books = nextBooks,
                adminFormOpen = false,
                adminEditingBookId = null
            ).also(::persist)
        }
        notify(if (editingId != null) "Buku \"$cleanTitle\" diperbarui!" else "Buku \"$cleanTitle\" ditambahkan ke katalog!")
    }

    fun adminDeleteBook(bookId: String) {
        val target = _uiState.value.books.firstOrNull { it.id == bookId }
        _uiState.update { state ->
            state.copy(
                books = state.books.filterNot { it.id == bookId },
                cart = state.cart.filterNot { it.bookId == bookId },
                wishlist = state.wishlist.filterNot { it == bookId }
            ).also(::persist)
        }
        notify("\"${target?.title ?: "Buku"}\" dihapus dari katalog")
    }

    fun adminResetCatalog() {
        _uiState.update { state ->
            state.copy(books = CatalogSeed.INITIAL_BOOKS).also(::persist)
        }
        notify("Katalog dikembalikan ke 12 buku bawaan")
    }

    fun adminDeleteUser(userId: String) {
        _uiState.update { state ->
            state.copy(
                users = state.users.filterNot { it.id == userId },
                currentUserId = if (state.currentUserId == userId) null else state.currentUserId
            ).also(::persist)
        }
        notify("Akun penjual dihapus")
    }

    fun adminUpdateOrderStatus(orderId: String, newStatus: String) {
        _uiState.update { state ->
            val updated = state.orders.map { order ->
                if (order.id == orderId) order.copy(status = newStatus) else order
            }
            state.copy(orders = updated).also(::persist)
        }
        notify("Status pesanan $orderId diubah ke \"$newStatus\"")
    }

    private fun formatTodayId(): String {
        return SimpleDateFormat("d MMM yyyy", Locale("id", "ID")).format(Date())
    }
}
