package com.example.forge.domain.i18n

object StringsRegistry {
    fun get(language: AppLanguage): AppStrings = when (language) {
        AppLanguage.RU -> StringsRu
        AppLanguage.EN -> StringsEn
    }
}
