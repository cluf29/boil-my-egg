package ch.cluf.boilmyegg.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ch.cluf.boilmyegg.BuildConfig
import ch.cluf.boilmyegg.R

private const val REPO_URL = "https://github.com/cluf29/boil-my-egg"
private const val README_URL = "$REPO_URL/blob/main/README.md"
private const val LICENSE_URL = "$REPO_URL/blob/main/LICENSE"
private const val CREDITS_URL = "$REPO_URL/blob/main/docs/credits.md"
private const val COOKING_MODEL_URL = "$REPO_URL/blob/main/docs/cooking-model.md"
private const val SOUND_SOURCE_URL =
    "https://commons.wikimedia.org/wiki/File:Chickens_demanding_food.ogg"

/**
 * Écran « À propos » 100 % local : version lue dans BuildConfig, licence,
 * crédits et liens ouverts dans le navigateur (aucune permission INTERNET).
 */
@Composable
fun AboutScreen(onBack: () -> Unit) {
    val context = LocalContext.current

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TextButton(onClick = onBack) {
                Text(stringResource(R.string.about_back))
            }
            Text(
                text = stringResource(R.string.about_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = stringResource(R.string.about_version, BuildConfig.VERSION_NAME),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            AboutSection(title = stringResource(R.string.about_license_title)) {
                Text(
                    text = stringResource(R.string.about_license_name),
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = stringResource(R.string.about_license_summary),
                    style = MaterialTheme.typography.bodyMedium,
                )
                LinkButton(
                    label = stringResource(R.string.about_license_link),
                    url = LICENSE_URL,
                    context = context,
                )
            }

            AboutSection(title = stringResource(R.string.about_credits_title)) {
                Text(
                    text = stringResource(R.string.about_credit_sound),
                    style = MaterialTheme.typography.bodyMedium,
                )
                LinkButton(
                    label = stringResource(R.string.about_credit_sound_link),
                    url = SOUND_SOURCE_URL,
                    context = context,
                )
                Text(
                    text = stringResource(R.string.about_credit_model),
                    style = MaterialTheme.typography.bodyMedium,
                )
                LinkButton(
                    label = stringResource(R.string.about_credit_model_link),
                    url = COOKING_MODEL_URL,
                    context = context,
                )
                LinkButton(
                    label = stringResource(R.string.about_credits_doc_link),
                    url = CREDITS_URL,
                    context = context,
                )
            }

            AboutSection(title = stringResource(R.string.about_links_title)) {
                LinkButton(
                    label = stringResource(R.string.about_repo_link),
                    url = REPO_URL,
                    context = context,
                )
                LinkButton(
                    label = stringResource(R.string.about_readme_link),
                    url = README_URL,
                    context = context,
                )
            }
        }
    }
}

@Composable
private fun AboutSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
        )
        content()
    }
}

@Composable
private fun LinkButton(
    label: String,
    url: String,
    context: Context,
) {
    TextButton(
        onClick = {
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            } catch (_: ActivityNotFoundException) {
                // Aucun navigateur disponible : l'écran reste fonctionnel hors ligne.
            }
        },
    ) {
        Text(label)
    }
}
