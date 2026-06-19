package com.example.vault

import android.content.Context
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.security.KeyStore

class MainActivity : AppCompatActivity() {

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            VaultTheme {
                var passkeysMain by remember { mutableStateOf<List<PasskeyEntity>>(emptyList()) }
                val db = PasskeyDatabase.getDatabase(this@MainActivity)
                val lifecycleOwner = androidx.compose.ui.platform.LocalLifecycleOwner.current
                DisposableEffect(lifecycleOwner) {
                    val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
                        if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                            Thread {
                                val list = db.passkeyDao().getAllPasskeys()
                                runOnUiThread { passkeysMain = list }
                            }.start()
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                    }
                }
                DashboardScreen(
                    passkeys = passkeysMain,
                    onDelete = { passkey ->
                        db.passkeyDao().deletePasskey(passkey.rpId, passkey.credentialId)
                        val keyStore = KeyStore.getInstance("AndroidKeyStore")
                        keyStore.load(null)
                        keyStore.deleteEntry(passkey.keyAlias)
                        passkeysMain = db.passkeyDao().getAllPasskeys()
                    }
                )
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun DashboardScreen(passkeys: List<PasskeyEntity>, onDelete: (PasskeyEntity) -> Unit) {
        var showInfoDialog by remember { mutableStateOf(false) }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Vault", style = VaultTypography.titleLarge) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = VaultColors.Background
                    ),
                    actions = {
                        IconButton(onClick = { showInfoDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Info",
                                tint = VaultColors.TextPrimary
                            )
                        }
                    }
                )
            },
            containerColor = VaultColors.Background
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp)
            ) {
                items(passkeys) { passkey ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = VaultColors.Surface,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(VaultColors.PastelGreen, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🔑", fontSize = 24.sp)
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = passkey.rpId,
                                    style = VaultTypography.bodyLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = passkey.userName,
                                    style = VaultTypography.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(onClick = { onDelete(passkey) }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete Passkey",
                                    tint = VaultColors.TextSecondary
                                )
                            }
                        }
                    }
                }
                if (passkeys.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier.fillParentMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No Passkeys Saved", style = VaultTypography.bodyLarge)
                        }
                    }
                }
            }
        }

        if (showInfoDialog) {
            AlertDialog(
                onDismissRequest = { showInfoDialog = false },
                title = { Text("How to add a Passkey", style = VaultTypography.titleLarge) },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "1. Open the website you want to log into on your laptop or another device.\n2. Select 'Create Passkey' and choose 'Use another device' to display a QR code.\n3. Open your phone's default Camera app and scan the QR code.\n4. Ensure you grant any necessary Bluetooth/Local Network permissions when Android asks.\n5. Follow the biometric prompt to save the key to this Vault.",
                            style = VaultTypography.bodyMedium
                        )
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Vault",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = VaultColors.TextSecondary.copy(alpha = 0.8f)
                            )
                            Text(
                                text = "Copyright (c) 2026 Shubham Rajput\nThis program comes with ABSOLUTELY NO WARRANTY.\nThis is free software, licensed under the GPLv3.\n\nThird-Party Notices:\n• Vault App Icon: 'Lock Alt 16' by Dazzle UI. CC Attribution License.",
                                fontSize = 11.sp,
                                color = VaultColors.TextSecondary.copy(alpha = 0.6f),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showInfoDialog = false }) {
                        Text("Got it", color = VaultColors.PrimaryAccent)
                    }
                },
                containerColor = VaultColors.Surface,
                titleContentColor = VaultColors.TextPrimary,
                textContentColor = VaultColors.TextSecondary
            )
        }
    }
}
