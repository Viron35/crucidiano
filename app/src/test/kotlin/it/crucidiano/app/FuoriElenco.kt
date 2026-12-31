package it.crucidiano.app

import it.crucidiano.motori.crucipuzzle.Mossa
import it.crucidiano.motori.crucipuzzle.PartitaCrucipuzzle

/** Le parole fuori elenco che questa griglia nasconde, ognuna con la mossa che la segna. */
fun PartitaCrucipuzzle.nascoste(conosciute: Set<String>): Map<String, Mossa.Traccia> = buildMap {
    for (da in schema.griglia.indices) for (a in schema.griglia.indices) {
        val mossa = Mossa.Traccia(da, a)
        val dopo = applica(mossa, conosciute)
        if (dopo.stato.fuori.size > stato.fuori.size) putIfAbsent(dopo.fuori.last(), mossa)
    }
}
