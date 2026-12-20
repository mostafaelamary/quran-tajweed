package com.mostafaelamary.qurantajweed.ui.reader

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mostafaelamary.qurantajweed.ui.theme.quranTextStyle

/**
 * الكتلة النصية القرآنية الوحيدة في التطبيق: خط أمير القرآن، سطر مرتفع،
 * وإبراز نطاق من النص (آية كاملة أو كلمة) بشريط لكل سطر عبر تخطيط النص نفسه.
 *
 * تُستخدم في صفحة المصحف وفي معاينة الرئيسية معاً، حتى يكون التشكيل واحداً في المكانين.
 */
@Composable
fun QuranTextBlock(
    text: String,
    fontSizeSp: Int,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    highlightRange: IntRange? = null,
    highlightColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
    textAlign: TextAlign = TextAlign.Justify,
    onTapOffset: ((Int) -> Unit)? = null,
    onLongPressOffset: ((Int) -> Unit)? = null,
    onLayout: ((TextLayoutResult) -> Unit)? = null,
) {
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }

    Text(
        text = text,
        style = quranTextStyle(fontSizeSp),
        color = color,
        textAlign = textAlign,
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                val result = layout ?: return@drawBehind
                val range = highlightRange ?: return@drawBehind
                if (range.first < 0 || range.last + 1 > result.layoutInput.text.length) return@drawBehind
                drawRangeHighlight(result, range, highlightColor)
            }
            .then(
                if (onTapOffset != null || onLongPressOffset != null) {
                    Modifier.pointerInput(text) {
                        detectTapGestures(
                            onTap = { position ->
                                val result = layout ?: return@detectTapGestures
                                onTapOffset?.invoke(result.getOffsetForPosition(position))
                            },
                            onLongPress = { position ->
                                val result = layout ?: return@detectTapGestures
                                onLongPressOffset?.invoke(result.getOffsetForPosition(position))
                            },
                        )
                    }
                } else {
                    Modifier
                }
            ),
        onTextLayout = {
            layout = it
            onLayout?.invoke(it)
        },
    )
}

/** شريط إبراز رفيع لكل سطر تشغله الآية، لا صندوقاً حول كلمة واحدة. */
internal fun DrawScope.drawRangeHighlight(
    layout: TextLayoutResult,
    range: IntRange,
    color: Color,
) {
    val textLength = layout.layoutInput.text.length
    if (textLength == 0) return
    val firstLine = layout.getLineForOffset(range.first.coerceIn(0, textLength - 1))
    val lastLine = layout.getLineForOffset(range.last.coerceIn(0, textLength - 1))
    val glyphHeight = layout.layoutInput.style.fontSize.toPx() * 1.45f
    for (line in firstLine..lastLine) {
        val lineTop = layout.getLineTop(line)
        val lineBottom = layout.getLineBottom(line)
        val lineLeft = layout.getLineLeft(line)
        val lineRight = layout.getLineRight(line)
        val startX = if (line == firstLine) {
            layout.getHorizontalPosition(range.first.coerceIn(0, textLength - 1), usePrimaryDirection = true)
        } else {
            lineRight
        }
        val endX = if (line == lastLine) {
            layout.getHorizontalPosition((range.last + 1).coerceAtMost(textLength), usePrimaryDirection = false)
        } else {
            lineLeft
        }
        val left = minOf(startX, endX).coerceIn(lineLeft, lineRight)
        val right = maxOf(startX, endX).coerceIn(lineLeft, lineRight)
        val top = (lineBottom - glyphHeight).coerceAtLeast(lineTop)
        drawRoundRect(
            color = color,
            topLeft = Offset(left, top),
            size = Size((right - left).coerceAtLeast(0f), lineBottom - top),
            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
        )
    }
}
