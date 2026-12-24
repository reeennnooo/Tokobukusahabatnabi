package id.sahabatnabi.tokobuku.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.sahabatnabi.tokobuku.data.CatalogSeed
import id.sahabatnabi.tokobuku.ui.theme.EditorialSerif
import id.sahabatnabi.tokobuku.ui.theme.parseHexColor

@Composable
fun EditorialBookCover(
    title: String,
    author: String,
    category: String,
    paletteId: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val palette = CatalogSeed.paletteById(paletteId)
    val bgColor = parseHexColor(palette.bgHex)
    val accentColor = parseHexColor(palette.accentHex)
    val inkColor = parseHexColor(palette.inkHex)
    val shape = RoundedCornerShape(topStart = 3.dp, topEnd = 9.dp, bottomEnd = 9.dp, bottomStart = 3.dp)

    Box(
        modifier = modifier
            .shadow(elevation = if (compact) 4.dp else 7.dp, shape = shape, clip = false)
            .clip(shape)
            .background(bgColor)
            .aspectRatio(240f / 340f)
    ) {
        // Motif & inner editorial frame
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val inset = w * (16f / 240f)
            drawRect(
                color = inkColor.copy(alpha = 0.16f),
                topLeft = Offset(inset, inset),
                size = Size(w - inset * 2f, h - inset * 2f),
                style = Stroke(width = (w / 240f).coerceAtLeast(1f))
            )
            drawBookMotif(palette.motif, accentColor, inkColor)
        }

        // Typography overlay
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = if (compact) 11.dp else 15.dp,
                    end = if (compact) 8.dp else 12.dp,
                    top = if (compact) 10.dp else 14.dp,
                    bottom = if (compact) 8.dp else 12.dp
                )
        ) {
            if (!compact) {
                Text(
                    text = category.uppercase(),
                    color = accentColor,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .width(26.dp)
                        .height(2.dp)
                        .background(accentColor)
                )
                Spacer(modifier = Modifier.height(7.dp))
            }

            Text(
                text = title.ifBlank { "Tanpa Judul" },
                color = inkColor,
                fontFamily = EditorialSerif,
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 10.sp else 14.sp,
                lineHeight = if (compact) 12.sp else 17.sp,
                maxLines = if (compact) 2 else 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(if (compact) 2.dp else 4.dp))

            Text(
                text = author,
                color = inkColor.copy(alpha = 0.82f),
                fontSize = if (compact) 8.sp else 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.weight(1f))

            if (!compact) {
                Text(
                    text = "aksara edition",
                    color = inkColor.copy(alpha = 0.55f),
                    fontFamily = EditorialSerif,
                    fontStyle = FontStyle.Italic,
                    fontSize = 9.sp,
                    maxLines = 1
                )
            }
        }

        // Tactile book spine sheen on left edge
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(if (compact) 7.dp else 11.dp)
                .background(
                    Brush.horizontalGradient(
                        0.0f to Color.Black.copy(alpha = 0.34f),
                        0.28f to Color.White.copy(alpha = 0.16f),
                        0.54f to Color.Black.copy(alpha = 0.18f),
                        0.78f to Color.White.copy(alpha = 0.08f),
                        1.0f to Color.Transparent
                    )
                )
        )
    }
}

private fun DrawScope.drawBookMotif(motif: String, accent: Color, ink: Color) {
    val sx = size.width / 240f
    val sy = size.height / 340f
    fun x(v: Float) = v * sx
    fun y(v: Float) = v * sy

    when (motif) {
        "waves" -> {
            val p1 = Path().apply {
                moveTo(0f, y(245f))
                quadraticTo(x(60f), y(220f), x(120f), y(245f))
                quadraticTo(x(180f), y(270f), x(240f), y(245f))
                lineTo(x(240f), y(340f))
                lineTo(0f, y(340f))
                close()
            }
            drawPath(p1, accent.copy(alpha = 0.22f))

            val p2 = Path().apply {
                moveTo(0f, y(268f))
                quadraticTo(x(60f), y(244f), x(120f), y(268f))
                quadraticTo(x(180f), y(292f), x(240f), y(268f))
                lineTo(x(240f), y(340f))
                lineTo(0f, y(340f))
                close()
            }
            drawPath(p2, accent.copy(alpha = 0.34f))
            drawCircle(accent.copy(alpha = 0.82f), radius = x(22f), center = Offset(x(176f), y(212f)))
        }

        "columns" -> {
            drawRect(accent.copy(alpha = 0.65f), Offset(x(34f), y(218f)), Size(x(172f), y(6f)))
            listOf(46f, 88f, 136f, 178f).forEach { colX ->
                drawRoundRect(
                    color = accent.copy(alpha = 0.32f),
                    topLeft = Offset(x(colX), y(228f)),
                    size = Size(x(16f), y(86f)),
                    cornerRadius = CornerRadius(x(2f), x(2f))
                )
            }
            drawCircle(
                color = accent,
                radius = x(14f),
                center = Offset(x(120f), y(196f)),
                style = Stroke(width = x(2f).coerceAtLeast(1f))
            )
        }

        "arch" -> {
            val outer = Path().apply {
                moveTo(x(46f), y(340f))
                lineTo(x(46f), y(238f))
                arcTo(Rect(x(46f), y(164f), x(194f), y(312f)), 180f, 180f, false)
                lineTo(x(194f), y(340f))
                close()
            }
            drawPath(outer, accent.copy(alpha = 0.18f))
            drawPath(outer, accent.copy(alpha = 0.55f), style = Stroke(width = x(1.5f).coerceAtLeast(1f)))

            val inner = Path().apply {
                moveTo(x(72f), y(340f))
                lineTo(x(72f), y(248f))
                arcTo(Rect(x(72f), y(200f), x(168f), y(296f)), 180f, 180f, false)
                lineTo(x(168f), y(340f))
                close()
            }
            drawPath(inner, accent.copy(alpha = 0.24f))
            drawCircle(accent.copy(alpha = 0.72f), radius = x(16f), center = Offset(x(120f), y(242f)))
        }

        "orbits" -> {
            val center = Offset(x(120f), y(248f))
            rotate(-24f, pivot = center) {
                drawOval(
                    color = accent.copy(alpha = 0.55f),
                    topLeft = Offset(x(44f), y(222f)),
                    size = Size(x(152f), y(52f)),
                    style = Stroke(width = x(1.6f).coerceAtLeast(1f))
                )
            }
            rotate(24f, pivot = center) {
                drawOval(
                    color = ink.copy(alpha = 0.3f),
                    topLeft = Offset(x(44f), y(222f)),
                    size = Size(x(152f), y(52f)),
                    style = Stroke(width = x(1.4f).coerceAtLeast(1f))
                )
            }
            drawCircle(accent, radius = x(12f), center = center)
            drawCircle(ink, radius = x(5f), center = Offset(x(176f), y(222f)))
            drawCircle(accent, radius = x(4f), center = Offset(x(66f), y(272f)))
        }

        "coins" -> {
            drawCircle(accent.copy(alpha = 0.22f), radius = x(44f), center = Offset(x(96f), y(252f)))
            drawCircle(ink.copy(alpha = 0.35f), radius = x(44f), center = Offset(x(96f), y(252f)), style = Stroke(x(1.5f).coerceAtLeast(1f)))
            drawCircle(ink.copy(alpha = 0.16f), radius = x(44f), center = Offset(x(144f), y(252f)))
            drawCircle(ink.copy(alpha = 0.55f), radius = x(44f), center = Offset(x(144f), y(252f)), style = Stroke(x(1.5f).coerceAtLeast(1f)))
            drawLine(ink.copy(alpha = 0.4f), Offset(x(40f), y(308f)), Offset(x(200f), y(308f)), strokeWidth = x(1.5f).coerceAtLeast(1f))
        }

        "botanical" -> {
            drawCircle(accent.copy(alpha = 0.22f), radius = x(42f), center = Offset(x(120f), y(244f)))
            val leaf = Path().apply {
                moveTo(x(120f), y(315f))
                cubicTo(x(120f), y(270f), x(80f), y(250f), x(74f), y(218f))
                cubicTo(x(102f), y(222f), x(118f), y(244f), x(120f), y(266f))
                cubicTo(x(122f), y(244f), x(138f), y(222f), x(166f), y(218f))
                cubicTo(x(160f), y(250f), x(120f), y(270f), x(120f), y(315f))
                close()
            }
            drawPath(leaf, accent.copy(alpha = 0.7f))
            drawCircle(ink.copy(alpha = 0.55f), radius = x(14f), center = Offset(x(120f), y(212f)), style = Stroke(x(1.5f).coerceAtLeast(1f)))
        }

        "cosmos" -> {
            drawCircle(
                color = accent.copy(alpha = 0.35f),
                radius = x(52f),
                center = Offset(x(120f), y(248f)),
                style = Stroke(
                    width = x(1.2f).coerceAtLeast(1f),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(x(4f), x(4f)))
                )
            )
            drawCircle(accent.copy(alpha = 0.26f), radius = x(30f), center = Offset(x(120f), y(248f)))
            drawCircle(accent, radius = x(11f), center = Offset(x(120f), y(248f)))
            drawCircle(ink, radius = x(2.5f), center = Offset(x(62f), y(214f)))
            drawCircle(accent, radius = x(3f), center = Offset(x(182f), y(204f)))
            drawCircle(ink, radius = x(2f), center = Offset(x(174f), y(292f)))
            drawCircle(accent, radius = x(2.5f), center = Offset(x(70f), y(288f)))
        }

        "bauhaus" -> {
            drawRect(accent.copy(alpha = 0.72f), Offset(x(44f), y(206f)), Size(x(66f), y(98f)))
            drawCircle(ink.copy(alpha = 0.18f), radius = x(46f), center = Offset(x(148f), y(255f)))
            drawRoundRect(
                color = ink.copy(alpha = 0.82f),
                topLeft = Offset(x(132f), y(246f)),
                size = Size(x(54f), y(16f)),
                cornerRadius = CornerRadius(x(8f), x(8f))
            )
        }

        "code" -> {
            drawRoundRect(
                color = ink.copy(alpha = 0.08f),
                topLeft = Offset(x(34f), y(200f)),
                size = Size(x(172f), y(106f)),
                cornerRadius = CornerRadius(x(8f), x(8f))
            )
            drawRoundRect(
                color = accent.copy(alpha = 0.45f),
                topLeft = Offset(x(34f), y(200f)),
                size = Size(x(172f), y(106f)),
                cornerRadius = CornerRadius(x(8f), x(8f)),
                style = Stroke(width = x(1.3f).coerceAtLeast(1f))
            )
            drawRoundRect(accent.copy(alpha = 0.85f), Offset(x(48f), y(220f)), Size(x(62f), y(7f)), CornerRadius(x(3.5f)))
            drawRoundRect(ink.copy(alpha = 0.38f), Offset(x(48f), y(238f)), Size(x(118f), y(6f)), CornerRadius(x(3f)))
            drawRoundRect(accent.copy(alpha = 0.5f), Offset(x(64f), y(254f)), Size(x(90f), y(6f)), CornerRadius(x(3f)))
            drawRoundRect(ink.copy(alpha = 0.28f), Offset(x(48f), y(270f)), Size(x(76f), y(6f)), CornerRadius(x(3f)))
            drawRoundRect(accent.copy(alpha = 0.65f), Offset(x(48f), y(286f)), Size(x(44f), y(6f)), CornerRadius(x(3f)))
        }

        "strata" -> {
            val s1 = Path().apply {
                moveTo(0f, y(226f))
                cubicTo(x(64f), y(208f), x(156f), y(242f), x(240f), y(216f))
                lineTo(x(240f), y(340f)); lineTo(0f, y(340f)); close()
            }
            val s2 = Path().apply {
                moveTo(0f, y(256f))
                cubicTo(x(82f), y(238f), x(148f), y(274f), x(240f), y(248f))
                lineTo(x(240f), y(340f)); lineTo(0f, y(340f)); close()
            }
            val s3 = Path().apply {
                moveTo(0f, y(288f))
                cubicTo(x(78f), y(274f), x(162f), y(302f), x(240f), y(282f))
                lineTo(x(240f), y(340f)); lineTo(0f, y(340f)); close()
            }
            drawPath(s1, accent.copy(alpha = 0.22f))
            drawPath(s2, accent.copy(alpha = 0.38f))
            drawPath(s3, ink.copy(alpha = 0.16f))
        }

        "map" -> {
            val route = Path().apply {
                moveTo(x(36f), y(248f))
                quadraticTo(x(64f), y(228f), x(96f), y(244f))
                quadraticTo(x(128f), y(260f), x(162f), y(238f))
                quadraticTo(x(184f), y(226f), x(206f), y(254f))
            }
            drawPath(route, accent.copy(alpha = 0.75f), style = Stroke(width = x(4f).coerceAtLeast(2f), cap = StrokeCap.Round))
            val dashed = Path().apply {
                moveTo(x(54f), y(274f))
                quadraticTo(x(94f), y(260f), x(132f), y(276f))
                quadraticTo(x(164f), y(288f), x(194f), y(268f))
            }
            drawPath(
                dashed,
                ink.copy(alpha = 0.45f),
                style = Stroke(
                    width = x(2f).coerceAtLeast(1f),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(x(5f), x(5f)))
                )
            )
            drawCircle(ink, radius = x(6f), center = Offset(x(96f), y(244f)))
            drawCircle(accent, radius = x(6f), center = Offset(x(162f), y(238f)))
        }

        else -> {
            val m1 = Path().apply {
                moveTo(x(36f), y(304f)); lineTo(x(120f), y(196f)); lineTo(x(204f), y(304f)); close()
            }
            val m2 = Path().apply {
                moveTo(x(84f), y(304f)); lineTo(x(152f), y(216f)); lineTo(x(210f), y(304f)); close()
            }
            drawPath(m1, accent.copy(alpha = 0.28f))
            drawPath(m2, accent.copy(alpha = 0.55f))
            drawLine(ink.copy(alpha = 0.45f), Offset(x(36f), y(304f)), Offset(x(204f), y(304f)), strokeWidth = x(1.5f).coerceAtLeast(1f))
        }
    }
}
