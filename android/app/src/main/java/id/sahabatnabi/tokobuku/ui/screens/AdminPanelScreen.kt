package id.sahabatnabi.tokobuku.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.sahabatnabi.tokobuku.data.Book
import id.sahabatnabi.tokobuku.data.CatalogSeed
import id.sahabatnabi.tokobuku.domain.MarketplaceEngine
import id.sahabatnabi.tokobuku.ui.components.EditorialBookCover
import id.sahabatnabi.tokobuku.ui.theme.AksaraThemeTokens
import id.sahabatnabi.tokobuku.ui.theme.EditorialSerif
import id.sahabatnabi.tokobuku.ui.theme.parseHexColor
import id.sahabatnabi.tokobuku.viewmodel.AdminTab
import id.sahabatnabi.tokobuku.viewmodel.MarketplaceUiState

@Composable
fun AdminPanelScreen(
    state: MarketplaceUiState,
    onClose: () -> Unit,
    onLoginPin: (String) -> Unit,
    onQuickLogin: () -> Unit,
    onLogoutAdmin: () -> Unit,
    onSelectTab: (AdminTab) -> Unit,
    onUpdateSearch: (String) -> Unit,
    onOpenAddForm: () -> Unit,
    onOpenEditForm: (String) -> Unit,
    onCloseForm: () -> Unit,
    onAdjustStock: (String, Int) -> Unit,
    onSaveBook: (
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
    ) -> Unit,
    onDeleteBook: (String) -> Unit,
    onResetCatalog: () -> Unit,
    onDeleteUser: (String) -> Unit,
    onUpdateOrderStatus: (String, String) -> Unit
) {
    val colors = AksaraThemeTokens.colors
    var pinInput by remember { mutableStateOf("") }
    var deleteConfirmId by remember { mutableStateOf<String?>(null) }
    var resetConfirm by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = colors.background
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Surface(color = colors.card, shadowElevation = 2.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onClose) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Tutup", tint = colors.foreground)
                        }
                        Column {
                            Text(
                                "Panel Admin Aksara",
                                fontFamily = EditorialSerif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = colors.foreground
                            )
                            Text("Kelola buku, stok, penjual & pesanan", fontSize = 11.sp, color = colors.mutedForeground)
                        }
                    }
                    if (state.adminAuthenticated) {
                        TextButton(onClick = onLogoutAdmin) {
                            Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(14.dp), tint = colors.mutedForeground)
                            Spacer(Modifier.width(4.dp))
                            Text("Kunci", fontSize = 12.sp, color = colors.mutedForeground)
                        }
                    }
                }
            }

            if (!state.adminAuthenticated) {
                // PIN Gate
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.card,
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                "Masuk Panel Admin",
                                fontFamily = EditorialSerif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = colors.foreground
                            )
                            Text(
                                "Kelola tambah/hapus buku, atur stok eksemplar, pantau penjual terdaftar, dan perbarui status pesanan.",
                                fontSize = 12.sp,
                                color = colors.mutedForeground
                            )
                            OutlinedTextField(
                                value = pinInput,
                                onValueChange = { pinInput = it },
                                label = { Text("PIN Admin (default: admin123)", fontSize = 12.sp) },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )
                            Button(
                                onClick = {
                                    onLoginPin(pinInput)
                                    pinInput = ""
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.primary,
                                    contentColor = colors.primaryForeground
                                )
                            ) {
                                Text("Buka Panel Admin", fontWeight = FontWeight.SemiBold)
                            }
                            HorizontalDivider(color = colors.border)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("PIN default: admin123", fontSize = 12.sp, color = colors.mutedForeground)
                                TextButton(onClick = onQuickLogin) {
                                    Text("Masuk Cepat →", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.primary)
                                }
                            }
                        }
                    }
                }
            } else {
                val totalStock = state.books.sumOf { it.stock }
                val q = state.adminSearch.trim().lowercase()
                val filteredBooks = state.books.filter { b ->
                    q.isEmpty() || "${b.title} ${b.author} ${b.seller} ${b.category} ${b.isbn}".lowercase().contains(q)
                }
                val editingBook = state.adminEditingBookId?.let { id -> state.books.firstOrNull { it.id == id } }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // KPI Summary Grid (2x2)
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                KpiBox("Judul Buku", "${state.books.size}", Modifier.weight(1f))
                                KpiBox("Total Stok", "$totalStock eks", Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                KpiBox("Penjual", "${state.users.size}", Modifier.weight(1f))
                                KpiBox("Pesanan", "${state.orders.size}", Modifier.weight(1f))
                            }
                        }
                    }

                    // Admin Tabs
                    item {
                        TabRow(
                            selectedTabIndex = state.adminTab.ordinal,
                            containerColor = colors.card,
                            contentColor = colors.primary
                        ) {
                            AdminTab.entries.forEach { tab ->
                                val count = when (tab) {
                                    AdminTab.BOOKS -> state.books.size
                                    AdminTab.SELLERS -> state.users.size
                                    AdminTab.ORDERS -> state.orders.size
                                }
                                Tab(
                                    selected = state.adminTab == tab,
                                    onClick = {
                                        deleteConfirmId = null
                                        onSelectTab(tab)
                                    },
                                    text = { Text("${tab.label} ($count)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
                                )
                            }
                        }
                    }

                    when (state.adminTab) {
                        AdminTab.BOOKS -> {
                            // Search + Toolbar
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = state.adminSearch,
                                        onValueChange = onUpdateSearch,
                                        placeholder = { Text("Cari judul, penulis, atau pustaka...", fontSize = 12.sp) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                if (!resetConfirm) {
                                                    resetConfirm = true
                                                } else {
                                                    resetConfirm = false
                                                    onResetCatalog()
                                                }
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                if (resetConfirm) "Yakin Reset 12 Buku?" else "Reset Default",
                                                fontSize = 11.sp,
                                                color = if (resetConfirm) colors.error else colors.mutedForeground
                                            )
                                        }
                                        Button(
                                            onClick = onOpenAddForm,
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = colors.primary,
                                                contentColor = colors.primaryForeground
                                            ),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("+ Tambah Buku", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }

                            // Inline Add / Edit Form
                            if (state.adminFormOpen) {
                                item {
                                    AdminBookFormCard(
                                        editBook = editingBook,
                                        onCancel = onCloseForm,
                                        onSave = onSaveBook
                                    )
                                }
                            }

                            // Inventory List
                            items(filteredBooks, key = { it.id }) { book ->
                                val confirming = deleteConfirmId == book.id
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = colors.card,
                                    border = BorderStroke(1.dp, colors.border),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            EditorialBookCover(
                                                title = book.title,
                                                author = book.author,
                                                category = book.category,
                                                paletteId = book.paletteId,
                                                compact = true,
                                                modifier = Modifier.width(44.dp)
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    book.title,
                                                    fontFamily = EditorialSerif,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    color = colors.foreground
                                                )
                                                Text(
                                                    "${book.author} • ${book.seller} (${book.city})",
                                                    fontSize = 11.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    color = colors.mutedForeground
                                                )
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Text(
                                                        MarketplaceEngine.formatRupiah(book.price),
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = colors.foreground
                                                    )
                                                    Text(book.condition, fontSize = 11.sp, color = colors.mutedForeground)
                                                    if (book.stock == 0) {
                                                        Text("Habis", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colors.error)
                                                    }
                                                }
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Stock stepper
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                OutlinedButton(
                                                    onClick = { onAdjustStock(book.id, -1) },
                                                    shape = RoundedCornerShape(8.dp),
                                                    contentPadding = PaddingValues(0.dp),
                                                    modifier = Modifier.size(32.dp)
                                                ) {
                                                    Text("−", fontWeight = FontWeight.Bold, color = colors.foreground)
                                                }
                                                Text("${book.stock} eks", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.foreground)
                                                OutlinedButton(
                                                    onClick = { onAdjustStock(book.id, 1) },
                                                    shape = RoundedCornerShape(8.dp),
                                                    contentPadding = PaddingValues(0.dp),
                                                    modifier = Modifier.size(32.dp)
                                                ) {
                                                    Text("+", fontWeight = FontWeight.Bold, color = colors.foreground)
                                                }
                                            }

                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                OutlinedButton(
                                                    onClick = { onOpenEditForm(book.id) },
                                                    shape = RoundedCornerShape(8.dp),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                    modifier = Modifier.height(32.dp)
                                                ) {
                                                    Text("Edit", fontSize = 11.sp, color = colors.foreground)
                                                }
                                                Button(
                                                    onClick = {
                                                        if (!confirming) {
                                                            deleteConfirmId = book.id
                                                        } else {
                                                            deleteConfirmId = null
                                                            onDeleteBook(book.id)
                                                        }
                                                    },
                                                    shape = RoundedCornerShape(8.dp),
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = if (confirming) colors.error else colors.content,
                                                        contentColor = if (confirming) Color.White else colors.error
                                                    ),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                    modifier = Modifier.height(32.dp)
                                                ) {
                                                    Text(if (confirming) "Yakin Hapus?" else "Hapus", fontSize = 11.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        AdminTab.SELLERS -> {
                            if (state.users.isEmpty()) {
                                item {
                                    Text("Belum ada penjual yang mendaftar.", fontSize = 12.sp, color = colors.mutedForeground)
                                }
                            } else {
                                items(state.users, key = { it.id }) { u ->
                                    val count = state.books.count { it.ownerUserId == u.id || it.seller == u.name }
                                    val confirming = deleteConfirmId == u.id
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = colors.card,
                                        border = BorderStroke(1.dp, colors.border),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(u.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = colors.foreground)
                                                Text("${u.sellerType} • ${u.city}", fontSize = 11.sp, color = colors.mutedForeground)
                                                Text(
                                                    "${u.email} • $count buku dijual",
                                                    fontSize = 11.sp,
                                                    color = colors.mutedForeground
                                                )
                                            }
                                            Button(
                                                onClick = {
                                                    if (!confirming) deleteConfirmId = u.id
                                                    else {
                                                        deleteConfirmId = null
                                                        onDeleteUser(u.id)
                                                    }
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (confirming) colors.error else colors.content,
                                                    contentColor = if (confirming) Color.White else colors.error
                                                ),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                            ) {
                                                Text(if (confirming) "Yakin?" else "Hapus", fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        AdminTab.ORDERS -> {
                            if (state.orders.isEmpty()) {
                                item {
                                    Text("Belum ada pesanan masuk.", fontSize = 12.sp, color = colors.mutedForeground)
                                }
                            } else {
                                items(state.orders, key = { it.id }) { order ->
                                    var statusMenu by remember(order.id) { mutableStateOf(false) }
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = colors.card,
                                        border = BorderStroke(1.dp, colors.border),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text(
                                                        order.id,
                                                        fontFamily = FontFamily.Monospace,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp,
                                                        color = colors.foreground
                                                    )
                                                    Text("${order.date} • ${order.buyerName}", fontSize = 11.sp, color = colors.mutedForeground)
                                                }
                                                Box {
                                                    OutlinedButton(
                                                        onClick = { statusMenu = true },
                                                        shape = RoundedCornerShape(8.dp),
                                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                        modifier = Modifier.height(32.dp)
                                                    ) {
                                                        Text(order.status, fontSize = 11.sp, color = colors.foreground)
                                                    }
                                                    DropdownMenu(expanded = statusMenu, onDismissRequest = { statusMenu = false }) {
                                                        CatalogSeed.ORDER_STATUSES.forEach { st ->
                                                            DropdownMenuItem(
                                                                text = { Text(st, fontSize = 12.sp) },
                                                                onClick = {
                                                                    statusMenu = false
                                                                    onUpdateOrderStatus(order.id, st)
                                                                }
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                            Text(
                                                order.items.joinToString(", ") { "${it.title} (×${it.qty})" },
                                                fontSize = 11.sp,
                                                color = colors.mutedForeground
                                            )
                                            HorizontalDivider(color = colors.border)
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(order.payment, fontSize = 11.sp, color = colors.mutedForeground)
                                                Text(
                                                    MarketplaceEngine.formatRupiah(order.total),
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = colors.foreground
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiBox(label: String, value: String, modifier: Modifier = Modifier) {
    val colors = AksaraThemeTokens.colors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = colors.card,
        border = BorderStroke(1.dp, colors.border)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, fontSize = 11.sp, color = colors.mutedForeground)
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = colors.foreground)
        }
    }
}

@Composable
private fun AdminBookFormCard(
    editBook: Book?,
    onCancel: () -> Unit,
    onSave: (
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
    ) -> Unit
) {
    val colors = AksaraThemeTokens.colors

    var title by remember(editBook?.id) { mutableStateOf(editBook?.title ?: "") }
    var author by remember(editBook?.id) { mutableStateOf(editBook?.author ?: "") }
    var category by remember(editBook?.id) { mutableStateOf(editBook?.category ?: CatalogSeed.BOOK_CATEGORIES.first()) }
    var seller by remember(editBook?.id) { mutableStateOf(editBook?.seller ?: "Pustaka Sahabat Nabi") }
    var sellerType by remember(editBook?.id) { mutableStateOf(editBook?.sellerType ?: "Pustaka / Toko Buku") }
    var city by remember(editBook?.id) { mutableStateOf(editBook?.city ?: "Jakarta Selatan") }
    var condition by remember(editBook?.id) { mutableStateOf(editBook?.condition ?: "Baru Segel") }
    var price by remember(editBook?.id) { mutableStateOf((editBook?.price ?: 85_000).toString()) }
    var retail by remember(editBook?.id) { mutableStateOf((editBook?.retailPrice ?: 115_000).toString()) }
    var stock by remember(editBook?.id) { mutableStateOf((editBook?.stock ?: 5).toString()) }
    var publisher by remember(editBook?.id) { mutableStateOf(editBook?.publisher ?: "Pustaka Aksara") }
    var year by remember(editBook?.id) { mutableStateOf((editBook?.year ?: 2024).toString()) }
    var pages by remember(editBook?.id) { mutableStateOf((editBook?.pages ?: 300).toString()) }
    var isbn by remember(editBook?.id) { mutableStateOf(editBook?.isbn ?: "") }
    var synopsis by remember(editBook?.id) { mutableStateOf(editBook?.synopsis ?: "") }
    var negotiable by remember(editBook?.id) { mutableStateOf(editBook?.negotiable ?: true) }
    var paletteId by remember(editBook?.id) { mutableStateOf(editBook?.paletteId ?: "ocean") }

    var showCatMenu by remember { mutableStateOf(false) }
    var showCondMenu by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.card,
        border = BorderStroke(2.dp, colors.primary),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (editBook != null) "Edit Buku" else "Tambah Buku Baru",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.foreground
                )
                TextButton(onClick = onCancel) {
                    Text("Batal", fontSize = 12.sp, color = colors.mutedForeground)
                }
            }

            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Judul Buku *", fontSize = 12.sp) }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp))
            OutlinedTextField(value = author, onValueChange = { author = it }, label = { Text("Penulis *", fontSize = 12.sp) }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedButton(onClick = { showCatMenu = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
                        Text(category, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = colors.foreground)
                    }
                    DropdownMenu(expanded = showCatMenu, onDismissRequest = { showCatMenu = false }) {
                        CatalogSeed.BOOK_CATEGORIES.forEach { c ->
                            DropdownMenuItem(text = { Text(c) }, onClick = { category = c; showCatMenu = false })
                        }
                    }
                }
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedButton(onClick = { showCondMenu = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
                        Text(condition, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = colors.foreground)
                    }
                    DropdownMenu(expanded = showCondMenu, onDismissRequest = { showCondMenu = false }) {
                        CatalogSeed.CONDITIONS.forEach { c ->
                            DropdownMenuItem(text = { Text(c) }, onClick = { condition = c; showCondMenu = false })
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = seller, onValueChange = { seller = it }, label = { Text("Penjual / Pustaka *", fontSize = 11.sp) }, singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp))
                OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("Kota", fontSize = 11.sp) }, singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = price, onValueChange = { price = it.filter(Char::isDigit) }, label = { Text("Harga (Rp)", fontSize = 11.sp) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp))
                OutlinedTextField(value = retail, onValueChange = { retail = it.filter(Char::isDigit) }, label = { Text("Ritel (Rp)", fontSize = 11.sp) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp))
                OutlinedTextField(value = stock, onValueChange = { stock = it.filter(Char::isDigit) }, label = { Text("Stok", fontSize = 11.sp) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(0.7f), shape = RoundedCornerShape(10.dp))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = publisher, onValueChange = { publisher = it }, label = { Text("Penerbit", fontSize = 11.sp) }, singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp))
                OutlinedTextField(value = year, onValueChange = { year = it.filter(Char::isDigit) }, label = { Text("Tahun", fontSize = 11.sp) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(0.6f), shape = RoundedCornerShape(10.dp))
                OutlinedTextField(value = pages, onValueChange = { pages = it.filter(Char::isDigit) }, label = { Text("Hal", fontSize = 11.sp) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(0.6f), shape = RoundedCornerShape(10.dp))
            }

            OutlinedTextField(value = isbn, onValueChange = { isbn = it }, label = { Text("ISBN-13 (opsional)", fontSize = 11.sp) }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp))
            OutlinedTextField(value = synopsis, onValueChange = { synopsis = it }, label = { Text("Sinopsis Singkat", fontSize = 11.sp) }, minLines = 2, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Warna:", fontSize = 11.sp, color = colors.mutedForeground)
                CatalogSeed.COVER_PALETTES.take(7).forEach { p ->
                    val active = paletteId == p.id
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(parseHexColor(p.bgHex))
                            .border(if (active) 2.dp else 1.dp, if (active) colors.foreground else colors.border, CircleShape)
                            .clickable { paletteId = p.id }
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = negotiable,
                    onCheckedChange = { negotiable = it },
                    colors = CheckboxDefaults.colors(checkedColor = colors.primary)
                )
                Text("Bisa Tawar Harga", fontSize = 12.sp, color = colors.foreground)
            }

            Button(
                onClick = {
                    onSave(
                        editBook?.id,
                        title,
                        author,
                        category,
                        publisher,
                        year.toIntOrNull() ?: 2024,
                        pages.toIntOrNull() ?: 300,
                        isbn,
                        seller,
                        sellerType,
                        city,
                        condition,
                        price.toIntOrNull() ?: 75_000,
                        retail.toIntOrNull() ?: (price.toIntOrNull() ?: 75_000),
                        stock.toIntOrNull() ?: 1,
                        negotiable,
                        synopsis,
                        paletteId
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.primaryForeground
                )
            ) {
                Text(if (editBook != null) "Simpan Perubahan" else "Simpan & Tambahkan Buku", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
