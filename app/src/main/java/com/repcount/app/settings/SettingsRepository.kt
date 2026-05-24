package com.repcount.app.settings

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.repcount.app.profile.GenderSelection
import com.repcount.app.profile.HeightValue
import com.repcount.app.profile.PersonalProfile
import com.repcount.app.profile.PersonalProfileRules
import com.repcount.app.profile.WeightValue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "repcount_settings")

class SettingsRepository(private val context: Context) {
    val onboardingComplete: Flow<Boolean> = context.settingsDataStore.data.map { preferences ->
        preferences[Keys.ONBOARDING_COMPLETE] ?: false
    }

    val personalProfile: Flow<PersonalProfile> = context.settingsDataStore.data.map { preferences ->
        PersonalProfile(
            gender = preferences[Keys.GENDER]?.let { value ->
                GenderSelection.entries.firstOrNull { it.name == value }
            },
            age = preferences[Keys.AGE]?.takeIf { it in PersonalProfileRules.ageRange },
            height = preferences[Keys.HEIGHT_INCHES]
                ?.takeIf { it in PersonalProfileRules.heightInchesRange }
                ?.let(::HeightValue),
            weight = preferences[Keys.WEIGHT_POUNDS]
                ?.takeIf { it in PersonalProfileRules.weightPoundsRange }
                ?.let(::WeightValue),
        )
    }

    suspend fun setOnboardingComplete(complete: Boolean) {
        context.settingsDataStore.edit { preferences ->
            preferences[Keys.ONBOARDING_COMPLETE] = complete
        }
    }

    suspend fun savePersonalProfile(profile: PersonalProfile) {
        context.settingsDataStore.edit { preferences ->
            profile.gender?.let { preferences[Keys.GENDER] = it.name } ?: preferences.remove(Keys.GENDER)
            profile.age?.let { preferences[Keys.AGE] = it } ?: preferences.remove(Keys.AGE)
            profile.height?.let { preferences[Keys.HEIGHT_INCHES] = it.totalInches } ?: preferences.remove(Keys.HEIGHT_INCHES)
            profile.weight?.let { preferences[Keys.WEIGHT_POUNDS] = it.pounds } ?: preferences.remove(Keys.WEIGHT_POUNDS)
        }
    }

    private object Keys {
        val ONBOARDING_COMPLETE = booleanPreferencesKey("onboarding_complete")
        val GENDER = stringPreferencesKey("profile_gender")
        val AGE = intPreferencesKey("profile_age")
        val HEIGHT_INCHES = intPreferencesKey("profile_height_inches")
        val WEIGHT_POUNDS = intPreferencesKey("profile_weight_pounds")
    }
}
