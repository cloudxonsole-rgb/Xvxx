package com.example.ui.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.OnboardingDraft
import com.example.data.RemoteAppConfig
import com.example.ui.components.BannerPosition
import com.example.ui.components.RemoteBannerAdBar
import com.example.ui.components.RemoteNativeAdCard

/**
 * 12-Step Personalized Onboarding Flow with clean, alternating Ad Placement:
 * - Odd Screens (1, 3, 5, 7, 9, 11):
 *     TOP    -> Compact progress header with Next button + Native Ad Card paired right beside it
 *     MIDDLE -> Scrollable 2-column visual selection cards
 *     BOTTOM -> Anchored edge-to-edge Banner Ad
 * - Even Screens (2, 4, 6, 8, 10, 12):
 *     TOP    -> Anchored edge-to-edge Banner Ad
 *     MIDDLE -> Compact progress header + Scrollable 2-column visual selection cards
 *     BOTTOM -> Elevated dock with Native Ad Card paired right above the Next / Launch button
 */
@Composable
fun OnboardingFlowScreen(
    currentStep: Int,
    draft: OnboardingDraft,
    remoteConfig: RemoteAppConfig,
    isSaving: Boolean,
    onUpdateDraft: ((OnboardingDraft) -> OnboardingDraft) -> Unit,
    onNextStep: () -> Unit,
    onPreviousStep: () -> Unit,
    onComplete: () -> Unit,
    onOpenRemoteUrl: (String) -> Unit
) {
    val maxSteps = remoteConfig.onboardingStepCount.coerceIn(1, OnboardingCatalog.steps.size)
    val safeStep = currentStep.coerceIn(1, maxSteps)
    val spec = OnboardingCatalog.steps[safeStep - 1]
    val isOddStep = safeStep % 2 == 1
    val isLastStep = safeStep == maxSteps
    val showNativeOnThisStep = remoteConfig.shouldShowNativeOnStep(safeStep)

    BackHandler(enabled = safeStep > 1) {
        onPreviousStep()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF0A0D16),
                        Color(0xFF101628),
                        Color(0xFF0A0D16)
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // ================= TOP ZONE =================
            if (isOddStep) {
                // ODD SCREENS (1, 3, 5, 7, 9, 11):
                // Clean Continue action bar paired with Medium Rectangle Native Ad
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = if (safeStep > 1) Arrangement.SpaceBetween else Arrangement.End
                        ) {
                            if (safeStep > 1) {
                                OnboardingBackIconButton(onClick = onPreviousStep)
                            }
                            CompactContinueButton(
                                isLastStep = isLastStep,
                                isSaving = isSaving,
                                onClick = if (isLastStep) onComplete else onNextStep
                            )
                        }

                        if (showNativeOnThisStep) {
                            RemoteNativeAdCard(
                                config = remoteConfig,
                                slotIndex = safeStep,
                                mediumRectangle = true,
                                onOpenUrl = onOpenRemoteUrl
                            )
                        }
                    }
                }
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                )
            } else {
                // EVEN SCREENS (2, 4, 6, 8, 10, 12):
                // Anchored Banner Ad cleanly positioned at the TOP
                RemoteBannerAdBar(
                    config = remoteConfig,
                    position = BannerPosition.TOP,
                    slotIndex = safeStep,
                    onOpenUrl = onOpenRemoteUrl
                )
            }

            // ================= MIDDLE SCROLLABLE CONTENT =================
            AnimatedContent(
                targetState = spec,
                transitionSpec = {
                    if (targetState.stepNumber >= initialState.stepNumber) {
                        (slideInHorizontally { it / 6 } + fadeIn()) togetherWith
                            (slideOutHorizontally { -it / 6 } + fadeOut())
                    } else {
                        (slideInHorizontally { -it / 6 } + fadeIn()) togetherWith
                            (slideOutHorizontally { it / 6 } + fadeOut())
                    }
                },
                label = "onboarding_step_anim",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { currentSpec ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StepHeadlineHeader(
                        spec = currentSpec,
                        onBack = if (!isOddStep && currentSpec.stepNumber > 1) onPreviousStep else null
                    )

                    if (currentSpec.stepNumber == 12) {
                        OnboardingSummaryCard(
                            draft = draft,
                            remoteConfig = remoteConfig,
                            onOpenRemoteUrl = onOpenRemoteUrl
                        )
                    } else {
                        val useGrid = currentSpec.options.size >= 4 && currentSpec.stepNumber !in setOf(8, 10, 11)
                        if (useGrid) {
                            StepOptionsTwoColumnGrid(
                                spec = currentSpec,
                                draft = draft,
                                onUpdateDraft = onUpdateDraft
                            )
                        } else {
                            StepOptionsRichList(
                                spec = currentSpec,
                                draft = draft,
                                onUpdateDraft = onUpdateDraft
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                }
            }

            // ================= BOTTOM ZONE =================
            if (isOddStep) {
                // ODD SCREENS (1, 3, 5, 7, 9, 11):
                // Anchored Banner Ad cleanly positioned at the BOTTOM
                RemoteBannerAdBar(
                    config = remoteConfig,
                    position = BannerPosition.BOTTOM,
                    slotIndex = safeStep,
                    onOpenUrl = onOpenRemoteUrl
                )
            } else {
                // EVEN SCREENS (2, 4, 6, 8, 10, 12):
                // Native Ad Card paired directly with the full-width Next / Finish button at BOTTOM
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (showNativeOnThisStep) {
                                RemoteNativeAdCard(
                                    config = remoteConfig,
                                    slotIndex = safeStep,
                                    mediumRectangle = true,
                                    onOpenUrl = onOpenRemoteUrl
                                )
                            }
                            FullWidthContinueButton(
                                isLastStep = isLastStep,
                                isSaving = isSaving,
                                onClick = if (isLastStep) onComplete else onNextStep
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingBackIconButton(onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .testTag("onboarding_back_button")
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = stringResource(R.string.back_step),
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun CompactContinueButton(
    isLastStep: Boolean,
    isSaving: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = !isSaving,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        modifier = Modifier
            .height(48.dp)
            .testTag(if (isLastStep) "onboarding_finish_button" else "onboarding_next_button")
    ) {
        if (isSaving) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp
            )
        } else {
            Text(
                text = if (isLastStep) "Continue" else stringResource(R.string.next_step),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun FullWidthContinueButton(
    isLastStep: Boolean,
    isSaving: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = !isSaving,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag(if (isLastStep) "onboarding_finish_button" else "onboarding_next_button")
    ) {
        if (isSaving) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text("Setting up...", style = MaterialTheme.typography.labelLarge)
        } else {
            Text(
                text = if (isLastStep) stringResource(R.string.finish_setup) else stringResource(R.string.next_step),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun StepHeadlineHeader(
    spec: OnboardingStepSpec,
    onBack: (() -> Unit)? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        if (onBack != null) {
            OnboardingBackIconButton(onClick = onBack)
            Spacer(modifier = Modifier.width(10.dp))
        }
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = spec.icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(25.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = spec.title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = spec.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StepOptionsTwoColumnGrid(
    spec: OnboardingStepSpec,
    draft: OnboardingDraft,
    onUpdateDraft: ((OnboardingDraft) -> OnboardingDraft) -> Unit
) {
    val rows = spec.options.chunked(2)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { option ->
                    val isSelected = isOptionSelected(spec.stepNumber, option.value, draft)
                    GridOptionCard(
                        option = option,
                        isSelected = isSelected,
                        onClick = {
                            onUpdateDraft { current ->
                                applySelection(spec.stepNumber, option.value, current)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("onboarding_option_${spec.stepNumber}_${option.value.lowercase().replace(" ", "_")}")
                    )
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun GridOptionCard(
    option: OnboardingOption,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "option_border"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.52f) else MaterialTheme.colorScheme.surfaceContainer,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "option_bg"
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        modifier = modifier
            .border(
                width = if (isSelected) 1.6.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(18.dp)
            )
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (option.badge.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = option.badge,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.secondary
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                Icon(
                    imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = if (isSelected) "Selected" else "Not selected",
                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column {
                Text(
                    text = option.label,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = option.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun StepOptionsRichList(
    spec: OnboardingStepSpec,
    draft: OnboardingDraft,
    onUpdateDraft: ((OnboardingDraft) -> OnboardingDraft) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        spec.options.forEach { option ->
            val isSelected = isOptionSelected(spec.stepNumber, option.value, draft)
            val borderColor by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
                label = "list_border"
            )
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surfaceContainer,
                label = "list_bg"
            )

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = bgColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = if (isSelected) 1.6.dp else 1.dp,
                        color = borderColor,
                        shape = RoundedCornerShape(18.dp)
                    )
                    .clip(RoundedCornerShape(18.dp))
                    .clickable {
                        onUpdateDraft { current ->
                            applySelection(spec.stepNumber, option.value, current)
                        }
                    }
                    .testTag("onboarding_option_${spec.stepNumber}_${option.value.lowercase().replace(" ", "_")}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 15.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (option.badge.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(11.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = option.badge,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.secondary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = option.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Icon(
                        imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = if (isSelected) "Selected" else "Not selected",
                        tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingSummaryCard(
    draft: OnboardingDraft,
    remoteConfig: RemoteAppConfig,
    onOpenRemoteUrl: (String) -> Unit
) {
    val summaryRows = listOf(
        "Language" to draft.language,
        "Video Interests" to draft.videoCategories.joinToString(", "),
        "Preferred Source" to draft.contentSource,
        "Age & Gender" to "${draft.ageGroup} · ${draft.gender}",
        "Country" to draft.country,
        "Default Quality" to draft.videoQuality,
        "Network Policy" to draft.networkPreference,
        "Subtitles" to draft.subtitleLanguage,
        "Storage & Engine" to "${draft.storageMode} · ${draft.speedMode}"
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                    RoundedCornerShape(20.dp)
                )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                summaryRows.forEach { (label, value) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = value,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        OutlinedButton(
            onClick = { onOpenRemoteUrl(remoteConfig.actionButtonUrl) },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("onboarding_chrome_tab_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "${remoteConfig.actionButtonLabel} (Chrome Tab)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

private fun isOptionSelected(step: Int, value: String, draft: OnboardingDraft): Boolean =
    when (step) {
        1 -> draft.language == value
        2 -> value in draft.videoCategories
        3 -> draft.contentSource == value
        4 -> draft.ageGroup == value
        5 -> draft.gender == value
        6 -> draft.country == value
        7 -> draft.videoQuality == value
        8 -> draft.networkPreference == value
        9 -> draft.subtitleLanguage == value
        10 -> draft.storageMode == value
        11 -> draft.speedMode == value
        else -> false
    }

private fun applySelection(step: Int, value: String, draft: OnboardingDraft): OnboardingDraft =
    when (step) {
        1 -> draft.copy(language = value)
        2 -> {
            val next = draft.videoCategories.toMutableSet()
            if (value in next && next.size > 1) {
                next.remove(value)
            } else {
                next.add(value)
            }
            draft.copy(videoCategories = next)
        }
        3 -> draft.copy(contentSource = value)
        4 -> draft.copy(ageGroup = value)
        5 -> draft.copy(gender = value)
        6 -> draft.copy(country = value)
        7 -> draft.copy(videoQuality = value)
        8 -> draft.copy(networkPreference = value)
        9 -> draft.copy(subtitleLanguage = value)
        10 -> draft.copy(storageMode = value)
        11 -> draft.copy(speedMode = value)
        else -> draft
    }
