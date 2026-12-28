package com.example.cheesebox_individual.view

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cheesebox_individual.R

private val PageCream = Color(0xFFFFF7EC)
private val Plum = Color(0xFF4A1D40)
private val Pink = Color(0xFFFF809F)
private val Yellow = Color(0xFFFFD593)
private val SoftYellow = Color(0xFFFFE8C4)

class LandingActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LandingScreen(
                onLogin = { startActivity(Intent(this, LoginActivity::class.java)) },
                onSignUp = { startActivity(Intent(this, SignUpActivity::class.java)) }
            )
        }
    }
}

@Composable
fun LandingScreen(onLogin: () -> Unit = {}, onSignUp: () -> Unit = {}) {
    Column(Modifier.fillMaxSize().background(PageCream).safeDrawingPadding()) {
        // Top bar
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(painterResource(R.drawable.cheesebox), "Cheese Box logo", Modifier.size(36.dp))
            Spacer(Modifier.width(8.dp))
            Text("cheese box", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Plum,
                modifier = Modifier.weight(1f))
            TextButton(onClick = onLogin) { Text("Log in", color = Plum) }
            ColorButton("Sign up", Pink, onSignUp)
        }
        HorizontalDivider(color = Plum.copy(alpha = 0.1f))

        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Hero(onLogin, onSignUp)
            Features()
            HowItWorks()
            Footer()
        }
    }
}

@Composable
private fun Hero(onLogin: () -> Unit, onSignUp: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(16.dp)) {
        Text(
            "ONLINE PHOTOBOOTH", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Plum,
            modifier = Modifier.background(Yellow, CircleShape)
                .padding(horizontal = 10.dp, vertical = 4.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text("Your photobooth,\nanywhere you go.", fontSize = 30.sp, lineHeight = 36.sp,
            fontWeight = FontWeight.Bold, color = Plum)
        Spacer(Modifier.height(10.dp))
        Text("Snap a strip with a 3-2-1 countdown, add filters, frames and stickers, " +
                "then save it and share it.", fontSize = 14.sp, color = Plum)
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ColorButton("Start the booth", Pink, onSignUp, Modifier.weight(1f))
            ColorButton("Log in", Yellow, onLogin, Modifier.weight(1f))
        }
        Spacer(Modifier.height(20.dp))
        Image(
            painter = painterResource(R.drawable.hero_camera),
            contentDescription = "Camera and photo strip",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().aspectRatio(1.08f)
                .clip(RoundedCornerShape(12.dp))
        )
    }
}

@Composable
private fun Features() {
    Column(
        Modifier.fillMaxWidth().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Heading("FEATURES", "Everything you need for the perfect strip")
        Text("From the first countdown to the final share link, Cheese Box keeps it simple.",
            fontSize = 13.sp, color = Plum, textAlign = TextAlign.Center)
        Row(
            Modifier.fillMaxWidth().height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val half = Modifier.weight(1f).fillMaxHeight()
            FeatureCard(Pink, "Live booth", "Countdown, multi-shot and instant strips.", half)
            FeatureCard(Color(0xFF7FA993), "Edit and decorate",
                "Filters, frames, stickers and captions.", half)
        }
        FeatureCard(Color(0xFFF8CF83), "Community",
            "Post strips, react, comment and follow other photo fans.", Modifier.fillMaxWidth())
    }
}

@Composable
private fun FeatureCard(dot: Color, title: String, body: String, modifier: Modifier) {
    Column(modifier.background(SoftYellow, RoundedCornerShape(12.dp)).padding(12.dp)) {
        Box(Modifier.size(30.dp).background(dot, CircleShape), contentAlignment = Alignment.Center) {
            Text("✧", color = Plum, fontSize = 16.sp)
        }
        Spacer(Modifier.height(8.dp))
        Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Plum)
        Text(body, fontSize = 12.sp, lineHeight = 16.sp, color = Plum)
    }
}

@Composable
private fun HowItWorks() {
    Column(
        Modifier.fillMaxWidth().background(SoftYellow).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Heading("HOW IT WORKS", "Snap, style, share")
        Step("1", "Snap", "Open the booth, allow the camera and smile through the countdown.")
        Step("2", "Style", "Pick a layout, then add filters, frames, stickers and your caption.")
        Step("3", "Share", "Download your strip or post it to the community.")
    }
}

@Composable
private fun Step(number: String, title: String, body: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(28.dp).background(Plum, CircleShape), contentAlignment = Alignment.Center) {
            Text(number, color = Color.White, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Plum)
            Text(body, fontSize = 12.sp, lineHeight = 16.sp, color = Plum)
        }
    }
}

@Composable
private fun Heading(label: String, title: String) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 11.sp, color = Plum)
        Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Plum,
            textAlign = TextAlign.Center)
    }
}

@Composable
private fun Footer() {
    Row(
        Modifier.fillMaxWidth().background(Plum).padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("Cheese Box", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Text("About   Privacy   Terms   Contact", color = Color.White, fontSize = 11.sp)
    }
}

@Composable
private fun ColorButton(
    text: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = color),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) { Text(text, color = Plum, fontWeight = FontWeight.Bold) }
}

@Preview(showBackground = true)
@Composable
fun LandingScreenPreview() {
    LandingScreen()
}