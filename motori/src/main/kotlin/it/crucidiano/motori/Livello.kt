package it.crucidiano.motori

/** Dal più semplice al più difficile. [ESPERTO] c'è solo nel sudoku, [ESTREMO] solo nel crucipuzzle. */
enum class Livello(val nome: String) {
    FACILE("Facile"), MEDIO("Medio"), DIFFICILE("Difficile"), ESPERTO("Esperto"), ESTREMO("Estremo")
}
