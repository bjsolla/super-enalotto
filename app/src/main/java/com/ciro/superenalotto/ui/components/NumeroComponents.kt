package com.ciro.superenalotto.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Sfera colorata per un numero estratto o generato (1..90). */
@Composable
fun SferaNumero(
    numero: Int,
    modifier: Modifier = Modifier,
    coloreSfondo: Color = Color(0xFFE6F1FB),
    coloreTesto: Color = Color(0xFF0C447C)
) {
    val scala by animateFloatAsState(targetValue = 1f, animationSpec = tween(220), label = "scalaSfera")
    Box(
        modifier = modifier
            .size(36.dp)
            .background(coloreSfondo, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = numero.toString(),
            color = coloreTesto,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp
        )
    }
}

@Composable
fun BadgeJolly(numero: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .background(Color(0xFFFAEEDA), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFF633806), modifier = Modifier.size(14.dp))
        Text(
            text = "  Jolly $numero",
            color = Color(0xFF633806),
            fontSize = 12.sp,
            modifier = Modifier.padding(start = 2.dp)
        )
    }
}

@Composable
fun BadgeSuperStar(numero: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .background(Color(0xFFFAECE7), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color(0xFF4A1B0C), modifier = Modifier.size(14.dp))
        Text(
            text = "  SuperStar $numero",
            color = Color(0xFF4A1B0C),
            fontSize = 12.sp,
            modifier = Modifier.padding(start = 2.dp)
        )
    }
}
