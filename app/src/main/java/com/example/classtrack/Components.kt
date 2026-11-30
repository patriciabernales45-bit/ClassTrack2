package com.example.classtrack

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

// =====================================================================
// Small building blocks used by every screen (like Lego pieces).
// =====================================================================

/** An icon from res/drawable */
@Composable
fun Ic(res: Int, tint: Color = Color.Black, size: Dp = 24.dp, modifier: Modifier = Modifier) {
    Icon(painterResource(res), contentDescription = null, tint = tint, modifier = modifier.size(size))
}

/** Big serif title ("Schedule", "Good Morning" ...) */
@Composable
fun TitleText(text: String, size: TextUnit = 28.sp, modifier: Modifier = Modifier, align: TextAlign? = null) {
    Text(text, modifier, fontFamily = FontFamily.Serif, fontSize = size, color = Color.Black, textAlign = align, lineHeight = size * 1.2f)
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.Black)
}

/** A card with a shadow = the "floating" effect */
@Composable
fun FloatCard(
    modifier: Modifier = Modifier, color: Color = CardBg, elevation: Dp = 6.dp, radius: Dp = 12.dp,
    onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = if (onClick != null) modifier.clickable { onClick() } else modifier,
        shape = RoundedCornerShape(radius),
        colors = CardDefaults.cardColors(containerColor = color),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation),
        content = content
    )
}

@Composable
fun NavyButton(
    text: String, onClick: () -> Unit, modifier: Modifier = Modifier, container: Color = Navy,
    content: Color = Color.White, radius: Dp = 22.dp, height: Dp = 46.dp, size: TextUnit = 15.sp
) {
    Button(
        onClick = onClick, modifier = modifier.height(height), shape = RoundedCornerShape(radius),
        colors = ButtonDefaults.buttonColors(containerColor = container, contentColor = content),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
    ) { Text(text, fontWeight = FontWeight.Bold, fontSize = size) }
}

/** Light grey text box (Login / Register / Edit Profile) */
@Composable
fun Field(
    value: String, onChange: (String) -> Unit, hint: String, modifier: Modifier = Modifier,
    password: Boolean = false, keyboard: KeyboardType = KeyboardType.Text, color: Color = Color(0xFFF2F0EB), error: Boolean = false
) {
    Box(
        modifier.fillMaxWidth().height(44.dp).background(color, RoundedCornerShape(6.dp))
            .then(if (error) Modifier.border(1.dp, Color(0xFFB42318), RoundedCornerShape(6.dp)) else Modifier).padding(horizontal = 12.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        if (value.isEmpty()) Text(hint, fontSize = 12.sp, color = Color(0xFF777777))
        BasicTextField(
            value, onChange, singleLine = true, modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(fontSize = 12.sp, color = Color.Black),
            visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = if (password) KeyboardType.Password else keyboard)
        )
    }
}

/** Grey tile with an icon (Add Class form). pick = true -> tapping opens a picker instead of the keyboard. */
@Composable
fun Tile(
    icon: Int, label: String, value: String, hint: String, modifier: Modifier = Modifier,
    pick: Boolean = false, onClick: () -> Unit = {}, onChange: (String) -> Unit = {}
) {
    Row(
        modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(9.dp)).background(TileBg, RoundedCornerShape(9.dp))
            .let { if (pick) it.clickable(onClick = onClick) else it }
            .padding(horizontal = 10.dp, vertical = 6.dp).heightIn(min = 52.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Ic(icon, Blue)
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f)) {
            Text(label, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            if (pick) {
                Text(value.ifEmpty { hint }, fontSize = 12.sp, color = if (value.isEmpty()) Color(0xFF555555) else Color(0xFF333333))
            } else Box {
                if (value.isEmpty()) Text(hint, fontSize = 12.sp, color = Color(0xFF555555))
                BasicTextField(value, onChange, singleLine = true, modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(fontSize = 12.sp, color = Color(0xFF333333)))
            }
        }
    }
}

/** Mon / Tue ... button (navy when selected) */
@Composable
fun RowScope.DayChip(text: String, on: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.weight(1f).padding(horizontal = 3.dp).height(30.dp)
            .background(if (on) Navy else ChipBg, RoundedCornerShape(15.dp)).clickable { onClick() },
        contentAlignment = Alignment.Center
    ) { Text(text, fontSize = 12.sp, color = if (on) Color.White else Color(0xFF1F3A6B)) }
}

/** Top bar: back arrow + title (+ something on the right) */
@Composable
fun Header(title: String, onBack: (() -> Unit)?, size: TextUnit = 29.sp, right: @Composable () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(28.dp)) { if (onBack != null) Ic(R.drawable.ic_back, size = 26.dp, modifier = Modifier.clickable { onBack() }) }
        TitleText(title, size, Modifier.weight(1f), TextAlign.Center)
        Box(Modifier.size(28.dp), contentAlignment = Alignment.Center) { right() }
    }
}

/** The information pop-up */
@Composable
fun InfoDialog(title: String, body: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss, containerColor = Color(0xFFF6F3EC),
        title = { TitleText(title, 22.sp) },
        text = { Column(Modifier.verticalScroll(rememberScrollState())) { Text(body, fontSize = 13.5.sp, lineHeight = 20.sp) } },
        confirmButton = { NavyButton("OK", onDismiss, Modifier.fillMaxWidth()) }
    )
}

/** "Logging out..." / "Account Deleted." box */
@Composable
fun MessageDialog(text: String) {
    Dialog(onDismissRequest = {}) {
        Box(Modifier.fillMaxWidth().background(Color(0xFFF6F3EC), RoundedCornerShape(14.dp)).padding(vertical = 50.dp), Alignment.Center) {
            Text(text, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
    }
}

/** One class card: colored border + stripe, pink "Now" badge. compact = smaller texts (Home with many classes). */


@Composable
fun ClassCard(
    c: ClassItem,
    now: Long,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    onClick: () -> Unit
) {
    val col = Util.colorFor(c.subject)
    val shape = RoundedCornerShape(10.dp)

    Box(
        modifier
            .height(IntrinsicSize.Min)
            .background(Color(0xFFF9F6F1), shape)
            .border(2.dp, col, shape)
            .clip(shape)
            .clickable { onClick() }
    ) {
        Box(
            Modifier
                .width(6.dp)
                .fillMaxHeight()
                .background(col)
                .align(Alignment.CenterStart)
        )


        Column(
            Modifier
                .fillMaxWidth()
                .padding(
                    start = 20.dp,
                    top = 12.dp,
                    bottom = 12.dp,
                    end = if (compact) 48.dp else 70.dp
                ),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                c.subject,
                fontSize = if (compact) 15.sp else 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End
            )

            Text(
                "TIME: ${Util.fmt(c.startMin)} - ${Util.fmt(c.endMin)}",
                fontSize = if (compact) 11.sp else 12.sp,
                modifier = Modifier.padding(top = 4.dp),
                color = Color(0xFF222222),
                textAlign = TextAlign.End
            )

            Text(
                "ROOM: ${c.room}",
                fontSize = if (compact) 11.sp else 12.sp,
                color = Color(0xFF222222),
                textAlign = TextAlign.End
            )
        }


        if (Util.isNow(c, now)) {
            Text(
                "Now",
                color = NowText,
                fontSize = if (compact) 9.sp else 11.sp,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 12.dp)
                    .background(NowBg, RoundedCornerShape(20.dp))
                    .padding(
                        horizontal = if (compact) 8.dp else 14.dp,
                        vertical = if (compact) 2.dp else 4.dp
                    )
            )
        }
    }
}



@Composable
fun NoteCard(subject: String, text: String, modifier: Modifier = Modifier, color: Color = PinBg, onClick: () -> Unit, trailing: @Composable () -> Unit = {}) {
    FloatCard(modifier.fillMaxWidth(), color, 3.dp, 10.dp, onClick) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(subject, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text(text, fontSize = 12.5.sp, color = Color(0xFF222222), modifier = Modifier.padding(top = 3.dp))
            }
            trailing()
        }
    }
}
/** "10 min v" drop-down */
@Composable
fun LeadPicker(seconds: Int, onChange: (Int) -> Unit, none: Boolean = false) {
    var open by remember { mutableStateOf(false) }
    Box {
        Row(Modifier.background(Color(0xFFEFE8DA), RoundedCornerShape(20.dp)).clickable { open = true }.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text(if (none && seconds == 0) "Remind me" else Util.leadLabel(seconds), fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Ic(R.drawable.ic_down, size = 20.dp)
        }
        DropdownMenu(open, { open = false }) {
            if (none) DropdownMenuItem(text = { Text("No reminder") }, onClick = { onChange(0); open = false })
            Util.LEAD_LABELS.forEachIndexed { i, label ->
                DropdownMenuItem(text = { Text(label) }, onClick = { onChange(Util.LEAD_VALUES[i]); open = false })
            }
        }
    }
}

/** Empty box: "No classes today / Tap Add to schedule one" */
@Composable
fun EmptyBox(modifier: Modifier = Modifier, button: (@Composable () -> Unit)? = null) {
    FloatCard(modifier.fillMaxWidth(), Color.White, 2.dp) {
        Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Ic(R.drawable.ic_calendar_plus, Gold, 48.dp)
            Text("No classes today", Modifier.padding(top = 12.dp), fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Text("Tap Add to schedule one", Modifier.padding(top = 3.dp), fontSize = 12.5.sp, color = Color(0xFF222222))
            if (button != null) { Spacer(Modifier.height(14.dp)); button() }
        }
    }
}

/** The round profile picture (the user's own photo, or the default avatar) */
@Composable
fun Avatar(bitmap: androidx.compose.ui.graphics.ImageBitmap?, size: Dp, modifier: Modifier = Modifier) {
    val m = modifier.size(size).clip(androidx.compose.foundation.shape.CircleShape)
    if (bitmap != null) androidx.compose.foundation.Image(bitmap, null, m, contentScale = androidx.compose.ui.layout.ContentScale.Crop)
    else androidx.compose.foundation.Image(painterResource(R.drawable.avatar), null, m, contentScale = androidx.compose.ui.layout.ContentScale.Crop)
}

/** Red warning text (or a red box when box = true). Shows nothing when text is null. */
@Composable
fun Warning(text: String?, modifier: Modifier = Modifier, box: Boolean = false) {
    if (text == null) return
    Text("⚠ $text",
        modifier.then(if (box) Modifier.fillMaxWidth().background(Color(0xFFFBE3E3), RoundedCornerShape(8.dp)).padding(10.dp) else Modifier.padding(top = 3.dp)),
        fontSize = 11.5.sp, color = Color(0xFFB42318))
}
