package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldBright
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.ParchmentMuted
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.StudioTeal
import kotlinx.coroutines.delay

/**
 * Exact EKS monogram where the letter E is mirrored/turned to the LEFT (scaleX = -1f).
 */
@Composable
fun ReversedEksWordmark(
    fontSize: TextUnit = 34.sp,
    color: Color = ChampagneGoldBright,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.semantics { contentDescription = "EKS Music logo with E turned left" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = "E",
            fontFamily = PlayfairDisplayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize,
            color = color,
            modifier = Modifier.graphicsLayer {
                scaleX = -1f
            }
        )
        Text(
            text = "K",
            fontFamily = PlayfairDisplayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize,
            color = color,
            letterSpacing = 1.sp
        )
        Text(
            text = "S",
            fontFamily = PlayfairDisplayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize,
            color = color,
            letterSpacing = 1.sp
        )
    }
}

/**
 * Full ornate EKS logo crest combining the generated musical instrument wreath
 * with the mathematically exact mirrored E monogram inside the center medallion.
 */
@Composable
fun EksCrestLogo(
    size: Dp = 200.dp,
    modifier: Modifier = Modifier
) {
    val wordmarkSize = (size.value * 0.185f).sp
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(
                width = 1.5.dp,
                brush = Brush.sweepGradient(listOf(ChampagneGold, StudioTeal, ChampagneGoldBright, ChampagneGold)),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_splash_crest),
            contentDescription = "EKS musical instruments crest",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .size(size * 0.44f)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(ObsidianSurface.copy(alpha = 0.96f), ObsidianVoid.copy(alpha = 0.98f))
                    )
                )
                .border(1.dp, ChampagneGold.copy(alpha = 0.7f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            ReversedEksWordmark(
                fontSize = wordmarkSize,
                color = ChampagneGoldBright
            )
        }
    }
}

/**
 * Compact EKS logo badge for app bars and headers.
 */
@Composable
fun EksMiniBadge(
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianSurface)
            .border(1.dp, ChampagneGold.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        EksCrestLogo(size = 34.dp)
        Column {
            Text(
                text = "MUSIC",
                style = MaterialTheme.typography.labelMedium,
                color = ChampagneGold,
                fontSize = 10.sp
            )
            Text(
                text = "STUDIO & ACADEMY",
                style = MaterialTheme.typography.labelSmall,
                color = ParchmentMuted,
                fontSize = 8.sp
            )
        }
    }
}

/**
 * Startup Pop-Up splash showcasing the EKS logo (E turned left) framed by instruments.
 * Auto-dismisses gracefully after ~2.4 seconds or on tap.
 */
@Composable
fun EksStartupSplashPopup(
    visible: Boolean,
    onDismiss: () -> Unit
) {
    if (!visible) return

    val scaleAnim = remember { Animatable(0.68f) }
    val alphaAnim = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        alphaAnim.animateTo(1f, tween(350))
        scaleAnim.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow))
        delay(2200L)
        onDismiss()
    }

    val pulseTransition = rememberInfiniteTransition(label = "glow")
    val glowAlpha by pulseTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            ObsidianVoid.copy(alpha = 0.98f),
                            ObsidianBg.copy(alpha = 0.98f),
                            ObsidianVoid.copy(alpha = 0.99f)
                        )
                    )
                )
                .clickable(onClick = onDismiss)
                .testTag("startup_splash_overlay"),
            contentAlignment = Alignment.Center
        ) {
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(tween(300)),
                exit = fadeOut(tween(250))
            ) {
                Column(
                    modifier = Modifier
                        .padding(32.dp)
                        .scale(scaleAnim.value)
                        .alpha(alphaAnim.value),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(258.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(
                                            ChampagneGold.copy(alpha = glowAlpha * 0.55f),
                                            StudioTeal.copy(alpha = glowAlpha * 0.2f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                        EksCrestLogo(size = 224.dp)
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    ReversedEksWordmark(fontSize = 40.sp, color = ChampagneGoldBright)

                    Text(
                        text = "AI TRANSCRIPTION • ENGRAVED SCORES • GLOBAL ACADEMY",
                        style = MaterialTheme.typography.labelMedium,
                        color = StudioTeal,
                        textAlign = TextAlign.Center,
                        letterSpacing = 1.2.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )

                    Text(
                        text = "Piano • Violin • Guitar • Saxophone • Trumpet • Drums • Flute",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ParchmentMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 6.dp)
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChampagneGold,
                            contentColor = ObsidianVoid
                        ),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("enter_studio_splash_button")
                    ) {
                        Text(
                            text = "Enter Studio",
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }
    }
}
