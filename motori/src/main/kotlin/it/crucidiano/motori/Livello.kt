package it.crucidiano.motori

/** Dal più semplice al più difficile. Le parole crociate e il crucipuzzle si fermano a [DIFFICILE]. */
enum class Livello(val nome: String) {
    FACILE("Facile"), MEDIO("Medio"), DIFFICILE("Difficile"), ESPERTO("Esperto")
}
