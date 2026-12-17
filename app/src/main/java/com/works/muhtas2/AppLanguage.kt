package com.works.muhtas2

import android.content.Context
import android.content.res.Configuration
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import java.util.Locale

object AppLanguage {
    fun localizedSpecialty(context: Context, specialty: String?): String? {
        if (specialty == null) return null

        val currentSpecialties = context.resources.getStringArray(R.array.doctor_specialties)
        val index = specialtyOptions(context, "en").indexOf(specialty)
            .takeIf { it >= 0 }
            ?: specialtyOptions(context, "tr").indexOf(specialty)
        return currentSpecialties.getOrNull(index) ?: specialty
    }

    fun specialtyIndex(context: Context, specialty: String?): Int {
        if (specialty == null) return -1

        return specialtyOptions(context, "en").indexOf(specialty)
            .takeIf { it >= 0 }
            ?: specialtyOptions(context, "tr").indexOf(specialty)
    }

    private fun specialtyOptions(context: Context, language: String): List<String> {
        val configuration = Configuration(context.resources.configuration).apply {
            setLocale(Locale.forLanguageTag(language))
        }
        return context.createConfigurationContext(configuration)
            .resources
            .getStringArray(R.array.doctor_specialties)
            .toList()
    }

    fun showLanguageDialog(activity: AppCompatActivity) {
        val languageTags = arrayOf("en", "tr")
        val languageNames = arrayOf(
            activity.getString(R.string.language_english),
            activity.getString(R.string.language_turkish)
        )
        val currentLanguage = AppCompatDelegate.getApplicationLocales()
            .get(0)
            ?.language
        val selectedIndex = languageTags.indexOf(currentLanguage).takeIf { it >= 0 } ?: 0

        AlertDialog.Builder(activity)
            .setTitle(R.string.select_language)
            .setSingleChoiceItems(languageNames, selectedIndex) { dialog, which ->
                AppCompatDelegate.setApplicationLocales(
                    LocaleListCompat.forLanguageTags(languageTags[which])
                )
                dialog.dismiss()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }
}
