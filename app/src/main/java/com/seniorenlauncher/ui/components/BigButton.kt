package com.seniorenlauncher.ui.components

import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import android.graphics.drawable.Drawable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.vector.ImageVector
import coil.compose.rememberAsyncImagePainter

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BigButton(
    emoji: String? = null,
    icon: Drawable? = null,
    vectorIcon: ImageVector? = null,
    iconRes: Int? = null,
    label: String, 
    color: Color, 
    onClick: () -> Unit,
    modifier: Modifier = Modifier, 
    onLongClick: (() -> Unit)? = null,
    badge: Int? = null, 
    small: Boolean = false,
    weatherText: String? = null,
    heightOverride: androidx.compose.ui.unit.Dp? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 500f),
        label = "scale"
    )
    
    val buttonHeight = heightOverride ?: if (small) 120.dp else 168.dp
    val tight = small || buttonHeight < 140.dp
    val cornerRadius = com.seniorenlauncher.ui.theme.LocalButtonCorner.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(buttonHeight)
            .scale(scale)
            .shadow(
                elevation = if (pressed) 2.dp else 8.dp,
                shape = RoundedCornerShape(cornerRadius),
                ambientColor = color.copy(alpha = 0.3f),
                spotColor = color
            )
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        color.copy(alpha = 0.85f),
                        color.copy(alpha = 0.95f)
                    )
                )
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.15f),
                shape = RoundedCornerShape(cornerRadius)
            )
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            ),
        contentAlignment = Alignment.Center
    ) {
        // High-end glass shine effect
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.12f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(0f, 0f),
                        radius = 400f
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = if (tight) 6.dp else 16.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (vectorIcon != null) {
                    Icon(
                        imageVector = vectorIcon,
                        contentDescription = null,
                        modifier = Modifier.size(if (tight) 44.dp else 60.dp),
                        tint = Color.White
                    )
                } else if (iconRes != null) {
                    Icon(
                        painter = androidx.compose.ui.res.painterResource(iconRes),
                        contentDescription = null,
                        modifier = Modifier.size(if (tight) 44.dp else 60.dp),
                        tint = Color.White
                    )
                } else if (icon != null) {
                    Image(
                        painter = rememberAsyncImagePainter(icon),
                        contentDescription = null,
                        modifier = Modifier.size(if (tight) 44.dp else 60.dp),
                        contentScale = ContentScale.Fit
                    )
                } else if (emoji != null) {
                    Text(
                        emoji, 
                        fontSize = if (tight) 40.sp else 56.sp,
                        style = androidx.compose.ui.text.TextStyle(
                            shadow = androidx.compose.ui.graphics.Shadow(
                                color = Color.Black.copy(alpha = 0.25f),
                                offset = androidx.compose.ui.geometry.Offset(2f, 4f),
                                blurRadius = 12f
                            )
                        )
                    )
                }
                
                if (weatherText != null) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = 10.dp, y = 10.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = Color.Black.copy(alpha = 0.5f),
                        border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.2f))
                    ) {
                        Text(
                            weatherText, 
                            color = Color.White, 
                            fontSize = 15.sp, 
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            
            Spacer(Modifier.height(if (tight) 6.dp else 14.dp))
            
            // Verklein het lettertype tot het label past (grote tekstgrootte / langere vertalingen)
            var labelSize by remember(label) { mutableStateOf(if (tight) 15f else 19f) }
            Text(
                label.uppercase(), 
                fontSize = labelSize.sp, 
                fontWeight = FontWeight.Black,
                color = Color.White, 
                textAlign = TextAlign.Center, 
                maxLines = 1,
                softWrap = false,
                letterSpacing = 0.6.sp,
                overflow = TextOverflow.Clip,
                onTextLayout = { if (it.hasVisualOverflow && labelSize > 8f) labelSize -= 0.5f }
            )
        }
        
        if (badge != null && badge > 0) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp)
                    .size(34.dp),
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 8.dp,
                border = BorderStroke(2.dp, color.copy(alpha = 0.2f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        badge.toString(), 
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black, 
                        color = color
                    )
                }
            }
        }
    }
}

/**
 * "Go to the home screen", provided by AppNavigation. The header's back button uses it so it always
 * leads straight home, however deep the senior is (Android's own back gesture still goes one step back).
 */
val LocalGoHome = androidx.compose.runtime.staticCompositionLocalOf<(() -> Unit)?> { null }

/**
 * "New …" button used as the first row of a list (contacts, messages, alarms, notes, calendar, medicines):
 * one line, 50 high, it scrolls away with the list instead of floating over it.
 */
@Composable
fun ListAddButton(
    label: String,
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector = androidx.compose.material.icons.Icons.Default.Add,
    color: Color = androidx.compose.material3.MaterialTheme.colorScheme.secondary,
    contentColor: Color = androidx.compose.material3.MaterialTheme.colorScheme.onSecondary
) {
    androidx.compose.material3.Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(50.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
        shape = RoundedCornerShape(40.dp),
        colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = color, contentColor = contentColor)
    ) {
        androidx.compose.material3.Icon(icon, null, modifier = Modifier.size(26.dp))
        Spacer(Modifier.width(10.dp))
        Text(label, fontSize = 18.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun ScreenHeader(
    title: String,
    onBack: () -> Unit,
    compact: Boolean = true,
    /** True inside a sub-level of the screen (a photo folder, a chat…): the arrow goes one level up, not Home. */
    inner: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val goHome = LocalGoHome.current
    // The status bar is hidden; drop the back button just below a camera hole on the left or in the middle.
    val cutout = rememberTopCutout()
    val topPad = if (cutout.left > 0.dp || cutout.center > 0.dp) cutout.height else 8.dp
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = if (compact) 4.dp else 16.dp, top = topPad),
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = if (compact) 52.dp else 72.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = { if (inner) onBack() else (goHome ?: onBack)() },
                modifier = if (compact) Modifier.size(width = 64.dp, height = 48.dp) else Modifier.size(64.dp),
                shape = RoundedCornerShape(if (compact) 20.dp else 28.dp),
                color = Color(0xFF1E293B), // Slate 800
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    androidx.compose.material3.Icon(
                        androidx.compose.material.icons.Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = com.seniorenlauncher.util.i18n(com.seniorenlauncher.R.string.terug),
                        modifier = Modifier.size(if (compact) 34.dp else 44.dp),
                        tint = Color.White
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            // One line: a long title shrinks instead of wrapping onto 3 lines.
            AutoSizeText(
                title,
                maxSize = 26.sp,
                minSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
            actions()
        }
    }
}

/** Text on one line that shrinks (down to [minSize]) until it fits, instead of wrapping letter by letter. */
@Composable
fun AutoSizeText(
    text: String,
    maxSize: TextUnit,
    modifier: Modifier = Modifier,
    minSize: TextUnit = 10.sp,
    fontWeight: FontWeight? = null,
    color: Color = Color.Unspecified,
    textAlign: TextAlign? = null
) {
    var size by remember(text, maxSize) { mutableStateOf(maxSize) }
    var ready by remember(text, maxSize) { mutableStateOf(false) }
    Text(
        text,
        modifier = modifier.drawWithContent { if (ready) drawContent() },
        fontSize = size,
        fontWeight = fontWeight,
        color = color,
        textAlign = textAlign,
        // softWrap stays on: text that does not fit then needs a 2nd line, which maxLines = 1 cuts off,
        // and that shows as hasVisualOverflow. (With softWrap = false the overflow was never reported.)
        maxLines = 1,
        overflow = TextOverflow.Clip,
        onTextLayout = { r ->
            if (r.hasVisualOverflow && size.value > minSize.value) {
                size = maxOf(size.value * 0.9f, minSize.value).sp
            } else ready = true
        }
    )
}
