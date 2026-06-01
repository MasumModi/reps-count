package com.repcount.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.repcount.app.R
import com.repcount.app.domain.profile.PersonalProfile
import com.repcount.app.ui.components.CheckIcon
import com.repcount.app.ui.components.TechnicalGrid
import com.repcount.app.ui.components.TopHudBar
import com.repcount.app.ui.design.RepColors

@Composable
fun PersonalSetupScreen(
    initialProfile: PersonalProfile = PersonalProfile(),
    onBackToOnboarding: () -> Unit,
    onComplete: (PersonalProfile) -> Unit,
) {
    val state = rememberPersonalSetupState(initialProfile)

    fun goBack() {
        if (!state.moveBack()) {
            onBackToOnboarding()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RepColors.Background),
    ) {
        TechnicalGrid()
        Column(Modifier.fillMaxSize()) {
            TopHudBar(
                title = stringResource(R.string.setup_step_title, state.step.number),
                onBack = ::goBack,
                trailingIcon = CheckIcon,
            )
            when (state.step) {
                PersonalSetupStep.Gender -> GenderSetupStep(
                    selected = state.gender,
                    onSelected = { state.gender = it },
                    onNext = { state.moveNext() },
                    onSkip = {
                        state.gender = null
                        state.moveNext()
                    },
                )
                PersonalSetupStep.Age -> AgeSetupStep(
                    age = state.ageValue,
                    onAgeChange = state::updateAge,
                    onNext = state::confirmAge,
                    onSkip = state::skipAge,
                )
                PersonalSetupStep.Height -> HeightSetupStep(
                    height = state.normalizedHeight,
                    unit = state.heightUnit,
                    onUnitChange = { state.heightUnit = it },
                    onHeightChange = state::updateHeight,
                    onNext = state::confirmHeight,
                    onSkip = state::skipHeight,
                )
                PersonalSetupStep.Weight -> WeightSetupStep(
                    weight = state.normalizedWeight,
                    unit = state.weightUnit,
                    onUnitChange = { state.weightUnit = it },
                    onWeightChange = state::updateWeight,
                    onNext = state::confirmWeight,
                    onSkip = state::skipWeight,
                )
                PersonalSetupStep.Confirmation -> ConfirmationSetupStep(
                    profile = state.currentProfile,
                    heightUnit = state.heightUnit,
                    weightUnit = state.weightUnit,
                    onEdit = state::editFromStart,
                    onStart = { onComplete(state.currentProfile) },
                )
            }
        }
    }
}
