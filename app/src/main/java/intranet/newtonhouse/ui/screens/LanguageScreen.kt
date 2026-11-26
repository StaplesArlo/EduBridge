package intranet.newtonhouse.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import intranet.newtonhouse.R
import intranet.newtonhouse.data.remote.model.Settings
import intranet.newtonhouse.ui.theme.*
import intranet.newtonhouse.ui.viewmodel.AppPreferencesViewModel

@Composable
fun LanguageScreen(
    appPreferencesViewModel: AppPreferencesViewModel = hiltViewModel()
) {
    val selectedLanguage by appPreferencesViewModel.languageCode.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.language_heading),
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = NewtonNavy
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.language_subtitle),
            fontSize = 12.sp,
            color = NewtonTextMuted
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.language_available),
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = NewtonTextDark
        )
        Spacer(modifier = Modifier.height(8.dp))

        LanguageOptionsList(
            selectedLanguageCode = selectedLanguage,
            onLanguageSelected = { newCode ->
                appPreferencesViewModel.changeLanguage(newCode)
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.Top) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = NewtonTextMuted,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.language_note),
                fontSize = 12.sp,
                color = NewtonTextMuted
            )
        }
    }
}

@Composable
fun LanguageOptionsList(
    selectedLanguageCode: String,
    onLanguageSelected: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, NewtonBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            for (option in Settings.SUPPORTED_LANGUAGES) {
                val isSelected = option.code == selectedLanguageCode

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onLanguageSelected(option.code) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Language,
                        contentDescription = null,
                        tint = NewtonTealPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = option.displayName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = NewtonTextDark
                        )
                        if (isSelected) {
                            Text(
                                text = stringResource(R.string.language_current),
                                fontSize = 11.sp,
                                color = NewtonTealPrimary
                            )
                        }
                    }
                    RadioButton(
                        selected = isSelected,
                        onClick = { onLanguageSelected(option.code) }
                    )
                }
                HorizontalDivider(color = Color(0xFFF1F5F9))
            }
        }
    }
}
