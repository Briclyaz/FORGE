package com.example.forge.domain.i18n

import com.example.forge.data.local.SeedCatalog
import com.example.forge.domain.math.PlanGenerationInput
import com.example.forge.domain.math.PlanGeneratorEngine
import com.example.forge.domain.math.RtsRpeEngine
import com.example.forge.domain.model.AccentOption
import com.example.forge.domain.model.EquipmentType
import com.example.forge.domain.model.ExperienceLevel
import com.example.forge.domain.model.Gender
import com.example.forge.domain.model.GymEquipmentAccess
import com.example.forge.domain.model.IntensityMetric
import com.example.forge.domain.model.MuscleGroup
import com.example.forge.domain.model.ProgressionType
import com.example.forge.domain.model.SetType
import com.example.forge.domain.model.SplitType
import com.example.forge.domain.model.ThemeMode
import com.example.forge.domain.model.TrainingGoal
import com.example.forge.domain.model.WeightMode
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalizationCompletenessTest {

    @Test
    fun allLanguagesCoverEnumsRpeAndBuiltInSeedCatalog() {
        val exercises = SeedCatalog.defaultExercises()
        val programsBundle = SeedCatalog.defaultPrograms()
        val gymProfiles = SeedCatalog.defaultGymProfiles()

        for (lang in AppLanguage.entries) {
            val s = StringsRegistry.get(lang)

            MuscleGroup.entries.forEach { assertTrue("Muscle $it blank for $lang", s.enums.muscleGroup(it).isNotBlank()) }
            EquipmentType.entries.forEach { assertTrue("Equipment $it blank for $lang", s.enums.equipmentType(it).isNotBlank()) }
            WeightMode.entries.forEach { assertTrue("WeightMode $it blank for $lang", s.enums.weightMode(it).isNotBlank()) }
            SetType.entries.forEach { assertTrue("SetType $it blank for $lang", s.enums.setType(it).isNotBlank()) }
            ProgressionType.entries.forEach { assertTrue("Progression $it blank for $lang", s.enums.progressionType(it).isNotBlank()) }
            SplitType.entries.forEach { assertTrue("Split $it blank for $lang", s.enums.splitType(it).isNotBlank()) }
            Gender.entries.forEach { assertTrue("Gender $it blank for $lang", s.enums.gender(it).isNotBlank()) }
            IntensityMetric.entries.forEach { assertTrue("Metric $it blank for $lang", s.enums.intensityMetric(it).isNotBlank()) }
            ThemeMode.entries.forEach { assertTrue("Theme $it blank for $lang", s.enums.themeMode(it).isNotBlank()) }
            AccentOption.entries.forEach { assertTrue("Accent $it blank for $lang", s.enums.accentOption(it).isNotBlank()) }
            TrainingGoal.entries.forEach {
                val (t, sub) = s.enums.trainingGoal(it)
                assertTrue("Goal $it blank for $lang", t.isNotBlank() && sub.isNotBlank())
            }
            ExperienceLevel.entries.forEach {
                val (l, sh) = s.enums.experienceLevel(it)
                assertTrue("Exp $it blank for $lang", l.isNotBlank() && sh.isNotBlank())
            }
            GymEquipmentAccess.entries.forEach {
                val (l, sub) = s.enums.gymEquipmentAccess(it)
                assertTrue("Access $it blank for $lang", l.isNotBlank() && sub.isNotBlank())
            }

            RtsRpeEngine.RPE_COLUMNS.forEach { rpe ->
                assertTrue("RPE $rpe description missing for $lang", s.rpe.descriptions[rpe].orEmpty().isNotBlank())
            }

            assertFalse(s.export.workoutHeaders.isEmpty())
            assertFalse(s.export.trackerHeaders.isEmpty())
            assertFalse(s.export.measurementHeaders.isEmpty())

            gymProfiles.forEach { gp ->
                assertTrue("Gym ${gp.id} name blank for $lang", s.gymProfileName(gp).isNotBlank())
            }

            programsBundle.programs.forEach { p ->
                assertTrue("Program ${p.id} name blank for $lang", s.programName(p).isNotBlank())
                assertTrue("Program ${p.id} desc blank for $lang", s.programDescription(p).isNotBlank())
            }

            programsBundle.days.forEach { d ->
                assertTrue("Day ${d.id} title blank for $lang", s.programDayTitle(d).isNotBlank())
            }
        }

        // Verify 100% EN coverage for every built-in exercise name, form cue & secondary muscles
        val en = StringsRegistry.get(AppLanguage.EN)
        val ru = StringsRegistry.get(AppLanguage.RU)
        exercises.forEach { ex ->
            assertTrue("Missing EN name for ${ex.id}", ex.nameEn.isNotBlank())
            assertTrue("Missing RU name for ${ex.id}", ex.nameRu.isNotBlank())
            assertTrue("Missing EN cue for ${ex.id}", en.exerciseInstructions(ex).isNotBlank())
            if (ex.instructionsRu.isNotBlank()) {
                assertNotEquals(
                    "EN cue fell back to untranslated RU for ${ex.id}",
                    ex.instructionsRu,
                    en.exerciseInstructions(ex)
                )
            }
            if (ex.secondaryMusclesCsv.isNotBlank()) {
                val enSec = en.secondaryMuscles(ex.secondaryMusclesCsv)
                assertFalse("Untranslated Cyrillic in secondary muscles for ${ex.id}: $enSec", enSec.any { it in '\u0400'..'\u04FF' })
            }
            assertTrue(ru.exerciseName(ex).isNotBlank())
        }
    }

    @Test
    fun planGeneratorProducesLocalizedOutput() {
        val enPlan = PlanGeneratorEngine.generatePlan(PlanGenerationInput(), AppLanguage.EN)
        val ruPlan = PlanGeneratorEngine.generatePlan(PlanGenerationInput(), AppLanguage.RU)
        assertNotEquals(enPlan.programName, ruPlan.programName)
        assertFalse(enPlan.programName.any { it in '\u0400'..'\u04FF' })
        assertTrue(enPlan.days.all { d -> d.title.none { it in '\u0400'..'\u04FF' } })
    }
}
