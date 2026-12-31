package com.example.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.data.DeviceFormFactor
import com.example.ui.theme.BezelRimHighlight
import com.example.ui.theme.BezelScreenOff
import com.example.ui.theme.BezelTitanium

@Composable
fun DeviceFrame(
    formFactor: DeviceFormFactor,
    isLandscape: Boolean,
    isPoweredOn: Boolean,
    onPowerClick: () -> Unit,
    onVolumeUpClick: () -> Unit,
    onVolumeDownClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val portraitRatio = when (formFactor) {
        DeviceFormFactor.PHONE -> 9f / 18.8f
        DeviceFormFactor.TABLET -> 3f / 4.15f
        DeviceFormFactor.RETRO -> 9f / 16.2f
    }
    val targetRatio = if (isLandscape) (1f / portraitRatio).coerceAtMost(1.68f) else portraitRatio
    val outerCorner = when (formFactor) {
        DeviceFormFactor.PHONE -> 34.dp
        DeviceFormFactor.TABLET -> 24.dp
        DeviceFormFactor.RETRO -> 26.dp
    }
    val innerCorner = when (formFactor) {
        DeviceFormFactor.PHONE -> 26.dp
        DeviceFormFactor.TABLET -> 16.dp
        DeviceFormFactor.RETRO -> 14.dp
    }
    val bezelPadding = when (formFactor) {
        DeviceFormFactor.RETRO -> if (isLandscape) 10.dp else 12.dp
        DeviceFormFactor.TABLET -> 10.dp
        DeviceFormFactor.PHONE -> 8.dp
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
        contentAlignment = Alignment.Center
    ) {
        val ratioModifier = if (isLandscape) {
            Modifier
                .fillMaxWidth(0.97f)
                .aspectRatio(targetRatio, matchHeightConstraintsFirst = false)
        } else {
            val containerRatio = if (maxHeight > 0.dp) maxWidth / maxHeight else 0.6f
            if (containerRatio > targetRatio) {
                Modifier
                    .fillMaxHeight(0.98f)
                    .aspectRatio(targetRatio, matchHeightConstraintsFirst = true)
            } else {
                Modifier
                    .fillMaxWidth(0.92f)
                    .aspectRatio(targetRatio, matchHeightConstraintsFirst = false)
            }
        }

        Box(contentAlignment = Alignment.Center) {
            // Side hardware buttons (clickable on the bezel edge)
            if (!isLandscape) {
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .offset(x = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    HardwareSideButton(
                        heightDp = 36,
                        contentDescription = "Aumentar volume",
                        testTag = "bezel_vol_up",
                        onClick = onVolumeUpClick
                    )
                    HardwareSideButton(
                        heightDp = 36,
                        contentDescription = "Diminuir volume",
                        testTag = "bezel_vol_down",
                        onClick = onVolumeDownClick
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    HardwareSideButton(
                        heightDp = 42,
                        accentColor = if (isPoweredOn) Color(0xFF3DDC84) else Color(0xFFFF5C72),
                        contentDescription = "Botão ligar ou desligar",
                        testTag = "bezel_power",
                        onClick = onPowerClick
                    )
                }
            }

            // Main physical body
            Box(
                modifier = ratioModifier
                    .shadow(
                        elevation = 24.dp,
                        shape = RoundedCornerShape(outerCorner),
                        ambientColor = Color(0xFF3DDC84).copy(alpha = 0.22f),
                        spotColor = Color.Black
                    )
                    .clip(RoundedCornerShape(outerCorner))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                BezelRimHighlight.copy(alpha = 0.72f),
                                BezelTitanium,
                                Color(0xFF10141A)
                            )
                        )
                    )
                    .border(
                        width = 1.5.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.22f),
                                Color.White.copy(alpha = 0.05f),
                                Color(0xFF3DDC84).copy(alpha = if (isPoweredOn) 0.22f else 0.05f)
                            )
                        ),
                        shape = RoundedCornerShape(outerCorner)
                    )
                    .padding(bezelPadding)
            ) {
                // Inner display viewport
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(innerCorner))
                        .background(BezelScreenOff)
                ) {
                    content()

                    // Front punch-hole camera cutout (phone portrait)
                    if (formFactor == DeviceFormFactor.PHONE && !isLandscape) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 6.dp)
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF0A0D10))
                                .border(0.75.dp, Color(0xFF283240), CircleShape)
                        )
                    } else if (formFactor == DeviceFormFactor.RETRO && !isLandscape) {
                        // Retro speaker bar
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 4.dp)
                                .width(38.dp)
                                .height(3.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF2A313C))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HardwareSideButton(
    heightDp: Int,
    contentDescription: String,
    testTag: String,
    accentColor: Color? = null,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
            .semantics { this.contentDescription = contentDescription }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(5.dp)
                .height(heightDp.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(accentColor?.copy(alpha = 0.72f) ?: BezelRimHighlight)
        )
    }
}
