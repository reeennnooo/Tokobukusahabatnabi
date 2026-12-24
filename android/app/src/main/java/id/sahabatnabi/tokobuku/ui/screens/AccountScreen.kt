package id.sahabatnabi.tokobuku.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.sahabatnabi.tokobuku.BuildConfig
import id.sahabatnabi.tokobuku.data.CatalogSeed
import id.sahabatnabi.tokobuku.ui.theme.AksaraThemeTokens
import id.sahabatnabi.tokobuku.ui.theme.EditorialSerif
import id.sahabatnabi.tokobuku.viewmodel.MarketplaceUiState

@Composable
fun AccountScreen(
    state: MarketplaceUiState,
    onRegister: (name: String, sellerType: String, email: String, phone: String, city: String, password: String) -> Boolean,
    onLogin: (identifier: String, password: String) -> Boolean,
    onQuickSwitchUser: (String) -> Unit,
    onLogout: () -> Unit,
    onGoToSell: () -> Unit,
    onGoToListings: () -> Unit,
    onOpenAdminPanel: () -> Unit
) {
    val colors = AksaraThemeTokens.colors
    val context = LocalContext.current
    val user = state.currentUser

    var forceRegisterNew by remember { mutableStateOf(false) }
    var isRegisterTab by remember { mutableStateOf(true) }
    var regSellerType by remember { mutableStateOf("Perorangan") }
    var regName by remember { mutableStateOf("") }
    var regEmail by remember { mutableStateOf("") }
    var regPhone by remember { mutableStateOf("") }
    var regCity by remember { mutableStateOf("") }
    var regPassword by remember { mutableStateOf("") }

    var loginId by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }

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
                "Akun Pengguna & Penjual",
                fontFamily = EditorialSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = colors.foreground
            )
            Text(
                "Daftar sebagai perorangan atau pustaka/toko buku untuk mulai berjualan.",
                fontSize = 12.sp,
                color = colors.mutedForeground
            )
        }

        if (state.authPendingSell && user == null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.content,
                border = BorderStroke(1.dp, colors.primary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Langkah 1 dari 2: Daftar atau masuk sebagai pengguna/penjual terlebih dahulu agar buku Anda tampil atas nama Anda atau nama pustaka Anda.",
                    fontSize = 12.sp,
                    color = colors.foreground,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        if (user != null && !forceRegisterNew) {
            val myBooksCount = state.books.count { it.ownerUserId == user.id || it.seller == user.name }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.card,
                border = BorderStroke(1.dp, colors.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = colors.content,
                                border = BorderStroke(1.dp, colors.border)
                            ) {
                                Text(
                                    user.sellerType,
                                    fontSize = 11.sp,
                                    color = colors.mutedForeground,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                user.name,
                                fontFamily = EditorialSerif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = colors.foreground
                            )
                            Text(
                                buildString {
                                    append(user.email)
                                    if (user.phone.isNotBlank()) append(" • ${user.phone}")
                                },
                                fontSize = 12.sp,
                                color = colors.mutedForeground
                            )
                        }
                        Text("Aktif", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = colors.success)
                    }

                    HorizontalDivider(color = colors.border)

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Kota: ${user.city}", fontSize = 12.sp, color = colors.foreground)
                        Text("Buku Tayang: $myBooksCount judul", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.foreground)
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onGoToSell,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primary,
                                contentColor = colors.primaryForeground
                            )
                        ) {
                            Text("+ Jual Buku", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        OutlinedButton(
                            onClick = onGoToListings,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, colors.border)
                        ) {
                            Text("Lapak Saya", fontSize = 12.sp, color = colors.foreground)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(onClick = {
                            forceRegisterNew = true
                            isRegisterTab = true
                        }) {
                            Text("Daftar akun baru", fontSize = 12.sp, color = colors.primary)
                        }
                        TextButton(onClick = onLogout) {
                            Text("Keluar Akun", fontSize = 12.sp, color = colors.error)
                        }
                    }
                }
            }
        } else {
            // Segmented Switch: Register vs Login
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.content,
                border = BorderStroke(1.dp, colors.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
                    Surface(
                        onClick = { isRegisterTab = true },
                        shape = RoundedCornerShape(9.dp),
                        color = if (isRegisterTab) colors.card else colors.content,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            "Daftar Penjual",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isRegisterTab) colors.foreground else colors.mutedForeground,
                            modifier = Modifier.padding(vertical = 9.dp, horizontal = 12.dp)
                        )
                    }
                    Surface(
                        onClick = { isRegisterTab = false },
                        shape = RoundedCornerShape(9.dp),
                        color = if (!isRegisterTab) colors.card else colors.content,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            "Masuk (${state.users.size} Akun)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (!isRegisterTab) colors.foreground else colors.mutedForeground,
                            modifier = Modifier.padding(vertical = 9.dp, horizontal = 12.dp)
                        )
                    }
                }
            }

            if (isRegisterTab) {
                val isPustaka = regSellerType == "Pustaka / Toko Buku"
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.card,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Daftar sebagai *", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.foreground)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CatalogSeed.SELLER_TYPES.forEach { type ->
                                val selected = regSellerType == type
                                Surface(
                                    onClick = { regSellerType = type },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) colors.content else colors.background,
                                    border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) colors.primary else colors.border),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(type, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.foreground)
                                        Text(
                                            if (type == "Perorangan") "Pakai nama orang" else "Pakai nama pustaka",
                                            fontSize = 10.sp,
                                            color = colors.mutedForeground
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = regName,
                            onValueChange = { regName = it },
                            label = { Text(if (isPustaka) "Nama Pustaka / Toko Buku *" else "Nama Lengkap Penjual *", fontSize = 12.sp) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )
                        OutlinedTextField(
                            value = regEmail,
                            onValueChange = { regEmail = it },
                            label = { Text("Email / Username *", fontSize = 12.sp) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = regPhone,
                                onValueChange = { regPhone = it },
                                label = { Text("No. WhatsApp", fontSize = 12.sp) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            )
                            OutlinedTextField(
                                value = regCity,
                                onValueChange = { regCity = it },
                                label = { Text("Kota Kirim *", fontSize = 12.sp) },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            )
                        }
                        OutlinedTextField(
                            value = regPassword,
                            onValueChange = { regPassword = it },
                            label = { Text("Kata Sandi / PIN (min. 4 karakter) *", fontSize = 12.sp) },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )

                        Button(
                            onClick = {
                                val ok = onRegister(regName, regSellerType, regEmail, regPhone, regCity, regPassword)
                                if (ok) {
                                    forceRegisterNew = false
                                    regName = ""
                                    regEmail = ""
                                    regPhone = ""
                                    regCity = ""
                                    regPassword = ""
                                }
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
                            Text(
                                if (state.authPendingSell) "Daftar & Lanjut Jual Buku" else "Daftar Pengguna / Penjual",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        if (forceRegisterNew && user != null) {
                            TextButton(
                                onClick = { forceRegisterNew = false },
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Text("Kembali ke profil ${user.name}", fontSize = 12.sp, color = colors.mutedForeground)
                            }
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.card,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = loginId,
                            onValueChange = { loginId = it },
                            label = { Text("Email atau Nama Penjual / Pustaka", fontSize = 12.sp) },
                            placeholder = { Text("pustaka@sahabatnabi.id", fontSize = 12.sp) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )
                        OutlinedTextField(
                            value = loginPassword,
                            onValueChange = { loginPassword = it },
                            label = { Text("Kata Sandi / PIN", fontSize = 12.sp) },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )
                        Button(
                            onClick = {
                                if (onLogin(loginId, loginPassword)) {
                                    forceRegisterNew = false
                                    loginId = ""
                                    loginPassword = ""
                                }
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
                            Text("Masuk Akun", fontWeight = FontWeight.SemiBold)
                        }

                        if (state.users.isNotEmpty()) {
                            HorizontalDivider(color = colors.border)
                            Text(
                                "Masuk Cepat (Akun di Perangkat Ini)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.mutedForeground
                            )
                            state.users.forEach { acc ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = colors.background,
                                    border = BorderStroke(1.dp, colors.border),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            forceRegisterNew = false
                                            onQuickSwitchUser(acc.id)
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(Icons.Filled.Storefront, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
                                            Column {
                                                Text(acc.name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, color = colors.foreground)
                                                Text("${acc.sellerType} • ${acc.city}", fontSize = 11.sp, color = colors.mutedForeground)
                                            }
                                        }
                                        Text("Masuk →", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.primary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Panel Admin Card
        Surface(
            onClick = onOpenAdminPanel,
            shape = RoundedCornerShape(16.dp),
            color = colors.card,
            border = BorderStroke(1.dp, colors.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.secondary,
                    modifier = Modifier.size(42.dp)
                ) {
                    Icon(
                        Icons.Filled.AdminPanelSettings,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.padding(9.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Panel Admin Aksara",
                        fontFamily = EditorialSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = colors.foreground
                    )
                    Text(
                        "Tambah/edit buku, atur stok eksemplar, kelola penjual & status pesanan (PIN: admin123).",
                        fontSize = 11.sp,
                        color = colors.mutedForeground
                    )
                }
                Spacer(Modifier.width(4.dp))
                Text("Buka →", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.primary)
            }
        }

        // Privacy Policy & App Version Card (Play Store compliance)
        Surface(
            onClick = {
                val intent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://tokobukusahabatnabi.web-id.id/privacy-policy.html")
                )
                runCatching { context.startActivity(intent) }
            },
            shape = RoundedCornerShape(14.dp),
            color = colors.content,
            border = BorderStroke(1.dp, colors.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Kebijakan Privasi & Ketentuan",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.foreground
                    )
                    Text(
                        "Toko Buku Sahabat Nabi v${BuildConfig.VERSION_NAME} • Data tersimpan lokal di perangkat",
                        fontSize = 11.sp,
                        color = colors.mutedForeground
                    )
                }
                Text("Baca →", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.primary)
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}
