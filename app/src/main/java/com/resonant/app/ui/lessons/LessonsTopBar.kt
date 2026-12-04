package com.resonant.app.ui.lessons

import com.resonant.app.ui.components.resonantClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.LocalIndication
import com.resonant.app.ui.components.pressScale
import com.resonant.app.ui.theme.MinTouchTarget
import androidx.compose.foundation.layout.heightIn
import com.resonant.app.ui.theme.controlShape
import com.resonant.app.ui.theme.controlBorder
import com.resonant.app.ui.theme.ResonantOnBar
import com.resonant.app.ui.theme.ResonantBar
import com.resonant.app.ui.theme.ResonantOnInk
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.resonant.app.R
import com.resonant.app.core.LocalAudioManager
import com.resonant.app.core.LocalHapticManager
import com.resonant.app.i18n.Str
import com.resonant.app.i18n.tr
import com.resonant.app.haptics.HapticPattern
import com.resonant.app.ui.home.SettingsIcon
import com.resonant.app.ui.theme.BrandInk
import com.resonant.app.ui.theme.MetropolisBlack

/** Shared by the Lessons list, the single-lesson screen and the Quizzes list (same Figma header). */
@Composable
internal fun LessonsTopBar(
    onBack: () -> Unit,
    title: String = tr(Str.LESSONS),
    backAnnouncement: String = tr(Str.BACK_HOME),
    onSettings: (() -> Unit)? = null,
    showSettings: Boolean = true
) {
    val audio = LocalAudioManager.current
    val haptics = LocalHapticManager.current
    val bar = ResonantBar
    val pressSource = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(0.6f)
                .heightIn(min = MinTouchTarget)
                .pressScale(pressSource)
                .clip(controlShape())
                .background(bar)
                .controlBorder(controlShape())
                .resonantClickable(interactionSource = pressSource, indication = LocalIndication.current) { haptics.play(HapticPattern.BACK); audio.announce(backAnnouncement); onBack() }
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ArrowIcon(pointRight = false, tint = ResonantOnBar, modifier = Modifier.size(22.dp))
            Text(
                text = title,
                style = TextStyle(fontFamily = MetropolisBlack, fontWeight = FontWeight.SemiBold, fontSize = 22.sp),
                color = ResonantOnBar
            )
        }
        if (showSettings) Box(
            modifier = Modifier
                .size(MinTouchTarget)
                .clip(CircleShape)
                .background(bar)
                .controlBorder(CircleShape)
                .then(if (onSettings != null) Modifier.resonantClickable { onSettings() } else Modifier),
            contentAlignment = Alignment.Center
        ) {
            SettingsIcon(tint = ResonantOnBar, modifier = Modifier.size(24.dp))
        }
    }
}

/**
 * Big title at the Figma size, shrunk just enough that the longest single word fits the width
 * (otherwise "Photosynthesis" would be broken mid-word). Short titles keep the full size.
 */
@Composable
internal fun FittedTitle(
    title: String,
    maxSp: Float = 56f,
    lineRatio: Float = 72f / 56f,
    minSp: Float = 26f,
    textAlign: TextAlign = TextAlign.Start,
    color: Color = BrandInk
) {
    val measurer = rememberTextMeasurer()
    val base = TextStyle(fontFamily = MetropolisBlack, fontWeight = FontWeight.SemiBold)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val maxPx = with(LocalDensity.current) { maxWidth.toPx() }
        val sizeSp = remember(title, maxPx, maxSp) {
            var sp = maxSp
            while (sp > minSp) {
                val widest = title.split(" ").maxOf { w ->
                    measurer.measure(w, base.copy(fontSize = sp.sp)).size.width
                }
                if (widest <= maxPx) break
                sp -= 2f
            }
            sp
        }
        Text(
            text = title,
            style = base.copy(fontSize = sizeSp.sp, lineHeight = (sizeSp * lineRatio).sp),
            color = color,
            textAlign = textAlign,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/** Figma back arrow (res/drawable/ic_back.xml); mirrored for the forward arrow. */
@Composable
internal fun ArrowIcon(pointRight: Boolean, tint: Color, modifier: Modifier = Modifier) {
    Icon(
        painterResource(R.drawable.ic_back),
        contentDescription = null,
        tint = tint,
        modifier = modifier.graphicsLayer { scaleX = if (pointRight) -1f else 1f }
    )
}
