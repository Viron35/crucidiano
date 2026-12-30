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

class MainActivity : ComponentActivity() {
    private val impostazioni: ImpostazioniViewModel by viewModels {
        viewModelFactory { initializer { ImpostazioniViewModel((application as CrucidianoApp).impostazioni) } }
    }

    @SuppressLint("SourceLockedOrientationActivity") // scelta di prodotto, solo sui telefoni
    override fun onCreate(savedInstanceState: Bundle?) {
        val chiaro = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(chiaro, chiaro)
        super.onCreate(savedInstanceState)
        // Il telefono resta in verticale, il tablet ruota liberamente.
        if (resources.configuration.smallestScreenWidthDp < 600) {
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        setContent { Crucidiano(impostazioni) }
    }
}
