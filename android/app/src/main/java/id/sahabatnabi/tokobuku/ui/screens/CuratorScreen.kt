package id.sahabatnabi.tokobuku.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.sahabatnabi.tokobuku.data.Book
import id.sahabatnabi.tokobuku.data.CuratorPrefs
import id.sahabatnabi.tokobuku.domain.MarketplaceEngine
import id.sahabatnabi.tokobuku.ui.components.EditorialBookCover
import id.sahabatnabi.tokobuku.ui.theme.AksaraThemeTokens
import id.sahabatnabi.tokobuku.ui.theme.EditorialSerif

@Composable
fun CuratorScreen(
    books: List<Book>,
    draftPrefs: CuratorPrefs,
    activeCurator: CuratorPrefs?,
    onUpdateDraft: (mood: String?, length: String?, budget: String?) -> Unit,
    onApplyCurator: () -> Unit,
    onClearCurator: () -> Unit,
    onOpenBook: (String) -> Unit
) {
    val colors = AksaraThemeTokens.colors
    val topPreview = remember(books, draftPrefs) {
        books
            .map { it to MarketplaceEngine.scoreBookForCurator(it, draftPrefs) }
            .sortedByDescending { it.second.score }
            .take(3)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                "Kurator Buku Pintar",
                fontFamily = EditorialSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = colors.foreground
            )
            Text(
                "Jawab 3 pertanyaan singkat untuk menemukan buku dengan kecocokan terbaik dari katalog Aksara.",
                fontSize = 12.sp,
                color = colors.mutedForeground
            )
        }

        // Step 1: Mood
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "1. Apa tujuan atau suasana bacamu saat ini?",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.foreground
            )
            val moods = listOf(
                Triple("sastra", "Cerita & Emosi Mendalam", "Novel sastra, sejarah hidup, kisah berkesan"),
                Triple("growth", "Upgrade Diri & Kebiasaan", "Psikologi praktis, filosofi tenang, produktivitas"),
                Triple("bisnis", "Karier, Uang & Strategi", "Keuangan pribadi, startup, teknologi & desain"),
                Triple("wawasan", "Perluas Cakrawala Ilmu", "Sejarah peradaban, semesta, sains populer")
            )
            moods.forEach { (id, title, subtitle) ->
                val selected = draftPrefs.mood == id
                Surface(
                    onClick = { onUpdateDraft(id, null, null) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) colors.content else colors.card,
                    border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) colors.primary else colors.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = colors.foreground)
                        Text(subtitle, fontSize = 11.sp, color = colors.mutedForeground)
                    }
                }
            }
        }

        // Step 2: Length
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "2. Ketebalan buku yang nyaman?",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.foreground
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Triple("short", "Ringkas", "< 300 hal"),
                    Triple("medium", "Sedang", "300–450 hal"),
                    Triple("long", "Mendalam", "> 450 hal")
                ).forEach { (id, title, sub) ->
                    val selected = draftPrefs.length == id
                    Surface(
                        onClick = { onUpdateDraft(null, id, null) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) colors.content else colors.card,
                        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) colors.primary else colors.border),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colors.foreground)
                            Text(sub, fontSize = 11.sp, color = colors.mutedForeground)
                        }
                    }
                }
            }
        }

        // Step 3: Budget
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "3. Preferensi anggaran?",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.foreground
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Triple("hemat", "Hemat", "≤ Rp 85rb"),
                    Triple("menengah", "Fleksibel", "≤ Rp 140rb"),
                    Triple("bebas", "Kolektor", "Bebas")
                ).forEach { (id, title, sub) ->
                    val selected = draftPrefs.budget == id
                    Surface(
                        onClick = { onUpdateDraft(null, null, id) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) colors.content else colors.card,
                        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) colors.primary else colors.border),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colors.foreground)
                            Text(sub, fontSize = 11.sp, color = colors.mutedForeground)
                        }
                    }
                }
            }
        }

        // CTA
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onApplyCurator,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.primaryForeground
                )
            ) {
                Text("Terapkan ke Katalog", fontWeight = FontWeight.SemiBold)
            }
            if (activeCurator != null) {
                OutlinedButton(
                    onClick = onClearCurator,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, colors.border)
                ) {
                    Text("Reset", color = colors.foreground)
                }
            }
        }

        // Instant Top-3 Preview
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "Pratinjau 3 Rekomendasi Teratas",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.foreground
            )
            topPreview.forEach { (book, match) ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.card,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenBook(book.id) }
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EditorialBookCover(
                            title = book.title,
                            author = book.author,
                            category = book.category,
                            paletteId = book.paletteId,
                            compact = true,
                            modifier = Modifier.width(52.dp)
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                "${match.score}% Cocok • ${match.reason}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.success
                            )
                            Text(
                                book.title,
                                fontFamily = EditorialSerif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = colors.foreground
                            )
                            Text(
                                "${book.author} • ${MarketplaceEngine.formatRupiah(book.price)}",
                                fontSize = 12.sp,
                                color = colors.mutedForeground
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}
