package com.example.ui

import android.app.Activity
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.example.R
import com.example.audio.TickSoundEngine
import com.example.model.ClockUiState
import com.example.model.HandAngles
import com.example.model.MovementType
import com.example.physics.HorologyEngine
import com.example.ui.components.AnalogClockDial
import com.example.ui.components.ClockControlsContent
import com.example.ui.components.dialPaletteFor
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.LumeBackground
import com.example.ui.theme.LumeCyan
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.VermilionBright
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClockHomeScreen(
    viewModel: ClockViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptic = LocalHapticFeedback.current

    var showSettingsSheet by remember { mutableStateOf(false) }

    // Exit fullscreen clock mode on system back gesture
    BackHandler(enabled = state.isImmersive) {
        viewModel.exitImmersive()
    }

    // Keep screen awake toggle for desk-clock use
    DisposableEffect(state.keepScreenOn, context) {
        val window = (context as? Activity)?.window
        if (state.keepScreenOn) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    // Zero-asset synthesized horological tick/tock engine
    val soundEngine = remember { TickSoundEngine() }
    DisposableEffect(Unit) {
        onDispose { soundEngine.release() }
    }
    LaunchedEffect(state.movementType, state.soundEnabled) {
        if (state.soundEnabled) {
            soundEngine.prepareFor(state.movementType)
        }
    }

    // Live frame-accurate kinematics loop (pauses cleanly in background)
    var angles by remember {
        mutableStateOf(
            HorologyEngine.computeAngles(
                epochMillis = System.currentTimeMillis(),
                movementType = state.movementType,
                overshootFactor = state.overshootFactor,
                dampingFactor = state.dampingFactor,
                previewOffsetSeconds = state.previewOffsetSeconds,
            )
        )
    }

    LaunchedEffect(
        lifecycleOwner,
        state.movementType,
        state.overshootFactor,
        state.dampingFactor,
        state.soundEnabled,
        state.hapticsEnabled,
        state.previewOffsetSeconds,
    ) {
        var lastBeat = Long.MIN_VALUE
        var lastMinuteJump = Long.MIN_VALUE
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                withFrameNanos {
                    val now = System.currentTimeMillis()
                    val computed = HorologyEngine.computeAngles(
                        epochMillis = now,
                        movementType = state.movementType,
                        overshootFactor = state.overshootFactor,
                        dampingFactor = state.dampingFactor,
                        previewOffsetSeconds = state.previewOffsetSeconds,
                    )
                    angles = computed

                    if (lastBeat != Long.MIN_VALUE && computed.beatIndex != lastBeat) {
                        if (state.movementType.hasDiscreteTickSound) {
                            if (state.soundEnabled) soundEngine.playBeat()
                            if (state.hapticsEnabled) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        }
                    }
                    if (lastMinuteJump != Long.MIN_VALUE && computed.minuteJumpIndex != lastMinuteJump) {
                        if (state.movementType == MovementType.SWISS_RAILWAY) {
                            if (state.soundEnabled) soundEngine.playMinuteRelay()
                            if (state.hapticsEnabled) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                        }
                    }
                    lastBeat = computed.beatIndex
                    lastMinuteJump = computed.minuteJumpIndex
                }
            }
        }
    }

    // Smooth atmospheric backdrop tinted by active dial style & night lume
    val dialPalette = dialPaletteFor(state.dialStyle)
    val bgTop by animateColorAsState(
        targetValue = if (state.lumeEnabled) LumeBackground else dialPalette.screenBackdropTop,
        animationSpec = tween(480),
        label = "bg_top",
    )
    val bgBottom by animateColorAsState(
        targetValue = if (state.lumeEnabled) Color.Black else dialPalette.screenBackdropBottom,
        animationSpec = tween(480),
        label = "bg_bottom",
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        val isExpanded = maxWidth >= 700.dp && !state.isImmersive

        if (isExpanded) {
            // Canonical side-by-side tablet / landscape horology console
            Row(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .weight(0.56f)
                        .fillMaxHeight()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    ClockTopBar(
                        state = state,
                        onToggleSound = viewModel::toggleSound,
                        onToggleLume = viewModel::toggleLume,
                        onToggleImmersive = viewModel::toggleImmersive,
                    )
                    Spacer(Modifier.weight(1f))
                    AnalogClockDial(
                        angles = angles,
                        dialStyle = state.dialStyle,
                        movementType = state.movementType,
                        lumeEnabled = state.lumeEnabled,
                        showDateWindow = state.showDateWindow,
                        onDialTap = viewModel::toggleImmersive,
                        modifier = Modifier
                            .widthIn(max = 480.dp)
                            .fillMaxWidth(0.90f),
                    )
                    Spacer(Modifier.height(20.dp))
                    if (state.showDigitalReadout) {
                        DigitalReadoutStrip(
                            angles = angles,
                            state = state,
                            onCancelPreview = viewModel::clearPreview,
                        )
                    }
                    Spacer(Modifier.weight(1f))
                }

                // Inline control deck on wide displays
                Surface(
                    modifier = Modifier
                        .weight(0.44f)
                        .fillMaxHeight()
                        .padding(top = 12.dp, end = 16.dp, bottom = 12.dp),
                    color = ObsidianSurface.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, ObsidianOutline.copy(alpha = 0.55f)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                    ) {
                        ClockControlsContent(
                            state = state,
                            onSelectMovement = viewModel::selectMovement,
                            onSelectDial = viewModel::selectDialStyle,
                            onOvershootChange = viewModel::updateOvershoot,
                            onDampingChange = viewModel::updateDamping,
                            onResetPhysics = viewModel::resetPhysics,
                            onToggleLume = viewModel::toggleLume,
                            onToggleDate = viewModel::toggleDateWindow,
                            onToggleDigital = viewModel::toggleDigitalReadout,
                            onToggleSound = viewModel::toggleSound,
                            onToggleHaptics = viewModel::toggleHaptics,
                            onToggleKeepAwake = viewModel::toggleKeepScreenOn,
                            onPreviewTopOfMinute = viewModel::triggerTopOfMinutePreview,
                            showScrollContainer = false,
                        )
                    }
                }
            }
        } else {
            // Compact phone portrait layout (or full immersive wall-clock mode)
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AnimatedVisibility(
                    visible = !state.isImmersive,
                    enter = fadeIn(tween(240)) + slideInVertically { -it / 2 },
                    exit = fadeOut(tween(200)) + slideOutVertically { -it / 2 },
                ) {
                    ClockTopBar(
                        state = state,
                        onToggleSound = viewModel::toggleSound,
                        onToggleLume = viewModel::toggleLume,
                        onToggleImmersive = viewModel::toggleImmersive,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }

                Spacer(Modifier.weight(1f))

                // Hero Analog Clock Face
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = if (state.isImmersive) 18.dp else 22.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    AnalogClockDial(
                        angles = angles,
                        dialStyle = state.dialStyle,
                        movementType = state.movementType,
                        lumeEnabled = state.lumeEnabled,
                        showDateWindow = state.showDateWindow,
                        onDialTap = viewModel::toggleImmersive,
                        modifier = Modifier
                            .widthIn(max = if (state.isImmersive) 540.dp else 430.dp)
                            .fillMaxWidth(),
                    )
                }

                Spacer(Modifier.height(if (state.isImmersive) 20.dp else 18.dp))

                AnimatedVisibility(
                    visible = state.showDigitalReadout || state.isPreviewActive,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    DigitalReadoutStrip(
                        angles = angles,
                        state = state,
                        onCancelPreview = viewModel::clearPreview,
                    )
                }

                Spacer(Modifier.weight(1f))

                // Subtle exit pill in immersive wall-clock mode
                AnimatedVisibility(
                    visible = state.isImmersive,
                    enter = fadeIn(tween(300)),
                    exit = fadeOut(tween(200)),
                ) {
                    Surface(
                        onClick = viewModel::exitImmersive,
                        shape = CircleShape,
                        color = ObsidianSurface.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, ObsidianOutline.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .navigationBarsPadding()
                            .padding(bottom = 24.dp)
                            .height(48.dp)
                            .testTag("exit_immersive_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FullscreenExit,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = stringResource(R.string.action_fullscreen_exit),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                // Bottom quick-movement selector deck (phone mode)
                AnimatedVisibility(
                    visible = !state.isImmersive,
                    enter = fadeIn(tween(240)) + slideInVertically { it / 2 },
                    exit = fadeOut(tween(200)) + slideOutVertically { it / 2 },
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        // Horizontal scrollable movement mode chips
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            MovementType.entries.forEach { movement ->
                                val selected = state.movementType == movement
                                val accent = if (movement == MovementType.SWISS_RAILWAY) VermilionBright else ChampagneGold
                                Surface(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("chip_movement_${movement.id}")
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable(role = Role.RadioButton) {
                                            viewModel.selectMovement(movement)
                                        },
                                    color = if (selected) accent.copy(alpha = 0.16f) else ObsidianSurface.copy(alpha = 0.85f),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(
                                        width = if (selected) 1.25.dp else 1.dp,
                                        color = if (selected) accent else ObsidianOutline.copy(alpha = 0.55f),
                                    ),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                                ),
                                        )
                                        Text(
                                            text = stringResource(movement.nameRes),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                                fontSize = 12.sp,
                                            ),
                                            color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }

                        // Action row: Tune/Settings + Swiss 12-o'clock jump preview
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                onClick = { showSettingsSheet = true },
                                color = ObsidianSurfaceHigh.copy(alpha = 0.92f),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, ObsidianOutline.copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("open_settings_button"),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Tune,
                                        contentDescription = null,
                                        tint = ChampagneGold,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "${stringResource(R.string.section_dial)} · ${stringResource(R.string.action_settings)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }

                            if (state.movementType == MovementType.SWISS_RAILWAY || state.movementType == MovementType.DEADBEAT) {
                                Surface(
                                    onClick = viewModel::triggerTopOfMinutePreview,
                                    color = VermilionBright.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, VermilionBright.copy(alpha = 0.7f)),
                                    modifier = Modifier
                                        .height(50.dp)
                                        .testTag("quick_preview_twelve_button"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = null,
                                            tint = VermilionBright,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = "55s→00s",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = VermilionBright,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Bottom Sheet for dial styles, movement list, physics curve tuning, and options
    if (showSettingsSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showSettingsSheet = false },
            sheetState = sheetState,
            containerColor = ObsidianSurface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            ClockControlsContent(
                state = state,
                onSelectMovement = viewModel::selectMovement,
                onSelectDial = viewModel::selectDialStyle,
                onOvershootChange = viewModel::updateOvershoot,
                onDampingChange = viewModel::updateDamping,
                onResetPhysics = viewModel::resetPhysics,
                onToggleLume = viewModel::toggleLume,
                onToggleDate = viewModel::toggleDateWindow,
                onToggleDigital = viewModel::toggleDigitalReadout,
                onToggleSound = viewModel::toggleSound,
                onToggleHaptics = viewModel::toggleHaptics,
                onToggleKeepAwake = viewModel::toggleKeepScreenOn,
                onPreviewTopOfMinute = {
                    showSettingsSheet = false
                    viewModel.triggerTopOfMinutePreview()
                },
            )
        }
    }
}

@Composable
private fun ClockTopBar(
    state: ClockUiState,
    onToggleSound: () -> Unit,
    onToggleLume: () -> Unit,
    onToggleImmersive: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineSmall,
                color = if (state.lumeEnabled) LumeCyan.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "${stringResource(state.movementType.nameRes)} · ${state.movementType.frequencyLabel}",
                style = MaterialTheme.typography.labelMedium,
                color = if (state.lumeEnabled) LumeCyan.copy(alpha = 0.55f) else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        IconButton(
            onClick = onToggleSound,
            modifier = Modifier.testTag("topbar_sound_button"),
        ) {
            Icon(
                imageVector = if (state.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                contentDescription = stringResource(if (state.soundEnabled) R.string.action_sound_on else R.string.action_sound_off),
                tint = if (state.soundEnabled) ChampagneGold else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        IconButton(
            onClick = onToggleLume,
            modifier = Modifier.testTag("topbar_lume_button"),
        ) {
            Icon(
                imageVector = Icons.Rounded.NightlightRound,
                contentDescription = stringResource(if (state.lumeEnabled) R.string.action_lume_on else R.string.action_lume_off),
                tint = if (state.lumeEnabled) LumeCyan else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        IconButton(
            onClick = onToggleImmersive,
            modifier = Modifier.testTag("topbar_fullscreen_button"),
        ) {
            Icon(
                imageVector = if (state.isImmersive) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                contentDescription = stringResource(if (state.isImmersive) R.string.action_fullscreen_exit else R.string.action_fullscreen_enter),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun DigitalReadoutStrip(
    angles: HandAngles,
    state: ClockUiState,
    onCancelPreview: () -> Unit,
) {
    val timeText = remember(angles.displayHour, angles.displayMinute, angles.displaySecond) {
        String.format(
            Locale.US,
            "%02d:%02d:%02d",
            angles.displayHour,
            angles.displayMinute,
            angles.displaySecond,
        )
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = timeText,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontFamily = MaterialTheme.typography.labelLarge.fontFamily,
                letterSpacing = 2.4.sp,
                fontSize = 26.sp,
            ),
            color = when {
                state.lumeEnabled -> LumeCyan.copy(alpha = 0.85f)
                angles.isPausedAtTwelve -> VermilionBright
                else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f)
            },
            modifier = Modifier.testTag("digital_time_readout"),
        )

        if (state.isPreviewActive) {
            Surface(
                onClick = onCancelPreview,
                shape = CircleShape,
                color = VermilionBright.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, VermilionBright.copy(alpha = 0.7f)),
                modifier = Modifier
                    .height(48.dp)
                    .padding(vertical = 6.dp)
                    .testTag("cancel_preview_chip"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "PREVIEW · 12時停止確認中",
                        style = MaterialTheme.typography.labelMedium,
                        color = VermilionBright,
                    )
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        tint = VermilionBright,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        } else if (!state.isImmersive) {
            Text(
                text = if (angles.isPausedAtTwelve) {
                    "STOP-TO-GO HOLD"
                } else {
                    stringResource(R.string.hint_tap_clock)
                },
                style = MaterialTheme.typography.labelMedium,
                color = if (angles.isPausedAtTwelve) VermilionBright else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            )
        }
    }
}
