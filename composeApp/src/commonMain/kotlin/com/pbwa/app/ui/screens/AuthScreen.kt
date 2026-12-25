package com.pbwa.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pbwa.app.localization.pbwaStrings
import com.pbwa.app.platform.PlatformBridge
import com.pbwa.app.resources.Res
import com.pbwa.app.resources.hero_pujo
import com.pbwa.app.resources.pbwa_logo
import com.pbwa.app.presentation.mvi.PbwaIntent
import com.pbwa.app.theme.AlpanaDivider
import com.pbwa.app.theme.AlpanaMandalaWatermark
import com.pbwa.app.theme.KoraParTrim
import com.pbwa.app.theme.PbwaColors
import com.pbwa.app.ui.components.BengaliText
import com.pbwa.app.ui.components.EyebrowLabel
import com.pbwa.app.ui.components.PbwaCard
import com.pbwa.app.ui.components.PbwaOutlinedPillButton
import com.pbwa.app.ui.components.PbwaPillButton
import org.jetbrains.compose.resources.painterResource

// Temporary local UI-preview credentials only — MUST be replaced with Firebase Auth Custom Claims before release.
private const val DEMO_ADMIN_EMAIL = "admin@pbwa.in"
private const val DEMO_MEMBER_EMAIL = "member@pbwa.in"
private const val DEMO_PASSWORD = "pbwa@2027"

@Composable
fun AuthScreen(
    onIntent: (PbwaIntent) -> Unit
) {
    val a = pbwaStrings.auth
    val c = pbwaStrings.common
    var selectedTab by remember { mutableStateOf(0) } // 0 = Member, 1 = Committee Admin
    var memberEmail by remember { mutableStateOf(DEMO_MEMBER_EMAIL) }
    var memberPassword by remember { mutableStateOf(DEMO_PASSWORD) }
    var memberError by remember { mutableStateOf<String?>(null) }
    var phoneInput by remember { mutableStateOf("+91 98201 44102") }
    var otpRequested by remember { mutableStateOf(false) }
    var otpInput by remember { mutableStateOf("") }
    var adminEmail by remember { mutableStateOf(DEMO_ADMIN_EMAIL) }
    var adminPassword by remember { mutableStateOf(DEMO_PASSWORD) }
    var adminError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PbwaColors.IvoryCanvas)
            .verticalScroll(rememberScrollState())
    ) {
        // Festive dark maroon cultural hero banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(275.dp)
                .clipToBounds()
        ) {
            Image(
                painter = painterResource(Res.drawable.hero_pujo),
                contentDescription = "Powai Durgotsav",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                PbwaColors.VelvetMaroon.copy(alpha = 0.72f),
                                PbwaColors.RoyalMaroon.copy(alpha = 0.86f),
                                PbwaColors.VelvetMaroon.copy(alpha = 0.94f)
                            )
                        )
                    )
            )
            AlpanaMandalaWatermark(
                modifier = Modifier.size(210.dp).align(Alignment.Center),
                color = PbwaColors.SoftGold,
                alpha = 0.14f
            )

            IconButton(
                onClick = { onIntent(PbwaIntent.CloseAuth) },
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(12.dp)
                    .align(Alignment.TopEnd)
                    .clip(CircleShape)
                    .background(PbwaColors.PureWhite.copy(alpha = 0.16f))
            ) {
                Icon(Icons.Outlined.Close, contentDescription = "Close", tint = PbwaColors.PureWhite)
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(PbwaColors.PureWhite)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Image(
                        painter = painterResource(Res.drawable.pbwa_logo),
                        contentDescription = "PBWA",
                        modifier = Modifier.height(38.dp),
                        contentScale = ContentScale.Fit
                    )
                }
                Spacer(Modifier.height(14.dp))
                BengaliText(
                    text = a.heroGreeting,
                    color = PbwaColors.SoftGold,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = a.welcomeTitle,
                    style = MaterialTheme.typography.displayMedium.copy(color = PbwaColors.PureWhite)
                )
                Text(
                    text = c.orgFullName,
                    style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.BlushRose)
                )
            }
        }

        KoraParTrim()

        Column(modifier = Modifier.padding(20.dp)) {
            // Clean segmented role switcher (UX convenience; server custom claims enforce real roles in Firebase)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(30.dp))
                    .background(PbwaColors.WarmSurface)
                    .border(1.dp, PbwaColors.HairlineBorder, RoundedCornerShape(30.dp))
                    .padding(4.dp)
            ) {
                listOf(a.memberTab, a.adminTab).forEachIndexed { idx, label ->
                    val active = selectedTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(26.dp))
                            .background(if (active) PbwaColors.SindoorCrimson else PbwaColors.WarmSurface)
                            .clickable {
                                selectedTab = idx
                                otpRequested = false
                            }
                            .padding(vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                letterSpacing = 0.8.sp,
                                color = if (active) PbwaColors.PureWhite else PbwaColors.MutedPlum
                            )
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            if (selectedTab == 0) {
                PbwaCard(cornerRadius = 24.dp, contentPadding = PaddingValues(18.dp)) {
                    EyebrowLabel(a.memberEyebrow)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = a.memberTitle,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = a.memberSubtitle,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(14.dp))

                    OutlinedTextField(
                        value = memberEmail,
                        onValueChange = { memberEmail = it },
                        label = { Text(a.memberEmailLabel) },
                        leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null, tint = PbwaColors.SindoorCrimson) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PbwaColors.SindoorCrimson,
                            unfocusedBorderColor = PbwaColors.HairlineBorder,
                            focusedLabelColor = PbwaColors.SindoorCrimson
                        )
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = memberPassword,
                        onValueChange = { memberPassword = it },
                        label = { Text(a.passwordLabel) },
                        leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null, tint = PbwaColors.SindoorCrimson) },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PbwaColors.SindoorCrimson,
                            unfocusedBorderColor = PbwaColors.HairlineBorder,
                            focusedLabelColor = PbwaColors.SindoorCrimson
                        )
                    )
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(PbwaColors.GoldTint)
                            .border(1.dp, PbwaColors.TempleGold.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                    ) {
                        Text(
                            text = "Preview Member Login: $DEMO_MEMBER_EMAIL  /  $DEMO_PASSWORD",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = PbwaColors.InkPlum,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                    if (memberError != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = memberError ?: "",
                            style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.StatusInactive)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    PbwaPillButton(
                        text = a.memberSignInButton,
                        onClick = {
                            val emailClean = memberEmail.trim().lowercase()
                            val passClean = memberPassword.trim()
                            if (emailClean == DEMO_MEMBER_EMAIL && passClean == DEMO_PASSWORD) {
                                memberError = null
                                onIntent(PbwaIntent.SignInAsMember(method = "Demo Member"))
                            } else {
                                memberError = "Use preview login: $DEMO_MEMBER_EMAIL / $DEMO_PASSWORD"
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(14.dp))
                    AlpanaDivider()
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = a.orOtpGoogle,
                        style = MaterialTheme.typography.bodySmall,
                        color = PbwaColors.SubtlePlum
                    )
                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { phoneInput = it },
                        label = { Text(a.mobileLabel) },
                        leadingIcon = { Icon(Icons.Outlined.PhoneAndroid, contentDescription = null, tint = PbwaColors.SindoorCrimson) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PbwaColors.SindoorCrimson,
                            unfocusedBorderColor = PbwaColors.HairlineBorder,
                            focusedLabelColor = PbwaColors.SindoorCrimson
                        )
                    )

                    if (otpRequested) {
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = otpInput,
                            onValueChange = { otpInput = it },
                            label = { Text("Enter 6-digit OTP (UI preview: any code)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PbwaColors.TempleGold,
                                unfocusedBorderColor = PbwaColors.HairlineBorder
                            )
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    PbwaOutlinedPillButton(
                        text = if (otpRequested) a.verifyAndSignIn else a.sendOtp,
                        onClick = {
                            if (!otpRequested) {
                                otpRequested = true
                                onIntent(PbwaIntent.ShowInfo("OTP preview ready — tap Verify to enter"))
                            } else {
                                onIntent(PbwaIntent.SignInAsMember(method = "Phone OTP"))
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(10.dp))

                    PbwaOutlinedPillButton(
                        text = a.continueGoogle,
                        icon = Icons.Outlined.Person,
                        onClick = { onIntent(PbwaIntent.SignInAsMember(method = "Google")) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (PlatformBridge.isIos) {
                        Spacer(Modifier.height(10.dp))
                        PbwaOutlinedPillButton(
                            text = a.continueApple,
                            onClick = { onIntent(PbwaIntent.SignInAsMember(method = "Apple")) },
                            borderColor = PbwaColors.InkPlum,
                            contentColor = PbwaColors.InkPlum,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            } else {
                PbwaCard(cornerRadius = 24.dp, contentPadding = PaddingValues(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Outlined.AdminPanelSettings,
                            contentDescription = null,
                            tint = PbwaColors.TempleGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        EyebrowLabel(a.adminEyebrow)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = a.adminTitle,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = a.adminSubtitle,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(16.dp))

                    OutlinedTextField(
                        value = adminEmail,
                        onValueChange = { adminEmail = it },
                        label = { Text(a.adminEmailLabel) },
                        leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null, tint = PbwaColors.SindoorCrimson) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PbwaColors.SindoorCrimson,
                            unfocusedBorderColor = PbwaColors.HairlineBorder,
                            focusedLabelColor = PbwaColors.SindoorCrimson
                        )
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = adminPassword,
                        onValueChange = { adminPassword = it },
                        label = { Text(a.passwordLabel) },
                        leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null, tint = PbwaColors.SindoorCrimson) },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PbwaColors.SindoorCrimson,
                            unfocusedBorderColor = PbwaColors.HairlineBorder,
                            focusedLabelColor = PbwaColors.SindoorCrimson
                        )
                    )
                    Spacer(Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(PbwaColors.GoldTint)
                            .border(1.dp, PbwaColors.TempleGold.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                    ) {
                        Text(
                            text = "Preview Admin Login (temporary): $DEMO_ADMIN_EMAIL  /  $DEMO_PASSWORD",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = PbwaColors.InkPlum,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                    if (adminError != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = adminError ?: "",
                            style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.StatusInactive)
                        )
                    }
                    Spacer(Modifier.height(16.dp))

                    PbwaPillButton(
                        text = a.enterAdminStudio,
                        containerColor = PbwaColors.RoyalMaroon,
                        onClick = {
                            val emailClean = adminEmail.trim().lowercase()
                            val passClean = adminPassword.trim()
                            if (emailClean == DEMO_ADMIN_EMAIL && passClean == DEMO_PASSWORD) {
                                adminError = null
                                onIntent(PbwaIntent.SignInAsAdmin(email = emailClean, method = "Demo Admin"))
                            } else {
                                adminError = "Use preview login: $DEMO_ADMIN_EMAIL / $DEMO_PASSWORD"
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(PbwaColors.GoldTint)
                    .border(1.dp, PbwaColors.TempleGold.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                Text(
                    text = a.previewModeBanner,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = PbwaColors.InkPlum,
                        fontWeight = FontWeight.Medium
                    ),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = a.browseAsGuest,
                style = MaterialTheme.typography.labelLarge.copy(color = PbwaColors.SindoorCrimson),
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onIntent(PbwaIntent.ContinueAsGuest) }
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}
