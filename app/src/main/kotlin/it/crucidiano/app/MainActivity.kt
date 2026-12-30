package it.crucidiano.app

import android.annotation.SuppressLint
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import it.crucidiano.app.impostazioni.ImpostazioniViewModel
import it.crucidiano.app.navigazione.Crucidiano
import it.crucidiano.app.partita.PartiteViewModel

class MainActivity : ComponentActivity() {
    private val app get() = application as CrucidianoApp
    private val impostazioni: ImpostazioniViewModel by viewModels {
        viewModelFactory { initializer { ImpostazioniViewModel(app.impostazioni) } }
    }
    private val partite: PartiteViewModel by viewModels {
        viewModelFactory { initializer { PartiteViewModel(app.partite) } }
    }

    @SuppressLint("SourceLockedOrientationActivity") // scelta di prodotto, solo sui telefoni
    override fun onCreate(savedInstanceState: Bundle?) {
        val chiaro = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(chiaro, chiaro)
        super.onCreate(savedInstanceState?.takeIf { it.getInt(VERSIONE) == BuildConfig.VERSION_CODE })
        // Il telefono resta in verticale, il tablet ruota liberamente.
        if (resources.configuration.smallestScreenWidthDp < 600) {
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        setContent { Crucidiano(app, impostazioni, partite) }
    }

    /**
     * Android conserva la posizione nell'app anche attraverso un aggiornamento, ma i nomi delle schermate cambiano da una
     * compilazione all'altra: rileggerli con un'altra versione la farebbe chiudere. In quel caso si riparte dalla prima pagina.
     */
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(VERSIONE, BuildConfig.VERSION_CODE)
    }

    private companion object { const val VERSIONE = "versione" }
}
