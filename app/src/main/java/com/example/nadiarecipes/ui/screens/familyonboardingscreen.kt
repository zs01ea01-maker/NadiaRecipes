package com.example.nadiarecipes.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nadiarecipes.data.sync.FamilySyncManager
import com.example.nadiarecipes.ui.components.LiquidGlassBackdrop
import com.example.nadiarecipes.ui.components.LiquidGlassSurface
import com.example.nadiarecipes.ui.components.NadiaPotLogo
import com.example.nadiarecipes.ui.theme.LocalAppStrings
import com.example.nadiarecipes.ui.theme.NadiaTheme
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

/**
 * Clean first-time onboarding screen:
 * - Asks for display name (e.g., زياد / ماما نادية) + easy Family Code (e.g., NADIA-2026)
 * - Supports scanning a family QR code directly via Google's zero-permission Code Scanner
 */
@Composable
fun FamilyOnboardingScreen(
    initialName: String = "",
    initialFamilyCode: String = FamilySyncManager.DEFAULT_FAMILY_CODE,
    onComplete: (userName: String, familyCode: String) -> Unit
) {
    val context = LocalContext.current
    val c = NadiaTheme.colors
    val s = LocalAppStrings.current

    var userName by remember { mutableStateOf(initialName) }
    var familyCode by remember { mutableStateOf(initialFamilyCode) }
    var nameError by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        LiquidGlassBackdrop(animated = true)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            NadiaPotLogo(
                modifier = Modifier.size(92.dp),
                tint = c.textPrimary,
                accentTint = c.accentDeep,
                animated = true
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = s.appName,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = c.textPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "اكتب اسمك وكود العيلة عشان تبدأ تشارك الوصفات فوراً",
                fontSize = 14.sp,
                color = c.textSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(26.dp))

            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 28.dp,
                strong = true
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    OutlinedTextField(
                        value = userName,
                        onValueChange = {
                            userName = it
                            nameError = false
                        },
                        label = { Text("اسمك (مثال: زياد أو ماما نادية)") },
                        singleLine = true,
                        isError = nameError,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = c.textPrimary,
                            unfocusedTextColor = c.textPrimary,
                            focusedBorderColor = c.accentDeep,
                            unfocusedBorderColor = c.divider,
                            focusedLabelColor = c.accentDeep,
                            unfocusedLabelColor = c.textMuted,
                            cursorColor = c.accentDeep
                        )
                    )
                    if (nameError) {
                        Text(
                            text = "اكتب اسمك الأول",
                            color = c.recordingRed,
                            fontSize = 12.sp
                        )
                    }

                    OutlinedTextField(
                        value = familyCode,
                        onValueChange = { familyCode = it.uppercase() },
                        label = { Text("كود العيلة (مثال: NADIA-2026)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = c.textPrimary,
                            unfocusedTextColor = c.textPrimary,
                            focusedBorderColor = c.accentDeep,
                            unfocusedBorderColor = c.divider,
                            focusedLabelColor = c.accentDeep,
                            unfocusedLabelColor = c.textMuted,
                            cursorColor = c.accentDeep
                        )
                    )

                    OutlinedButton(
                        onClick = {
                            launchFamilyQrScanner(context) { scanned ->
                                familyCode = FamilySyncManager.extractCodeFromQrOrText(scanned)
                                Toast.makeText(context, "تم قراءة كود العيلة: $familyCode", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, c.accentDeep.copy(alpha = 0.55f))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.QrCodeScanner,
                            contentDescription = null,
                            tint = c.accentDeep,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "امسح QR من موبايل تاني",
                            color = c.textPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {
                            if (userName.trim().isEmpty()) {
                                nameError = true
                            } else {
                                onComplete(
                                    userName.trim(),
                                    FamilySyncManager.sanitizeFamilyCode(familyCode)
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = c.accentDeep,
                            contentColor = c.onAccent
                        )
                    ) {
                        Text(
                            text = "دخول للعيلة",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

/**
 * Generates a crisp high-contrast QR bitmap encoding "NADIA-FAMILY:<CODE>".
 */
fun generateFamilyQrBitmap(familyCode: String, sizePx: Int = 560): Bitmap? {
    return try {
        val payload = FamilySyncManager.buildQrPayload(familyCode)
        val matrix = QRCodeWriter().encode(payload, BarcodeFormat.QR_CODE, sizePx, sizePx)
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        for (x in 0 until sizePx) {
            for (y in 0 until sizePx) {
                bitmap.setPixel(
                    x,
                    y,
                    if (matrix.get(x, y)) AndroidColor.BLACK else AndroidColor.WHITE
                )
            }
        }
        bitmap
    } catch (_: Exception) {
        null
    }
}

/**
 * Launches Google Play Services zero-permission QR scanner.
 */
fun launchFamilyQrScanner(context: Context, onResult: (String) -> Unit) {
    try {
        val options = GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .enableAutoZoom()
            .build()
        val scanner = GmsBarcodeScanning.getClient(context, options)
        scanner.startScan()
            .addOnSuccessListener { barcode ->
                val raw = barcode.rawValue
                if (!raw.isNullOrBlank()) {
                    onResult(raw)
                }
            }
            .addOnFailureListener {
                Toast.makeText(
                    context,
                    "تعذّر فتح الكاميرا — تقدر تكتب الكود يدوي",
                    Toast.LENGTH_SHORT
                ).show()
            }
    } catch (_: Exception) {
        Toast.makeText(
            context,
            "الماسح غير متاح على الجهاز — اكتب الكود يدوي",
            Toast.LENGTH_SHORT
        ).show()
    }
}

/**
 * Shares a ready-made Arabic family invite message (WhatsApp / Telegram / etc.).
 */
fun shareFamilyInvite(context: Context, familyCode: String, userName: String) {
    val cleanCode = FamilySyncManager.sanitizeFamilyCode(familyCode)
    val text = buildString {
        append("أهلاً! $userName بيدعوك لمشاركة وصفات ماما في تطبيق «وصفات نادية».\n\n")
        append("كود العيلة: $cleanCode\n")
        append("حمّل التطبيق واكتب اسمك وكود العيلة عشان تشوف كل الوصفات وتسمع التسجيلات أول بأول!")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "إرسال دعوة العيلة"))
}

/**
 * Theme-matched dialog showing the scannable Family QR code + WhatsApp Invite button.
 */
@Composable
fun FamilyQrInviteDialog(
    familyCode: String,
    userName: String,
    onCopyCode: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val c = NadiaTheme.colors
    val qrBitmap = remember(familyCode) { generateFamilyQrBitmap(familyCode, 560) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.surface,
        titleContentColor = c.textPrimary,
        textContentColor = c.textSecondary,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.QrCode2, contentDescription = null, tint = c.accentDeep)
                Text("دعوة فرد جديد للعيلة", fontWeight = FontWeight.Bold, color = c.textPrimary)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "خلّي والدتك أو أي حد في العيلة يمسح الكود ده من شاشة الدخول، أو ابعتلهم الكود على واتساب.",
                    fontSize = 13.sp,
                    color = c.textSecondary,
                    textAlign = TextAlign.Center
                )
                if (qrBitmap != null) {
                    Box(
                        modifier = Modifier
                            .size(200.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White)
                            .padding(10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            bitmap = qrBitmap.asImageBitmap(),
                            contentDescription = "Family QR Code",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                Text(
                    text = familyCode,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = c.textPrimary,
                    letterSpacing = 1.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onCopyCode,
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, c.divider)
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = c.textPrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("نسخ", color = c.textPrimary, fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = { shareFamilyInvite(context, familyCode, userName) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = c.accentDeep,
                            contentColor = c.onAccent
                        )
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("إرسال", fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("إغلاق", color = c.accentDeep, fontWeight = FontWeight.Bold)
            }
        }
    )
}