package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AvatarStyle
import com.example.ui.components.AvatarMedallion
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.PlayMoneyBanner
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.DeepNavySurface
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SlateCardElevated
import com.example.ui.theme.SlateCardSurface
import com.example.viewmodel.AuthStep
import com.example.viewmodel.ClubUiState

private val countryCodes = listOf("+91", "+1", "+44", "+971", "+65")

@Composable
fun OtpAuthScreen(
    uiState: ClubUiState,
    onCountryCodeChange: (String) -> Unit,
    onPhoneDigitsChange: (String) -> Unit,
    onRequestOtp: () -> Unit,
    onOtpInputChange: (String) -> Unit,
    onFillDemoOtp: () -> Unit,
    onVerifyOtp: () -> Unit,
    onBackToPhone: () -> Unit,
    onOnboardingNameChange: (String) -> Unit,
    onOnboardingAvatarSelect: (Int) -> Unit,
    onFinishOnboarding: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        // Full-bleed luxury hero artwork behind top half
        Image(
            painter = painterResource(id = R.drawable.img_club_hero),
            contentDescription = stringResource(R.string.cd_hero_banner),
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ObsidianBg.copy(alpha = 0.25f),
                            ObsidianBg.copy(alpha = 0.72f),
                            ObsidianBg
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(20.dp))

                // Luxury Crown Emblem
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .border(2.dp, ChampagneGold.copy(alpha = 0.8f), CircleShape)
                        .background(DeepNavySurface),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_royal_crest_icon),
                        contentDescription = stringResource(R.string.cd_app_emblem),
                        modifier = Modifier.size(84.dp),
                        contentScale = ContentScale.Crop
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "ROYAL CREST",
                    style = MaterialTheme.typography.displaySmall.copy(
                        color = ChampagneGold,
                        letterSpacing = 3.sp
                    )
                )
                Text(
                    text = "VIRTUAL CHIPS SOCIAL ARCADE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MutedSilver,
                        letterSpacing = 2.sp
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))

                AnimatedContent(
                    targetState = uiState.authStep,
                    label = "authStepTransition"
                ) { step ->
                    when (step) {
                        AuthStep.PHONE_ENTRY -> PhoneEntryCard(
                            countryCode = uiState.countryCode,
                            phoneDigits = uiState.phoneDigits,
                            error = uiState.authError,
                            onCountryCodeChange = onCountryCodeChange,
                            onPhoneDigitsChange = onPhoneDigitsChange,
                            onRequestOtp = onRequestOtp
                        )

                        AuthStep.OTP_VERIFY -> OtpVerifyCard(
                            uiState = uiState,
                            onOtpInputChange = onOtpInputChange,
                            onFillDemoOtp = onFillDemoOtp,
                            onVerifyOtp = onVerifyOtp,
                            onResendOtp = onRequestOtp,
                            onBackToPhone = onBackToPhone
                        )

                        AuthStep.ONBOARDING -> OnboardingCard(
                            name = uiState.onboardingName,
                            selectedAvatarId = uiState.onboardingAvatarId,
                            onNameChange = onOnboardingNameChange,
                            onAvatarSelect = onOnboardingAvatarSelect,
                            onFinish = onFinishOnboarding
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                PlayMoneyBanner()
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun PhoneEntryCard(
    countryCode: String,
    phoneDigits: String,
    error: String?,
    onCountryCodeChange: (String) -> Unit,
    onPhoneDigitsChange: (String) -> Unit,
    onRequestOtp: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = SlateCardSurface.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, GoldHairline)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.PhoneAndroid,
                    contentDescription = null,
                    tint = RoyalGold,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Sign in with Phone OTP",
                    style = MaterialTheme.typography.titleMedium.copy(color = IvoryText)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Enter your mobile number to receive a 6-digit verification code and start with 5,000 free virtual chips.",
                style = MaterialTheme.typography.bodyMedium.copy(color = MutedSilver)
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(countryCodes) { code ->
                    val selected = code == countryCode
                    Surface(
                        onClick = { onCountryCodeChange(code) },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("country_code_${code.removePrefix("+")}"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) RoyalGold.copy(alpha = 0.18f) else SlateCardElevated,
                        border = BorderStroke(1.dp, if (selected) RoyalGold else HairlineOutline)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = code,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) ChampagneGold else IvoryText,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = phoneDigits,
                onValueChange = onPhoneDigitsChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("phone_number_input"),
                label = { Text("Mobile Number") },
                placeholder = { Text("9876543210") },
                prefix = {
                    Text(
                        text = "$countryCode ",
                        fontFamily = JetBrainsMonoFamily,
                        color = ChampagneGold,
                        fontWeight = FontWeight.Bold
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RoyalGold,
                    unfocusedBorderColor = HairlineOutline,
                    focusedLabelColor = ChampagneGold,
                    unfocusedLabelColor = MutedSilver,
                    focusedTextColor = IvoryText,
                    unfocusedTextColor = IvoryText,
                    cursorColor = RoyalGold
                )
            )

            if (!error.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodyMedium.copy(color = CrimsonAccent)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            GoldPrimaryButton(
                text = "Send OTP Code",
                onClick = onRequestOtp,
                modifier = Modifier.fillMaxWidth(),
                testTag = "send_otp_button"
            )
        }
    }
}

@Composable
private fun OtpVerifyCard(
    uiState: ClubUiState,
    onOtpInputChange: (String) -> Unit,
    onFillDemoOtp: () -> Unit,
    onVerifyOtp: () -> Unit,
    onResendOtp: () -> Unit,
    onBackToPhone: () -> Unit
) {
    val challenge = uiState.otpChallenge
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = SlateCardSurface.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, GoldHairline)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBackToPhone,
                    modifier = Modifier.testTag("otp_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = IvoryText
                    )
                }
                Column {
                    Text(
                        text = "Verify OTP",
                        style = MaterialTheme.typography.titleMedium.copy(color = IvoryText)
                    )
                    Text(
                        text = challenge?.phoneE164 ?: "",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 12.sp,
                        color = ChampagneGold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Transparent On-Device Demo Verification Code Banner
            if (challenge != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = EmeraldGlow.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, EmeraldGlow.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Info,
                                contentDescription = null,
                                tint = EmeraldGlow,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Demo OTP: ${challenge.previewCodeForDemo}",
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = IvoryText
                                )
                                Text(
                                    text = stringResource(R.string.otp_demo_notice),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = MutedSilver,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }
                        TextButton(
                            onClick = onFillDemoOtp,
                            modifier = Modifier.testTag("fill_demo_otp_button")
                        ) {
                            Text("Fill", color = ChampagneGold, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Styled 6-digit OTP box display backed by BasicTextField
            BasicTextField(
                value = uiState.otpInput,
                onValueChange = onOtpInputChange,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                cursorBrush = SolidColor(RoyalGold),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("otp_code_input"),
                decorationBox = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (index in 0 until 6) {
                            val char = uiState.otpInput.getOrNull(index)?.toString() ?: ""
                            val isActive = uiState.otpInput.length == index
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SlateCardElevated)
                                    .border(
                                        width = if (isActive) 2.dp else 1.dp,
                                        color = when {
                                            isActive -> ChampagneGold
                                            char.isNotEmpty() -> RoyalGold
                                            else -> HairlineOutline
                                        },
                                        shape = RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = char,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = IvoryText,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            )

            if (!uiState.authError.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = uiState.authError,
                    style = MaterialTheme.typography.bodyMedium.copy(color = CrimsonAccent)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (uiState.otpSecondsLeft > 0)
                        "Expires in ${uiState.otpSecondsLeft}s"
                    else
                        "Code expired",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 12.sp,
                    color = MutedSilver
                )
                TextButton(
                    onClick = onResendOtp,
                    modifier = Modifier.testTag("resend_otp_button")
                ) {
                    Text(
                        text = "Resend OTP",
                        color = ChampagneGold,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            GoldPrimaryButton(
                text = "Verify & Enter Club",
                onClick = onVerifyOtp,
                enabled = uiState.otpInput.length == 6,
                modifier = Modifier.fillMaxWidth(),
                testTag = "verify_otp_button"
            )
        }
    }
}

@Composable
private fun OnboardingCard(
    name: String,
    selectedAvatarId: Int,
    onNameChange: (String) -> Unit,
    onAvatarSelect: (Int) -> Unit,
    onFinish: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = SlateCardSurface.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, GoldHairline)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = EmeraldGlow,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Personalize Your Crest",
                style = MaterialTheme.typography.titleLarge.copy(color = IvoryText)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Choose a player name and emblem for your virtual-chips profile.",
                style = MaterialTheme.typography.bodyMedium.copy(color = MutedSilver),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(18.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(horizontal = 4.dp)
            ) {
                items(AvatarStyle.entries) { style ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { onAvatarSelect(style.id) }
                            .testTag("onboarding_avatar_${style.id}")
                    ) {
                        AvatarMedallion(
                            avatarId = style.id,
                            size = 56.dp,
                            selected = style.id == selectedAvatarId
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = style.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (style.id == selectedAvatarId) ChampagneGold else MutedSilver
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_name_input"),
                label = { Text("Display Name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RoyalGold,
                    unfocusedBorderColor = HairlineOutline,
                    focusedLabelColor = ChampagneGold,
                    unfocusedLabelColor = MutedSilver,
                    focusedTextColor = IvoryText,
                    unfocusedTextColor = IvoryText,
                    cursorColor = RoyalGold
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            GoldPrimaryButton(
                text = "Enter Royal Crest",
                onClick = onFinish,
                modifier = Modifier.fillMaxWidth(),
                testTag = "finish_onboarding_button"
            )
        }
    }
}
