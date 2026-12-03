package com.rahul2327.cardledger.ui.screens

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PersistableBundle
import android.os.SystemClock
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EnhancedEncryption
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rahul2327.cardledger.model.CardColorToken
import com.rahul2327.cardledger.model.CardNetwork
import com.rahul2327.cardledger.model.VaultCard
import com.rahul2327.cardledger.model.VaultCardInput
import com.rahul2327.cardledger.model.formatCardNumberGrouped
import com.rahul2327.cardledger.ui.components.CircleIconButton
import com.rahul2327.cardledger.ui.components.LedgerCard
import com.rahul2327.cardledger.ui.theme.LocalCardLedgerColors
import com.rahul2327.cardledger.ui.theme.MonoFontFamily
import com.rahul2327.cardledger.ui.theme.swatchColor
import com.rahul2327.cardledger.viewmodel.VaultUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private object VaultClipboardGuard {
    private const val AUTO_CLEAR_MS = 30_000L
    private val handler = Handler(Looper.getMainLooper())
    private var pendingRunnable: Runnable? = null
    private var lastCopiedValue: String? = null
    var expiresAtElapsedMs: Long = 0L
        private set

    fun copyWithAutoClear(context: Context, label: String, value: String): Long {
        val appContext = context.applicationContext
        val cm = appContext.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return 0L
        val clip = ClipData.newPlainText(label, value)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            clip.description.extras = PersistableBundle().apply {
                putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
            }
        }
        cm.setPrimaryClip(clip)
        lastCopiedValue = value

        pendingRunnable?.let { handler.removeCallbacks(it) }
        val expiry = SystemClock.elapsedRealtime() + AUTO_CLEAR_MS
        expiresAtElapsedMs = expiry
        val runnable = Runnable {
            clearIfMatching(appContext)
        }
        pendingRunnable = runnable
        handler.postDelayed(runnable, AUTO_CLEAR_MS)
        return expiry
    }

    fun clearNow(context: Context) {
        pendingRunnable?.let { handler.removeCallbacks(it) }
        pendingRunnable = null
        expiresAtElapsedMs = 0L
        clearIfMatching(context.applicationContext)
    }

    private fun clearIfMatching(appContext: Context) {
        val expected = lastCopiedValue ?: return
        lastCopiedValue = null
        expiresAtElapsedMs = 0L
        val cm = appContext.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        val currentText = runCatching {
            cm.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(appContext)?.toString()
        }.getOrNull()
        // Clear only if clipboard still holds our copied vault value (or if Android restricts background read)
        if (currentText == null || currentText == expected) {
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    cm.clearPrimaryClip()
                } else {
                    cm.setPrimaryClip(ClipData.newPlainText("", ""))
                }
            }
        }
    }
}

@Composable
fun CardVaultScreen(
    vaultState: VaultUiState,
    biometricAvailable: Boolean,
    onRequestUnlock: () -> Unit,
    onUnlockWithoutDeviceLock: () -> Unit,
    onLockVault: () -> Unit,
    onClose: () -> Unit,
    onSaveVaultCard: (VaultCardInput) -> Unit,
    onDeleteVaultCard: (String) -> Unit,
) {
    val context = LocalContext.current
    val extras = LocalCardLedgerColors.current
    val cs = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showFormSheet by remember { mutableStateOf(false) }
    var editingCard by remember { mutableStateOf<VaultCard?>(null) }
    var deletingCard by remember { mutableStateOf<VaultCard?>(null) }
    val revealedMap = remember { mutableStateMapOf<String, Boolean>() }
    var clipExpiryMs by remember { mutableStateOf(VaultClipboardGuard.expiresAtElapsedMs) }
    var clipSecondsLeft by remember { mutableStateOf(0) }

    LaunchedEffect(clipExpiryMs) {
        if (clipExpiryMs <= 0L) {
            clipSecondsLeft = 0
            return@LaunchedEffect
        }
        while (true) {
            val remMs = clipExpiryMs - SystemClock.elapsedRealtime()
            if (remMs <= 0L) {
                clipSecondsLeft = 0
                clipExpiryMs = 0L
                break
            }
            clipSecondsLeft = ((remMs + 999L) / 1000L).toInt()
            delay(500L)
        }
    }

    LaunchedEffect(vaultState.isUnlocked) {
        if (!vaultState.isUnlocked) {
            revealedMap.clear()
        }
    }

    fun showVaultToast(msg: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    Scaffold(
        containerColor = cs.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(cs.background)
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = cs.onSurface,
                        )
                    }
                    Column {
                        Text(
                            text = "Card Vault",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = cs.onSurface,
                        )
                        Text(
                            text = "AES-256 encrypted · App-only access",
                            fontSize = 11.sp,
                            color = cs.onSurfaceVariant,
                        )
                    }
                }

                if (vaultState.isUnlocked) {
                    CircleIconButton(
                        onClick = {
                            revealedMap.clear()
                            onLockVault()
                            showVaultToast("Vault locked.")
                        },
                        size = 40.dp,
                        containerColor = extras.surfaceHigh,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Lock Vault",
                            tint = cs.onSurface,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (vaultState.isUnlocked) {
                ExtendedFloatingActionButton(
                    onClick = {
                        editingCard = null
                        showFormSheet = true
                    },
                    shape = RoundedCornerShape(18.dp),
                    containerColor = cs.primaryContainer,
                    contentColor = cs.onPrimaryContainer,
                    icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                    text = { Text("Save card", fontWeight = FontWeight.Medium) },
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (!vaultState.isUnlocked) {
                // Locked Gate
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(cs.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EnhancedEncryption,
                            contentDescription = null,
                            tint = cs.onPrimaryContainer,
                            modifier = Modifier.size(34.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = "Encrypted Card Vault",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onSurface,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Store card numbers, expiry dates, CVV, and PINs encrypted with a random hardware-backed key that only CardLedger on this phone can decrypt.",
                        fontSize = 13.sp,
                        color = cs.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(18.dp))

                    LedgerCard(containerColor = extras.surfaceLow) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            VaultSafeguardBullet(
                                text = "Encrypted with AES-256-GCM & fresh random IV on every save",
                            )
                            VaultSafeguardBullet(
                                text = "Key stays sealed inside Android Keystore (never leaves this app)",
                            )
                            VaultSafeguardBullet(
                                text = "Excluded from cloud backups & JSON exports; screenshots blocked",
                            )
                        }
                    }

                    if (!vaultState.errorMessage.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = vaultState.errorMessage,
                            fontSize = 12.sp,
                            color = cs.error,
                            textAlign = TextAlign.Center,
                        )
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    if (biometricAvailable) {
                        Button(
                            onClick = onRequestUnlock,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = cs.primaryContainer,
                                contentColor = cs.onPrimaryContainer,
                            ),
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Fingerprint,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Unlock Card Vault", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        Text(
                            text = "Tip: Enable fingerprint or PIN in Android Settings for biometric unlock.",
                            fontSize = 12.sp,
                            color = cs.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onUnlockWithoutDeviceLock,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = cs.primaryContainer,
                                contentColor = cs.onPrimaryContainer,
                            ),
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Open Encrypted Vault", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            } else {
                // Unlocked Vault Content
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 104.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    item(key = "vault-banner") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = extras.successContainer.copy(alpha = 0.7f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Security,
                                    contentDescription = null,
                                    tint = extras.onSuccessContainer,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "Encrypted with Android Keystore · Screenshots blocked · Clipboard auto-clears in 30s",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = extras.onSuccessContainer,
                                )
                            }
                        }
                    }

                    if (clipSecondsLeft > 0) {
                        item(key = "vault-clip-countdown") {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = cs.tertiaryContainer.copy(alpha = 0.7f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Clipboard clears automatically in ${clipSecondsLeft}s",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = cs.onTertiaryContainer,
                                    )
                                    TextButton(
                                        onClick = {
                                            VaultClipboardGuard.clearNow(context)
                                            clipExpiryMs = 0L
                                            clipSecondsLeft = 0
                                            showVaultToast("Clipboard cleared.")
                                        },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                        modifier = Modifier.height(28.dp),
                                    ) {
                                        Text("Clear now", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }

                    if (vaultState.cards.isEmpty()) {
                        item(key = "vault-empty") {
                            LedgerCard(contentPadding = PaddingValues(24.dp)) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(cs.primaryContainer),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CreditCard,
                                            contentDescription = null,
                                            tint = cs.onPrimaryContainer,
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = "Your encrypted vault is empty",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = cs.onSurface,
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Add your credit or debit card details securely. Everything is encrypted into random ciphertext that only this app can read.",
                                        fontSize = 13.sp,
                                        color = cs.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Button(
                                        onClick = {
                                            editingCard = null
                                            showFormSheet = true
                                        },
                                        shape = RoundedCornerShape(50),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = cs.primaryContainer,
                                            contentColor = cs.onPrimaryContainer,
                                        ),
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Save First Card", fontSize = 13.sp)
                                    }
                                }
                            }
                        }
                    } else {
                        items(vaultState.cards, key = { it.id }) { card ->
                            val revealed = revealedMap[card.id] == true
                            VaultCardTile(
                                card = card,
                                revealed = revealed,
                                onToggleReveal = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    revealedMap[card.id] = !revealed
                                },
                                onCopyNumber = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    clipExpiryMs = VaultClipboardGuard.copyWithAutoClear(
                                        context,
                                        "${card.nickname} Card Number",
                                        card.cardNumber,
                                    )
                                    showVaultToast("Card number copied · auto-clears in 30s.")
                                },
                                onCopyCvv = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    clipExpiryMs = VaultClipboardGuard.copyWithAutoClear(
                                        context,
                                        "${card.nickname} CVV",
                                        card.cvv,
                                    )
                                    showVaultToast("CVV copied · auto-clears in 30s.")
                                },
                                onEdit = {
                                    editingCard = card
                                    showFormSheet = true
                                },
                                onDelete = { deletingCard = card },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showFormSheet) {
        VaultCardFormSheet(
            editingCard = editingCard,
            onDismiss = {
                showFormSheet = false
                editingCard = null
            },
            onSave = { input ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                val wasEdit = editingCard != null
                onSaveVaultCard(input)
                showFormSheet = false
                editingCard = null
                showVaultToast(if (wasEdit) "Vault card updated & re-encrypted." else "Card encrypted & saved to vault.")
            },
        )
    }

    deletingCard?.let { card ->
        AlertDialog(
            onDismissRequest = { deletingCard = null },
            title = { Text("Remove from Vault?") },
            text = {
                Text(
                    text = "Permanently delete \"${card.nickname}\" from the encrypted Card Vault? This cannot be undone.",
                    fontSize = 14.sp,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        revealedMap.remove(card.id)
                        onDeleteVaultCard(card.id)
                        deletingCard = null
                        showVaultToast("${card.nickname} removed from vault.")
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = cs.error),
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingCard = null }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun VaultSafeguardBullet(text: String) {
    val cs = MaterialTheme.colorScheme
    val extras = LocalCardLedgerColors.current
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = null,
            tint = extras.success,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(14.dp),
        )
        Text(
            text = text,
            fontSize = 12.sp,
            color = cs.onSurfaceVariant,
        )
    }
}

@Composable
private fun VaultCardTile(
    card: VaultCard,
    revealed: Boolean,
    onToggleReveal: () -> Unit,
    onCopyNumber: () -> Unit,
    onCopyCvv: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val baseSwatch = Color(card.colorToken.lightSwatch)
    val darkTint = Color(
        red = (baseSwatch.red * 0.45f).coerceIn(0f, 1f),
        green = (baseSwatch.green * 0.45f).coerceIn(0f, 1f),
        blue = (baseSwatch.blue * 0.45f).coerceIn(0f, 1f),
        alpha = 1f,
    )
    val gradient = Brush.linearGradient(listOf(baseSwatch, darkTint))

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.4f)),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Visual encrypted card face
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(gradient)
                    .padding(18.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = card.nickname,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (card.bankName.isNotBlank()) {
                                Text(
                                    text = card.bankName,
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.8f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.18f),
                        ) {
                            Text(
                                text = card.network.label.uppercase(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }

                    // Card number
                    Text(
                        text = formatCardNumberGrouped(card.cardNumber, masked = !revealed),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = MonoFontFamily,
                        letterSpacing = 1.sp,
                        color = Color.White,
                    )

                    // Bottom row: Cardholder, Expiry, CVV, optional PIN
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CARDHOLDER",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.7f),
                            )
                            Text(
                                text = card.cardholderName.ifBlank { "—" },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "VALID THRU",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.7f),
                            )
                            Text(
                                text = if (card.expiryMonth.isNotEmpty() && card.expiryYear.isNotEmpty()) {
                                    "${card.expiryMonth}/${card.expiryYear}"
                                } else {
                                    "—"
                                },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = MonoFontFamily,
                                color = Color.White,
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "CVV",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.7f),
                            )
                            Text(
                                text = when {
                                    card.cvv.isEmpty() -> "—"
                                    revealed -> card.cvv
                                    else -> "•".repeat(card.cvv.length)
                                },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = MonoFontFamily,
                                color = Color.White,
                            )
                        }
                        if (!card.pin.isNullOrEmpty()) {
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "PIN",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White.copy(alpha = 0.7f),
                                )
                                Text(
                                    text = if (revealed) card.pin else "•".repeat(card.pin.length),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = MonoFontFamily,
                                    color = Color.White,
                                )
                            }
                        }
                    }

                    if (revealed && !card.notes.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.Black.copy(alpha = 0.22f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = card.notes,
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.92f),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
            }

            // Card Controls Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(LocalCardLedgerColors.current.surfaceCard)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FilledTonalButton(
                        onClick = onToggleReveal,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier.height(32.dp),
                    ) {
                        Icon(
                            imageVector = if (revealed) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(if (revealed) "Hide" else "Reveal", fontSize = 12.sp)
                    }
                    FilledTonalButton(
                        onClick = onCopyNumber,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        modifier = Modifier.height(32.dp),
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Number", fontSize = 12.sp)
                    }
                    if (card.cvv.isNotEmpty()) {
                        FilledTonalButton(
                            onClick = onCopyCvv,
                            shape = RoundedCornerShape(50),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                            modifier = Modifier.height(32.dp),
                        ) {
                            Text("CVV", fontSize = 12.sp)
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircleIconButton(onClick = onEdit, size = 34.dp) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit ${card.nickname}",
                            tint = cs.onSurfaceVariant,
                            modifier = Modifier.size(17.dp),
                        )
                    }
                    CircleIconButton(onClick = onDelete, size = 34.dp) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "Delete ${card.nickname}",
                            tint = cs.error,
                            modifier = Modifier.size(17.dp),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun VaultCardFormSheet(
    editingCard: VaultCard?,
    onDismiss: () -> Unit,
    onSave: (VaultCardInput) -> Unit,
) {
    val extras = LocalCardLedgerColors.current
    val cs = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var nickname by remember { mutableStateOf(editingCard?.nickname ?: "") }
    var bankName by remember { mutableStateOf(editingCard?.bankName ?: "") }
    var cardholderName by remember { mutableStateOf(editingCard?.cardholderName ?: "") }
    var cardNumber by remember { mutableStateOf(editingCard?.cardNumber ?: "") }
    var expiryMonth by remember { mutableStateOf(editingCard?.expiryMonth ?: "") }
    var expiryYear by remember { mutableStateOf(editingCard?.expiryYear ?: "") }
    var cvv by remember { mutableStateOf(editingCard?.cvv ?: "") }
    var pin by remember { mutableStateOf(editingCard?.pin ?: "") }
    var showSecretInputs by remember { mutableStateOf(false) }
    var network by remember { mutableStateOf(editingCard?.network ?: CardNetwork.OTHER) }
    var networkManuallyPicked by remember { mutableStateOf(editingCard != null) }
    var colorToken by remember { mutableStateOf(editingCard?.colorToken ?: CardColorToken.INDIGO) }
    var notes by remember { mutableStateOf(editingCard?.notes ?: "") }
    var errorText by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = extras.surfaceCard,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (editingCard != null) "Edit Vault Card" else "Add Card to Vault",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = cs.onSurface,
            )
            Text(
                text = "Stored strictly on this device with Android Keystore AES-256 encryption.",
                fontSize = 12.sp,
                color = cs.onSurfaceVariant,
            )

            OutlinedTextField(
                value = nickname,
                onValueChange = { nickname = it; errorText = null },
                label = { Text("Card Name (e.g. HDFC Millennia)") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = bankName,
                    onValueChange = { bankName = it },
                    label = { Text("Bank / Issuer") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = cardholderName,
                    onValueChange = { cardholderName = it },
                    label = { Text("Name on Card") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f),
                )
            }

            OutlinedTextField(
                value = cardNumber,
                onValueChange = { raw ->
                    val digits = raw.filter { it.isDigit() }.take(19)
                    cardNumber = digits
                    if (!networkManuallyPicked) {
                        network = CardNetwork.detectFromNumber(digits)
                    }
                    errorText = null
                },
                label = { Text("Card Number (digits)") },
                placeholder = { Text("16-digit card number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = expiryMonth,
                    onValueChange = { expiryMonth = it.filter { c -> c.isDigit() }.take(2); errorText = null },
                    label = { Text("MM") },
                    placeholder = { Text("08") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = expiryYear,
                    onValueChange = { expiryYear = it.filter { c -> c.isDigit() }.take(2); errorText = null },
                    label = { Text("YY") },
                    placeholder = { Text("29") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = cvv,
                    onValueChange = { cvv = it.filter { c -> c.isDigit() }.take(4); errorText = null },
                    label = { Text("CVV") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = if (showSecretInputs) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f),
                )
            }

            OutlinedTextField(
                value = pin,
                onValueChange = { pin = it.filter { c -> c.isDigit() }.take(8) },
                label = { Text("Card PIN (Optional)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                visualTransformation = if (showSecretInputs) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showSecretInputs = !showSecretInputs }) {
                        Icon(
                            imageVector = if (showSecretInputs) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = if (showSecretInputs) "Hide CVV & PIN" else "Show CVV & PIN",
                        )
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            // Network Chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Card Network",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = cs.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    CardNetwork.entries.forEach { net ->
                        val active = network == net
                        Surface(
                            modifier = Modifier.clickable {
                                network = net
                                networkManuallyPicked = true
                            },
                            shape = RoundedCornerShape(50),
                            color = if (active) cs.primaryContainer else extras.surfaceHigh,
                            border = BorderStroke(
                                1.dp,
                                if (active) cs.primary.copy(alpha = 0.5f) else cs.outlineVariant.copy(alpha = 0.5f),
                            ),
                        ) {
                            Text(
                                text = net.label,
                                fontSize = 12.sp,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (active) cs.onPrimaryContainer else cs.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }

            // Card Color Picker
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Card Color",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = cs.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CardColorToken.entries.forEach { token ->
                        val selected = colorToken == token
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(token.swatchColor(extras.isDark))
                                .clickable { colorToken = token },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = token.label,
                                    tint = if (extras.isDark) Color(0xFF131314) else Color.White,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it.take(240) },
                label = { Text("Private Notes (Optional, e.g. Customer ID, lounge info)") },
                maxLines = 3,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            if (errorText != null) {
                Text(text = errorText!!, fontSize = 12.sp, color = cs.error)
            }

            HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.4f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        val trimmedName = nickname.trim()
                        val cleanNumber = cardNumber.filter { it.isDigit() }
                        val mmInt = expiryMonth.toIntOrNull()
                        if (trimmedName.isEmpty()) {
                            errorText = "Enter a card name."
                            return@Button
                        }
                        if (cleanNumber.length < 12 || cleanNumber.length > 19) {
                            errorText = "Enter a valid card number (12–19 digits)."
                            return@Button
                        }
                        if (expiryMonth.isNotEmpty() && (mmInt == null || mmInt !in 1..12)) {
                            errorText = "Expiry month must be between 01 and 12."
                            return@Button
                        }
                        if (expiryMonth.isNotEmpty() && expiryYear.length != 2) {
                            errorText = "Enter a 2-digit expiry year (e.g. 29)."
                            return@Button
                        }
                        if (cvv.isNotEmpty() && cvv.length !in 3..4) {
                            errorText = "CVV must be 3 or 4 digits."
                            return@Button
                        }
                        val formattedMonth = if (mmInt != null) mmInt.toString().padStart(2, '0') else ""
                        onSave(
                            VaultCardInput(
                                id = editingCard?.id,
                                nickname = trimmedName,
                                bankName = bankName.trim(),
                                cardholderName = cardholderName.trim(),
                                cardNumber = cleanNumber,
                                expiryMonth = formattedMonth,
                                expiryYear = expiryYear.trim(),
                                cvv = cvv.trim(),
                                pin = pin.trim().ifEmpty { null },
                                network = network,
                                colorToken = colorToken,
                                notes = notes.trim().ifEmpty { null },
                            ),
                        )
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = cs.primaryContainer,
                        contentColor = cs.onPrimaryContainer,
                    ),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(if (editingCard != null) "Save Changes" else "Encrypt & Save")
                }
            }
        }
    }
}
