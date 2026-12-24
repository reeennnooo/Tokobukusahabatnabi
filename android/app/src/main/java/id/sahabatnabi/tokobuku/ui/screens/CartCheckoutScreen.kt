package id.sahabatnabi.tokobuku.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.sahabatnabi.tokobuku.data.CatalogSeed
import id.sahabatnabi.tokobuku.domain.MarketplaceEngine
import id.sahabatnabi.tokobuku.ui.components.EditorialBookCover
import id.sahabatnabi.tokobuku.ui.theme.AksaraThemeTokens
import id.sahabatnabi.tokobuku.ui.theme.EditorialSerif
import id.sahabatnabi.tokobuku.viewmodel.CartStep
import id.sahabatnabi.tokobuku.viewmodel.MarketplaceUiState
import kotlin.math.max

@Composable
fun CartCheckoutScreen(
    state: MarketplaceUiState,
    onClose: () -> Unit,
    onUpdateQty: (bookId: String, delta: Int) -> Unit,
    onApplyPromo: (String) -> Unit,
    onSelectShipping: (String) -> Unit,
    onSelectPayment: (String) -> Unit,
    onSetStep: (CartStep) -> Unit,
    onCompleteCheckout: (buyerName: String, address: String) -> Unit,
    onGoToOrders: () -> Unit
) {
    val colors = AksaraThemeTokens.colors
    val context = LocalContext.current

    val totals = remember(state.books, state.cart, state.shippingMethod, state.appliedPromo) {
        MarketplaceEngine.computeCartTotals(
            books = state.books,
            cart = state.cart,
            shippingMethod = state.shippingMethod,
            appliedPromo = state.appliedPromo
        )
    }

    var promoInput by remember(state.appliedPromo) { mutableStateOf(state.appliedPromo ?: "") }
    var buyerName by remember { mutableStateOf(state.currentUser?.name ?: "Rina Kusuma") }
    var buyerAddress by remember { mutableStateOf("Jl. Kemang Raya No. 18, Jakarta Selatan 12730") }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = colors.background
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Surface(color = colors.card, shadowElevation = 2.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Tutup", tint = colors.foreground)
                    }
                    Column {
                        Text(
                            "Keranjang Belanja",
                            fontFamily = EditorialSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = colors.foreground
                        )
                        Text("${totals.totalQty} buku dipilih", fontSize = 11.sp, color = colors.mutedForeground)
                    }
                }
            }

            // Free shipping progress bar
            if (state.cartStep != CartStep.SUCCESS) {
                val remaining = max(0, CatalogSeed.FREE_SHIPPING_THRESHOLD - totals.subtotal)
                val progress = (totals.subtotal.toFloat() / CatalogSeed.FREE_SHIPPING_THRESHOLD.toFloat()).coerceIn(0f, 1f)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.content)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (remaining == 0)
                            "Selamat! Pesananmu dapat Gratis Ongkir Reguler."
                        else
                            "Tambah ${MarketplaceEngine.formatRupiah(remaining)} lagi untuk Gratis Ongkir Reguler",
                        fontSize = 11.sp,
                        fontWeight = if (remaining == 0) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (remaining == 0) colors.success else colors.mutedForeground
                    )
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = colors.primary,
                        trackColor = colors.border
                    )
                }
            }

            // Body
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when {
                    state.cartStep == CartStep.SUCCESS && state.lastOrder != null -> {
                        val o = state.lastOrder
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(colors.content),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = colors.success, modifier = Modifier.size(30.dp))
                            }
                            Text(
                                "Pesanan Berhasil Dibuat!",
                                fontFamily = EditorialSerif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 21.sp,
                                color = colors.foreground
                            )
                            Text(
                                "Nomor resi & detail pesanan tersimpan di menu Rak Saya → Pesanan.",
                                fontSize = 12.sp,
                                color = colors.mutedForeground
                            )

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.card,
                                border = BorderStroke(1.dp, colors.border),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    SummaryRow("ID Pesanan", o.id, monospace = true, bold = true)
                                    SummaryRow("Penerima", o.buyerName)
                                    SummaryRow("Pembayaran", o.payment)
                                    SummaryRow("Total Bayar", MarketplaceEngine.formatRupiah(o.total), bold = true)
                                }
                            }

                            OutlinedButton(
                                onClick = {
                                    val receipt = "Pesanan ${o.id} (${o.date}) — ${o.buyerName}, Total ${MarketplaceEngine.formatRupiah(o.total)}, ${o.payment}."
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, receipt)
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Bagikan Bukti Pesanan"))
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Bagikan Bukti Pesanan", color = colors.foreground)
                            }
                        }
                    }

                    totals.items.isEmpty() -> {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.card,
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("Keranjang masih kosong", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = colors.foreground)
                                Text(
                                    "Tambahkan 2+ buku sekaligus untuk hemat diskon paket otomatis 5%.",
                                    fontSize = 12.sp,
                                    color = colors.mutedForeground
                                )
                            }
                        }
                    }

                    state.cartStep == CartStep.CHECKOUT -> {
                        TextButton(onClick = { onSetStep(CartStep.ITEMS) }) {
                            Text("← Kembali ke Keranjang", fontSize = 12.sp, color = colors.primary)
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.card,
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Alamat Pengiriman", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colors.foreground)
                                OutlinedTextField(
                                    value = buyerName,
                                    onValueChange = { buyerName = it },
                                    label = { Text("Nama Penerima *", fontSize = 12.sp) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                OutlinedTextField(
                                    value = buyerAddress,
                                    onValueChange = { buyerAddress = it },
                                    label = { Text("Alamat Lengkap *", fontSize = 12.sp) },
                                    minLines = 2,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.card,
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Pilih Pengiriman", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colors.foreground)
                                val options = listOf(
                                    Triple("reguler", "Reguler Hemat (2–3 hari)", if (totals.qualifiesFreeShip) "Gratis" else "Rp 16.000"),
                                    Triple("sameday", "Same Day Instan (Hari ini)", "Rp 28.000"),
                                    Triple("pickup", "Ambil di Titik Aksara", "Gratis")
                                )
                                options.forEach { (id, label, cost) ->
                                    val selected = state.shippingMethod == id
                                    Surface(
                                        onClick = { onSelectShipping(id) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selected) colors.content else colors.background,
                                        border = BorderStroke(1.dp, if (selected) colors.primary else colors.border),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                RadioButton(
                                                    selected = selected,
                                                    onClick = { onSelectShipping(id) },
                                                    colors = RadioButtonDefaults.colors(selectedColor = colors.primary)
                                                )
                                                Text(label, fontSize = 12.sp, color = colors.foreground)
                                            }
                                            Text(cost, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.foreground)
                                        }
                                    }
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.card,
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Metode Pembayaran", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colors.foreground)
                                CatalogSeed.PAYMENT_METHODS.chunked(2).forEach { pair ->
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        pair.forEach { pm ->
                                            val selected = state.paymentMethod == pm
                                            Surface(
                                                onClick = { onSelectPayment(pm) },
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (selected) colors.content else colors.background,
                                                border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) colors.primary else colors.border),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    pm,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = colors.foreground,
                                                    modifier = Modifier.padding(10.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        // Cart Items list
                        totals.items.forEach { item ->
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
                                        title = item.book.title,
                                        author = item.book.author,
                                        category = item.book.category,
                                        paletteId = item.book.paletteId,
                                        compact = true,
                                        modifier = Modifier.width(50.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(
                                            item.book.title,
                                            fontFamily = EditorialSerif,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            color = colors.foreground
                                        )
                                        Text(
                                            buildString {
                                                append(item.book.condition)
                                                if (item.isDealPrice) append(" • Harga Deal")
                                            },
                                            fontSize = 11.sp,
                                            color = colors.mutedForeground
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                MarketplaceEngine.formatRupiah(item.unitPrice),
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = colors.foreground
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                OutlinedButton(
                                                    onClick = { onUpdateQty(item.book.id, -1) },
                                                    shape = RoundedCornerShape(8.dp),
                                                    contentPadding = PaddingValues(0.dp),
                                                    modifier = Modifier.size(30.dp)
                                                ) {
                                                    Text("−", fontWeight = FontWeight.Bold, color = colors.foreground)
                                                }
                                                Text("${item.qty}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colors.foreground)
                                                OutlinedButton(
                                                    onClick = { onUpdateQty(item.book.id, 1) },
                                                    shape = RoundedCornerShape(8.dp),
                                                    contentPadding = PaddingValues(0.dp),
                                                    modifier = Modifier.size(30.dp)
                                                ) {
                                                    Text("+", fontWeight = FontWeight.Bold, color = colors.foreground)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Promo code box
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.card,
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Kode Promo (AKSARA10 / ONGKIRFREE)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.foreground)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = promoInput,
                                        onValueChange = { promoInput = it.uppercase() },
                                        placeholder = { Text("AKSARA10", fontSize = 12.sp) },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    Button(
                                        onClick = { onApplyPromo(promoInput) },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = colors.secondary,
                                            contentColor = colors.secondaryForeground
                                        )
                                    ) {
                                        Text("Pakai", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Footer
            Surface(color = colors.card, shadowElevation = 6.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when {
                        state.cartStep == CartStep.SUCCESS -> {
                            Button(
                                onClick = onGoToOrders,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.primary,
                                    contentColor = colors.primaryForeground
                                )
                            ) {
                                Text("Lacak di Pesanan Saya", fontWeight = FontWeight.SemiBold)
                            }
                        }

                        totals.items.isEmpty() -> {
                            Button(
                                onClick = onClose,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.secondary,
                                    contentColor = colors.secondaryForeground
                                )
                            ) {
                                Text("Jelajahi Buku", fontWeight = FontWeight.SemiBold)
                            }
                        }

                        else -> {
                            SummaryRow("Subtotal (${totals.totalQty} buku)", MarketplaceEngine.formatRupiah(totals.subtotal))
                            if (totals.bundleDiscount > 0) {
                                SummaryRow("Diskon Paket 2+ Buku (5%)", "-${MarketplaceEngine.formatRupiah(totals.bundleDiscount)}", isSuccess = true)
                            }
                            if (totals.promoDiscount > 0) {
                                SummaryRow("Promo ${state.appliedPromo}", "-${MarketplaceEngine.formatRupiah(totals.promoDiscount)}", isSuccess = true)
                            }
                            if (state.cartStep == CartStep.CHECKOUT) {
                                SummaryRow(
                                    "Ongkos Kirim",
                                    if (totals.shippingCost == 0) "Gratis" else MarketplaceEngine.formatRupiah(totals.shippingCost)
                                )
                            }
                            HorizontalDivider(color = colors.border)
                            SummaryRow(
                                if (state.cartStep == CartStep.CHECKOUT) "Total Pembayaran" else "Estimasi Total",
                                MarketplaceEngine.formatRupiah(totals.grandTotal),
                                bold = true
                            )
                            Button(
                                onClick = {
                                    if (state.cartStep == CartStep.ITEMS) {
                                        onSetStep(CartStep.CHECKOUT)
                                    } else {
                                        onCompleteCheckout(buyerName, buyerAddress)
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.primary,
                                    contentColor = colors.primaryForeground
                                )
                            ) {
                                Text(
                                    if (state.cartStep == CartStep.ITEMS) "Lanjut ke Checkout"
                                    else "Bayar Sekarang • ${MarketplaceEngine.formatRupiah(totals.grandTotal)}",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    bold: Boolean = false,
    isSuccess: Boolean = false,
    monospace: Boolean = false
) {
    val colors = AksaraThemeTokens.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            fontSize = if (bold) 14.sp else 12.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = if (isSuccess) colors.success else if (bold) colors.foreground else colors.mutedForeground
        )
        Text(
            value,
            fontSize = if (bold) 14.sp else 12.sp,
            fontFamily = if (monospace) FontFamily.Monospace else FontFamily.SansSerif,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
            color = if (isSuccess) colors.success else colors.foreground
        )
    }
}
