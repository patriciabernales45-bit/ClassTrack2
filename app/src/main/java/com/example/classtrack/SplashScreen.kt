package com.example.classtrack

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/** First screen: the CT logo, then the title and the yellow "Get Started" button fade in. */
@Composable
fun SplashScreen(onStart: () -> Unit) {
    var show by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(900); show = true }           // after 0.9 second ...
    val a by animateFloatAsState(if (show) 1f else 0f, tween(600), label = "fade")   // ... fade in the rest

    Column(
        Modifier.fillMaxSize().background(SplashBg).padding(30.dp),
        verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(88.dp).background(Color(0xFF151B2B), CircleShape).border(3.dp, Color(0xFFF5C518), CircleShape), Alignment.Center) {
            Text("CT", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        }
        // APP TITLE
        Text(
            text = "Class Track",
            modifier = Modifier
                .padding(top = 18.dp)
                .alpha(a),
            color = Color.White,
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold
        )

// TAGLINE
        Text(
            text = "Your schedule, minus the chaos.",
            modifier = Modifier
                .padding(top = 8.dp)
                .alpha(a),
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(Modifier.height(110.dp))

// GET STARTED BUTTON
        Button(
            onClick = onStart,
            modifier = Modifier
                .alpha(a)
                .width(230.dp)
                .height(46.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Yellow,
                contentColor = Color.Black
            )
        ) {
            Text(
                "Get Started",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
