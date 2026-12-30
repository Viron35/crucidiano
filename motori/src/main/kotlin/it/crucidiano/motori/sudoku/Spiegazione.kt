package it.crucidiano.motori.sudoku

import it.crucidiano.motori.inLettere

/** Il testo di un aiuto. Le caselle e le zone di cui parla sono in evidenza sulla griglia. */
data class Spiegazione(val titolo: String, val testo: String)

/** Le zone da guardare per prime: non dicono ancora quale casella. */
val Passo.dove: List<Int>
    get() = when (tecnica) {
        Tecnica.SINGOLO_NUDO -> listOf(18 + Tavola.riquadro(caselle[0]))
        Tecnica.X_WING, Tecnica.SKYSCRAPER -> zone.take(2)
        Tecnica.SWORDFISH -> zone.take(3)
        Tecnica.XY_WING -> caselle.drop(1).map { ala -> zonaComune(caselle[0], ala) }.distinct()
        else -> zone.take(1)
    }

/** Le parole per l'aiuto, al suo gradino attuale. */
fun PartitaSudoku.spiega(aiuto: Aiuto): Spiegazione {
    val passo = aiuto.passo
        ?: return Spiegazione("Prima un errore", "C’è almeno una cifra sbagliata: va corretta prima di andare avanti.")
    return when (aiuto.gradino) {
        Gradino.DOVE -> Spiegazione(
            "Dove guardare",
            "Guarda ${elenco(passo.dove, "la", "il")}: " +
                if (passo.scrivi != null) "c’è una cifra da scrivere." else "c’è qualcosa da escludere.",
        )
        Gradino.PERCHE -> Spiegazione(passo.tecnica.nome, perche(passo))
        Gradino.MOSSA -> Spiegazione("Fatto", fatto(passo))
    }
}

private val Tecnica.nome
    get() = when (this) {
        Tecnica.ULTIMA_CASELLA -> "Ultima casella libera"
        Tecnica.SINGOLO_NASCOSTO_RIQUADRO, Tecnica.SINGOLO_NASCOSTO_LINEA -> "Singolo nascosto"
        Tecnica.SINGOLO_NUDO -> "Singolo nudo"
        Tecnica.CANDIDATI_BLOCCATI -> "Candidati bloccati"
        Tecnica.COPPIA_NUDA -> "Coppia nuda"
        Tecnica.COPPIA_NASCOSTA -> "Coppia nascosta"
        Tecnica.TERNA_NUDA -> "Terna nuda"
        Tecnica.TERNA_NASCOSTA -> "Terna nascosta"
        Tecnica.QUATERNA_NUDA -> "Quaterna nuda"
        Tecnica.QUATERNA_NASCOSTA -> "Quaterna nascosta"
        Tecnica.X_WING -> "X-Wing"
        Tecnica.SWORDFISH -> "Swordfish"
        Tecnica.SKYSCRAPER -> "Skyscraper"
        Tecnica.XY_WING -> "XY-Wing"
    }

private fun PartitaSudoku.perche(passo: Passo): String {
    val cifra = passo.cifre.last() // per XY-Wing è quella che si esclude, per le altre figure è l'unica
    val zona = passo.zone.firstOrNull()?.let(::Zona)
    return when (passo.tecnica) {
        Tecnica.ULTIMA_CASELLA ->
            "${zona!!.nella.maiuscola()} resta una casella sola: ci va la cifra che manca."

        Tecnica.SINGOLO_NASCOSTO_RIQUADRO, Tecnica.SINGOLO_NASCOSTO_LINEA -> {
            val altre = Tavola.zone[passo.zone[0]].filter { cifra(it) == 0 && it != passo.caselle[0] }
            val aVista = altre.all { a -> Tavola.vicine[a].any { cifra(it) == cifra } }
            "${zona!!.nella.maiuscola()} ${il(cifra)} può stare in una casella sola: " +
                if (aVista) "le altre sono occupate oppure hanno già un $cifra in riga, colonna o riquadro."
                else "le altre sono occupate, hanno già un $cifra in riga, colonna o riquadro, o sono state escluse prima."
        }

        Tecnica.SINGOLO_NUDO -> {
            val viste = Tavola.vicine[passo.caselle[0]].map { cifra(it) }.filter { it != 0 }.toSet()
            "Nella casella in evidenza è possibile una cifra sola: le altre otto " +
                if (viste.size == 8) "sono già nella sua riga, nella sua colonna o nel suo riquadro."
                else "sono già nella sua riga, colonna o riquadro, oppure sono state escluse prima."
        }

        Tecnica.CANDIDATI_BLOCCATI -> {
            val altra = Zona(passo.zone[1])
            val tutte = if (passo.caselle.size == 2) "entrambe" else "tutte"
            "${zona!!.nella.maiuscola()} ${il(cifra)} può stare solo nelle ${inLettere(passo.caselle.size)} caselle in " +
                "evidenza, $tutte ${altra.nella}. Uno di quei posti sarà suo: " +
                "si può escludere dal resto di ${altra.quella}."
        }

        Tecnica.COPPIA_NUDA, Tecnica.TERNA_NUDA, Tecnica.QUATERNA_NUDA ->
            "${zona!!.nella.maiuscola()} ci sono ${inLettere(passo.caselle.size)} caselle che ammettono solo " +
                "${passo.cifre.elenco()}. Quelle cifre andranno lì, in qualche ordine: " +
                "si possono escludere dalle altre caselle di ${zona.quella}."

        Tecnica.COPPIA_NASCOSTA, Tecnica.TERNA_NASCOSTA, Tecnica.QUATERNA_NASCOSTA ->
            "${zona!!.nella.maiuscola()} le cifre ${passo.cifre.elenco()} possono stare solo nelle " +
                "${inLettere(passo.caselle.size)} caselle in evidenza. Quei posti servono tutti a loro: " +
                "ogni altra cifra si può escludere da lì."

        Tecnica.X_WING, Tecnica.SWORDFISH -> {
            val n = passo.zone.size / 2
            val (linee, traverse) = listOf("righe", "colonne").let { if (passo.zone[0] < 9) it else it.reversed() }
            val quante = inLettere(n)
            "${elenco(passo.zone.take(n), "nella", "nel").maiuscola()} ${il(cifra)} può stare solo in " +
                "$quante $traverse, sempre le stesse. Le $quante $linee occupano così il suo posto in " +
                "${if (n == 2) "entrambe" else "tutte e tre"}: si può escludere dal resto di quelle $traverse."
        }

        Tecnica.SKYSCRAPER -> {
            val traversa = Zona(passo.zone[2]).tipo
            "${elenco(passo.zone.take(2), "nella", "nel").maiuscola()} ${il(cifra)} ha due soli posti per parte. " +
                "Due di quei posti sono nella stessa $traversa, quindi non possono essere giusti entrambi: " +
                "${il(cifra)} è per forza in almeno uno degli altri due. Si può escludere dalle caselle che li incrociano entrambi."
        }

        Tecnica.XY_WING -> {
            val (perno, a, b) = passo.caselle
            val (x, y) = passo.cifre
            fun coppia(c: Int) = candidati(c).elenco()
            val (alaX, alaY) = if (x in candidati(a)) a to b else b to a
            "La casella con ${coppia(perno)} fa da perno. Se vale $x, quella con ${coppia(alaX)} diventa $cifra; " +
                "se vale $y, lo diventa quella con ${coppia(alaY)}. In ogni caso ${il(cifra)} finisce in una delle due: " +
                "si può escludere dalle caselle che le incrociano entrambe."
        }
    }
}

private fun fatto(passo: Passo): String {
    passo.scrivi?.let { (casella, cifra) ->
        return "${il(cifra).maiuscola()} va ${Zona(Tavola.riga(casella)).nella}, ${ordinali[Tavola.colonna(casella)]} colonna."
    }
    val cifre = passo.togli.map { it.cifra }.distinct().sorted()
    val caselle = passo.togli.map { it.casella }.distinct().size
    return "${if (cifre.size == 1) "Escluso ${il(cifre[0])}" else "Escluse le cifre ${cifre.elenco()}"} da " +
        "${if (caselle == 1) "una casella" else "${inLettere(caselle)} caselle"}. Le note sono aggiornate."
}

private val ordinali = listOf("prima", "seconda", "terza", "quarta", "quinta", "sesta", "settima", "ottava", "nona")
private val riquadri = listOf(
    "in alto a sinistra", "in alto al centro", "in alto a destra",
    "al centro a sinistra", "centrale", "al centro a destra",
    "in basso a sinistra", "in basso al centro", "in basso a destra",
)

/** Una riga, una colonna o un riquadro, con l'articolo e le preposizioni che servono: "l’ottava riga", "nel riquadro…". */
private class Zona(numero: Int) {
    val tipo = if (numero < 9) "riga" else if (numero < 18) "colonna" else "riquadro"
    private val quale = if (numero < 18) ordinali[numero % 9] else riquadri[numero - 18]
    private val linea = numero < 18

    /** Senza il nome, per elencare più linee: "la seconda e l’ottava" (colonna). */
    fun breve(la: String, il: String) = when {
        !linea -> "$il $tipo $quale"
        quale == "ottava" -> la.dropLast(1) + "’$quale"
        else -> "$la $quale"
    }
    private fun con(la: String, il: String) = if (linea) "${breve(la, il)} $tipo" else breve(la, il)

    val la get() = con("la", "il")
    val nella get() = con("nella", "nel")
    val quella = if (linea) "quella $tipo" else "quel riquadro"
}

/** "Nella seconda e nell’ottava colonna", oppure "la terza riga e il riquadro centrale". */
private fun elenco(zone: List<Int>, la: String, il: String): String {
    val nomi = zone.map(::Zona)
    val simili = zone.all { it < 18 } && nomi.map { it.tipo }.distinct().size == 1
    return if (simili) unisci(nomi.map { it.breve(la, il) }) + " " + nomi[0].tipo
    else unisci(nomi.map { if (it.tipo == "riquadro") it.breve(la, il) else it.breve(la, il) + " " + it.tipo })
}

private fun zonaComune(a: Int, b: Int) = when {
    Tavola.riquadro(a) == Tavola.riquadro(b) -> 18 + Tavola.riquadro(a)
    Tavola.riga(a) == Tavola.riga(b) -> Tavola.riga(a)
    else -> 9 + Tavola.colonna(a)
}

private fun il(cifra: Int) = if (cifra == 1 || cifra == 8) "l’$cifra" else "il $cifra"
private fun String.maiuscola() = replaceFirstChar(Char::uppercaseChar)
private fun List<Int>.elenco() = unisci(map { "$it" })
private fun unisci(voci: List<String>) =
    if (voci.size < 2) voci.joinToString() else voci.dropLast(1).joinToString() + " e " + voci.last()
