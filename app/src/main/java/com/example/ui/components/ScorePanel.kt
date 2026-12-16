package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.Player
import com.example.domain.ScoreBoard
import com.example.ui.theme.NeonTheme

@Composable
fun ScorePanel(
    scores: ScoreBoard,
    playerXLabel: String,
    playerOLabel: String,
    drawsLabel: String,
    activeTurn: Player? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("score_panel"),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ScoreStatCard(
            label = playerXLabel,
            value = scores.playerXWins,
            accentColor = NeonTheme.extended.playerX,
            isActive = activeTurn == Player.X,
            valueTag = "score_x_value",
            modifier = Modifier.weight(1f)
        )
        ScoreStatCard(
            label = drawsLabel,
            value = scores.draws,
            accentColor = NeonTheme.extended.accentBlue,
            isActive = false,
            valueTag = "score_draws_value",
            modifier = Modifier.weight(1f)
        )
        ScoreStatCard(
            label = playerOLabel,
            value = scores.playerOOrAiWins,
            accentColor = NeonTheme.extended.playerO,
            isActive = activeTurn == Player.O,
            valueTag = "score_o_value",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ScoreStatCard(
    label: String,
    value: Int,
    accentColor: Color,
    isActive: Boolean,
    valueTag: String,
    modifier: Modifier = Modifier
) {
    val borderColor by animateColorAsState(
        targetValue = if (isActive) {
            accentColor.copy(alpha = 0.9f)
        } else {
            NeonTheme.extended.borderSubtle.copy(alpha = 0.85f)
        },
        animationSpec = tween(250),
        label = "score_card_border"
    )

    val cardBg by animateColorAsState(
        targetValue = if (isActive) {
            accentColor.copy(alpha = 0.14f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        animationSpec = tween(250),
        label = "score_card_bg"
    )

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = cardBg,
        border = BorderStroke(
            width = if (isActive) 1.5.dp else 1.dp,
            color = borderColor
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .width(28.dp)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = if (isActive) 1f else 0.7f))
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                modifier = Modifier.testTag(valueTag)
            )
        }
    }
}
