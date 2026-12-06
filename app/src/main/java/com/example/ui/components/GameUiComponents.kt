package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CosmeticItem
import com.example.model.JellyCharacter
import com.example.ui.theme.ActionGreenBottom
import com.example.ui.theme.ActionGreenShadow
import com.example.ui.theme.ActionGreenTop
import com.example.ui.theme.CoinBadgeBg
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldDark
import com.example.ui.theme.DeepRoyalBlue
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.HeaderBlueBottom
import com.example.ui.theme.HeaderBlueTop
import com.example.ui.theme.NavPurpleBottom
import com.example.ui.theme.NavPurpleShadow
import com.example.ui.theme.NavPurpleTop
import com.example.ui.theme.PlayOrangeBottom
import com.example.ui.theme.PlayOrangeShadow
import com.example.ui.theme.PlayOrangeTop
import com.example.ui.theme.RibbonRedBottom
import com.example.ui.theme.RibbonRedTop
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class GlossyButtonStyle(
    val top: Color,
    val bottom: Color,
    val shadow: Color,
    val border: Color
) {
    ORANGE(PlayOrangeTop, PlayOrangeBottom, PlayOrangeShadow, Color(0xFFFFEE9C)),
    GREEN(ActionGreenTop, ActionGreenBottom, ActionGreenShadow, Color(0xFFC5FF8B)),
    PURPLE(NavPurpleTop, NavPurpleBottom, NavPurpleShadow, Color(0xFFD6B5FF)),
    BLUE(HeaderBlueTop, HeaderBlueBottom, DeepRoyalBlue, Color(0xFF9CD8FF)),
    RED(RibbonRedTop, RibbonRedBottom, Color(0xFF7D0914), Color(0xFFFF9EA6))
}

@Composable
fun GlossyGameButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: GlossyButtonStyle = GlossyButtonStyle.GREEN,
    icon: ImageVector? = null,
    fontSize: TextUnit = 18.sp,
    height: Dp = 50.dp,
    enabled: Boolean = true,
    tag: String = "game_button"
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed && enabled) 0.94f else 1f, label = "btnScale")

    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .testTag(tag)
            .scale(scale)
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .height(height)
            .shadow(6.dp, shape)
            .clip(shape)
            .background(if (enabled) style.shadow else Color(0xFF455A64))
            .padding(bottom = 4.dp)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = if (enabled) listOf(style.top, style.bottom)
                    else listOf(Color(0xFF78909C), Color(0xFF546E7A))
                )
            )
            .border(2.dp, if (enabled) style.border.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.3f), shape)
            .drawWithContent {
                drawContent()
                val insetX = 14.dp.toPx()
                val shineW = (size.width - insetX * 2f).coerceAtLeast(0f)
                if (shineW > 0f) {
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.30f),
                        topLeft = Offset(insetX, 4.dp.toPx()),
                        size = Size(shineW, 7.dp.toPx()),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                }
            }
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 18.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size((fontSize.value + 4).dp)
                )
                Spacer(Modifier.width(6.dp))
            }
            OutlinedGameText(
                text = text,
                fontSize = fontSize,
                fillColor = Color.White,
                strokeColor = Color(0xFF1A1040)
            )
        }
    }
}

@Composable
fun OutlinedGameText(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 20.sp,
    fillColor: Color = Color.White,
    strokeColor: Color = Color(0xFF1B1045),
    strokeWidth: Float = 6f,
    textAlign: TextAlign = TextAlign.Center
) {
    val baseStyle = TextStyle(
        fontFamily = FredokaFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = fontSize,
        textAlign = textAlign,
        letterSpacing = 0.6.sp
    )
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Text(
            text = text,
            style = baseStyle.copy(
                color = strokeColor,
                drawStyle = Stroke(width = strokeWidth, join = StrokeJoin.Round)
            )
        )
        Text(
            text = text,
            style = baseStyle.copy(color = fillColor)
        )
    }
}

@Composable
fun WobblyLogoBanner(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val titleSize = if (compact) 34.sp else 48.sp
    val runSize = if (compact) 30.sp else 44.sp
    val strokeW = if (compact) 9f else 12f

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedGameText(
            text = "WOBBLY",
            fontSize = titleSize,
            fillColor = Color(0xFFFFD426),
            strokeColor = Color(0xFF281263),
            strokeWidth = strokeW
        )
        OutlinedGameText(
            text = "RUN",
            fontSize = runSize,
            fillColor = Color(0xFF5AE4FF),
            strokeColor = Color(0xFF172B7A),
            strokeWidth = strokeW,
            modifier = Modifier.offset(y = (-8).dp)
        )
    }
}

@Composable
fun HeaderPillBanner(
    title: String,
    modifier: Modifier = Modifier,
    isRedRibbon: Boolean = false
) {
    val shape = RoundedCornerShape(50)
    val colors = if (isRedRibbon) {
        listOf(RibbonRedTop, RibbonRedBottom)
    } else {
        listOf(HeaderBlueTop, HeaderBlueBottom)
    }
    val borderColor = if (isRedRibbon) Color(0xFFFFD86B) else Color(0xFF8CD9FF)

    Box(
        modifier = modifier
            .shadow(8.dp, shape)
            .clip(shape)
            .background(Brush.verticalGradient(colors))
            .border(2.5.dp, borderColor, shape)
            .padding(horizontal = 24.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        OutlinedGameText(
            text = title,
            fontSize = 20.sp,
            fillColor = if (isRedRibbon) Color.White else Color(0xFFFFE047),
            strokeColor = Color(0xFF19124A),
            strokeWidth = 6f
        )
    }
}

@Composable
fun CoinCounterPill(
    coins: Int,
    onAddClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier = modifier
            .testTag("coin_counter_pill")
            .shadow(4.dp, shape)
            .clip(shape)
            .background(CoinBadgeBg)
            .border(2.dp, Color(0xFF63C7FF), shape)
            .padding(start = 6.dp, end = if (onAddClick != null) 4.dp else 12.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CoinIconBadge(size = 26.dp)
        Spacer(Modifier.width(7.dp))
        Text(
            text = coins.toString(),
            style = MaterialTheme.typography.titleLarge.copy(
                color = Color.White,
                fontWeight = FontWeight.ExtraBold
            )
        )
        if (onAddClick != null) {
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .testTag("coin_add_button")
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(ActionGreenTop, ActionGreenBottom)))
                    .border(1.5.dp, Color.White, CircleShape)
                    .clickable(onClick = onAddClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Get bonus coins",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun CoinIconBadge(size: Dp = 24.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val r = this.size.minDimension / 2f
        val c = Offset(this.size.width / 2f, this.size.height / 2f)
        drawCircle(color = CoinGoldDark, radius = r, center = c)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF59D), CoinGold, CoinGoldDark),
                center = Offset(c.x - r * 0.25f, c.y - r * 0.25f),
                radius = r * 1.15f
            ),
            radius = r * 0.88f,
            center = c
        )
        drawCircle(
            color = Color(0xFFFFE57F),
            radius = r * 0.62f,
            center = c,
            style = Stroke(width = r * 0.14f)
        )
        // Star emblem inside coin
        drawCircle(color = Color(0xFFFFF9C4), radius = r * 0.22f, center = Offset(c.x - r * 0.2f, c.y - r * 0.22f))
    }
}

@Composable
fun CircularMenuButton(
    icon: ImageVector,
    label: String? = null,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: GlossyButtonStyle = GlossyButtonStyle.PURPLE,
    size: Dp = 54.dp,
    badgeDot: Boolean = false,
    tag: String = "circle_button"
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.91f else 1f, label = "circScale")

    Column(
        modifier = modifier
            .testTag(tag)
            .scale(scale)
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Box(
                modifier = Modifier
                    .size(size)
                    .shadow(6.dp, CircleShape)
                    .clip(CircleShape)
                    .background(style.shadow)
                    .padding(bottom = 3.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(style.top, style.bottom)))
                    .border(2.5.dp, Color.White.copy(alpha = 0.9f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = Color.White,
                    modifier = Modifier.size(size * 0.52f)
                )
            }
            if (badgeDot) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFF3B30))
                        .border(2.dp, Color.White, CircleShape)
                )
            }
        }
        if (label != null) {
            Spacer(Modifier.height(3.dp))
            OutlinedGameText(
                text = label,
                fontSize = 11.sp,
                fillColor = Color.White,
                strokeColor = Color(0xFF151245),
                strokeWidth = 4f
            )
        }
    }
}

@Composable
fun JellyMascotAvatar(
    character: JellyCharacter,
    modifier: Modifier = Modifier,
    hat: CosmeticItem? = null,
    glasses: CosmeticItem? = null,
    isDizzy: Boolean = false,
    animateBounce: Boolean = true
) {
    val infinite = rememberInfiniteTransition(label = "jellyBounce")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1350, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "jellyPhase"
    )
    val bounceOffset = if (animateBounce && !isDizzy) sin(phase) * 5f else 0f
    val wobbleX = if (animateBounce && !isDizzy) 1f + sin(phase) * 0.04f else 1f
    val wobbleY = if (animateBounce && !isDizzy) 1f - sin(phase) * 0.04f else 1f

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h * 0.54f + bounceOffset

        // Soft ground shadow
        drawOval(
            color = Color(0x440B1A48),
            topLeft = Offset(cx - w * 0.28f, h * 0.86f),
            size = Size(w * 0.56f, h * 0.10f)
        )

        val bodyW = w * (if (isDizzy) 0.70f else 0.54f) * wobbleX
        val bodyH = h * (if (isDizzy) 0.44f else 0.62f) * wobbleY
        val bodyTop = if (isDizzy) h * 0.48f else cy - bodyH * 0.5f

        // Short cute legs
        if (!isDizzy) {
            val legW = bodyW * 0.28f
            val legH = h * 0.18f
            drawRoundRect(
                color = character.shadowColor,
                topLeft = Offset(cx - bodyW * 0.34f, bodyTop + bodyH * 0.78f),
                size = Size(legW, legH),
                cornerRadius = CornerRadius(legW / 2f)
            )
            drawRoundRect(
                color = character.shadowColor,
                topLeft = Offset(cx + bodyW * 0.06f, bodyTop + bodyH * 0.78f),
                size = Size(legW, legH),
                cornerRadius = CornerRadius(legW / 2f)
            )
        }

        // Cute waving arms
        val armW = bodyW * 0.24f
        val armH = bodyH * 0.34f
        val armY = bodyTop + bodyH * 0.44f
        drawOval(
            color = character.primaryColor,
            topLeft = Offset(cx - bodyW * 0.64f, armY),
            size = Size(armW, armH)
        )
        drawOval(
            color = character.primaryColor,
            topLeft = Offset(cx + bodyW * 0.40f, armY - if (!isDizzy) bodyH * 0.08f else 0f),
            size = Size(armW, armH)
        )

        // Glossy Jelly Body
        drawRoundRect(
            brush = Brush.radialGradient(
                colors = listOf(character.highlightColor, character.primaryColor, character.shadowColor),
                center = Offset(cx - bodyW * 0.18f, bodyTop + bodyH * 0.24f),
                radius = maxOf(bodyW, bodyH) * 0.82f
            ),
            topLeft = Offset(cx - bodyW / 2f, bodyTop),
            size = Size(bodyW, bodyH),
            cornerRadius = CornerRadius(bodyW * 0.48f, bodyW * 0.48f)
        )

        // Subsurface glossy specular highlight on top-left forehead
        drawOval(
            color = Color.White.copy(alpha = 0.46f),
            topLeft = Offset(cx - bodyW * 0.30f, bodyTop + bodyH * 0.08f),
            size = Size(bodyW * 0.26f, bodyH * 0.13f)
        )

        // Expressive Eyes
        val eyeY = bodyTop + bodyH * 0.40f
        val eyeOffsetX = bodyW * 0.19f
        if (isDizzy) {
            // Cute "> <" dizzy eyes + orbiting yellow stars
            val s = bodyW * 0.09f
            val stroke = Stroke(width = w * 0.026f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val leftEyePath = Path().apply {
                moveTo(cx - eyeOffsetX - s, eyeY - s)
                lineTo(cx - eyeOffsetX + s, eyeY)
                lineTo(cx - eyeOffsetX - s, eyeY + s)
            }
            val rightEyePath = Path().apply {
                moveTo(cx + eyeOffsetX + s, eyeY - s)
                lineTo(cx + eyeOffsetX - s, eyeY)
                lineTo(cx + eyeOffsetX + s, eyeY + s)
            }
            drawPath(leftEyePath, Color(0xFF1F0A2B), style = stroke)
            drawPath(rightEyePath, Color(0xFF1F0A2B), style = stroke)

            // Dizzy spiral ring + golden stars
            drawOval(
                color = Color(0xAAFFE44D),
                topLeft = Offset(cx - bodyW * 0.45f, bodyTop - h * 0.14f),
                size = Size(bodyW * 0.90f, h * 0.12f),
                style = Stroke(width = 3f)
            )
            for (k in 0 until 4) {
                val a = phase + k * (PI.toFloat() / 2f)
                val sx = cx + cos(a) * bodyW * 0.44f
                val sy = bodyTop - h * 0.08f + sin(a) * h * 0.05f
                drawCircle(color = Color(0xFFFFE53B), radius = w * 0.042f, center = Offset(sx, sy))
            }
        } else {
            val eyeW = bodyW * 0.19f
            val eyeH = bodyH * 0.22f
            for (side in listOf(-1f, 1f)) {
                val ex = cx + side * eyeOffsetX
                drawOval(
                    color = Color(0xFF140C28),
                    topLeft = Offset(ex - eyeW / 2f, eyeY - eyeH / 2f),
                    size = Size(eyeW, eyeH)
                )
                // Glossy white eye highlights
                drawCircle(
                    color = Color.White,
                    radius = eyeW * 0.26f,
                    center = Offset(ex - eyeW * 0.15f, eyeY - eyeH * 0.18f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.85f),
                    radius = eyeW * 0.13f,
                    center = Offset(ex + eyeW * 0.16f, eyeY + eyeH * 0.18f)
                )
            }
        }

        // Cute smiling mouth
        val mouthY = bodyTop + bodyH * 0.62f
        if (isDizzy) {
            drawOval(
                color = Color(0xFF420C28),
                topLeft = Offset(cx - bodyW * 0.07f, mouthY - bodyH * 0.04f),
                size = Size(bodyW * 0.14f, bodyH * 0.11f)
            )
        } else {
            drawArc(
                color = Color(0xFF4A0A2A),
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = true,
                topLeft = Offset(cx - bodyW * 0.13f, mouthY - bodyH * 0.06f),
                size = Size(bodyW * 0.26f, bodyH * 0.16f)
            )
            drawArc(
                color = Color(0xFFFF75A0),
                startAngle = 25f,
                sweepAngle = 130f,
                useCenter = true,
                topLeft = Offset(cx - bodyW * 0.08f, mouthY - bodyH * 0.01f),
                size = Size(bodyW * 0.16f, bodyH * 0.09f)
            )
        }

        // Equipped Glasses overlay
        if (glasses != null && !isDizzy) {
            val gColor = when (glasses) {
                CosmeticItem.SUNGLASSES -> Color(0xFF182026)
                CosmeticItem.STAR_SHADES -> Color(0xFFFFC400)
                CosmeticItem.NEON_VISOR -> Color(0xFF00E5FF)
                else -> Color(0xFF222222)
            }
            val lensW = bodyW * 0.30f
            val lensH = bodyH * 0.18f
            drawRoundRect(
                color = gColor,
                topLeft = Offset(cx - eyeOffsetX - lensW / 2f, eyeY - lensH / 2f),
                size = Size(lensW, lensH),
                cornerRadius = CornerRadius(lensH * 0.35f)
            )
            drawRoundRect(
                color = gColor,
                topLeft = Offset(cx + eyeOffsetX - lensW / 2f, eyeY - lensH / 2f),
                size = Size(lensW, lensH),
                cornerRadius = CornerRadius(lensH * 0.35f)
            )
            drawLine(
                color = gColor,
                start = Offset(cx - eyeOffsetX + lensW / 2f, eyeY),
                end = Offset(cx + eyeOffsetX - lensW / 2f, eyeY),
                strokeWidth = 4f
            )
        }

        // Equipped Hat overlay
        if (hat != null && !isDizzy) {
            val hatBaseY = bodyTop + bodyH * 0.04f
            when (hat) {
                CosmeticItem.CROWN -> {
                    val crownPath = Path().apply {
                        moveTo(cx - bodyW * 0.28f, hatBaseY)
                        lineTo(cx - bodyW * 0.34f, hatBaseY - bodyH * 0.24f)
                        lineTo(cx - bodyW * 0.12f, hatBaseY - bodyH * 0.12f)
                        lineTo(cx, hatBaseY - bodyH * 0.28f)
                        lineTo(cx + bodyW * 0.12f, hatBaseY - bodyH * 0.12f)
                        lineTo(cx + bodyW * 0.34f, hatBaseY - bodyH * 0.24f)
                        lineTo(cx + bodyW * 0.28f, hatBaseY)
                        close()
                    }
                    drawPath(crownPath, Color(0xFFFFD028))
                    drawPath(crownPath, Color(0xFFB56E00), style = Stroke(width = 3f))
                }
                CosmeticItem.BASEBALL_CAP -> {
                    drawArc(
                        color = Color(0xFFFF3B30),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(cx - bodyW * 0.36f, hatBaseY - bodyH * 0.22f),
                        size = Size(bodyW * 0.72f, bodyH * 0.34f)
                    )
                    drawRoundRect(
                        color = Color(0xFFD61F18),
                        topLeft = Offset(cx - bodyW * 0.22f, hatBaseY - bodyH * 0.06f),
                        size = Size(bodyW * 0.68f, bodyH * 0.08f),
                        cornerRadius = CornerRadius(8f)
                    )
                }
                CosmeticItem.WIZARD_HAT -> {
                    drawOval(
                        color = Color(0xFF3928B8),
                        topLeft = Offset(cx - bodyW * 0.48f, hatBaseY - bodyH * 0.06f),
                        size = Size(bodyW * 0.96f, bodyH * 0.12f)
                    )
                    val cone = Path().apply {
                        moveTo(cx - bodyW * 0.28f, hatBaseY)
                        lineTo(cx + bodyW * 0.06f, hatBaseY - bodyH * 0.36f)
                        lineTo(cx + bodyW * 0.28f, hatBaseY)
                        close()
                    }
                    drawPath(cone, Color(0xFF4F38E8))
                }
                CosmeticItem.COWBOY_HAT -> {
                    drawOval(
                        color = Color(0xFF8D4E20),
                        topLeft = Offset(cx - bodyW * 0.50f, hatBaseY - bodyH * 0.06f),
                        size = Size(bodyW, bodyH * 0.13f)
                    )
                    drawRoundRect(
                        color = Color(0xFFB86C32),
                        topLeft = Offset(cx - bodyW * 0.28f, hatBaseY - bodyH * 0.22f),
                        size = Size(bodyW * 0.56f, bodyH * 0.20f),
                        cornerRadius = CornerRadius(14f)
                    )
                }
                CosmeticItem.PARTY_HAT -> {
                    val cone = Path().apply {
                        moveTo(cx - bodyW * 0.24f, hatBaseY)
                        lineTo(cx, hatBaseY - bodyH * 0.34f)
                        lineTo(cx + bodyW * 0.24f, hatBaseY)
                        close()
                    }
                    drawPath(cone, Color(0xFFFF409A))
                    drawCircle(Color(0xFFFFE53B), radius = bodyW * 0.08f, center = Offset(cx, hatBaseY - bodyH * 0.35f))
                }
                CosmeticItem.GOLDEN_HALO -> {
                    drawOval(
                        color = Color(0xFFFFEA54),
                        topLeft = Offset(cx - bodyW * 0.34f, hatBaseY - bodyH * 0.22f),
                        size = Size(bodyW * 0.68f, bodyH * 0.12f),
                        style = Stroke(width = 6f)
                    )
                }
                else -> {}
            }
        }
    }
}

@Composable
fun CosmeticItemIllustration(item: CosmeticItem, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        when (item) {
            CosmeticItem.CROWN -> {
                val p = Path().apply {
                    moveTo(w * 0.18f, h * 0.72f)
                    lineTo(w * 0.12f, h * 0.30f)
                    lineTo(w * 0.34f, h * 0.50f)
                    lineTo(cx, h * 0.20f)
                    lineTo(w * 0.66f, h * 0.50f)
                    lineTo(w * 0.88f, h * 0.30f)
                    lineTo(w * 0.82f, h * 0.72f)
                    close()
                }
                drawPath(p, Color(0xFFFFD028))
                drawPath(p, Color(0xFFB56E00), style = Stroke(width = 4f))
                drawCircle(Color(0xFFFF3B6B), radius = w * 0.06f, center = Offset(cx, h * 0.56f))
            }
            CosmeticItem.BASEBALL_CAP -> {
                drawArc(Color(0xFFFF3B30), 180f, 180f, true, Offset(w * 0.16f, h * 0.28f), Size(w * 0.58f, h * 0.58f))
                drawRoundRect(Color(0xFFD61F18), Offset(w * 0.32f, h * 0.54f), Size(w * 0.56f, h * 0.14f), CornerRadius(12f))
            }
            CosmeticItem.WIZARD_HAT -> {
                drawOval(Color(0xFF2B1C9E), Offset(w * 0.10f, h * 0.62f), Size(w * 0.80f, h * 0.20f))
                val p = Path().apply {
                    moveTo(w * 0.26f, h * 0.68f)
                    lineTo(w * 0.58f, h * 0.14f)
                    lineTo(w * 0.74f, h * 0.68f)
                    close()
                }
                drawPath(p, Color(0xFF4F38E8))
                drawCircle(Color(0xFFFFE047), radius = w * 0.06f, center = Offset(w * 0.52f, h * 0.48f))
            }
            CosmeticItem.COWBOY_HAT -> {
                drawOval(Color(0xFF8C4A1C), Offset(w * 0.08f, h * 0.56f), Size(w * 0.84f, h * 0.24f))
                drawRoundRect(Color(0xFFC47A3A), Offset(w * 0.26f, h * 0.26f), Size(w * 0.48f, h * 0.36f), CornerRadius(18f))
            }
            CosmeticItem.PARTY_HAT -> {
                val p = Path().apply {
                    moveTo(w * 0.24f, h * 0.78f)
                    lineTo(cx, h * 0.18f)
                    lineTo(w * 0.76f, h * 0.78f)
                    close()
                }
                drawPath(p, Color(0xFFFF4FA3))
                drawCircle(Color(0xFFFFE53B), radius = w * 0.09f, center = Offset(cx, h * 0.18f))
            }
            CosmeticItem.GOLDEN_HALO -> {
                drawOval(
                    color = Color(0xFFFFE55C),
                    topLeft = Offset(w * 0.14f, h * 0.34f),
                    size = Size(w * 0.72f, h * 0.30f),
                    style = Stroke(width = 10f)
                )
            }
            CosmeticItem.SUNGLASSES, CosmeticItem.STAR_SHADES, CosmeticItem.NEON_VISOR -> {
                drawRoundRect(item.accentColor, Offset(w * 0.12f, h * 0.36f), Size(w * 0.32f, h * 0.28f), CornerRadius(14f))
                drawRoundRect(item.accentColor, Offset(w * 0.56f, h * 0.36f), Size(w * 0.32f, h * 0.28f), CornerRadius(14f))
                drawLine(item.accentColor, Offset(w * 0.44f, h * 0.46f), Offset(w * 0.56f, h * 0.46f), strokeWidth = 6f)
            }
            CosmeticItem.RAINBOW_TRAIL -> {
                val colors = listOf(Color(0xFFFF3B30), Color(0xFFFFCC00), Color(0xFF34C759), Color(0xFF00C7FF))
                colors.forEachIndexed { idx, col ->
                    val inset = idx * w * 0.07f
                    drawArc(
                        color = col,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(w * 0.12f + inset, h * 0.28f + inset),
                        size = Size(w * 0.76f - inset * 2f, h * 0.76f - inset * 2f),
                        style = Stroke(width = w * 0.07f, cap = StrokeCap.Round)
                    )
                }
            }
            CosmeticItem.STAR_TRAIL, CosmeticItem.SPARKLE_AURA -> {
                drawCircle(Color(0xFFFFE047), radius = w * 0.16f, center = Offset(w * 0.65f, h * 0.36f))
                drawCircle(Color(0xFF66E3FF), radius = w * 0.12f, center = Offset(w * 0.38f, h * 0.56f))
                drawCircle(Color(0xFFFFFFFF), radius = w * 0.08f, center = Offset(w * 0.22f, h * 0.70f))
            }
            CosmeticItem.FIRE_TRAIL -> {
                drawCircle(Color(0xFFFF5722), radius = w * 0.26f, center = Offset(cx, h * 0.58f))
                drawCircle(Color(0xFFFFC107), radius = w * 0.16f, center = Offset(cx, h * 0.62f))
                drawCircle(Color(0xFFFF9800), radius = w * 0.14f, center = Offset(cx, h * 0.36f))
            }
            CosmeticItem.CONFETTI_BURST, CosmeticItem.GALAXY_GLOW -> {
                drawCircle(item.accentColor, radius = w * 0.24f, center = Offset(cx, cy))
                drawCircle(Color.White.copy(alpha = 0.75f), radius = w * 0.11f, center = Offset(cx - w * 0.22f, cy - h * 0.18f))
                drawCircle(Color(0xFFFFE047), radius = w * 0.09f, center = Offset(cx + w * 0.24f, cy + h * 0.18f))
            }
        }
    }
}
