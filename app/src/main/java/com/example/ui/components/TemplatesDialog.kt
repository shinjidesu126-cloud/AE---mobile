package com.example.ui.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.Composition
import com.example.model.Project
import com.example.ui.theme.AeCyanGlow
import com.example.ui.theme.AeKeyframeGold
import com.example.ui.theme.AePrimaryViolet
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceBorder
import com.example.ui.theme.StudioSurfaceElevated

data class TemplateItem(
    val id: String,
    val title: String,
    val desc: String,
    val ratio: String,
    val layersCount: Int,
    val color: Color,
    val factory: () -> Composition
)

@Composable
fun TemplatesDialog(
    onDismiss: () -> Unit,
    onSelectComposition: (Composition) -> Unit,
    onCreateBlank: (width: Int, height: Int) -> Unit
) {
    val templates = listOf(
        TemplateItem(
            id = "t_cyber",
            title = "Cyberpunk Title Reveal",
            desc = "Kinetic glitch typography, chromatic aberration, tech reticle & sparks",
            ratio = "9:16 Vertical",
            layersCount = 7,
            color = Color(0xFF00E5FF),
            factory = { Project.createCyberpunkTemplate() }
        ),
        TemplateItem(
            id = "t_liquid",
            title = "Liquid Kinetic Logo Reveal",
            desc = "Elastic bounce pop, star morphing, floating bokeh & golden bloom",
            ratio = "1:1 Square",
            layersCount = 4,
            color = Color(0xFFAB47BC),
            factory = { Project.createLiquidMotionTemplate() }
        ),
        TemplateItem(
            id = "t_hud",
            title = "Sci-Fi HUD Hologram",
            desc = "Concentric rotating radar reticle, telemetry text, cyber matrix",
            ratio = "16:9 Landscape",
            layersCount = 5,
            color = Color(0xFF10B981),
            factory = { Project.createSciFiHudTemplate() }
        ),
        TemplateItem(
            id = "t_synth",
            title = "Retro 80s Synthwave",
            desc = "Neon glowing sunset circle, starfield warp, wave float text & grain",
            ratio = "9:16 Vertical",
            layersCount = 5,
            color = Color(0xFFEC407A),
            factory = { Project.createSynthwaveTemplate() }
        )
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = StudioSurface,
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .testTag("dialog_templates")
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.FolderOpen, contentDescription = null, tint = AeCyanGlow, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Motion Presets & Templates",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(templates) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(StudioSurfaceElevated)
                                .border(1.dp, StudioSurfaceBorder, RoundedCornerShape(10.dp))
                                .clickable {
                                    onSelectComposition(item.factory())
                                    onDismiss()
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(item.color.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.MovieCreation, contentDescription = null, tint = item.color, modifier = Modifier.size(22.dp))
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = item.desc,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.Gray,
                                    maxLines = 2
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${item.ratio} • ${item.layersCount} Layers",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = item.color
                                )
                            }
                        }
                    }

                    // Blank Comp option
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(StudioSurfaceElevated)
                                .border(1.dp, StudioSurfaceBorder, RoundedCornerShape(10.dp))
                                .clickable {
                                    onCreateBlank(1080, 1920)
                                    onDismiss()
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(AeKeyframeGold.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.AddCircleOutline, contentDescription = null, tint = AeKeyframeGold, modifier = Modifier.size(22.dp))
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Blank 9:16 Social Reel",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = "Start clean 1080×1920 composition from scratch",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
