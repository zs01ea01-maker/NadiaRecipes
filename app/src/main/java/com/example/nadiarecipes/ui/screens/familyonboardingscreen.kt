package com.example.nadiarecipes.ui.screens
import androidx.compose.ui.draw.clip

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nadiarecipes.data.sync.FamilySyncManager
import com.example.nadiarecipes.data.sync.JoinFamilyResult
import com.example.nadiarecipes.ui.components.LiquidGlassBackdrop
import com.example.nadiarecipes.ui.components.LiquidGlassSurface
import com.example.nadiarecipes.ui.theme.LocalAppStrings
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.nadiarecipes.R
import com.example.nadiarecipes.ui.theme.AppThemeMode
import com.example.nadiarecipes.ui.theme.NadiaTheme
import kotlinx.coroutines.launch

/**
 * Clean, minimal first-time onboarding screen:
 * - Empty "الاسم" and empty "كود العيلة" fields (zero examples, zero hardcoded defaults)
 * - No QR code
 * - Checks username uniqueness inside the family (like Instagram) before entering
 */
@Composable
fun FamilyOnboardingScreen(
    onComplete: (userName: String, familyCode: String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val c = NadiaTheme.colors
    val s = LocalAppStrings.current

    var userName by remember { mutableStateOf("") }
    var familyCode by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        LiquidGlassBackdrop(animated = true)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 22.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // No pot icon on entry (v13) — title only.
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = s.appName,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = c.textPrimary
            )

            Spacer(modifier = Modifier.height(26.dp))

            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 26.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "دخول العيلة",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = c.textPrimary
                    )
                    Text(
                        text = "أدخل بياناتك للانضمام لوصفات العيلة",
                        fontSize = 17.sp,
                        color = c.textSecondary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    OutlinedTextField(
                        value = userName,
                        onValueChange = {
                            userName = it
                            errorMessage = null
                        },
                        label = { Text("الاسم") },
                        singleLine = true,
                        enabled = !isLoading,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = c.textPrimary,
                            unfocusedTextColor = c.textPrimary,
                            focusedContainerColor = c.background.copy(alpha = 0.65f),
                            unfocusedContainerColor = c.background.copy(alpha = 0.55f),
                            focusedBorderColor = c.accent,
                            unfocusedBorderColor = c.divider,
                            focusedLabelColor = c.accent,
                            unfocusedLabelColor = c.textMuted,
                            cursorColor = c.accent
                        )
                    )

                    OutlinedTextField(
                        value = familyCode,
                        onValueChange = {
                            familyCode = FamilySyncManager.sanitizeFamilyCode(it)
                            errorMessage = null
                        },
                        label = { Text("كود العيلة") },
                        singleLine = true,
                        enabled = !isLoading,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = c.textPrimary,
                            unfocusedTextColor = c.textPrimary,
                            focusedContainerColor = c.background.copy(alpha = 0.65f),
                            unfocusedContainerColor = c.background.copy(alpha = 0.55f),
                            focusedBorderColor = c.accent,
                            unfocusedBorderColor = c.divider,
                            focusedLabelColor = c.accent,
                            unfocusedLabelColor = c.textMuted,
                            cursorColor = c.accent
                        )
                    )

                    if (!errorMessage.isNullOrBlank()) {
                        Text(
                            text = errorMessage!!,
                            color = c.recordingRed,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Button(
                        onClick = {
                            errorMessage = null
                            isLoading = true
                            scope.launch {
                                when (val result = FamilySyncManager.joinFamily(context, userName, familyCode)) {
                                    is JoinFamilyResult.Success -> {
                                        isLoading = false
                                        onComplete(result.userName, result.familyCode)
                                    }
                                    is JoinFamilyResult.UsernameTaken -> {
                                        isLoading = false
                                        errorMessage = "الاسم ده مستخدم فعلاً في العيلة، اختار اسم مختلف أو ضيف رقم."
                                    }
                                    is JoinFamilyResult.Error -> {
                                        isLoading = false
                                        errorMessage = result.message
                                    }
                                }
                            }
                        },
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp),
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = c.accent,
                            contentColor = c.onAccent
                        )
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = c.onAccent,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(22.dp)
                            )
                        } else {
                            Text(
                                text = "دخول",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Shares a ready-made invite with the 1-tap direct APK download link + family code.
 */
fun shareFamilyInvite(context: Context, familyCode: String, userName: String) {
    val cleanCode = FamilySyncManager.sanitizeFamilyCode(familyCode)
    val text = buildString {
        append("حمّل تطبيق «وصفات نادية» مباشرة من الرابط ده:\n")
        append("${FamilySyncManager.DIRECT_DOWNLOAD_URL}\n\n")
        append("كود العيلة: $cleanCode\n")
        append("افتح التطبيق واكتب اسمك وكود العيلة.")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "إرسال دعوة العيلة"))
}
/**
 * Role selection — v13 entry screen "انت مين؟".
 * Shown once on entry. Picking mom shows the dedication; then tap دخول.
 */
@Composable
fun RoleSelectionScreen(
    onRoleSelected: (role: String) -> Unit
) {
    val c = NadiaTheme.colors
    val s = LocalAppStrings.current
    var selected by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        LiquidGlassBackdrop(animated = false)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 22.dp, vertical = 26.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = s.appName,
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraBold,
                color = c.textPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = s.roleTitle,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = c.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(26.dp))

            RoleOption(emoji = "👩‍🍳", title = s.roleMom, selected = selected == "mom") { selected = "mom" }
            RoleOption(emoji = "👨‍🍳", title = s.roleDad, selected = selected == "dad") { selected = "dad" }
            RoleOption(emoji = "🧑‍🤝‍🧑", title = s.roleSiblings, selected = selected == "sib") { selected = "sib" }
            RoleOption(emoji = "🙋", title = s.roleOther, selected = selected == "other") { selected = "other" }

            if (selected == "mom") {
                Text(
                    text = s.dedicationText,
                    fontSize = 17.5.sp,
                    lineHeight = 32.sp,
                    color = c.textPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 18.dp)
                )
            }

            if (selected != null) {
                Spacer(modifier = Modifier.height(20.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            androidx.compose.ui.graphics.Brush.linearGradient(
                                listOf(c.accentDeep, c.accent)
                            )
                        )
                        .clickable { onRoleSelected(selected!!) }
                        .padding(vertical = 18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = s.startButton,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = c.onAccent
                    )
                }
            }
        }
    }
}

@Composable
private fun RoleOption(
    emoji: String,
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val c = NadiaTheme.colors
    LiquidGlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 11.dp)
            .clip(RoundedCornerShape(26.dp))
            .clickable(onClick = onClick),
        cornerRadius = 26.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 19.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(text = emoji, fontSize = 31.sp)
            Text(
                text = title,
                fontSize = 21.sp,
                fontWeight = FontWeight.ExtraBold,
                color = c.textPrimary,
                modifier = Modifier.weight(1f)
            )
            if (selected) {
                Text(text = "✓", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = c.accent)
            }
        }
    }
}
