package it.crucidiano.app.partita

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.Etichetta
import it.crucidiano.app.aspetto.Filetto
import it.crucidiano.app.aspetto.FilettoVerticale
import it.crucidiano.app.aspetto.Lettura
import it.crucidiano.app.aspetto.LocalPenna
import it.crucidiano.app.aspetto.Miniatura
import it.crucidiano.app.aspetto.Stili
import it.crucidiano.app.aspetto.Testo
import it.crucidiano.app.aspetto.scrivi
import it.crucidiano.app.crociate.livelli
import it.crucidiano.app.crucipuzzle.ovale
import it.crucidiano.app.crucipuzzle.spiegazioni
import it.crucidiano.app.impostazioni.Impostazioni
import it.crucidiano.app.sudoku.GrigliaSudoku
import it.crucidiano.motori.Gioco
import it.crucidiano.motori.Livello
import it.crucidiano.motori.crucipuzzle.Direzione
import it.crucidiano.motori.crucipuzzle.direzioni
import it.crucidiano.motori.sudoku.Mossa
import it.crucidiano.motori.sudoku.PartitaSudoku
import it.crucidiano.motori.sudoku.SchemaSudoku
import kotlin.math.hypot
import it.crucidiano.app.sudoku.spiegazioni as livelliSudoku

/** Una parte della guida: un titolo, poche righe e, se serve, una figura accanto. */
private class Parte(val titolo: String, val testo: String, val figura: (@Composable () -> Unit)? = null, val livelli: Boolean = false)

private class Testi(val inizio: String, val livelli: Map<Livello, String>, val parti: List<Parte>)

private val segnare = Parte(
    "Segnare una parola",
    "Trascina il dito dalla prima all’ultima lettera, o al contrario. Vanno bene anche due tocchi, uno per estremità. " +
        "Se sbagli non succede nulla.",
)
private val nascoste = Parte(
    "Dove si nascondono",
    "Qui SOLE va verso destra, LUNA in diagonale, MARE al contrario e RIO dal basso in alto. Spazi e accenti non ci sono.",
    { Esempio() },
)
private val livelliCrucipuzzle = Parte(
    "I livelli", "Cambiano le direzioni in cui sono scritte le parole. All’Estremo manca anche l’elenco.", livelli = true,
)

/** Al livello Estremo le regole cambiano abbastanza da meritare una guida a parte. */
private val estremo = Testi(
    "Nella griglia ci sono parole nascoste, ma non sai quali: scoprine più che puoi.", spiegazioni,
    listOf(
        Parte(
            "Che cosa cercare",
            "Parole del tema, conosciute e di almeno quattro lettere. Sopra la griglia leggi quante ne hai trovate e quante sono in tutto. " +
                "Quelle che trovi si scrivono sotto.",
        ),
        segnare, nascoste,
        Parte(
            "Parole in più",
            "Una parola vera di almeno quattro lettere che non è tra quelle da trovare si cerchia in verde. È un di più, e si conta a parte.",
        ),
        Parte(
            "Se ti blocchi",
            "“Aiuto” cerchia la prima lettera di una parola che manca, senza dirti quale. Ogni cerchio conta come un aiuto.",
        ),
        Parte("Consegnare", "Puoi finire quando vuoi con “Consegna”: vedi quante ne hai trovate e quali mancavano."),
        Parte(
            "La chiave",
            "Le lettere che nessuna parola usa formano una frase, o una parola nella griglia piccola. Si svela da sola, ma solo se le trovi tutte.",
        ),
        livelliCrucipuzzle,
    ),
)

private val guide = mapOf(
    Gioco.CRUCIPUZZLE to Testi(
        "Trova nella griglia tutte le parole dell’elenco. Le lettere che restano formano la chiave.", spiegazioni,
        listOf(
            segnare, nascoste,
            Parte(
                "La chiave",
                "Leggi le lettere rimaste riga per riga: nell’esempio dicono BUONANOTTE. L’indizio sotto la griglia ti aiuta. " +
                    "Puoi scriverla anche prima di aver trovato tutte le parole.",
            ),
            livelliCrucipuzzle,
            Parte("Se ti blocchi", "Tocca una parola dell’elenco: prima si cerchia la sua lettera iniziale, poi, se vuoi, si segna tutta."),
            Parte(
                "Fuori elenco",
                "Se trovi una parola di almeno quattro lettere che non è in elenco, si cerchia in verde e si aggiunge sotto. " +
                    "È un di più: per finire non serve.",
            ),
            Parte("La fine", "Servono tutte le parole e la chiave giusta."),
        ),
    ),
    Gioco.SUDOKU to Testi(
        "In ogni riga, in ogni colonna e in ogni riquadro ci sono le cifre da 1 a 9, una volta sola.", livelliSudoku,
        listOf(
            Parte(
                "Le tre zone",
                "Ogni casella sta in una riga, in una colonna e in un riquadro, qui in grigio. Una cifra già presente in una delle " +
                    "tre zone non ci può andare.",
                { ZoneSudoku() },
            ),
            Parte(
                "Scrivere", "Tocca una casella, poi una cifra. Se tieni premuta una cifra, la scrivi in tutte le caselle che tocchi dopo.",
            ),
            Parte(
                "Le note",
                "Con “Matita” segni le cifre possibili. Quelle che diventano inutili si cancellano da sole. Nel menu, “Riempi le note” " +
                    "le scrive tutte.",
            ),
            Parte("Gli errori", "Due cifre uguali nella stessa zona si sottolineano subito. Gli altri sbagli li trova “Verifica”."),
            Parte("Se ti blocchi", "“Aiuto” dice prima dove guardare, poi perché, e solo alla fine fa la mossa."),
            Parte("I livelli", "La soluzione è una sola e si trova sempre ragionando.", livelli = true),
        ),
    ),
    Gioco.CROCIATE to Testi(
        "A ogni definizione corrisponde una parola, in orizzontale o in verticale. Dove due parole si incrociano la lettera è la stessa.",
        livelli,
        listOf(
            Parte(
                "Scrivere",
                "Tocca una casella e scrivi. Un secondo tocco passa da orizzontale a verticale. Le frecce accanto alla definizione " +
                    "portano alla parola prima o dopo.",
            ),
            Parte(
                "Penna e matita",
                "Se non sei sicuro usa “Matita”. Qui SOLE e SALE sono a penna, LAGHI è a matita. A partita finita diventa tutto a penna.",
                { Miniatura(listOf("SOLE#", "A#?A#.", "L.?G..", "E#?H#.", "#.?I.."), 24.dp) },
            ),
            Parte(
                "Come sono le risposte",
                "Senza accenti, spazi e apostrofi: CITTÀ diventa CITTA. Se la risposta ha più parole, o è un’abbreviazione, " +
                    "la definizione lo dice.",
            ),
            Parte("L’elenco", "Le parole complete sono barrate, anche se sbagliate. Tocca una definizione per andare alla sua parola."),
            Parte(
                "Se ti blocchi",
                "“Verifica” segna gli errori in una casella, in una parola o ovunque. “Aiuto” mostra un’altra definizione, se c’è, oppure " +
                    "scrive una lettera o la parola. Gli aiuti si contano, le verifiche no.",
            ),
            Parte(
                "Una definizione sbagliata",
                "Tienila premuta, o usa il menu, per segnalarla: non esce più. L’elenco delle segnalate è nelle impostazioni.",
            ),
            Parte("I livelli", "Cambiano le parole e il modo di definirle.", livelli = true),
        ),
    ),
)

/** La guida di un gioco: un articolo a una colonna sul telefono, a due sul tablet. */
@Composable
fun Guida(gioco: Gioco, livello: Livello, telefono: Boolean, onChiudi: () -> Unit) =
    FoglioDalBasso("Come si gioca", onChiudi, intero = telefono) { m ->
        val testi = if (livello == Livello.ESTREMO) estremo else guide.getValue(gioco)
        val nomi = mapOf(Gioco.CROCIATE to "Parole crociate", Gioco.CRUCIPUZZLE to "Crucipuzzle", Gioco.SUDOKU to "Sudoku")
        val corpo = if (telefono) 15.sp else 18.sp
        val parte = @Composable { p: Parte ->
            Column(Modifier.fillMaxWidth()) {
                Testo(p.titolo, Stili.Titolo.copy(fontSize = corpo * 1.35f), Modifier.padding(bottom = 4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    p.figura?.let { Box(Modifier.padding(top = 4.dp).clearAndSetSemantics {}) { it() } }
                    Testo(p.testo, Stili.Corpo.copy(fontSize = corpo), Modifier.weight(1f))
                }
                if (p.livelli) testi.livelli.forEach { (l, spiega) -> RigaLivello(gioco, l, spiega, l == livello, telefono) }
            }
        }
        val spazio = Arrangement.spacedBy(if (telefono) 16.dp else 22.dp)
        Column(m.verticalScroll(rememberScrollState()).padding(if (telefono) 14.dp else 28.dp)) {
            Etichetta(nomi.getValue(gioco))
            Testo(testi.inizio, Stili.Corsivo.copy(fontSize = corpo * 1.25f, lineHeight = 1.22.em), Modifier.padding(top = 4.dp, bottom = 14.dp))
            if (telefono) Column(verticalArrangement = spazio) { testi.parti.forEach { parte(it) } }
            else Row(Modifier.height(IntrinsicSize.Min)) {
                val meta = (testi.parti.size + 1) / 2
                Column(Modifier.weight(1f).padding(end = 26.dp), spazio) { testi.parti.take(meta).forEach { parte(it) } }
                FilettoVerticale()
                Column(Modifier.weight(1f).padding(start = 26.dp), spazio) { testi.parti.drop(meta).forEach { parte(it) } }
            }
        }
    }

/** Un livello, con le direzioni disegnate se è un crucipuzzle. Quello della partita in corso è su fondo scuro. */
@Composable
private fun RigaLivello(gioco: Gioco, livello: Livello, testo: String, attuale: Boolean, telefono: Boolean) = Column {
    Filetto(Modifier.padding(top = if (livello == Livello.FACILE) 8.dp else 0.dp))
    Row(
        Modifier.fillMaxWidth().background(if (attuale) Colori.Selezione else Color.Transparent).padding(8.dp),
        Arrangement.spacedBy(12.dp), Alignment.CenterVertically,
    ) {
        if (gioco == Gioco.CRUCIPUZZLE) Rosa(livello.direzioni)
        Column(Modifier.weight(1f)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Testo(livello.nome, Stili.Tasto.copy(fontSize = if (telefono) 15.5.sp else 18.sp), Modifier.alignByBaseline())
                if (attuale) Etichetta("questa partita", Modifier.alignByBaseline())
            }
            Testo(testo, Stili.Corpo.copy(fontSize = if (telefono) 14.sp else 17.sp), colore = Colori.Secondario)
        }
    }
}

/** Una freccia per ogni direzione possibile. */
@Composable
private fun Rosa(direzioni: List<Direzione>) = Canvas(Modifier.size(46.dp).clearAndSetSemantics {}) {
    val spesso = 1.8.dp.toPx()
    drawCircle(Colori.Inchiostro, 2.2.dp.toPx())
    for (d in direzioni) {
        val verso = Offset(d.dc.toFloat(), d.dr.toFloat()) / hypot(d.dc.toFloat(), d.dr.toFloat())
        val fianco = Offset(-verso.y, verso.x)
        val punta = center + verso * (size.width * 0.48f)
        drawLine(Colori.Inchiostro, center + verso * (size.width * 0.16f), punta, spesso, StrokeCap.Round)
        for (lato in listOf(-1f, 1f)) {
            drawLine(Colori.Inchiostro, punta, punta - verso * 5.dp.toPx() + fianco * (3.5.dp.toPx() * lato), spesso, StrokeCap.Round)
        }
    }
}

/** Un crucipuzzle minuscolo già risolto: quattro parole, e le lettere rimaste dicono BUONANOTTE. */
@Composable
private fun Esempio() {
    val griglia = "SOLEB" + "OLUON" + "IAUNO" + "RTTNE" + "ERAMA"
    val parole = listOf(0 to 3, 6 to 24, 15 to 5, 23 to 20)
    val coperte = setOf(0, 1, 2, 3, 6, 12, 18, 24, 15, 10, 5, 23, 22, 21, 20)
    val penna = LocalPenna.current.colore
    val misura = rememberTextMeasurer()
    Canvas(Modifier.size(132.dp)) {
        val bordo = 1.5.dp.toPx()
        val passo = (size.width - bordo) / 5
        fun origine(c: Int) = Offset(bordo / 2 + c % 5 * passo, bordo / 2 + c / 5 * passo)
        drawRect(Colori.Casella)
        griglia.forEachIndexed { c, lettera ->
            if (c !in coperte) drawRect(Colori.Selezione, origine(c), Size(passo, passo))
            scrivi(
                misura, lettera, Lettura, 0.6f, if (c in coperte) Colori.Secondario else Colori.Inchiostro, origine(c), Size(passo, passo),
                if (c in coperte) FontWeight.Normal else FontWeight.Black,
            )
        }
        val mezzo = Offset(passo / 2, passo / 2)
        for ((da, a) in parole) drawPath(ovale(origine(da) + mezzo, origine(a) + mezzo, passo * 0.4f), penna, style = Stroke(passo * 0.055f))
        drawRect(Colori.Inchiostro, Offset(bordo / 2, bordo / 2), Size(size.width - bordo, size.height - bordo), style = Stroke(bordo))
    }
}

@Composable
private fun ZoneSudoku() = Box(Modifier.size(150.dp)) { GrigliaSudoku(conZone, Impostazioni()) {} }

/** Una griglia qualsiasi, con una casella scelta: riga, colonna e riquadro si vedono da soli. */
private val conZone = PartitaSudoku(
    SchemaSudoku(
        livello = Livello.FACILE,
        date = "...574.9..58..1.76..1..2.4..46...7..73.418.52..2...13..2.1..4..61.7..92..9.286...",
        soluzione = "263574891458931276971862345146325789739418652582697134827159463615743928394286517",
    ),
).applica(Mossa.Seleziona(42))
