package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.ArenaUiState
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.NeonLime
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    state: ArenaUiState,
    onSetLanguage: (Boolean) -> Unit,
    onSetHaptics: (Boolean) -> Unit,
    onSaveCallsign: (String) -> Unit
) {
    val isBn = state.preferences.isBengali
    var callsignInput by remember(state.preferences.callsign) { mutableStateOf(state.preferences.callsign) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = if (isBn) "প্রোফাইল ও সেটিংস" else "PROFILE & SETTINGS",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary
        )

        // Player Callsign Card
        Surface(
            color = SurfaceCard,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SurfaceBorder, RoundedCornerShape(18.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = NeonLime)
                    Text(
                        text = if (isBn) "প্লেয়ার কলসাইন" else "Player Callsign",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }
                OutlinedTextField(
                    value = callsignInput,
                    onValueChange = { callsignInput = it },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonLime,
                        unfocusedBorderColor = SurfaceBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("callsign_input")
                )
                Button(
                    onClick = { onSaveCallsign(callsignInput) },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonLime),
                    modifier = Modifier
                        .align(Alignment.End)
                        .testTag("save_callsign_button")
                ) {
                    Text(
                        text = if (isBn) "সেভ করুন" else "Save Name",
                        color = ObsidianBg,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Language Toggle
        Surface(
            color = SurfaceCard,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SurfaceBorder, RoundedCornerShape(18.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Language, contentDescription = null, tint = CyberCyan)
                    Column {
                        Text(
                            text = if (isBn) "বাংলা ভাষা (Bengali)" else "Bengali Language (বাংলা)",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = if (isBn) "বন্ধ করলে English চালু হবে" else "Switch to বাংলা interface",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
                Switch(
                    checked = isBn,
                    onCheckedChange = onSetLanguage,
                    colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBg, checkedTrackColor = CyberCyan),
                    modifier = Modifier.testTag("language_switch")
                )
            }
        }

        // Haptics Toggle
        Surface(
            color = SurfaceCard,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SurfaceBorder, RoundedCornerShape(18.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Vibration, contentDescription = null, tint = NeonLime)
                    Column {
                        Text(
                            text = if (isBn) "ভাইব্রেশন / হ্যাপটিক্স" else "Combat Haptics",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = if (isBn) "গুলি ও ড্যামেজের সময় হালকা ভাইব্রেশন" else "Tactile vibration during shots & impacts",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
                Switch(
                    checked = state.preferences.hapticsEnabled,
                    onCheckedChange = onSetHaptics,
                    colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBg, checkedTrackColor = NeonLime),
                    modifier = Modifier.testTag("haptics_switch")
                )
            }
        }

        // Offline Engine Notice
        Surface(
            color = SurfaceCard,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, NeonLime.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.WifiOff, contentDescription = null, tint = NeonLime)
                    Text(
                        text = if (isBn) "১০০% অফলাইন AI ইঞ্জিন" else "100% Offline AI Engine",
                        style = MaterialTheme.typography.titleMedium,
                        color = NeonLime
                    )
                }
                Text(
                    text = if (isBn) {
                        "এই অ্যাপে কোনো ইন্টারনেট পারমিশন নেই। সব ব্যাটল রয়্যাল, স্নাইপার, স্কোয়াড ক্ল্যাশ, রেসিং ও পাজল গেম সরাসরি আপনার ফোনের লোকাল AI বটের সাহায্যে চলে এবং আপনার স্কোর ফোনেই সংরক্ষিত থাকে।"
                    } else {
                        "This app requires zero internet permissions. All Battle Royale, Sniper, Squad Clash, Racing, Snake, and Strategy games run locally against built-in AI bots with scores stored safely on your device."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(2.dp))
            }
        }
    }
}
