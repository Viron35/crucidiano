package it.crucidiano.app.aspetto

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

/** Le animazioni si spengono nelle impostazioni. Spente in Android, lo sono comunque: ci pensa Compose. */
val LocalAnimazioni = staticCompositionLocalOf { true }

/** Quanto dura un'animazione: 0 se sono spente, e allora si passa subito alla fine. Ogni animazione dell'app chiede qui. */
@Composable
fun durata(millisecondi: Int) = if (LocalAnimazioni.current) millisecondi else 0
