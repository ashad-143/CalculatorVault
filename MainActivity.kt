package com.ashadujjaman.calculatorvault

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

private val Bg = Color(0xFF0B1020)
private val Panel = Color(0xFF171F33)
private val Accent = Color(0xFFFF9B54)
private val Ink = Color(0xFFF4F6FB)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(background = Bg, surface = Panel, primary = Accent)) {
                CalculatorVaultApp(this)
            }
        }
    }
}

@Composable
private fun CalculatorVaultApp(activity: ComponentActivity) {
    val prefs = remember {
        val key = MasterKey.Builder(activity).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build()
        EncryptedSharedPreferences.create(activity, "vault_settings", key,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM)
    }
    var masterPin by remember { mutableStateOf("") }
    var input by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("0") }
    var unlocked by remember { mutableStateOf(false) }
    var showSetup by remember { mutableStateOf(prefs.getString("master_pin", null) == null) }
    var pinEntry by remember { mutableStateOf("") }
    var setupPin by remember { mutableStateOf("") }
    var setupConfirm by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Vault") }

    if (showSetup) {
        Column(Modifier.fillMaxSize().background(Bg).padding(24.dp), verticalArrangement = Arrangement.Center) {
            Text("Create your Vault PIN", color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Text("Set a private PIN to open the hidden area. Use at least 6 digits.", color = Color.LightGray)
            Spacer(Modifier.height(20.dp))
            PinField(setupPin, { setupPin = it }, "New PIN")
            Spacer(Modifier.height(12.dp))
            PinField(setupConfirm, { setupConfirm = it }, "Confirm PIN")
            Spacer(Modifier.height(18.dp))
            Button(onClick = {
                if (setupPin.length >= 6 && setupPin == setupConfirm) {
                    prefs.edit().putString("master_pin", setupPin).apply()
                    showSetup = false; message = "PIN saved securely on this device."
                } else message = "PIN must be at least 6 digits and both entries must match."
            }, modifier = Modifier.fillMaxWidth()) { Text("Save PIN") }
            Text(message, color = Accent)
        }
    } else if (unlocked) {
        Column(Modifier.fillMaxSize().background(Bg).padding(20.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("PRIVATE VAULT", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("LOCK", color = Accent, modifier = Modifier.clickable { unlocked = false; pinEntry = "" }.padding(8.dp))
            }
            Text("Encrypted storage prototype", color = Color.LightGray, fontSize = 12.sp)
            Spacer(Modifier.height(22.dp))
            listOf("Apps", "Media", "Documents").forEach { item ->
                Card(Modifier.fillMaxWidth().padding(vertical = 6.dp).clickable { category = item }, colors = CardDefaults.cardColors(containerColor = Panel)) {
                    Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(item, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.weight(1f))
                        Text("OPEN  ›", color = Accent)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("$category", color = Accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("This preview establishes the vault navigation. Secure file import, per-category locks, and app shortcuts are the next implementation stage.", color = Color.LightGray)
        }
    } else {
        Column(Modifier.fillMaxSize().background(Bg).padding(18.dp), verticalArrangement = Arrangement.Center) {
            Text("CALCULATOR", color = Color.LightGray, fontSize = 13.sp, modifier = Modifier.align(Alignment.End))
            Spacer(Modifier.height(10.dp))
            Text(if (input.isBlank()) result else input, color = Ink, fontSize = 38.sp, modifier = Modifier.fillMaxWidth(), maxLines = 1)
            Spacer(Modifier.height(24.dp))
            val keys = listOf("7","8","9","÷","4","5","6","×","1","2","3","−","C","0","=","+")
            keys.chunked(4).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    row.forEach { key ->
                        Box(Modifier.weight(1f).padding(vertical = 5.dp).height(64.dp).background(if (key in listOf("÷","×","−","+","=")) Accent else Panel, RoundedCornerShape(18.dp)).clickable {
                            when (key) {
                                "C" -> { input = ""; result = "0" }
                                "=" -> {
                                    val saved = prefs.getString("master_pin", "") ?: ""
                                    if (input == saved) { unlocked = true; input = "" }
                                    else { result = calculate(input) ?: "Error"; input = "" }
                                }
                                else -> input += key
                            }
                        }, contentAlignment = Alignment.Center) {
                            Text(key, color = if (key in listOf("÷","×","−","+","=")) Bg else Ink, fontSize = 23.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("Enter your private PIN, then press = to open Vault.", color = Color.Gray, fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        }
    }
}

@Composable
private fun PinField(value: String, onValue: (String) -> Unit, hint: String) {
    BasicTextField(value = value, onValueChange = { if (it.length <= 12 && it.all(Char::isDigit)) onValue(it) },
        modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(12.dp)).padding(16.dp),
        textStyle = androidx.compose.ui.text.TextStyle(color = Ink, fontSize = 18.sp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        visualTransformation = PasswordVisualTransformation(), decorationBox = { inner ->
            if (value.isEmpty()) Text(hint, color = Color.Gray)
            inner()
        })
}

private fun calculate(raw: String): String? {
    val s = raw.replace("×", "*").replace("÷", "/").replace("−", "-")
    return try {
        // Minimal safe arithmetic parser: supports two operands and one operator in this preview.
        val opIndex = s.drop(1).indexOfFirst { it in "+-*/" }.let { if (it < 0) -1 else it + 1 }
        if (opIndex < 0) return s.toDoubleOrNull()?.toString()
        val a = s.substring(0, opIndex).toDouble(); val b = s.substring(opIndex + 1).toDouble()
        val v = when (s[opIndex]) { '+' -> a+b; '-' -> a-b; '*' -> a*b; '/' -> if (b == 0.0) return "Error" else a/b; else -> return null }
        if (v % 1.0 == 0.0) v.toLong().toString() else v.toString()
    } catch (_: Exception) { null }
}
