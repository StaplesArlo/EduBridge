package intranet.newtonhouse.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import intranet.newtonhouse.util.LanguageHelper

@Composable
fun LanguageProvider(
    languageCode: String,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current

    val localizedContext = remember(languageCode, context) {
        LanguageHelper.createLocalizedContext(context, languageCode)
    }

    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalResources provides localizedContext.resources,
        LocalConfiguration provides localizedContext.resources.configuration
    ) {
        content()
    }
}
