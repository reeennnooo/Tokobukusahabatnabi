package id.sahabatnabi.tokobuku.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.sahabatnabi.tokobuku.ui.screens.AccountScreen
import id.sahabatnabi.tokobuku.ui.screens.AdminPanelScreen
import id.sahabatnabi.tokobuku.ui.screens.BookDetailScreen
import id.sahabatnabi.tokobuku.ui.screens.CartCheckoutScreen
import id.sahabatnabi.tokobuku.ui.screens.CatalogScreen
import id.sahabatnabi.tokobuku.ui.screens.CuratorScreen
import id.sahabatnabi.tokobuku.ui.screens.SellBookScreen
import id.sahabatnabi.tokobuku.ui.screens.ShelfScreen
import id.sahabatnabi.tokobuku.ui.theme.AksaraThemeTokens
import id.sahabatnabi.tokobuku.ui.theme.EditorialSerif
import id.sahabatnabi.tokobuku.viewmodel.DetailTab
import id.sahabatnabi.tokobuku.viewmodel.MainTab
import id.sahabatnabi.tokobuku.viewmodel.MarketplaceViewModel
import id.sahabatnabi.tokobuku.viewmodel.ShelfTab

@Composable
fun TokoBukuApp(viewModel: MarketplaceViewModel) {
    val state by viewModel.uiState.collectAsState()
    val colors = AksaraThemeTokens.colors
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.notice?.id) {
        val notice = state.notice ?: return@LaunchedEffect
        snackbarHostState.currentSnackbarData?.dismiss()
        snackbarHostState.showSnackbar(
            message = notice.message,
            duration = SnackbarDuration.Short
        )
        viewModel.clearNotice()
    }

    // Smart Android Back handling across overlays & tabs
    BackHandler(
        enabled = state.showCartOverlay ||
            state.showAdminOverlay ||
            state.activeDetailBookId != null ||
            state.activeTab != MainTab.CATALOG
    ) {
        when {
            state.showCartOverlay -> viewModel.closeCart()
            state.showAdminOverlay -> viewModel.closeAdminPanel()
            state.activeDetailBookId != null -> viewModel.closeBookDetail()
            state.activeTab != MainTab.CATALOG -> viewModel.selectTab(MainTab.CATALOG)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = colors.background,
            topBar = {
                Surface(
                    color = colors.background,
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = colors.primary,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Filled.MenuBook,
                                        contentDescription = null,
                                        tint = colors.primaryForeground,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Toko Buku Sahabat Nabi",
                                    fontFamily = EditorialSerif,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = colors.foreground
                                )
                                Text(
                                    text = "Aksara · Pasar Buku Baru & Preloved",
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = colors.mutedForeground
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(onClick = { viewModel.openAdminPanel() }) {
                                Icon(
                                    Icons.Filled.AdminPanelSettings,
                                    contentDescription = "Panel Admin",
                                    tint = colors.foreground,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Surface(
                                onClick = { viewModel.openCart() },
                                shape = RoundedCornerShape(10.dp),
                                color = colors.card,
                                border = BorderStroke(1.dp, colors.border)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.ShoppingCart,
                                        contentDescription = "Keranjang",
                                        tint = colors.foreground,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = state.totalCartItems.toString(),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.foreground
                                    )
                                }
                            }
                        }
                    }
                }
            },
            bottomBar = {
                NavigationBar(
                    containerColor = colors.card,
                    tonalElevation = 4.dp
                ) {
                    val items = listOf(
                        Triple(MainTab.CATALOG, Icons.Filled.MenuBook, 0),
                        Triple(MainTab.CURATOR, Icons.Filled.AutoAwesome, 0),
                        Triple(MainTab.SELL, Icons.Filled.AddCircleOutline, 0),
                        Triple(MainTab.SHELF, Icons.Filled.Bookmarks, state.wishlist.size),
                        Triple(MainTab.ACCOUNT, Icons.Filled.Person, 0)
                    )
                    items.forEach { (tab, icon, badgeCount) ->
                        val selected = state.activeTab == tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (tab == MainTab.SELL) viewModel.openSellFlow()
                                else viewModel.selectTab(tab)
                            },
                            icon = {
                                if (badgeCount > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge(
                                                containerColor = colors.primary,
                                                contentColor = colors.primaryForeground
                                            ) {
                                                Text(badgeCount.toString(), fontSize = 10.sp)
                                            }
                                        }
                                    ) {
                                        Icon(icon, contentDescription = tab.label)
                                    }
                                } else {
                                    Icon(icon, contentDescription = tab.label)
                                }
                            },
                            label = {
                                Text(tab.label, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = colors.primary,
                                selectedTextColor = colors.primary,
                                indicatorColor = colors.secondary,
                                unselectedIconColor = colors.mutedForeground,
                                unselectedTextColor = colors.mutedForeground
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.background)
                    .padding(innerPadding)
            ) {
                when (state.activeTab) {
                    MainTab.CATALOG -> CatalogScreen(
                        state = state,
                        onSearchChange = viewModel::updateSearch,
                        onSelectCategory = viewModel::selectCategory,
                        onSelectCondition = viewModel::selectCondition,
                        onToggleDiscount = viewModel::toggleDiscountOnly,
                        onToggleNego = viewModel::toggleNegoOnly,
                        onSelectPriceRange = viewModel::selectPriceRange,
                        onSelectSort = viewModel::selectSort,
                        onResetFilters = viewModel::resetAllFilters,
                        onOpenCurator = { viewModel.selectTab(MainTab.CURATOR) },
                        onClearCurator = viewModel::clearCurator,
                        onOpenSell = viewModel::openSellFlow,
                        onOpenBookDetail = { id, tab -> viewModel.openBookDetail(id, tab) },
                        onToggleWishlist = viewModel::toggleWishlist,
                        onAddToCart = { id -> viewModel.addToCart(id) }
                    )

                    MainTab.CURATOR -> CuratorScreen(
                        books = state.books,
                        draftPrefs = state.draftCurator,
                        activeCurator = state.curator,
                        onUpdateDraft = viewModel::updateDraftCurator,
                        onApplyCurator = viewModel::applyCurator,
                        onClearCurator = viewModel::clearCurator,
                        onOpenBook = { id -> viewModel.openBookDetail(id, DetailTab.OVERVIEW) }
                    )

                    MainTab.SELL -> SellBookScreen(
                        currentUser = state.currentUser,
                        onOpenAccountForSeller = { viewModel.selectTab(MainTab.ACCOUNT) },
                        onShowMessage = { msg -> viewModel.showMessage(msg) },
                        onPublishBook = viewModel::publishBookListing
                    )

                    MainTab.SHELF -> ShelfScreen(
                        state = state,
                        onSelectTab = viewModel::openShelfTab,
                        onOpenBook = { id -> viewModel.openBookDetail(id, DetailTab.OVERVIEW) },
                        onAddToCart = { id -> viewModel.addToCart(id) },
                        onToggleWishlist = viewModel::toggleWishlist,
                        onDeleteListing = viewModel::deleteUserListing,
                        onOpenSell = viewModel::openSellFlow
                    )

                    MainTab.ACCOUNT -> AccountScreen(
                        state = state,
                        onRegister = viewModel::registerSeller,
                        onLogin = viewModel::loginSeller,
                        onQuickSwitchUser = viewModel::quickSwitchUser,
                        onLogout = viewModel::logoutSeller,
                        onGoToSell = { viewModel.selectTab(MainTab.SELL) },
                        onGoToListings = { viewModel.openShelfTab(ShelfTab.LISTINGS) },
                        onOpenAdminPanel = { viewModel.openAdminPanel() }
                    )
                }
            }
        }

        // Full-Screen Overlays (Detail, Cart, Admin)
        val detailBook = state.activeDetailBookId?.let { id -> state.books.firstOrNull { it.id == id } }
        if (detailBook != null) {
            BookDetailScreen(
                book = detailBook,
                isWished = state.wishlist.contains(detailBook.id),
                activeTab = state.detailTab,
                excerptFontSizeSp = state.excerptFontSizeSp,
                onClose = viewModel::closeBookDetail,
                onToggleWishlist = { viewModel.toggleWishlist(detailBook.id) },
                onSelectTab = viewModel::selectDetailTab,
                onAdjustExcerptFont = viewModel::adjustExcerptFontSize,
                onAddToCart = { customPrice, openCart ->
                    viewModel.addToCart(detailBook.id, customPrice = customPrice, openCartAfter = openCart)
                },
                onSubmitReview = { name, rating, text ->
                    viewModel.addBookReview(detailBook.id, name, rating, text)
                }
            )
        }

        if (state.showCartOverlay) {
            CartCheckoutScreen(
                state = state,
                onClose = viewModel::closeCart,
                onUpdateQty = viewModel::updateCartQty,
                onApplyPromo = viewModel::applyPromoCode,
                onSelectShipping = viewModel::selectShippingMethod,
                onSelectPayment = viewModel::selectPaymentMethod,
                onSetStep = viewModel::setCartStep,
                onCompleteCheckout = viewModel::completeCheckout,
                onGoToOrders = { viewModel.openShelfTab(ShelfTab.ORDERS) }
            )
        }

        if (state.showAdminOverlay) {
            AdminPanelScreen(
                state = state,
                onClose = viewModel::closeAdminPanel,
                onLoginPin = viewModel::loginAdminWithPin,
                onQuickLogin = viewModel::quickAdminLogin,
                onLogoutAdmin = viewModel::logoutAdmin,
                onSelectTab = viewModel::selectAdminTab,
                onUpdateSearch = viewModel::updateAdminSearch,
                onOpenAddForm = viewModel::adminOpenAddForm,
                onOpenEditForm = viewModel::adminOpenEditForm,
                onCloseForm = viewModel::adminCloseBookForm,
                onAdjustStock = viewModel::adminAdjustStock,
                onSaveBook = viewModel::adminSaveBook,
                onDeleteBook = viewModel::adminDeleteBook,
                onResetCatalog = viewModel::adminResetCatalog,
                onDeleteUser = viewModel::adminDeleteUser,
                onUpdateOrderStatus = viewModel::adminUpdateOrderStatus
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 12.dp)
        )
    }
}
