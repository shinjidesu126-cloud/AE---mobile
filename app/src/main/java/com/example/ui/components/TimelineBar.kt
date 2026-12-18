package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Composition
import com.example.ui.theme.AeCyanGlow
import com.example.ui.theme.AeKeyframeGold
import com.example.ui.theme.AePlayheadRed
import com.example.ui.theme.AePrimaryViolet
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated

@Composable
fun TimelineBar(
    composition: Composition,
    currentTimeMs: Long,
    isPlaying: Boolean,
    isLooping: Boolean,
    hasSelectedLayer: Boolean,
    onTogglePlay: () -> Unit,
    onStepFrame: (Int) -> Unit,
    onSeekTo: (Long) -> Unit,
    onToggleLoop: () -> Unit,
    onAddKeyframe: () -> Unit,
    onDuplicateLayer: () -> Unit,
    onDeleteLayer: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = StudioSurface,
        tonalElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("timeline_transport_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: Digital Timecode Display
            Column(
                modifier = Modifier.padding(start = 4.dp)
            ) {
                Text(
                    text = Composition.formatTimecode(currentTimeMs, composition.fps),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = AeCyanGlow,
                    modifier = Modifier.testTag("timecode_display")
                )
                Text(
                    text = "F: ${composition.frameAt(currentTimeMs)} / ${composition.totalFrames}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                    color = Color.Gray
                )
            }

            // Center: Transport Buttons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                // Jump to Start
                IconButton(
                    onClick = { onSeekTo(0L) },
                    modifier = Modifier.size(38.dp).testTag("btn_jump_start")
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipPrevious,
                        contentDescription = "Jump to Start",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Step Frame Back
                IconButton(
                    onClick = { onStepFrame(-1) },
                    modifier = Modifier.size(38.dp).testTag("btn_step_back")
                ) {
                    Icon(
                        imageVector = Icons.Default.FastRewind,
                        contentDescription = "Step 1 Frame Back",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Play / Pause main button
                FilledIconButton(
                    onClick = onTogglePlay,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = if (isPlaying) AePlayheadRed else AePrimaryViolet
                    ),
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("btn_play_pause")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }

                // Step Frame Forward
                IconButton(
                    onClick = { onStepFrame(1) },
                    modifier = Modifier.size(38.dp).testTag("btn_step_forward")
                ) {
                    Icon(
                        imageVector = Icons.Default.FastForward,
                        contentDescription = "Step 1 Frame Forward",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Jump to End
                IconButton(
                    onClick = { onSeekTo(composition.durationMs) },
                    modifier = Modifier.size(38.dp).testTag("btn_jump_end")
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Jump to End",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Loop button
                IconButton(
                    onClick = onToggleLoop,
                    modifier = Modifier.size(38.dp).testTag("btn_loop")
                ) {
                    Icon(
                        imageVector = Icons.Default.Repeat,
                        contentDescription = "Toggle Loop Playback",
                        tint = if (isLooping) AeCyanGlow else Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Right: Keyframe and Layer quick actions
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                // Add Keyframe button (Ae Diamond with +)
                IconButton(
                    onClick = onAddKeyframe,
                    enabled = hasSelectedLayer,
                    modifier = Modifier
                        .size(38.dp)
                        .testTag("btn_add_keyframe")
                ) {
                    Text(
                        text = "◆+",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (hasSelectedLayer) AeKeyframeGold else Color.DarkGray
                    )
                }

                // Duplicate Layer
                IconButton(
                    onClick = onDuplicateLayer,
                    enabled = hasSelectedLayer,
                    modifier = Modifier.size(38.dp).testTag("btn_duplicate_layer")
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Duplicate Layer",
                        tint = if (hasSelectedLayer) Color.White else Color.DarkGray,
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Delete Layer
                IconButton(
                    onClick = onDeleteLayer,
                    enabled = hasSelectedLayer,
                    modifier = Modifier.size(38.dp).testTag("btn_delete_layer")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Layer",
                        tint = if (hasSelectedLayer) AePlayheadRed else Color.DarkGray,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
