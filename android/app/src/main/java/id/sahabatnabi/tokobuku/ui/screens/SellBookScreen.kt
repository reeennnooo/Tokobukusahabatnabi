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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.sahabatnabi.tokobuku.data.CatalogSeed
import id.sahabatnabi.tokobuku.data.SellerUser
import id.sahabatnabi.tokobuku.domain.MarketplaceEngine
import id.sahabatnabi.tokobuku.ui.components.EditorialBookCover
import id.sahabatnabi.tokobuku.ui.theme.AksaraThemeTokens
import id.sahabatnabi.tokobuku.ui.theme.EditorialSerif
import id.sahabatnabi.tokobuku.ui.theme.parseHexColor
import kotlin.math.roundToInt

@Composable
fun SellBookScreen(
    currentUser: SellerUser?,
    onOpenAccountForSeller: () -> Unit,
    onShowMessage: (String) -> Unit,
    onPublishBook: (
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
    ) -> Unit
) {
    val colors = AksaraThemeTokens.colors

    var sellerType by remember { mutableStateOf(currentUser?.sellerType ?: "Perorangan") }
    var sellerName by remember { mutableStateOf(currentUser?.name ?: "") }
    var city by remember { mutableStateOf(currentUser?.city ?: "Jakarta Selatan") }
    var isbn by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(CatalogSeed.BOOK_CATEGORIES.first()) }
    var publisher by remember { mutableStateOf("") }
    var pages by remember { mutableStateOf("310") }
    var year by remember { mutableStateOf("2024") }
    var stock by remember { mutableStateOf("1") }
    var condition by remember { mutableStateOf("Preloved Mulus") }
    var retailPrice by remember { mutableStateOf("110000") }
    var sellPrice by remember { mutableStateOf("72000") }
    var negotiable by remember { mutableStateOf(true) }
    var synopsis by remember { mutableStateOf("") }
    var paletteId by remember { mutableStateOf("forest") }

    var showCategoryMenu by remember { mutableStateOf(false) }

    LaunchedEffect(currentUser?.id) {
        if (currentUser != null) {
            if (sellerName.isBlank()) sellerName = currentUser.name
            sellerType = currentUser.sellerType
            if (currentUser.city.isNotBlank()) city = currentUser.city
        }
    }

    val retailInt = retailPrice.toIntOrNull() ?: 100_000
    val sellInt = sellPrice.toIntOrNull() ?: 0
    val estimate = MarketplaceEngine.estimateSellPrices(retailInt, condition, sellInt)

    fun applyIsbnLookup(raw: String) {
        val found = MarketplaceEngine.lookupIsbnPreset(raw)
        if (found != null) {
            isbn = found.isbn
            title = found.title
            author = found.author
            category = found.category
            pages = found.pages.toString()
            retailPrice = found.retailPrice.toString()
            synopsis = found.synopsis
            paletteId = found.paletteId
            val suggested = ((found.retailPrice * 0.65) / 1000.0).roundToInt() * 1000
            sellPrice = suggested.toString()
            onShowMessage("Metadata ISBN \"${found.title}\" otomatis terisi!")
        } else {
            onShowMessage("ISBN tidak ada di preset demo — silakan isi manual atau pilih pindai cepat.")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                "Jual Buku di Aksara",
                fontFamily = EditorialSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = colors.foreground
            )
            Text(
                "Auto-isi via ISBN & estimasi harga pasar instan dalam 30 detik.",
                fontSize = 12.sp,
                color = colors.mutedForeground
            )
        }

        // Seller Identity Box
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = colors.card,
            border = BorderStroke(1.dp, colors.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Identitas Penjual", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colors.foreground)
                    Text(
                        if (currentUser != null) "Ganti akun" else "Daftar / Masuk",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.primary,
                        modifier = Modifier.clickable(onClick = onOpenAccountForSeller)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CatalogSeed.SELLER_TYPES.forEach { type ->
                        val active = sellerType == type
                        Surface(
                            onClick = { sellerType = type },
                            shape = RoundedCornerShape(8.dp),
                            color = if (active) colors.primary else colors.content,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                type,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (active) colors.primaryForeground else colors.foreground,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = sellerName,
                    onValueChange = { sellerName = it },
                    label = { Text("Nama Orang / Pustaka Penjual *", fontSize = 12.sp) },
                    placeholder = { Text("Mis. Pustaka Sahabat Nabi", fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
            }
        }

        // Smart ISBN Auto-Fill Box
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = colors.card,
            border = BorderStroke(1.dp, colors.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Deteksi Cepat ISBN-13", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colors.foreground)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = isbn,
                        onValueChange = { isbn = it },
                        placeholder = { Text("9786020332956", fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    Button(
                        onClick = { applyIsbnLookup(isbn) },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.secondary,
                            contentColor = colors.secondaryForeground
                        )
                    ) {
                        Text("Auto-Isi", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Text("Coba pindai cepat:", fontSize = 11.sp, color = colors.mutedForeground)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CatalogSeed.ISBN_PRESETS.forEach { preset ->
                        Surface(
                            onClick = { applyIsbnLookup(preset.isbn) },
                            shape = RoundedCornerShape(8.dp),
                            color = colors.content,
                            border = BorderStroke(1.dp, colors.border)
                        ) {
                            Text(
                                "${preset.title} – ${preset.author}",
                                fontSize = 11.sp,
                                color = colors.foreground,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // Book Metadata Form
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = colors.card,
            border = BorderStroke(1.dp, colors.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Detail Buku", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colors.foreground)
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Judul Buku *", fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
                OutlinedTextField(
                    value = author,
                    onValueChange = { author = it },
                    label = { Text("Penulis *", fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
                Box {
                    OutlinedButton(
                        onClick = { showCategoryMenu = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, colors.border)
                    ) {
                        Text("Kategori: $category", color = colors.foreground, fontSize = 13.sp)
                    }
                    DropdownMenu(expanded = showCategoryMenu, onDismissRequest = { showCategoryMenu = false }) {
                        CatalogSeed.BOOK_CATEGORIES.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = {
                                    category = cat
                                    showCategoryMenu = false
                                }
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = publisher,
                        onValueChange = { publisher = it },
                        label = { Text("Penerbit", fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = city,
                        onValueChange = { city = it },
                        label = { Text("Kota Kirim", fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = pages,
                        onValueChange = { pages = it.filter(Char::isDigit) },
                        label = { Text("Halaman", fontSize = 11.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = year,
                        onValueChange = { year = it.filter(Char::isDigit) },
                        label = { Text("Tahun", fontSize = 11.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = stock,
                        onValueChange = { stock = it.filter(Char::isDigit) },
                        label = { Text("Stok", fontSize = 11.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }
        }

        // Condition & Smart Price Estimator
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = colors.card,
            border = BorderStroke(1.dp, colors.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Kondisi & Estimator Harga", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colors.foreground)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CatalogSeed.CONDITIONS.forEach { cond ->
                        val active = condition == cond
                        Surface(
                            onClick = { condition = cond },
                            shape = RoundedCornerShape(8.dp),
                            color = if (active) colors.primary else colors.content
                        ) {
                            Text(
                                cond,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (active) colors.primaryForeground else colors.foreground,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = retailPrice,
                        onValueChange = { retailPrice = it.filter(Char::isDigit) },
                        label = { Text("Harga Ritel (Rp)", fontSize = 11.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = sellPrice,
                        onValueChange = { sellPrice = it.filter(Char::isDigit) },
                        label = { Text("Harga Jual (Rp) *", fontSize = 11.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    )
                }

                // Suggested price card
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.content,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Saran Harga Cepat Laku", fontSize = 11.sp, color = colors.mutedForeground)
                            Text(
                                MarketplaceEngine.formatRupiah(estimate.suggestedPrice),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.foreground
                            )
                        }
                        Button(
                            onClick = { sellPrice = estimate.suggestedPrice.toString() },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primary,
                                contentColor = colors.primaryForeground
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text("Pakai", fontSize = 12.sp)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = negotiable,
                        onCheckedChange = { negotiable = it },
                        colors = CheckboxDefaults.colors(checkedColor = colors.primary)
                    )
                    Text("Aktifkan fitur Tawar Harga untuk pembeli", fontSize = 12.sp, color = colors.foreground)
                }

                Text(
                    "Estimasi terima bersih (pot. 3%): ${MarketplaceEngine.formatRupiah(estimate.netPayout)}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.success
                )

                OutlinedTextField(
                    value = synopsis,
                    onValueChange = { synopsis = it },
                    label = { Text("Sinopsis & Catatan Kondisi", fontSize = 12.sp) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
            }
        }

        // Cover Palette Picker + Live 3D Book Preview
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = colors.card,
            border = BorderStroke(1.dp, colors.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Warna Sampul & Pratinjau Langsung", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colors.foreground)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CatalogSeed.COVER_PALETTES.take(7).forEach { p ->
                        val selected = paletteId == p.id
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(parseHexColor(p.bgHex))
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) colors.foreground else colors.border,
                                    shape = CircleShape
                                )
                                .clickable { paletteId = p.id }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EditorialBookCover(
                        title = title.ifBlank { "Judul Buku Anda" },
                        author = author.ifBlank { "Nama Penulis" },
                        category = category,
                        paletteId = paletteId,
                        modifier = Modifier.width(108.dp)
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            title.ifBlank { "Judul Buku Anda" },
                            fontFamily = EditorialSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            color = colors.foreground
                        )
                        Text(author.ifBlank { "Nama Penulis" }, fontSize = 12.sp, color = colors.mutedForeground)
                        Text(
                            "Penjual: ${sellerName.ifBlank { currentUser?.name ?: "Lapak Anda" }}",
                            fontSize = 11.sp,
                            color = colors.mutedForeground
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            MarketplaceEngine.formatRupiah(sellInt),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.foreground
                        )
                        if (retailInt > sellInt) {
                            Text(
                                MarketplaceEngine.formatRupiah(retailInt),
                                fontSize = 11.sp,
                                color = colors.mutedForeground,
                                textDecoration = TextDecoration.LineThrough
                            )
                        }
                    }
                }
            }
        }

        Button(
            onClick = {
                onPublishBook(
                    sellerName,
                    sellerType,
                    title,
                    author,
                    category,
                    publisher,
                    city,
                    pages.toIntOrNull() ?: 280,
                    year.toIntOrNull() ?: 2024,
                    stock.toIntOrNull() ?: 1,
                    condition,
                    retailInt,
                    sellInt.coerceAtLeast(10_000),
                    negotiable,
                    isbn,
                    synopsis,
                    paletteId
                )
                if (title.isNotBlank() && author.isNotBlank()) {
                    isbn = ""
                    title = ""
                    author = ""
                    publisher = ""
                    synopsis = ""
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.primary,
                contentColor = colors.primaryForeground
            )
        ) {
            Text("Tayangkan Buku Sekarang", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        Spacer(Modifier.height(16.dp))
    }
}
