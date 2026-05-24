package com.repcount.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.repcount.app.ui.components.ForwardIcon
import com.repcount.app.ui.components.FireIcon
import com.repcount.app.ui.components.GymBackdrop
import com.repcount.app.ui.components.Label
import com.repcount.app.ui.components.PrimaryActionButton
import com.repcount.app.ui.components.StatusPill
import com.repcount.app.ui.components.TechnicalGrid
import com.repcount.app.ui.components.TopHudBar
import com.repcount.app.ui.design.RepColors
import com.repcount.app.ui.design.RepSpacing
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(onComplete: () -> Unit) {
    val pages = listOf(
        OnboardingPage(
            title = "Count Every Rep.\nPerfect Every Set.",
            body = "AI-powered tracking that lets you focus on form and breathing.",
            status = "Vision Ready",
        ),
        OnboardingPage(
            title = "Position Your Phone",
            body = "Place the front camera 5-8 feet away with your full body visible.",
            status = "Full Body Frame",
        ),
        OnboardingPage(
            title = "Train With Precision",
            body = "RepCount reads squat depth, counts clean reps, and gives cues without saving video.",
            status = "On-Device AI",
        ),
    )
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val currentPage = pagerState.currentPage
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        GymBackdrop(alpha = 0.74f)
        TechnicalGrid()
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.35f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.92f),
                        ),
                    ),
                ),
        )
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            TopHudBar(title = "RepCount", trailingIcon = FireIcon)
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) { pageIndex ->
                val page = pages[pageIndex]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = RepSpacing.Gutter),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        OnboardingAthleteSilhouette(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = 14.dp, bottom = 10.dp),
                            crouched = pageIndex != 0,
                        )
                        if (pageIndex == 1) {
                            PositionFrame(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .height(156.dp),
                            )
                        }
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 218.dp)
                            .padding(top = 12.dp, bottom = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        StatusPill(text = page.status, accent = true)
                        Spacer(Modifier.height(18.dp))
                        Text(
                            page.title,
                            color = RepColors.OnSurface,
                            style = MaterialTheme.typography.displayLarge,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            page.body,
                            color = RepColors.OnVariant,
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 18.sp, lineHeight = 26.sp),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(0.86f),
                        )
                    }
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(RepSpacing.Gutter),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    pages.indices.forEach { index ->
                        Box(
                            modifier = Modifier
                                .size(if (index == currentPage) 10.dp else 8.dp)
                                .background(if (index == currentPage) RepColors.Volt else RepColors.SurfaceHigh, CircleShape),
                        )
                    }
                }
                Spacer(Modifier.height(24.dp))
                PrimaryActionButton(
                    text = if (currentPage == pages.lastIndex) "Get Started" else "Next",
                    icon = ForwardIcon,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        if (currentPage == pages.lastIndex) {
                            onComplete()
                        } else {
                            scope.launch { pagerState.animateScrollToPage(currentPage + 1) }
                        }
                    },
                )
            }
        }
    }
}

private data class OnboardingPage(
    val title: String,
    val body: String,
    val status: String,
)

@Composable
private fun PositionFrame(modifier: Modifier) {
    Canvas(modifier = modifier) {
        val inset = 18.dp.toPx()
        val corner = 42.dp.toPx()
        val stroke = 3.dp.toPx()
        val left = inset
        val right = size.width - inset
        val top = inset
        val bottom = size.height - inset

        drawLine(RepColors.Volt, Offset(left, top), Offset(left + corner, top), stroke)
        drawLine(RepColors.Volt, Offset(left, top), Offset(left, top + corner), stroke)
        drawLine(RepColors.Volt, Offset(right, top), Offset(right - corner, top), stroke)
        drawLine(RepColors.Volt, Offset(right, top), Offset(right, top + corner), stroke)
        drawLine(RepColors.Volt, Offset(left, bottom), Offset(left + corner, bottom), stroke)
        drawLine(RepColors.Volt, Offset(left, bottom), Offset(left, bottom - corner), stroke)
        drawLine(RepColors.Volt, Offset(right, bottom), Offset(right - corner, bottom), stroke)
        drawLine(RepColors.Volt, Offset(right, bottom), Offset(right, bottom - corner), stroke)
    }
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            androidx.compose.material3.Icon(Icons.Outlined.CenterFocusStrong, contentDescription = null, tint = RepColors.Volt)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Position your phone", color = RepColors.OnSurface, style = MaterialTheme.typography.titleMedium)
                Label("Keep full body in frame")
            }
        }
    }
}

@Composable
private fun OnboardingAthleteSilhouette(
    modifier: Modifier,
    crouched: Boolean,
) {
    Canvas(modifier = modifier) {
        val centerX = size.width / 2f
        val scale = minOf(size.width / 430f, size.height / 620f).coerceAtMost(1.08f)
        val baseY = size.height * 0.46f
        val head = Offset(centerX, baseY - 180f * scale)
        val neck = Offset(centerX, baseY - 142f * scale)
        val leftShoulder = Offset(centerX - 82f * scale, baseY - 112f * scale)
        val rightShoulder = Offset(centerX + 82f * scale, baseY - 112f * scale)
        val pelvis = Offset(centerX, baseY + if (crouched) 26f * scale else 0f)
        val kneeSpread = if (crouched) 124f * scale else 72f * scale
        val leftKnee = Offset(centerX - kneeSpread, baseY + if (crouched) 142f * scale else 142f * scale)
        val rightKnee = Offset(centerX + kneeSpread, baseY + if (crouched) 142f * scale else 142f * scale)
        val leftAnkle = Offset(centerX - 92f * scale, baseY + 258f * scale)
        val rightAnkle = Offset(centerX + 92f * scale, baseY + 258f * scale)

        drawCircle(RepColors.OnSurface.copy(alpha = 0.10f), radius = 115f * scale, center = Offset(centerX, baseY - 42f * scale))
        drawCircle(RepColors.OnSurface.copy(alpha = 0.13f), radius = 42f * scale, center = head)

        listOf(
            neck to pelvis,
            leftShoulder to rightShoulder,
            leftShoulder to pelvis,
            rightShoulder to pelvis,
            pelvis to leftKnee,
            pelvis to rightKnee,
            leftKnee to leftAnkle,
            rightKnee to rightAnkle,
        ).forEach { (start, end) ->
            drawLine(RepColors.OnSurface.copy(alpha = 0.12f), start, end, strokeWidth = 30f * scale, cap = StrokeCap.Round)
            drawLine(RepColors.Cyan.copy(alpha = 0.72f), start, end, strokeWidth = 4f * scale, cap = StrokeCap.Round)
        }

        listOf(head, neck, leftShoulder, rightShoulder, pelvis, leftKnee, rightKnee, leftAnkle, rightAnkle).forEach {
            drawCircle(RepColors.Volt.copy(alpha = 0.82f), radius = 8f * scale, center = it)
        }

        drawArc(
            RepColors.Volt.copy(alpha = 0.42f),
            startAngle = 194f,
            sweepAngle = 152f,
            useCenter = false,
            style = Stroke(width = 3f, cap = StrokeCap.Round),
            topLeft = Offset(centerX - 150f * scale, baseY - 232f * scale),
            size = androidx.compose.ui.geometry.Size(300f * scale, 300f * scale),
        )
    }
}
