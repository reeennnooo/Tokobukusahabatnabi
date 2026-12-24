package id.sahabatnabi.tokobuku.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.sahabatnabi.tokobuku.data.Book
import id.sahabatnabi.tokobuku.data.CatalogSeed
import id.sahabatnabi.tokobuku.data.CuratorMatch
import id.sahabatnabi.tokobuku.data.PriceRangeFilter
import id.sahabatnabi.tokobuku.data.SortOption
import id.sahabatnabi.tokobuku.domain.MarketplaceEngine
import id.sahabatnabi.tokobuku.ui.components.EditorialBookCover
import id.sahabatnabi.tokobuku.ui.theme.AksaraThemeTokens
import id.sahabatnabi.tokobuku.ui.theme.EditorialSerif
import id.sahabatnabi.tokobuku.viewmodel.DetailTab
import id.sahabatnabi.tokobuku.viewmodel.MarketplaceUiState

@Composable
fun CatalogScreen(
    state: MarketplaceUiState,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (String) -> Unit,
    onSelectCondition: (String) -> Unit,
    onToggleDiscount: () -> Unit,
    onToggleNego: () -> Unit,
    onSelectPriceRange: (PriceRangeFilter) -> Unit,
    onSelectSort: (SortOption) -> Unit,
    onResetFilters: () -> Unit,
    onOpenCurator: () -> Unit,
    onClearCurator: () -> Unit,
    onOpenSell: () -> Unit,
    onOpenBookDetail: (String, DetailTab) -> Unit,
    onToggleWishlist: (String) -> Unit,
    onAddToCart: (String) -> Unit
) {
    val colors = AksaraThemeTokens.colors
    var showAdvancedFilters by remember { mutableStateOf(false) }
    var showPriceMenu by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }

    val filteredBooks = remember(state.books, state.filter, state.curator) {
        MarketplaceEngine.filterAndSortBooks(state.books, state.filter, state.curator)
    }
    val spotlightBooks = remember(state.books) {
        listOfNotNull(
            state.books.getOrNull(0),
            state.books.getOrNull(2),
            state.books.getOrNull(11)
        )
    }
    val hasActiveFilters = state.filter.search.isNotBlank() ||
        state.filter.category != "Semua" ||
        state.filter.condition != "all" ||
        state.filter.discountOnly ||
        state.filter.negoOnly ||
        state.filter.priceRange != PriceRangeFilter.ALL

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        // Search Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = state.filter.search,
                    onValueChange = onSearchChange,
                    modifier = Modifier.weight(1f),
                    placeholder = {
                        Text(
                            "Cari judul, penulis, ISBN, kota...",
                            fontSize = 13.sp,
                            color = colors.placeholder,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Filled.Search,
                            contentDescription = "Cari",
                            tint = colors.mutedForeground,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        if (state.filter.search.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(
                                    Icons.Filled.Close,
                                    contentDescription = "Hapus pencarian",
                                    tint = colors.mutedForeground,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = colors.card,
                        unfocusedContainerColor = colors.card,
                        focusedBorderColor = colors.primary,
                        unfocusedBorderColor = colors.border,
                        focusedTextColor = colors.foreground,
                        unfocusedTextColor = colors.foreground
                    )
                )

                Surface(
                    onClick = { showAdvancedFilters = !showAdvancedFilters },
                    shape = RoundedCornerShape(12.dp),
                    color = if (showAdvancedFilters || hasActiveFilters) colors.primary else colors.card,
                    border = BorderStroke(1.dp, if (showAdvancedFilters || hasActiveFilters) colors.primary else colors.border),
                    modifier = Modifier.size(52.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.Tune,
                            contentDescription = "Filter",
                            tint = if (showAdvancedFilters || hasActiveFilters) colors.primaryForeground else colors.foreground,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Editorial Hero Card
        if (state.filter.search.isBlank() && state.curator == null) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.card,
                    border = BorderStroke(1.dp, colors.border)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "KURASI BUKU BARU, PRELOVED & KOLEKTOR",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.sp,
                            color = colors.mutedForeground
                        )
                        Text(
                            text = "Temukan bacaan berikutnya, atau beri rumah baru bagi buku koleksimu.",
                            fontFamily = EditorialSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 21.sp,
                            lineHeight = 26.sp,
                            color = colors.foreground
                        )
                        Text(
                            text = "Intip bab pertama sebelum membeli, tawar harga preloved langsung, dan jual buku dalam 30 detik via Auto-ISBN.",
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = colors.mutedForeground
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onOpenCurator,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.primary,
                                    contentColor = colors.primaryForeground
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                            ) {
                                Icon(
                                    Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Kurator Pintar", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                            OutlinedButton(
                                onClick = onOpenSell,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, colors.border),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    "Titip Jual Buku",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.foreground
                                )
                            }
                        }

                        HorizontalDivider(color = colors.border)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            MetricTile("${state.books.size}+", "Judul Terkurasi")
                            MetricTile("100%", "Cek Kondisi Asli")
                            MetricTile("30 dtk", "Auto-ISBN")
                        }
                    }
                }
            }

            // Editorial Spotlight Trio
            if (spotlightBooks.isNotEmpty()) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = colors.card,
                        border = BorderStroke(1.dp, colors.border)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        "Pilihan Editor Minggu Ini",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        color = colors.foreground
                                    )
                                    Text(
                                        "Ketuk sampul untuk intip isi & detail",
                                        fontSize = 11.sp,
                                        color = colors.mutedForeground
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = colors.content,
                                    border = BorderStroke(1.dp, colors.border)
                                ) {
                                    Text(
                                        "Gratis Ongkir ≥150rb",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = colors.mutedForeground,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                spotlightBooks.forEach { book ->
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { onOpenBookDetail(book.id, DetailTab.OVERVIEW) },
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        EditorialBookCover(
                                            title = book.title,
                                            author = book.author,
                                            category = book.category,
                                            paletteId = book.paletteId,
                                            compact = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Text(
                                            text = book.title,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            color = colors.foreground
                                        )
                                        Text(
                                            text = MarketplaceEngine.formatRupiah(book.price),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.mutedForeground
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Category Horizontal Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CatalogSeed.CATEGORIES.forEach { cat ->
                    val selected = state.filter.category == cat
                    Surface(
                        onClick = { onSelectCategory(cat) },
                        shape = RoundedCornerShape(50),
                        color = if (selected) colors.primary else colors.card,
                        border = BorderStroke(1.dp, if (selected) colors.primary else colors.border)
                    ) {
                        Text(
                            text = cat,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (selected) colors.primaryForeground else colors.mutedForeground,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        // Collapsible Advanced Filter Bar
        if (showAdvancedFilters) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = colors.card,
                    border = BorderStroke(1.dp, colors.border)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Kondisi Buku", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = colors.mutedForeground)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                "all" to "Semua",
                                "Baru Segel" to "Baru Segel",
                                "Preloved Mulus" to "Preloved",
                                "Langka / Kolektor" to "Kolektor"
                            ).forEach { (value, label) ->
                                val active = state.filter.condition == value
                                Surface(
                                    onClick = { onSelectCondition(value) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (active) colors.primary else colors.content,
                                    border = BorderStroke(1.dp, if (active) colors.primary else colors.border)
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (active) colors.primaryForeground else colors.foreground,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TogglePill(
                                label = "Hemat ≥30%",
                                active = state.filter.discountOnly,
                                onClick = onToggleDiscount
                            )
                            TogglePill(
                                label = "Bisa Tawar",
                                active = state.filter.negoOnly,
                                onClick = onToggleNego
                            )

                            Box {
                                Surface(
                                    onClick = { showPriceMenu = true },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (state.filter.priceRange != PriceRangeFilter.ALL) colors.secondary else colors.background,
                                    border = BorderStroke(1.dp, colors.border)
                                ) {
                                    Text(
                                        text = state.filter.priceRange.label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = colors.foreground,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                                DropdownMenu(expanded = showPriceMenu, onDismissRequest = { showPriceMenu = false }) {
                                    PriceRangeFilter.entries.forEach { range ->
                                        DropdownMenuItem(
                                            text = { Text(range.label, fontSize = 13.sp) },
                                            onClick = {
                                                onSelectPriceRange(range)
                                                showPriceMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Results Summary + Sort Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${filteredBooks.size} buku tersedia",
                        fontSize = 12.sp,
                        color = colors.mutedForeground
                    )
                    if (hasActiveFilters) {
                        Text(
                            text = "Reset",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.primary,
                            modifier = Modifier.clickable(onClick = onResetFilters)
                        )
                    }
                }

                Box {
                    Surface(
                        onClick = { showSortMenu = true },
                        shape = RoundedCornerShape(8.dp),
                        color = colors.card,
                        border = BorderStroke(1.dp, colors.border)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.FilterList, contentDescription = null, modifier = Modifier.size(14.dp), tint = colors.mutedForeground)
                            Text(
                                text = "Urut: ${state.filter.sort.label}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.foreground
                            )
                        }
                    }
                    DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                        SortOption.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label, fontSize = 13.sp) },
                                onClick = {
                                    onSelectSort(option)
                                    showSortMenu = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // Active Curator Recommendation Banner
        if (state.curator != null) {
            val moodLabel = when (state.curator.mood) {
                "sastra" -> "Cerita Mendalam"
                "growth" -> "Upgrade Diri"
                "bisnis" -> "Karier & Bisnis"
                else -> "Cakrawala Ilmu"
            }
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = colors.card,
                    border = BorderStroke(1.dp, colors.primary)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Hasil Kurator Pintar • $moodLabel",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.foreground
                            )
                            Text(
                                "Diurutkan berdasarkan kecocokan tujuan baca, halaman & anggaran.",
                                fontSize = 11.sp,
                                color = colors.mutedForeground
                            )
                        }
                        Row {
                            TextButton(onClick = onOpenCurator) {
                                Text("Ubah", fontSize = 12.sp, color = colors.primary)
                            }
                            TextButton(onClick = onClearCurator) {
                                Text("Tutup", fontSize = 12.sp, color = colors.mutedForeground)
                            }
                        }
                    }
                }
            }
        }

        // Empty State or 2-Column Grid
        if (filteredBooks.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.card,
                    border = BorderStroke(1.dp, colors.border)
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Buku tidak ditemukan",
                            fontFamily = EditorialSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = colors.foreground
                        )
                        Text(
                            "Coba ubah kata kunci pencarian atau longgarkan filter kategori, kondisi, dan rentang harga.",
                            fontSize = 12.sp,
                            color = colors.mutedForeground
                        )
                        Spacer(Modifier.height(4.dp))
                        Button(
                            onClick = onResetFilters,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primary,
                                contentColor = colors.primaryForeground
                            )
                        ) {
                            Text("Tampilkan Semua Buku", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        } else {
            val rows = filteredBooks.chunked(2)
            items(rows, key = { row -> row.joinToString("-") { it.id } }) { pair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { book ->
                        val match = state.curator?.let { MarketplaceEngine.scoreBookForCurator(book, it) }
                        BookGridCard(
                            book = book,
                            isWished = state.wishlist.contains(book.id),
                            curatorMatch = match,
                            onOpenDetail = { onOpenBookDetail(book.id, DetailTab.OVERVIEW) },
                            onOpenExcerpt = { onOpenBookDetail(book.id, DetailTab.EXCERPT) },
                            onToggleWishlist = { onToggleWishlist(book.id) },
                            onAddToCart = { onAddToCart(book.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Promo Footer Banner
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                shape = RoundedCornerShape(12.dp),
                color = colors.content,
                border = BorderStroke(1.dp, colors.border)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "Toko Buku Sahabat Nabi · Aksara",
                        fontFamily = EditorialSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = colors.foreground
                    )
                    Text(
                        "Promo aktif di keranjang: AKSARA10 (diskon 10%) & ONGKIRFREE (gratis ongkir). Beli 2+ buku otomatis hemat 5%!",
                        fontSize = 11.sp,
                        color = colors.mutedForeground
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricTile(value: String, label: String) {
    val colors = AksaraThemeTokens.colors
    Column {
        Text(value, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = colors.foreground)
        Text(label, fontSize = 11.sp, color = colors.mutedForeground)
    }
}

@Composable
private fun TogglePill(label: String, active: Boolean, onClick: () -> Unit) {
    val colors = AksaraThemeTokens.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = if (active) colors.primary else colors.background,
        border = BorderStroke(1.dp, if (active) colors.primary else colors.border)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = if (active) colors.primaryForeground else colors.foreground,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun BookGridCard(
    book: Book,
    isWished: Boolean,
    curatorMatch: CuratorMatch?,
    onOpenDetail: () -> Unit,
    onOpenExcerpt: () -> Unit,
    onToggleWishlist: () -> Unit,
    onAddToCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AksaraThemeTokens.colors
    val discount = MarketplaceEngine.getDiscountPct(book)
    val outOfStock = book.stock <= 0

    Surface(
        modifier = modifier.alpha(if (outOfStock) 0.78f else 1f),
        shape = RoundedCornerShape(14.dp),
        color = colors.card,
        border = BorderStroke(1.dp, colors.border)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Cover + overlays
            Box(modifier = Modifier.fillMaxWidth()) {
                EditorialBookCover(
                    title = book.title,
                    author = book.author,
                    category = book.category,
                    paletteId = book.paletteId,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenDetail)
                )

                // Wishlist heart
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(colors.card.copy(alpha = 0.94f))
                        .border(1.dp, colors.border, CircleShape)
                        .clickable(onClick = onToggleWishlist),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isWished) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Wishlist",
                        tint = if (isWished) colors.error else colors.foreground,
                        modifier = Modifier.size(15.dp)
                    )
                }

                // Top-left badge (Stok Habis / Penjual)
                if (outOfStock) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp),
                        shape = RoundedCornerShape(6.dp),
                        color = colors.card,
                        border = BorderStroke(1.dp, colors.error)
                    ) {
                        Text(
                            "Habis",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.error,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                } else if (book.isUserListing) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp),
                        shape = RoundedCornerShape(6.dp),
                        color = colors.primary
                    ) {
                        Text(
                            "Penjual",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.primaryForeground,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                // Bottom-left discount badge
                if (discount >= 15) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(6.dp),
                        shape = RoundedCornerShape(6.dp),
                        color = colors.card,
                        border = BorderStroke(1.dp, colors.border)
                    ) {
                        Text(
                            "-$discount%",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.foreground,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // Curator match pill
            if (curatorMatch != null) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colors.content,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)) {
                        Text(
                            "${curatorMatch.score}% Cocok",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.success
                        )
                        Text(
                            curatorMatch.reason,
                            fontSize = 10.sp,
                            color = colors.mutedForeground,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Condition + Nego badges
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Surface(
                    shape = RoundedCornerShape(5.dp),
                    color = colors.content
                ) {
                    Text(
                        text = when (book.condition) {
                            "Preloved Mulus" -> "Preloved"
                            "Langka / Kolektor" -> "Kolektor"
                            else -> book.condition
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.mutedForeground,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                if (book.negotiable && !outOfStock) {
                    Surface(
                        shape = RoundedCornerShape(5.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, colors.border)
                    ) {
                        Text(
                            text = "Tawar",
                            fontSize = 10.sp,
                            color = colors.mutedForeground,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // Title & Author
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenDetail)
            ) {
                Text(
                    text = book.title,
                    fontFamily = EditorialSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    lineHeight = 18.sp,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = colors.foreground
                )
                Text(
                    text = book.author,
                    fontSize = 11.sp,
                    color = colors.mutedForeground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            HorizontalDivider(color = colors.border)

            // Price + Rating
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = MarketplaceEngine.formatRupiah(book.price),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.foreground,
                        maxLines = 1
                    )
                    if (discount > 0) {
                        Text(
                            text = MarketplaceEngine.formatRupiah(book.retailPrice),
                            fontSize = 10.sp,
                            color = colors.mutedForeground,
                            textDecoration = TextDecoration.LineThrough,
                            maxLines = 1
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = colors.warning, modifier = Modifier.size(13.dp))
                    Text(String.format("%.1f", book.rating), fontSize = 11.sp, color = colors.mutedForeground)
                }
            }

            // Seller + Stock
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = book.seller,
                    fontSize = 10.sp,
                    color = colors.mutedForeground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = if (outOfStock) "Habis" else "${book.stock} eks",
                    fontSize = 10.sp,
                    color = if (outOfStock) colors.error else colors.mutedForeground
                )
            }

            // Intip + Cart Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenExcerpt,
                    modifier = Modifier
                        .weight(0.42f)
                        .height(34.dp),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, colors.border),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("Intip", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = colors.foreground)
                }
                Button(
                    onClick = onAddToCart,
                    enabled = !outOfStock,
                    modifier = Modifier
                        .weight(0.58f)
                        .height(34.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.primaryForeground,
                        disabledContainerColor = colors.content,
                        disabledContentColor = colors.mutedForeground
                    ),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        if (outOfStock) "Habis" else "+ Keranjang",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
