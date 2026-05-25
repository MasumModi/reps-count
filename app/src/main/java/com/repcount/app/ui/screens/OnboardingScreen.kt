package com.repcount.app.ui.screens

import com.repcount.app.ui.design.RepDimens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.repcount.app.R
import com.repcount.app.ui.components.ForwardIcon
import com.repcount.app.ui.components.PrimaryActionButton
import com.repcount.app.ui.components.StatusPill
import com.repcount.app.ui.components.TechnicalGrid
import com.repcount.app.ui.design.RepColors
import com.repcount.app.ui.design.RepSpacing
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(onComplete: () -> Unit) {
    val pages = listOf(
        OnboardingPage(
            title = stringResource(R.string.onboarding_title_count),
            body = stringResource(R.string.onboarding_body_count),
            status = stringResource(R.string.onboarding_status_vision_ready),
        ),
        OnboardingPage(
            title = stringResource(R.string.onboarding_title_position),
            body = stringResource(R.string.onboarding_body_position),
            status = stringResource(R.string.onboarding_status_full_body_frame),
        ),
        OnboardingPage(
            title = stringResource(R.string.onboarding_title_precision),
            body = stringResource(R.string.onboarding_body_precision),
            status = stringResource(R.string.onboarding_status_on_device_ai),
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
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            modifier = Modifier.fillMaxSize(),
        ) { pageIndex ->
            OnboardingPageContent(page = pages[pageIndex], pageIndex = pageIndex)
        }
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Spacer(Modifier.weight(1f))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(RepSpacing.Gutter),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                StatusPill(text = pages[currentPage].status, accent = true)
                Spacer(Modifier.height(RepDimens.Dp24))
                Row(horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp10)) {
                    pages.indices.forEach { index ->
                        Box(
                            modifier = Modifier
                                .size(if (index == currentPage) RepDimens.Dp10 else RepDimens.Dp8)
                                .background(if (index == currentPage) RepColors.Volt else RepColors.SurfaceHigh, CircleShape),
                        )
                    }
                }
                Spacer(Modifier.height(RepDimens.Dp24))
                PrimaryActionButton(
                    text = if (currentPage == pages.lastIndex) {
                        stringResource(R.string.action_get_started)
                    } else {
                        stringResource(R.string.action_next)
                    },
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

@Composable
private fun OnboardingPageContent(
    page: OnboardingPage,
    pageIndex: Int,
) {
    Box(Modifier.fillMaxSize()) {
        OnboardingImageBackground(resourceId = onboardingImageResource(pageIndex))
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
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = RepSpacing.Gutter)
                .padding(top = RepDimens.Dp96, bottom = RepDimens.Dp208),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom,
        ) {
            Text(
                page.title,
                color = RepColors.OnSurface,
                style = MaterialTheme.typography.displayLarge,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(RepDimens.Dp12))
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

private fun onboardingImageResource(pageIndex: Int): Int {
    return when (pageIndex) {
        0 -> R.drawable.onboarding_welcome_athlete
        1 -> R.drawable.onboarding_phone_setup
        else -> R.drawable.onboarding_pose_tracking
    }
}

@Composable
private fun OnboardingImageBackground(resourceId: Int) {
    Image(
        painter = painterResource(resourceId),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
    )
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.34f)),
    )
}

private data class OnboardingPage(
    val title: String,
    val body: String,
    val status: String,
)
