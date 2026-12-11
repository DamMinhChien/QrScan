package com.damminhchien.qrscan.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

private val RowMinHeight = 72.dp
private val RowStart = 16.dp
private val RowEnd = 4.dp

/** Hình dạng của dòng thứ [index] trong một nhóm [count] dòng: nhóm trông như một thẻ, chỉ bo hai đầu. */
internal fun groupedShape(index: Int, count: Int): Shape {
    val top = if (index == 0) Dimens.CardRadius else 0.dp
    val bottom = if (index == count - 1) Dimens.CardRadius else 0.dp
    return RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom)
}

/** Một dòng danh sách mã: ô biểu tượng theo loại, tiêu đề, dòng phụ và nút xoá. */
@Composable
internal fun CodeRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    deleteDescription: String,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    shape: Shape,
    showDivider: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier.fillMaxWidth(), shape = shape, color = MaterialTheme.colorScheme.surfaceContainerLowest) {
        Column {
            Row(
                modifier = Modifier
                    .clickable(onClick = onClick)
                    .heightIn(min = RowMinHeight)
                    .padding(start = RowStart, end = RowEnd),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.GapMedium),
            ) {
                TypeTile(icon, tint, size = Dimens.RowTileSize, radius = Dimens.RowTileRadius, iconSize = Dimens.RowTileIcon)
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(Dimens.MinTouch)) {
                    Icon(Icons.Default.Delete, contentDescription = deleteDescription, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (showDivider) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = RowStart),
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
            }
        }
    }
}
