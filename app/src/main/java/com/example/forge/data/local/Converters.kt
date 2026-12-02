package com.example.forge.data.local

import androidx.room.TypeConverter
import com.example.forge.domain.model.EquipmentType
import com.example.forge.domain.model.MuscleGroup
import com.example.forge.domain.model.ProgressionType
import com.example.forge.domain.model.SetType
import com.example.forge.domain.model.SplitType
import com.example.forge.domain.model.WeightMode

class Converters {
    @TypeConverter fun fromMuscleGroup(v: MuscleGroup): String = v.name
    @TypeConverter fun toMuscleGroup(v: String): MuscleGroup = enumValueOr(v, MuscleGroup.FULL_BODY)

    @TypeConverter fun fromEquipment(v: EquipmentType): String = v.name
    @TypeConverter fun toEquipment(v: String): EquipmentType = enumValueOr(v, EquipmentType.BARBELL)

    @TypeConverter fun fromWeightMode(v: WeightMode): String = v.name
    @TypeConverter fun toWeightMode(v: String): WeightMode = enumValueOr(v, WeightMode.BARBELL_TOTAL)

    @TypeConverter fun fromSetType(v: SetType): String = v.name
    @TypeConverter fun toSetType(v: String): SetType = enumValueOr(v, SetType.WORKING)

    @TypeConverter fun fromProgression(v: ProgressionType): String = v.name
    @TypeConverter fun toProgression(v: String): ProgressionType = enumValueOr(v, ProgressionType.DOUBLE_PROGRESSION)

    @TypeConverter fun fromSplit(v: SplitType): String = v.name
    @TypeConverter fun toSplit(v: String): SplitType = enumValueOr(v, SplitType.CUSTOM)

    private inline fun <reified T : Enum<T>> enumValueOr(name: String, fallback: T): T {
        return runCatching { enumValueOf<T>(name) }.getOrDefault(fallback)
    }
}
