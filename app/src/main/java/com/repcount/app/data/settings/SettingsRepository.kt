package com.repcount.app.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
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

class SettingsRepository(
    private val dataStore: DataStore<Preferences>,
) {
    constructor(context: Context) : this(context.settingsDataStore)

    val firstRunComplete: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[SettingsPreferenceKeys.FIRST_RUN_COMPLETE] ?: false
    }

    val personalProfile: Flow<PersonalProfile> = dataStore.data.map { preferences ->
        PersonalProfile(
            gender = preferences[SettingsPreferenceKeys.GENDER]?.let { value ->
                GenderSelection.entries.firstOrNull { it.name == value }
            },
            age = preferences[SettingsPreferenceKeys.AGE]?.takeIf { it in PersonalProfileRules.ageRange },
            height = readHeightCentimeters(preferences)?.let(::HeightValue),
            weight = readWeightGrams(preferences)?.let(::WeightValue),
        )
    }

    suspend fun setFirstRunComplete(complete: Boolean) {
        dataStore.edit { preferences ->
            preferences[SettingsPreferenceKeys.FIRST_RUN_COMPLETE] = complete
        }
    }

    suspend fun savePersonalProfile(profile: PersonalProfile) {
        dataStore.edit { preferences ->
            profile.gender?.let { preferences[SettingsPreferenceKeys.GENDER] = it.name } ?: preferences.remove(SettingsPreferenceKeys.GENDER)
            profile.age?.let { preferences[SettingsPreferenceKeys.AGE] = it } ?: preferences.remove(SettingsPreferenceKeys.AGE)
            profile.height?.let { preferences[SettingsPreferenceKeys.HEIGHT_CENTIMETERS] = it.centimeters } ?: preferences.remove(SettingsPreferenceKeys.HEIGHT_CENTIMETERS)
            profile.weight?.let { preferences[SettingsPreferenceKeys.WEIGHT_GRAMS] = it.grams } ?: preferences.remove(SettingsPreferenceKeys.WEIGHT_GRAMS)
            preferences.remove(SettingsPreferenceKeys.HEIGHT_INCHES)
            preferences.remove(SettingsPreferenceKeys.WEIGHT_POUNDS)
        }
    }

    suspend fun clearPersonalProfile() {
        dataStore.edit { preferences ->
            preferences.remove(SettingsPreferenceKeys.GENDER)
            preferences.remove(SettingsPreferenceKeys.AGE)
            preferences.remove(SettingsPreferenceKeys.HEIGHT_CENTIMETERS)
            preferences.remove(SettingsPreferenceKeys.HEIGHT_INCHES)
            preferences.remove(SettingsPreferenceKeys.WEIGHT_GRAMS)
            preferences.remove(SettingsPreferenceKeys.WEIGHT_POUNDS)
        }
    }

    private fun readHeightCentimeters(preferences: Preferences): Int? {
        return preferences[SettingsPreferenceKeys.HEIGHT_CENTIMETERS]
            ?.takeIf { it in PersonalProfileRules.heightCentimetersRange }
            ?: preferences[SettingsPreferenceKeys.HEIGHT_INCHES]
                ?.takeIf { it in PersonalProfileRules.heightInchesRange }
                ?.let { PersonalProfileRules.normalizeHeightInches(it).centimeters }
    }

    private fun readWeightGrams(preferences: Preferences): Int? {
        return preferences[SettingsPreferenceKeys.WEIGHT_GRAMS]
            ?.takeIf { it in PersonalProfileRules.weightGramsRange }
            ?: preferences[SettingsPreferenceKeys.WEIGHT_POUNDS]
                ?.takeIf { it in PersonalProfileRules.weightPoundsRange }
                ?.let { PersonalProfileRules.normalizeWeightPounds(it).grams }
    }
}

internal object SettingsPreferenceKeys {
    // Keep the original key so existing completed installs do not re-enter first-run setup.
    val FIRST_RUN_COMPLETE = booleanPreferencesKey("onboarding_complete")
    val GENDER = stringPreferencesKey("profile_gender")
    val AGE = intPreferencesKey("profile_age")
    val HEIGHT_CENTIMETERS = intPreferencesKey("profile_height_centimeters")
    val HEIGHT_INCHES = intPreferencesKey("profile_height_inches")
    val WEIGHT_GRAMS = intPreferencesKey("profile_weight_grams")
    val WEIGHT_POUNDS = intPreferencesKey("profile_weight_pounds")
}
