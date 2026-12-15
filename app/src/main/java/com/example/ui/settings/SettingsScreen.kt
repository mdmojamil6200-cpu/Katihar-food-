package com.example.ui.settings

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.RestaurantEntity
import com.example.data.local.SessionState
import com.example.ui.components.KatiharFoodBrandBadge
import com.example.ui.components.KatiharLocalities
import com.example.ui.theme.KatiharOrange
import com.example.ui.theme.KatiharRed
import com.example.ui.theme.KatiharWhite
import com.example.ui.theme.NonVegCrimson
import com.example.ui.theme.VegGreen
import com.example.util.ApkExporter
import com.example.util.LocalApkHttpServer
import com.example.util.QrCodeView
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    sessionState: SessionState,
    loggedInRestaurant: RestaurantEntity?,
    onSelectLocality: (String) -> Unit,
    onSaveHostedApkUrl: (String) -> Unit,
    onClearGuestProfile: () -> Unit,
    onLogoutPartner: () -> Unit,
    onLogoutAdmin: () -> Unit,
    onLogoutAll: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    val apkSizeLabel = remember { ApkExporter.getInstalledApkSizeLabel(context) }
    val localServer = remember { LocalApkHttpServer(context.applicationContext) }
    var localDownloadUrl by remember { mutableStateOf<String?>(null) }
    var serverError by remember { mutableStateOf<String?>(null) }

    var customUrlInput by remember(sessionState.hostedApkUrl) {
        mutableStateOf(sessionState.hostedApkUrl)
    }
    var showCustomUrlEditor by remember { mutableStateOf(false) }
    var isExportingApk by remember { mutableStateOf(false) }
    var lastApkStatus by remember { mutableStateOf<String?>(null) }
    var showLogoutAllConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val res = localServer.start(scope)
        res.onSuccess { url -> localDownloadUrl = url }
            .onFailure { err -> serverError = err.message }
    }

    DisposableEffect(Unit) {
        onDispose { localServer.stop() }
    }

    val saveApkLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.android.package-archive")
    ) { uri ->
        if (uri != null) {
            isExportingApk = true
            scope.launch {
                val res = ApkExporter.copyInstalledApkToUri(context, uri)
                isExportingApk = false
                res.onSuccess {
                    lastApkStatus = "APK saved to your device successfully!"
                    onShowMessage("KatiharFood-v1.0.apk saved to device")
                }.onFailure { err ->
                    lastApkStatus = err.message ?: "Failed to save APK"
                    onShowMessage(lastApkStatus!!)
                }
            }
        }
    }

    val activeDownloadUrl = sessionState.hostedApkUrl.ifBlank { localDownloadUrl.orEmpty() }
    val isEmulatorIp = activeDownloadUrl.contains("10.0.2.") || activeDownloadUrl.contains("127.0.0.1")

    val hasPartner = loggedInRestaurant != null
    val hasAdmin = sessionState.loggedInAdminEmail != null
    val hasGuest = sessionState.lastCustomerName.isNotBlank() || sessionState.lastCustomerPhone.isNotBlank()
    val hasAnySession = hasPartner || hasAdmin || hasGuest

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            KatiharFoodBrandBadge(subtitle = "Settings • APK Download & Log Out")
        }

        // 1. Prominent APK Download Section with Direct Link & QR Code
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(listOf(KatiharRed, KatiharOrange))
                            )
                            .padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = KatiharWhite.copy(alpha = 0.2f)
                            ) {
                                Icon(
                                    Icons.Rounded.Android,
                                    contentDescription = "Katihar Food APK",
                                    tint = KatiharWhite,
                                    modifier = Modifier.padding(10.dp).size(28.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Download & Install APK",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = KatiharWhite
                                )
                                Text(
                                    text = "Katihar Food v1.0 • $apkSizeLabel • Scan QR or use direct link",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = KatiharWhite.copy(alpha = 0.92f)
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (activeDownloadUrl.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = Color.White,
                                border = BorderStroke(1.5.dp, KatiharRed.copy(alpha = 0.25f)),
                                shadowElevation = 2.dp
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    QrCodeView(
                                        payload = activeDownloadUrl,
                                        modifier = Modifier
                                            .size(184.dp)
                                            .testTag("apk_qr_code")
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.QrCode2,
                                            contentDescription = null,
                                            tint = KatiharRed,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (sessionState.hostedApkUrl.isNotBlank())
                                                "Scan QR to download Katihar Food APK"
                                            else
                                                "Scan on same Wi-Fi to install APK",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF1C1917),
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }

                            // Direct Link Display Box
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.Link, contentDescription = null, tint = KatiharRed, modifier = Modifier.size(18.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (sessionState.hostedApkUrl.isNotBlank()) "Direct Public APK Link" else "Direct Wi-Fi APK Link",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = activeDownloadUrl,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.testTag("apk_direct_link_text")
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            clipboard.setText(AnnotatedString(activeDownloadUrl))
                                            onShowMessage("APK link copied to clipboard")
                                        },
                                        modifier = Modifier.testTag("copy_apk_link_button")
                                    ) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy Link", tint = KatiharRed)
                                    }
                                    IconButton(
                                        onClick = {
                                            runCatching {
                                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(activeDownloadUrl))
                                                context.startActivity(intent)
                                            }.onFailure {
                                                onShowMessage("Could not open browser for link")
                                            }
                                        },
                                        modifier = Modifier.testTag("open_apk_link_button")
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "Open Link", tint = KatiharOrange)
                                    }
                                }
                            }
                        } else if (serverError != null) {
                            Text(
                                text = "Local Wi-Fi server unavailable: $serverError",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        // Save to Device & Share APK buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { saveApkLauncher.launch("KatiharFood-v1.0.apk") },
                                enabled = !isExportingApk,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("settings_download_apk_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = KatiharRed),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                if (isExportingApk) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = KatiharWhite,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Save APK")
                                }
                            }

                            OutlinedButton(
                                onClick = {
                                    isExportingApk = true
                                    scope.launch {
                                        val res = ApkExporter.createShareApkIntent(context)
                                        isExportingApk = false
                                        res.onSuccess { chooserIntent ->
                                            context.startActivity(chooserIntent)
                                        }.onFailure { err ->
                                            lastApkStatus = err.message ?: "Unable to share APK"
                                            onShowMessage(lastApkStatus!!)
                                        }
                                    }
                                },
                                enabled = !isExportingApk,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("settings_share_apk_button"),
                                border = BorderStroke(1.dp, KatiharOrange),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = KatiharOrange),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Share APK")
                            }
                        }

                        // Custom Hosted URL toggle / editor
                        TextButton(
                            onClick = { showCustomUrlEditor = !showCustomUrlEditor },
                            modifier = Modifier.testTag("toggle_custom_apk_url_button")
                        ) {
                            Text(
                                text = if (showCustomUrlEditor) "Hide Custom Hosted URL" else "Set Public Hosted APK Link (Drive / GitHub)",
                                color = KatiharRed
                            )
                        }

                        if (showCustomUrlEditor) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = customUrlInput,
                                    onValueChange = { customUrlInput = it },
                                    label = { Text("Public APK HTTPS URL") },
                                    placeholder = { Text("https://example.com/KatiharFood.apk") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("custom_apk_url_input")
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    Button(
                                        onClick = {
                                            onSaveHostedApkUrl(customUrlInput)
                                            showCustomUrlEditor = false
                                        },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(containerColor = KatiharOrange)
                                    ) { Text("Update QR & Link") }
                                    if (sessionState.hostedApkUrl.isNotBlank()) {
                                        OutlinedButton(
                                            onClick = {
                                                customUrlInput = ""
                                                onSaveHostedApkUrl("")
                                                showCustomUrlEditor = false
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) { Text("Use Wi-Fi Link") }
                                    }
                                }
                            }
                        }

                        if (lastApkStatus != null) {
                            Surface(
                                color = VegGreen.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = VegGreen, modifier = Modifier.size(18.dp))
                                    Text(lastApkStatus!!, style = MaterialTheme.typography.labelMedium, color = VegGreen)
                                }
                            }
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (isEmulatorIp)
                                        "Cloud emulator IP detected: Wi-Fi Direct QR works on physical phones on the same Wi-Fi. To download directly to your phone from browser preview, use AI Studio's top-right Settings → Generate APK, or set a public HTTPS link above."
                                    else
                                        "Keep this screen open while another phone on your Wi-Fi scans the QR code or opens the direct link to download KatiharFood-v1.0.apk.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Account & Log Out Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = KatiharRed)
                        Text("Account & Log Out", style = MaterialTheme.typography.titleLarge)
                    }

                    SessionRow(
                        icon = Icons.Rounded.Person,
                        title = "Customer Checkout Profile",
                        subtitle = if (hasGuest) {
                            "${sessionState.lastCustomerName.ifBlank { "Guest" }} • ${sessionState.lastCustomerPhone}"
                        } else {
                            "Ordering without login (no saved details)"
                        },
                        actionLabel = "Clear",
                        enabled = hasGuest,
                        onAction = onClearGuestProfile,
                        testTag = "settings_clear_guest_button"
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

                    SessionRow(
                        icon = Icons.Rounded.Storefront,
                        title = "Restaurant Partner",
                        subtitle = if (loggedInRestaurant != null) {
                            "Signed in: ${loggedInRestaurant.name} (${loggedInRestaurant.ownerEmail})"
                        } else {
                            "Not signed in"
                        },
                        actionLabel = "Log Out",
                        enabled = hasPartner,
                        onAction = {
                            onLogoutPartner()
                            onShowMessage("Logged out of Restaurant Partner account")
                        },
                        testTag = "settings_logout_partner_button"
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

                    SessionRow(
                        icon = Icons.Rounded.AdminPanelSettings,
                        title = "Admin Console",
                        subtitle = if (sessionState.loggedInAdminEmail != null) {
                            "Unlocked: ${sessionState.loggedInAdminEmail}"
                        } else {
                            "Locked (Admin signed out)"
                        },
                        actionLabel = "Log Out",
                        enabled = hasAdmin,
                        onAction = {
                            onLogoutAdmin()
                            onShowMessage("Admin account locked & logged out")
                        },
                        testTag = "settings_logout_admin_button"
                    )

                    Spacer(Modifier.height(4.dp))

                    Button(
                        onClick = { showLogoutAllConfirm = true },
                        enabled = hasAnySession,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_logout_all_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = NonVegCrimson),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Log Out All Accounts")
                    }
                }
            }
        }

        // 3. Default Katihar Locality Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = KatiharRed)
                        Text("Default Katihar Delivery Area", style = MaterialTheme.typography.titleMedium)
                    }
                    KatiharLocalities.areas.take(6).chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pair.forEach { area ->
                                val selected = sessionState.selectedLocality == area
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectLocality(area) },
                                    label = { Text(area.substringBefore(","), maxLines = 1) },
                                    modifier = Modifier.weight(1f),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = KatiharRed,
                                        selectedLabelColor = KatiharWhite
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLogoutAllConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutAllConfirm = false },
            title = { Text("Log out of all sessions?") },
            text = {
                Text("This signs out your Partner and Admin accounts and clears saved guest checkout info. Your permanent order history stays safely saved in the database.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onLogoutAll()
                        showLogoutAllConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NonVegCrimson)
                ) {
                    Text("Log Out")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutAllConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SessionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String,
    enabled: Boolean,
    onAction: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, contentDescription = null, tint = KatiharOrange, modifier = Modifier.size(22.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        OutlinedButton(
            onClick = onAction,
            enabled = enabled,
            modifier = Modifier.testTag(testTag),
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(actionLabel)
        }
    }
}
