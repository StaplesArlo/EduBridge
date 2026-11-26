package intranet.newtonhouse.util

import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import java.util.Locale

class LocalizedContextWrapper(
    base: Context,
    private val localizedResources: Resources
) : ContextWrapper(base) {

    override fun getResources(): Resources {
        return localizedResources
    }
}

object LanguageHelper {

    const val ENGLISH = "en"
    const val ISIZULU = "zu"
    const val AFRIKAANS = "af"

    fun isSupported(languageCode: String): Boolean {
        if (languageCode == ENGLISH) {
            return true
        }
        if (languageCode == ISIZULU) {
            return true
        }
        if (languageCode == AFRIKAANS) {
            return true
        }
        return false
    }

    fun createLocalizedContext(context: Context, languageCode: String): Context {
        var codeToUse = languageCode
        if (isSupported(codeToUse) == false) {
            codeToUse = ENGLISH
        }

        val locale = Locale.forLanguageTag(codeToUse)

        val newConfiguration = Configuration(context.resources.configuration)
        newConfiguration.setLocale(locale)

        val configurationContext = context.createConfigurationContext(newConfiguration)

        return LocalizedContextWrapper(context, configurationContext.resources)
    }
}
