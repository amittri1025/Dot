package com.example.mediacompressor.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import com.composables.icons.lucide.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mediacompressor.ui.theme.Bg
import com.example.mediacompressor.ui.theme.Card
import com.example.mediacompressor.ui.theme.CardBorder
import com.example.mediacompressor.ui.theme.GradientHeroCard
import com.example.mediacompressor.ui.theme.GradientWine
import com.example.mediacompressor.ui.theme.Primary
import com.example.mediacompressor.ui.theme.PrimaryContainer
import com.example.mediacompressor.ui.theme.PrimaryLighter
import com.example.mediacompressor.ui.theme.TextMuted
import com.example.mediacompressor.ui.theme.TextPrimary
import com.example.mediacompressor.ui.theme.TextSecondary

@Composable
fun AboutScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Compact Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PrimaryContainer)
                    .border(1.dp, Primary.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Lucide.Info,
                    contentDescription = null,
                    tint = PrimaryLighter,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = "About",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "App & Developer Info",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Spacer(Modifier.height(18.dp))
        // Application Info Card
        Text(
            text = "Application Info",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(8.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Card)
                .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InfoRow(label = "Version", value = "1.0.10")
            InfoRow(label = "Developer", value = "Amit Tripathi")

        }

        Spacer(Modifier.height(14.dp))

        // Highlights Card
        Text(
            text = "Key Highlights",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(8.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Card)
                .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FeatureItem(
                icon = Lucide.ShieldCheck,
                title = "100% Offline & Private",
                description = "All compression is processed locally on your phone. No files are uploaded to the cloud."
            )
            FeatureItem(
                icon = Lucide.Minimize2,
                title = "Smart Batch Compression",
                description = "Compress photos and videos with configurable quality presets (WhatsApp, High, Medium, Low, Custom)."
            )
            FeatureItem(
                icon = Lucide.Zap,
                title = "On-Demand Gallery Saving",
                description = "Compressed files stay in private cache until you choose to download or save them."
            )
            FeatureItem(
                icon = Lucide.HardDrive,
                title = "Safe Original Protection",
                description = "Original source files are never deleted automatically, keeping your high-res masters secure."
            )
        }

        Spacer(Modifier.height(18.dp))

    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun FeatureItem(icon: ImageVector, title: String, description: String) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(PrimaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = PrimaryLighter,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(title, style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(2.dp))
            Text(description, style = MaterialTheme.typography.bodyMedium, fontSize = 11.sp, lineHeight = 15.sp)
        }
    }
}
