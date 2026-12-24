package app.rork.s243685zipvgq3o24cize

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import app.rork.s243685zipvgq3o24cize.data.LocalStore
import app.rork.s243685zipvgq3o24cize.ui.AppViewModel
import app.rork.s243685zipvgq3o24cize.ui.navigation.FactoryPulseApp
import app.rork.s243685zipvgq3o24cize.ui.theme.AppTheme
import java.util.Locale

class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(applyLanguage(newBase))
    }

    private fun applyLanguage(context: Context): Context {
        val lang = try {
            LocalStore(context).load().language
        } catch (_: Exception) {
            "en"
        }
        val locale = Locale(lang)
        Locale.setDefault(locale)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        return context.createConfigurationContext(config)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTheme {
                val viewModel: AppViewModel = viewModel()
                FactoryPulseApp(viewModel, onLanguageChanged = { recreate() })
            }
        }
    }
}
