package id.sahabatnabi.tokobuku.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.sahabatnabi.tokobuku.data.Book
import id.sahabatnabi.tokobuku.data.NegotiationResult
import id.sahabatnabi.tokobuku.domain.MarketplaceEngine
import id.sahabatnabi.tokobuku.ui.components.EditorialBookCover
import id.sahabatnabi.tokobuku.ui.theme.AksaraThemeTokens
import id.sahabatnabi.tokobuku.ui.theme.EditorialSerif
import id.sahabatnabi.tokobuku.viewmodel.DetailTab
import kotlin.math.roundToInt

@Composable
fun BookDetailScreen(
    book: Book,
    isWished: Boolean,
    activeTab: DetailTab,
    excerptFontSizeSp: Int,
    onClose: () -> Unit,
    onToggleWishlist: () -> Unit,
    onSelectTab: (DetailTab) -> Unit,
    onAdjustExcerptFont: (Int) -> Unit,
    onAddToCart: (customPrice: Int?, openCartAfter: Boolean) -> Unit,
    onSubmitReview: (userName: String, rating: Int, text: String) -> Unit
) {
    val colors = AksaraThemeTokens.colors
    val context = LocalContext.current
    val discount = MarketplaceEngine.getDiscountPct(book)
    val outOfStock = book.stock <= 0

    val defaultOffer = remember(book.id) {
        (((book.price * 0.9) / 1000.0).roundToInt() * 1000).coerceAtLeast(1000).toString()
    }
    var offerInput by remember(book.id) { mutableStateOf(defaultOffer) }
    var negotiationResult by remember(book.id) { mutableStateOf<NegotiationResult?>(null) }

    var reviewName by remember(book.id) { mutableStateOf("") }
    var reviewRating by remember(book.id) { mutableIntStateOf(5) }
    var reviewText by remember(book.id) { mutableStateOf("") }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = colors.background
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Surface(
                color = colors.card,
                shadowElevation = 2.dp
            ) {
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
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Kembali",
                                tint = colors.foreground
                            )
                        }
                        Text(
                            book.category,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.foreground
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = {
                            val shareText = "${book.title} oleh ${book.author} — ${MarketplaceEngine.formatRupiah(book.price)} (${book.condition}) di Toko Buku Sahabat Nabi · Aksara"
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "Bagikan Buku"))
                        }) {
                            Icon(Icons.Filled.Share, contentDescription = "Bagikan", tint = colors.foreground)
                        }
                        IconButton(onClick = onToggleWishlist) {
                            Icon(
                                if (isWished) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = "Simpan Wishlist",
                                tint = if (isWished) colors.error else colors.foreground
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top hero: Cover + Core info
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    EditorialBookCover(
                        title = book.title,
                        author = book.author,
                        category = book.category,
                        paletteId = book.paletteId,
                        modifier = Modifier.width(126.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = colors.secondary
                        ) {
                            Text(
                                book.condition,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.secondaryForeground,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            book.title,
                            fontFamily = EditorialSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 21.sp,
                            lineHeight = 26.sp,
                            color = colors.foreground
                        )
                        Text(
                            "oleh ${book.author}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.mutedForeground
                        )
                        Text(
                            "${book.publisher} (${book.year})",
                            fontSize = 11.sp,
                            color = colors.mutedForeground
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = colors.warning, modifier = Modifier.size(15.dp))
                            Text(
                                "${String.format("%.1f", book.rating)} (${book.reviewsCount} ulasan)",
                                fontSize = 12.sp,
                                color = colors.mutedForeground
                            )
                        }
                    }
                }

                // Price & Action Card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.card,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                MarketplaceEngine.formatRupiah(book.price),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.foreground
                            )
                            if (discount > 0) {
                                Text(
                                    MarketplaceEngine.formatRupiah(book.retailPrice),
                                    fontSize = 13.sp,
                                    color = colors.mutedForeground,
                                    textDecoration = TextDecoration.LineThrough
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = colors.content
                                ) {
                                    Text(
                                        "Hemat $discount%",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.success,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        if (outOfStock) {
                            Text("Stok sedang habis", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.error)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onAddToCart(null, true) },
                                enabled = !outOfStock,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.primary,
                                    contentColor = colors.primaryForeground
                                )
                            ) {
                                Text(if (outOfStock) "Stok Habis" else "Beli Sekarang", fontWeight = FontWeight.SemiBold)
                            }
                            OutlinedButton(
                                onClick = { onAddToCart(null, false) },
                                enabled = !outOfStock,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, colors.border)
                            ) {
                                Text("+ Keranjang", color = colors.foreground)
                            }
                        }
                    }
                }

                // Seller Info Card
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
                        SpecRow("Penjual", book.seller, boldValue = true)
                        SpecRow("Jenis", book.sellerType)
                        SpecRow("Lokasi", book.city)
                        if (book.sellerPhone.isNotBlank()) {
                            SpecRow("WhatsApp", book.sellerPhone)
                        }
                        SpecRow("Rating Toko", "★ ${String.format("%.1f", book.sellerRating)}")
                        SpecRow("ISBN", book.isbn.ifBlank { "-" })

                        if (book.sellerPhone.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            OutlinedButton(
                                onClick = {
                                    val digits = book.sellerPhone.filter { it.isDigit() }
                                    val waNumber = if (digits.startsWith("0")) "62${digits.drop(1)}" else digits
                                    val msg = Uri.encode("Halo ${book.seller}, saya tertarik dengan buku \"${book.title}\" di Toko Buku Sahabat Nabi.")
                                    val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$waNumber?text=$msg"))
                                    runCatching { context.startActivity(waIntent) }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, colors.primary)
                            ) {
                                Text("Hubungi Penjual via WhatsApp", fontSize = 12.sp, color = colors.primary)
                            }
                        }
                    }
                }

                // Interactive Negotiation Box
                if (book.negotiable && !outOfStock) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.card,
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Tawar Harga Langsung", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colors.foreground)
                                Text("Respon instan", fontSize = 11.sp, color = colors.mutedForeground)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = offerInput,
                                    onValueChange = { offerInput = it.filter { c -> c.isDigit() } },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    prefix = { Text("Rp ", fontSize = 13.sp) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                Button(
                                    onClick = {
                                        val offer = offerInput.toIntOrNull() ?: 0
                                        negotiationResult = MarketplaceEngine.evaluateNegotiation(book, offer)
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.secondary,
                                        contentColor = colors.secondaryForeground
                                    )
                                ) {
                                    Text("Tawar", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }

                            when (val res = negotiationResult) {
                                null -> Text(
                                    "Masukkan tawaran wajar untuk buku ${book.condition.lowercase()} ini.",
                                    fontSize = 11.sp,
                                    color = colors.mutedForeground
                                )
                                NegotiationResult.Invalid -> Text(
                                    "Masukkan nominal tawaran yang valid.",
                                    fontSize = 11.sp,
                                    color = colors.error
                                )
                                NegotiationResult.AlreadyAtOrAbovePrice -> Text(
                                    "Tawaran Anda sama/lebih tinggi dari harga jual. Ketuk \"Beli Sekarang\".",
                                    fontSize = 11.sp,
                                    color = colors.warning
                                )
                                is NegotiationResult.Accepted -> {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "Deal! Penjual setuju ${MarketplaceEngine.formatRupiah(res.dealPrice)}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.success,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Button(
                                            onClick = { onAddToCart(res.dealPrice, true) },
                                            shape = RoundedCornerShape(8.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = colors.primary,
                                                contentColor = colors.primaryForeground
                                            ),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text("Ambil Deal", fontSize = 11.sp)
                                        }
                                    }
                                }
                                is NegotiationResult.CounterOffer -> {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "Tawaran terlalu rendah. Penjual tawar balik ${MarketplaceEngine.formatRupiah(res.counterPrice)}",
                                            fontSize = 12.sp,
                                            color = colors.warning,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Button(
                                            onClick = { onAddToCart(res.counterPrice, true) },
                                            shape = RoundedCornerShape(8.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = colors.secondary,
                                                contentColor = colors.secondaryForeground
                                            ),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text("Setuju", fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Detail Sub-tabs
                TabRow(
                    selectedTabIndex = activeTab.ordinal,
                    containerColor = colors.background,
                    contentColor = colors.primary
                ) {
                    DetailTab.entries.forEach { tab ->
                        val title = if (tab == DetailTab.REVIEWS) "Ulasan (${book.reviews.size})" else tab.label
                        Tab(
                            selected = activeTab == tab,
                            onClick = { onSelectTab(tab) },
                            text = { Text(title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                        )
                    }
                }

                when (activeTab) {
                    DetailTab.OVERVIEW -> {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                book.synopsis,
                                fontSize = 13.sp,
                                lineHeight = 20.sp,
                                color = colors.mutedForeground
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MiniSpecBox("Halaman", "${book.pages} hal", Modifier.weight(1f))
                                MiniSpecBox("Bahasa", book.language, Modifier.weight(1f))
                                MiniSpecBox("Terbit", "${book.year}", Modifier.weight(1f))
                                MiniSpecBox("Stok", "${book.stock} eks", Modifier.weight(1f))
                            }
                            Text(
                                "Laporan Cek Fisik Aksara",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.foreground
                            )
                            val notes = book.conditionNotes.ifEmpty { listOf("Kondisi telah diperiksa layak baca") }
                            notes.forEach { note ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.Check, contentDescription = null, tint = colors.success, modifier = Modifier.size(16.dp))
                                    Text(note, fontSize = 12.sp, color = colors.mutedForeground)
                                }
                            }
                        }
                    }

                    DetailTab.EXCERPT -> {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.card,
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Pratinjau Kutipan — Bab 1",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.mutedForeground
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedButton(
                                            onClick = { onAdjustExcerptFont(-1) },
                                            shape = RoundedCornerShape(6.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                            modifier = Modifier.height(30.dp)
                                        ) {
                                            Text("A-", fontSize = 12.sp, color = colors.foreground)
                                        }
                                        OutlinedButton(
                                            onClick = { onAdjustExcerptFont(1) },
                                            shape = RoundedCornerShape(6.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                            modifier = Modifier.height(30.dp)
                                        ) {
                                            Text("A+", fontSize = 12.sp, color = colors.foreground)
                                        }
                                    }
                                }
                                HorizontalDivider(color = colors.border)
                                Text(
                                    text = "“${book.excerpt.ifBlank { book.synopsis }}”",
                                    fontFamily = EditorialSerif,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = excerptFontSizeSp.sp,
                                    lineHeight = (excerptFontSizeSp + 8).sp,
                                    color = colors.foreground
                                )
                                HorizontalDivider(color = colors.border)
                                Text(
                                    "Lanjutkan membaca seluruh ${book.pages} halaman dengan memesan buku ini.",
                                    fontSize = 11.sp,
                                    color = colors.mutedForeground
                                )
                            }
                        }
                    }

                    DetailTab.REVIEWS -> {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (book.reviews.isEmpty()) {
                                Text(
                                    "Belum ada ulasan. Jadilah yang pertama mengulas!",
                                    fontSize = 12.sp,
                                    color = colors.mutedForeground
                                )
                            } else {
                                book.reviews.forEach { review ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = colors.card,
                                        border = BorderStroke(1.dp, colors.border),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(review.user, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.foreground)
                                                Text(review.date, fontSize = 11.sp, color = colors.mutedForeground)
                                            }
                                            Text("★".repeat(review.rating), fontSize = 12.sp, color = colors.warning)
                                            Text(review.text, fontSize = 12.sp, color = colors.mutedForeground)
                                        }
                                    }
                                }
                            }

                            // Add Review Form
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.card,
                                border = BorderStroke(1.dp, colors.border),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("Tulis Ulasan Singkat", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colors.foreground)
                                    OutlinedTextField(
                                        value = reviewName,
                                        onValueChange = { reviewName = it },
                                        label = { Text("Nama Anda", fontSize = 12.sp) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf(5, 4, 3).forEach { stars ->
                                            val active = reviewRating == stars
                                            Surface(
                                                onClick = { reviewRating = stars },
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (active) colors.primary else colors.content
                                            ) {
                                                Text(
                                                    "$stars ★",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (active) colors.primaryForeground else colors.foreground,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                    }
                                    OutlinedTextField(
                                        value = reviewText,
                                        onValueChange = { reviewText = it },
                                        label = { Text("Bagikan kesan tentang buku ini...", fontSize = 12.sp) },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    Button(
                                        onClick = {
                                            if (reviewName.isNotBlank() && reviewText.isNotBlank()) {
                                                onSubmitReview(reviewName, reviewRating, reviewText)
                                                reviewName = ""
                                                reviewText = ""
                                                reviewRating = 5
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = colors.primary,
                                            contentColor = colors.primaryForeground
                                        )
                                    ) {
                                        Text("Kirim Ulasan", fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun SpecRow(label: String, value: String, boldValue: Boolean = false) {
    val colors = AksaraThemeTokens.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 12.sp, color = colors.mutedForeground)
        Text(
            value,
            fontSize = 12.sp,
            fontWeight = if (boldValue) FontWeight.SemiBold else FontWeight.Normal,
            color = colors.foreground
        )
    }
}

@Composable
private fun MiniSpecBox(label: String, value: String, modifier: Modifier = Modifier) {
    val colors = AksaraThemeTokens.colors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = colors.card,
        border = BorderStroke(1.dp, colors.border)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text(label, fontSize = 10.sp, color = colors.mutedForeground)
            Text(value, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.foreground)
        }
    }
}
