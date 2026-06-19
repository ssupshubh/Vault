package com.example.mycredman

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// 1. Design Tokens
object VaultColors {
    val Background = Color(0xFFF8F9FA)
    val Surface = Color(0xFFFFFFFF)
    val PrimaryAccent = Color(0xFF689F38)
    val TextPrimary = Color(0xFF1E1E1E)
    val TextSecondary = Color(0xFF8A8A8E)
    val PastelGreen = Color(0xFFE8F5E9)
    val PastelBlue = Color(0xFFE3F2FD)
}

val VaultShapes = Shapes(
    extraLarge = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(8.dp)
)

val VaultTypography = Typography(
    titleLarge = androidx.compose.ui.text.TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        color = VaultColors.TextPrimary
    ),
    bodyLarge = androidx.compose.ui.text.TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        color = VaultColors.TextPrimary
    ),
    bodyMedium = androidx.compose.ui.text.TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        color = VaultColors.TextSecondary
    ),
    labelLarge = androidx.compose.ui.text.TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        color = Color.White
    )
)

@Composable
fun VaultTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            background = VaultColors.Background,
            surface = VaultColors.Surface,
            primary = VaultColors.PrimaryAccent,
            onSurface = VaultColors.TextPrimary,
            onSurfaceVariant = VaultColors.TextSecondary
        ),
        shapes = VaultShapes,
        typography = VaultTypography,
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasskeyBottomSheet(
    onDismissRequest: () -> Unit,
    content: @Composable () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = VaultColors.Background,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            content()
        }
    }
}

@Composable
fun CreatePasskeyScreen(
    domain: String,
    userName: String,
    onContinue: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header Icon
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(VaultColors.PastelBlue, shape = RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("🔐", fontSize = 32.sp) // Fallback icon
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Title
        Text(
            text = "Create a passkey for $domain",
            style = VaultTypography.titleLarge,
            modifier = Modifier.fillMaxWidth(),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        // User Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = VaultColors.Surface,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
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
                    Text("👤", fontSize = 24.sp)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = userName,
                    style = VaultTypography.bodyLarge
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Continue Button
        Button(
            onClick = onContinue,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = VaultColors.PrimaryAccent)
        ) {
            Text("Continue", style = VaultTypography.labelLarge)
        }
    }
}

@Composable
fun GetPasskeyScreen(
    domain: String,
    accounts: List<PasskeyEntity>,
    onSelect: (PasskeyEntity) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start
    ) {
        // Title & Subtitle
        Text(
            text = "Sign in to $domain",
            style = VaultTypography.titleLarge
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Choose an account to use your passkey",
            style = VaultTypography.bodyMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Accounts List
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = VaultColors.Surface,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            LazyColumn {
                items(accounts) { account ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(account) }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(VaultColors.PastelBlue, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("👤", fontSize = 24.sp)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = account.userName,
                                style = VaultTypography.bodyLarge
                            )
                            Text(
                                text = "Passkey • ${account.userName}",
                                style = VaultTypography.bodyMedium
                            )
                        }
                    }
                    if (account != accounts.last()) {
                        Divider(
                            color = VaultColors.Background,
                            thickness = 1.dp,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
    }
}
