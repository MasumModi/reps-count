package com.repcount.app.data.settings

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.repcount.app.domain.profile.GenderSelection
import com.repcount.app.domain.profile.HeightValue
import com.repcount.app.domain.profile.PersonalProfile
import com.repcount.app.domain.profile.PersonalProfileRules
import com.repcount.app.domain.profile.WeightValue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "repcount_settings")

class SettingsRepository(private val context: Context) {
    val firstRunComplete: Flow<Boolean> = context.settingsDataStore.data.map { preferences ->
        preferences[Keys.FIRST_RUN_COMPLETE] ?: false
    }

    val personalProfile: Flow<PersonalProfile> = context.settingsDataStore.data.map { preferences ->
        PersonalProfile(
            gender = preferences[Keys.GENDER]?.let { value ->
                GenderSelection.entries.firstOrNull { it.name == value }
            },
            age = preferences[Keys.AGE]?.takeIf { it in PersonalProfileRules.ageRange },
            height = readHeightCentimeters(preferences)?.let(::HeightValue),
            weight = readWeightGrams(preferences)?.let(::WeightValue),
        )
    }

    suspend fun setFirstRunComplete(complete: Boolean) {
        context.settingsDataStore.edit { preferences ->
            preferences[Keys.FIRST_RUN_COMPLETE] = complete
        }
    }

    suspend fun savePersonalProfile(profile: PersonalProfile) {
        context.settingsDataStore.edit { preferences ->
            profile.gender?.let { preferences[Keys.GENDER] = it.name } ?: preferences.remove(Keys.GENDER)
            profile.age?.let { preferences[Keys.AGE] = it } ?: preferences.remove(Keys.AGE)
            profile.height?.let { preferences[Keys.HEIGHT_CENTIMETERS] = it.centimeters } ?: preferences.remove(Keys.HEIGHT_CENTIMETERS)
            profile.weight?.let { preferences[Keys.WEIGHT_GRAMS] = it.grams } ?: preferences.remove(Keys.WEIGHT_GRAMS)
            preferences.remove(Keys.HEIGHT_INCHES)
            preferences.remove(Keys.WEIGHT_POUNDS)
        }
    }

    private fun readHeightCentimeters(preferences: Preferences): Int? {
        return preferences[Keys.HEIGHT_CENTIMETERS]
            ?.takeIf { it in PersonalProfileRules.heightCentimetersRange }
            ?: preferences[Keys.HEIGHT_INCHES]
                ?.takeIf { it in PersonalProfileRules.heightInchesRange }
                ?.let { PersonalProfileRules.normalizeHeightInches(it).centimeters }
    }

    private fun readWeightGrams(preferences: Preferences): Int? {
        return preferences[Keys.WEIGHT_GRAMS]
            ?.takeIf { it in PersonalProfileRules.weightGramsRange }
            ?: preferences[Keys.WEIGHT_POUNDS]
                ?.takeIf { it in PersonalProfileRules.weightPoundsRange }
                ?.let { PersonalProfileRules.normalizeWeightPounds(it).grams }
    }

    private object Keys {
        // Keep the original key so existing completed installs do not re-enter first-run setup.
        val FIRST_RUN_COMPLETE = booleanPreferencesKey("onboarding_complete")
        val GENDER = stringPreferencesKey("profile_gender")
        val AGE = intPreferencesKey("profile_age")
        val HEIGHT_CENTIMETERS = intPreferencesKey("profile_height_centimeters")
        val HEIGHT_INCHES = intPreferencesKey("profile_height_inches")
        val WEIGHT_GRAMS = intPreferencesKey("profile_weight_grams")
        val WEIGHT_POUNDS = intPreferencesKey("profile_weight_pounds")
    }
}
