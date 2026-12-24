package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ScreenLockPortrait
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ClockUiState
import com.example.model.DialStyle
import com.example.model.MovementType
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.LumeCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.VermilionBright
import kotlin.math.roundToInt

/**
 * Reusable precision control content used both inside the ModalBottomSheet on phones
 * and inside the supporting side panel on expanded/tablet displays.
 */
@Composable
fun ClockControlsContent(
    state: ClockUiState,
    onSelectMovement: (MovementType) -> Unit,
    onSelectDial: (DialStyle) -> Unit,
    onOvershootChange: (Float) -> Unit,
    onDampingChange: (Float) -> Unit,
    onResetPhysics: () -> Unit,
    onToggleLume: () -> Unit,
    onToggleDate: () -> Unit,
    onToggleDigital: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onToggleKeepAwake: () -> Unit,
    onPreviewTopOfMinute: () -> Unit,
    modifier: Modifier = Modifier,
    showScrollContainer: Boolean = true,
) {
    val contentModifier = if (showScrollContainer) {
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .navigationBarsPadding()
            .padding(bottom = 28.dp)
    } else {
        modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    }

    Column(
        modifier = contentModifier,
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // Section: Dial Style
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionLabel(stringResource(R.string.section_dial))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                DialStyle.entries.forEach { style ->
                    DialSwatchCard(
                        dialStyle = style,
                        selected = state.dialStyle == style,
                        onClick = { onSelectDial(style) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        HorizontalDivider(color = ObsidianOutline.copy(alpha = 0.45f))

        // Section: Movement Selection
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionLabel(stringResource(R.string.section_movement))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MovementType.entries.forEach { movement ->
                    MovementOptionRow(
                        movement = movement,
                        selected = state.movementType == movement,
                        onClick = { onSelectMovement(movement) },
                    )
                }
            }

            if (state.movementType == MovementType.SWISS_RAILWAY || state.movementType == MovementType.DEADBEAT) {
                OutlinedButton(
                    onClick = onPreviewTopOfMinute,
                    border = BorderStroke(1.dp, VermilionBright.copy(alpha = 0.65f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = VermilionBright),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("preview_twelve_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.action_preview_12),
                        style = MaterialTheme.typography.titleSmall,
                    )
                }
            }
        }

        HorizontalDivider(color = ObsidianOutline.copy(alpha = 0.45f))

        // Section: Motion Physics Tuning with live step-response curve
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SectionLabel(stringResource(R.string.section_physics))
                TextButton(
                    onClick = onResetPhysics,
                    modifier = Modifier.testTag("reset_physics_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.label_reset_physics),
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            Surface(
                color = ObsidianBg,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, ObsidianOutline.copy(alpha = 0.6f)),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = state.movementType.vphLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = state.movementType.frequencyLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (state.movementType == MovementType.SWISS_RAILWAY) VermilionBright else ChampagneGold,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    StepResponseGraph(
                        movementType = state.movementType,
                        overshootFactor = state.overshootFactor,
                        dampingFactor = state.dampingFactor,
                    )
                }
            }

            val slidersEnabled = state.movementType != MovementType.SPRING_DRIVE
            PhysicsSliderRow(
                label = stringResource(R.string.label_overshoot),
                value = state.overshootFactor,
                valueRange = 0f..1f,
                displayValue = "${(state.overshootFactor * 100).roundToInt()}%",
                enabled = slidersEnabled,
                onValueChange = onOvershootChange,
                testTag = "overshoot_slider",
            )
            PhysicsSliderRow(
                label = stringResource(R.string.label_damping),
                value = state.dampingFactor,
                valueRange = 0.22f..1f,
                displayValue = "${(state.dampingFactor * 100).roundToInt()}%",
                enabled = slidersEnabled,
                onValueChange = onDampingChange,
                testTag = "damping_slider",
            )
        }

        HorizontalDivider(color = ObsidianOutline.copy(alpha = 0.45f))

        // Section: Display & Audio Toggles
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            SectionLabel(stringResource(R.string.section_display))
            Spacer(Modifier.height(4.dp))
            SettingsToggleRow(
                icon = Icons.Rounded.NightlightRound,
                label = stringResource(R.string.label_lume_mode),
                checked = state.lumeEnabled,
                accentColor = LumeCyan,
                onToggle = onToggleLume,
                testTag = "toggle_lume_switch",
            )
            SettingsToggleRow(
                icon = Icons.Rounded.VolumeUp,
                label = stringResource(R.string.label_tick_sound),
                checked = state.soundEnabled,
                onToggle = onToggleSound,
                testTag = "toggle_sound_switch",
            )
            SettingsToggleRow(
                icon = Icons.Rounded.Vibration,
                label = stringResource(R.string.label_haptic_tick),
                checked = state.hapticsEnabled,
                onToggle = onToggleHaptics,
                testTag = "toggle_haptics_switch",
            )
            SettingsToggleRow(
                icon = Icons.Rounded.CalendarToday,
                label = stringResource(R.string.label_date_window),
                checked = state.showDateWindow,
                onToggle = onToggleDate,
                testTag = "toggle_date_switch",
            )
            SettingsToggleRow(
                icon = Icons.Rounded.Schedule,
                label = stringResource(R.string.label_digital_readout),
                checked = state.showDigitalReadout,
                onToggle = onToggleDigital,
                testTag = "toggle_digital_switch",
            )
            SettingsToggleRow(
                icon = Icons.Rounded.ScreenLockPortrait,
                label = stringResource(R.string.label_keep_screen_on),
                checked = state.keepScreenOn,
                onToggle = onToggleKeepAwake,
                testTag = "toggle_keep_awake_switch",
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = ChampagneGold,
    )
}

@Composable
private fun DialSwatchCard(
    dialStyle: DialStyle,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = dialPaletteFor(dialStyle)
    Surface(
        modifier = modifier
            .testTag("dial_swatch_${dialStyle.id}")
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.RadioButton, onClick = onClick),
        color = if (selected) ObsidianSurfaceHigh else ObsidianSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) ChampagneGold else ObsidianOutline.copy(alpha = 0.55f),
        ),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(listOf(palette.dialCenter, palette.dialEdge))
                    )
                    .border(2.dp, palette.outerBezelTop, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(palette.secondHand),
                )
            }
            Text(
                text = stringResource(dialStyle.nameRes),
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun MovementOptionRow(
    movement: MovementType,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val accent = if (movement == MovementType.SWISS_RAILWAY) VermilionBright else ChampagneGold
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("movement_row_${movement.id}")
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.RadioButton, onClick = onClick),
        color = if (selected) ObsidianSurfaceHigh else ObsidianSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (selected) 1.2.dp else 1.dp,
            color = if (selected) accent.copy(alpha = 0.85f) else ObsidianOutline.copy(alpha = 0.4f),
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (selected) accent.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.05f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (selected) Icons.Rounded.Check else Icons.Rounded.GraphicEq,
                    contentDescription = null,
                    tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(movement.nameRes),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = movement.frequencyLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(movement.descRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun PhysicsSliderRow(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    displayValue: String,
    enabled: Boolean,
    onValueChange: (Float) -> Unit,
    testTag: String,
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            )
            Text(
                text = displayValue,
                style = MaterialTheme.typography.labelLarge,
                color = if (enabled) ChampagneGold else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            enabled = enabled,
            colors = SliderDefaults.colors(
                thumbColor = ChampagneGold,
                activeTrackColor = ChampagneGold,
                inactiveTrackColor = ObsidianOutline,
            ),
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    onToggle: () -> Unit,
    testTag: String,
    accentColor: Color = ChampagneGold,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Switch, onClick = onToggle)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (checked) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianBg,
                checkedTrackColor = accentColor,
                uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                uncheckedTrackColor = ObsidianSurfaceHigh,
                uncheckedBorderColor = ObsidianOutline,
            ),
            modifier = Modifier.testTag(testTag),
        )
    }
}
