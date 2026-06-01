package com.repcount.app.data.settings

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import com.repcount.app.domain.profile.GenderSelection
import com.repcount.app.domain.profile.PersonalProfile
import com.repcount.app.domain.profile.PersonalProfileRules
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SettingsRepositoryTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun readsLegacyProfileUnitsAndFirstRunState() = runTest {
        val dataStore = PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = { temporaryFolder.root.resolve("legacy-profile.preferences_pb") },
        )
        dataStore.edit { preferences ->
            preferences[SettingsPreferenceKeys.FIRST_RUN_COMPLETE] = true
            preferences[SettingsPreferenceKeys.GENDER] = GenderSelection.Female.name
            preferences[SettingsPreferenceKeys.AGE] = 32
            preferences[SettingsPreferenceKeys.HEIGHT_INCHES] = 70
            preferences[SettingsPreferenceKeys.WEIGHT_POUNDS] = 180
        }
        val repository = SettingsRepository(dataStore)

        val profile = repository.personalProfile.first()

        assertEquals(true, repository.firstRunComplete.first())
        assertEquals(GenderSelection.Female, profile.gender)
        assertEquals(32, profile.age)
        assertEquals(PersonalProfileRules.normalizeHeightInches(70), profile.height)
        assertEquals(PersonalProfileRules.normalizeWeightPounds(180), profile.weight)
    }

    @Test
    fun savingProfileUsesCurrentMetricKeysAndClearsLegacyUnits() = runTest {
        val dataStore = PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = { temporaryFolder.root.resolve("current-profile.preferences_pb") },
        )
        dataStore.edit { preferences ->
            preferences[SettingsPreferenceKeys.HEIGHT_INCHES] = 70
            preferences[SettingsPreferenceKeys.WEIGHT_POUNDS] = 180
        }
        val repository = SettingsRepository(dataStore)

        repository.savePersonalProfile(
            PersonalProfile(
                gender = GenderSelection.Male,
                age = 35,
                height = PersonalProfileRules.normalizeHeightCentimeters(181),
                weight = PersonalProfileRules.normalizeWeightKilograms(82),
            ),
        )
        val preferences = dataStore.data.first()

        assertEquals(GenderSelection.Male.name, preferences[SettingsPreferenceKeys.GENDER])
        assertEquals(35, preferences[SettingsPreferenceKeys.AGE])
        assertEquals(181, preferences[SettingsPreferenceKeys.HEIGHT_CENTIMETERS])
        assertEquals(82_000, preferences[SettingsPreferenceKeys.WEIGHT_GRAMS])
        assertNull(preferences[SettingsPreferenceKeys.HEIGHT_INCHES])
        assertNull(preferences[SettingsPreferenceKeys.WEIGHT_POUNDS])
    }

    @Test
    fun clearingProfileRemovesCurrentAndLegacyProfileKeysButPreservesFirstRun() = runTest {
        val dataStore = PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = { temporaryFolder.root.resolve("clear-profile.preferences_pb") },
        )
        dataStore.edit { preferences ->
            preferences[SettingsPreferenceKeys.FIRST_RUN_COMPLETE] = true
            preferences[SettingsPreferenceKeys.GENDER] = GenderSelection.NonBinary.name
            preferences[SettingsPreferenceKeys.AGE] = 28
            preferences[SettingsPreferenceKeys.HEIGHT_CENTIMETERS] = 172
            preferences[SettingsPreferenceKeys.HEIGHT_INCHES] = 68
            preferences[SettingsPreferenceKeys.WEIGHT_GRAMS] = 70_000
            preferences[SettingsPreferenceKeys.WEIGHT_POUNDS] = 155
        }
        val repository = SettingsRepository(dataStore)

        repository.clearPersonalProfile()
        val preferences = dataStore.data.first()

        assertEquals(true, repository.firstRunComplete.first())
        assertEquals(PersonalProfile(), repository.personalProfile.first())
        assertNull(preferences[SettingsPreferenceKeys.GENDER])
        assertNull(preferences[SettingsPreferenceKeys.AGE])
        assertNull(preferences[SettingsPreferenceKeys.HEIGHT_CENTIMETERS])
        assertNull(preferences[SettingsPreferenceKeys.HEIGHT_INCHES])
        assertNull(preferences[SettingsPreferenceKeys.WEIGHT_GRAMS])
        assertNull(preferences[SettingsPreferenceKeys.WEIGHT_POUNDS])
    }
}
