
package com.example.classtrack

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// General card colors
private val ClassNavy = Color(0xFF101B91)
private val ClassText = Color(0xFF0D1B35)

// Each subject gets its own consistent color
private val SubjectColors = listOf(
    Color(0xFF4A6FA5), // Blue
    Color(0xFF4F8A68), // Green
    Color(0xFF9673B9), // Purple
    Color(0xFFD58A45), // Orange
    Color(0xFFC75C5C), // Red
    Color(0xFF3D9A9A), // Teal
    Color(0xFFB58A35), // Gold
    Color(0xFF6876B5)  // Indigo
)

private fun getSubjectColor(subject: String): Color {
    val index = Math.floorMod(
        subject.trim().lowercase().hashCode(),
        SubjectColors.size
    )
    return SubjectColors[index]
}

// Unified class card
@Composable
fun UnifiedClassCard(
    item: ClassItem,
    nowMin: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isNext: Boolean = false
) {
    // Different color for each subject
    val classColor = getSubjectColor(item.subject)

    val status = when {
        nowMin >= item.startMin && nowMin < item.endMin -> "NOW"
        nowMin >= item.endMin -> "DONE"
        isNext -> "NEXT UP"
        else -> "UPCOMING"
    }

    val statusColor = when (status) {
        "NOW" -> Color(0xFFC95757)
        "DONE" -> Color(0xFF777777)
        "NEXT UP" -> ClassNavy
        else -> Color(0xFF99702C)
    }

    val statusBackground = when (status) {
        "NOW" -> Color(0xFFE8B3B0)
        "DONE" -> Color(0xFFEEEEEE)
        "NEXT UP" -> Color(0xFFDCE5F5)
        else -> Color(0xFFF3E5C8)
    }

    FloatCard(
        modifier = modifier.clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Subject color on the left edge
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(88.dp)
                    .background(
                        color = classColor,
                        shape = RoundedCornerShape(
                            topStart = 12.dp,
                            bottomStart = 12.dp
                        )
                    )
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = item.subject,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = ClassText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = "TIME: ${Util.fmt(item.startMin)} - ${Util.fmt(item.endMin)}",
                        fontSize = 11.sp,
                        color = Color(0xFF333333),
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Text(
                        text = "ROOM: ${item.room}",
                        fontSize = 11.sp,
                        color = Color(0xFF333333)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                // Status badge
                Box(
                    modifier = Modifier
                        .background(
                            statusBackground,
                            RoundedCornerShape(8.dp)
                        )
                        .padding(
                            horizontal = 10.dp,
                            vertical = 9.dp
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = status,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = statusColor
                    )
                }
            }
        }
    }
}
