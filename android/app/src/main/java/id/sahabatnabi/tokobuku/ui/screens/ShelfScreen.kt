package id.sahabatnabi.tokobuku.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.sahabatnabi.tokobuku.domain.MarketplaceEngine
import id.sahabatnabi.tokobuku.ui.components.EditorialBookCover
import id.sahabatnabi.tokobuku.ui.theme.AksaraThemeTokens
import id.sahabatnabi.tokobuku.ui.theme.EditorialSerif
import id.sahabatnabi.tokobuku.viewmodel.MarketplaceUiState
import id.sahabatnabi.tokobuku.viewmodel.ShelfTab

@Composable
fun ShelfScreen(
    state: MarketplaceUiState,
    onSelectTab: (ShelfTab) -> Unit,
    onOpenBook: (String) -> Unit,
    onAddToCart: (String) -> Unit,
    onToggleWishlist: (String) -> Unit,
    onDeleteListing: (String) -> Unit,
    onOpenSell: () -> Unit
) {
    val colors = AksaraThemeTokens.colors
    val context = LocalContext.current
    val wishedBooks = state.books.filter { state.wishlist.contains(it.id) }
    val myListings = state.currentUser?.let { user ->
        state.books.filter { it.ownerUserId == user.id || it.seller == user.name }
    } ?: state.books.filter { it.isUserListing }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                "Rak Saya",
                fontFamily = EditorialSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = colors.foreground
            )
            Text(
                "Wishlist, lapak buku yang Anda jual, dan riwayat pesanan.",
                fontSize = 12.sp,
                color = colors.mutedForeground
            )
        }

        TabRow(
            selectedTabIndex = state.shelfTab.ordinal,
            containerColor = colors.card,
            contentColor = colors.primary
        ) {
            ShelfTab.entries.forEach { tab ->
                val count = when (tab) {
                    ShelfTab.WISHLIST -> wishedBooks.size
                    ShelfTab.LISTINGS -> myListings.size
                    ShelfTab.ORDERS -> state.orders.size
                }
                Tab(
                    selected = state.shelfTab == tab,
                    onClick = { onSelectTab(tab) },
                    text = { Text("${tab.label} ($count)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (state.shelfTab) {
                ShelfTab.WISHLIST -> {
                    if (wishedBooks.isEmpty()) {
                        item {
                            EmptyShelfCard("Belum ada buku di Wishlist. Ketuk ikon hati pada buku favoritmu.")
                        }
                    } else {
                        items(wishedBooks, key = { it.id }) { book ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.card,
                                border = BorderStroke(1.dp, colors.border),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    EditorialBookCover(
                                        title = book.title,
                                        author = book.author,
                                        category = book.category,
                                        paletteId = book.paletteId,
                                        compact = true,
                                        modifier = Modifier.width(48.dp)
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
                                            "${book.author} • ${MarketplaceEngine.formatRupiah(book.price)}",
                                            fontSize = 11.sp,
                                            color = colors.mutedForeground
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Button(
                                                onClick = { onAddToCart(book.id) },
                                                shape = RoundedCornerShape(8.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = colors.primary,
                                                    contentColor = colors.primaryForeground
                                                ),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                modifier = Modifier.height(30.dp)
                                            ) {
                                                Text("+ Keranjang", fontSize = 11.sp)
                                            }
                                            OutlinedButton(
                                                onClick = { onToggleWishlist(book.id) },
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                modifier = Modifier.height(30.dp)
                                            ) {
                                                Text("Hapus", fontSize = 11.sp, color = colors.mutedForeground)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                ShelfTab.LISTINGS -> {
                    if (myListings.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.card,
                                border = BorderStroke(1.dp, colors.border),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        if (state.currentUser != null)
                                            "Akun ${state.currentUser!!.name} belum menayangkan buku."
                                        else
                                            "Anda belum menayangkan buku untuk dijual.",
                                        fontSize = 12.sp,
                                        color = colors.mutedForeground
                                    )
                                    Button(
                                        onClick = onOpenSell,
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = colors.primary,
                                            contentColor = colors.primaryForeground
                                        )
                                    ) {
                                        Text("Jual Buku Pertama Anda", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    } else {
                        items(myListings, key = { it.id }) { book ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.card,
                                border = BorderStroke(1.dp, colors.border),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    EditorialBookCover(
                                        title = book.title,
                                        author = book.author,
                                        category = book.category,
                                        paletteId = book.paletteId,
                                        compact = true,
                                        modifier = Modifier.width(48.dp)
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
                                            "${book.seller} • ${MarketplaceEngine.formatRupiah(book.price)} • ${book.stock} eks",
                                            fontSize = 11.sp,
                                            color = colors.mutedForeground
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            OutlinedButton(
                                                onClick = { onOpenBook(book.id) },
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                modifier = Modifier.height(30.dp)
                                            ) {
                                                Text("Lihat", fontSize = 11.sp, color = colors.foreground)
                                            }
                                            OutlinedButton(
                                                onClick = { onDeleteListing(book.id) },
                                                shape = RoundedCornerShape(8.dp),
                                                border = BorderStroke(1.dp, colors.error),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                modifier = Modifier.height(30.dp)
                                            ) {
                                                Text("Tarik", fontSize = 11.sp, color = colors.error)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                ShelfTab.ORDERS -> {
                    if (state.orders.isEmpty()) {
                        item {
                            EmptyShelfCard("Belum ada riwayat pesanan. Pesanan yang selesai checkout akan muncul di sini.")
                        }
                    } else {
                        items(state.orders, key = { it.id }) { order ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.card,
                                border = BorderStroke(1.dp, colors.border),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                order.id,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = colors.foreground
                                            )
                                            Text(order.date, fontSize = 11.sp, color = colors.mutedForeground)
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = colors.content,
                                            border = BorderStroke(1.dp, colors.border)
                                        ) {
                                            Text(
                                                order.status,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (order.status == "Dibatalkan") colors.error else colors.success,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        order.items.joinToString(", ") { "${it.title} (×${it.qty})" },
                                        fontSize = 12.sp,
                                        color = colors.mutedForeground
                                    )
                                    HorizontalDivider(color = colors.border)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "${order.payment} • ${order.buyerName}",
                                            fontSize = 11.sp,
                                            color = colors.mutedForeground
                                        )
                                        Text(
                                            MarketplaceEngine.formatRupiah(order.total),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.foreground
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val summary = buildString {
                                                appendLine("Struk Pesanan Toko Buku Sahabat Nabi · Aksara")
                                                appendLine("ID: ${order.id} (${order.date})")
                                                appendLine("Penerima: ${order.buyerName}")
                                                appendLine("Alamat: ${order.address}")
                                                appendLine("Item: ${order.items.joinToString(", ") { "${it.title} x${it.qty}" }}")
                                                appendLine("Pembayaran: ${order.payment}")
                                                appendLine("Status: ${order.status}")
                                                append("Total: ${MarketplaceEngine.formatRupiah(order.total)}")
                                            }
                                            val intent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, summary)
                                            }
                                            context.startActivity(Intent.createChooser(intent, "Bagikan Ringkasan Pesanan"))
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Bagikan Ringkasan Pesanan", fontSize = 11.sp, color = colors.foreground)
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
private fun EmptyShelfCard(message: String) {
    val colors = AksaraThemeTokens.colors
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.card,
        border = BorderStroke(1.dp, colors.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            message,
            fontSize = 12.sp,
            color = colors.mutedForeground,
            modifier = Modifier.padding(24.dp)
        )
    }
}
