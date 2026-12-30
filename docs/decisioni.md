# Decisioni di progetto

Ogni decisione riporta: scelta, motivo, alternative scartate.

---

## Round 1 — Le basi

### D1. Nome dell'app
**Scelta:** Crucidiano
**Motivo:** breve, originale, unisce "cruciverba" e "quotidiano", funziona come testata di giornale.

### D2. Sfida giornaliera
**Scelta:** No. Partite generate su richiesta, quando l'utente vuole giocare.
**Scartate:** sfida giornaliera per tutti i giochi (A), solo sudoku e crucipuzzle (B).

### D4. Sincronizzazione tra dispositivi
**Scelta:** A — Progressi separati. Ogni dispositivo ha i suoi salvataggi.
**Motivo:** zero complessità per un'app personale su pochi dispositivi.
**Scartate:** esportazione manuale (B), sincronizzazione automatica (C).

### D5. Orientamento
**Scelta:** C — Rotazione libera ovunque, layout ottimizzato per portrait su telefono.
**Motivo:** rispetta le linee guida Android, non sorprende l'utente.
**Scartate:** libero senza ottimizzazione (A), portrait bloccato su telefono (B).

### D6. S Pen nella v1
**Scelta:** A — S Pen come puntatore preciso (selezione, hover, trascinamento). Input lettere/numeri via tastiera.
**Motivo:** quasi gratis da supportare, valore aggiunto nella precisione senza la complessità di ML Kit.
**Scartate:** rimandare tutto alla v2 (B).

### D7. Stile schema parole crociate
**Scelta:** A — Italiano classico (non simmetrico, 2 lettere ammesse, Orizzontali/Verticali).
**Motivo:** è lo stile delle riviste italiane e del progetto web esistente.
**Scartate:** americano (B), ibrido (C).

### D14. Temi crucipuzzle
**Scelta:** C — Misto. Il giocatore sceglie un tema (dalle 18 materie dell'archivio) o gioca con parole casuali.
**Motivo:** varietà e rigiocabilità, l'archivio web ha già le materie taggate.
**Scartate:** solo temi (A), solo materie senza scelta (B).

### D15. Varianti sudoku
**Scelta:** A — Solo 9×9 classico nella v1.
**Motivo:** i 5 livelli di difficoltà coprono un'ampia gamma. Le varianti aggiungono complessità al generatore e all'interfaccia.
**Scartate:** 9×9 + mini (B), 9×9 + varianti (C).

### D19. Stile visivo / texture
**Scelta:** B stilizzato, con riferimento allo stile "inchiostro" di temi-minimal.
**Riferimento:** monocromo, gerarchia con dimensione del testo e filetti sottili, zero decorazione, angoli vivi, nessuna texture di carta. Colore solo per errori. Light: sfondo quasi bianco, testo quasi nero. Dark: sfondo nero, testo chiaro.
**Scartate:** realistico con grana (A), minimalista generico (C).

### D21. Suoni e vibrazione
**Scelta:** B — Solo vibrazione aptica, breve e discreta (come la tastiera Android).
**Motivo:** feedback senza disturbare.
**Scartate:** silenzio totale (A), suoni + vibrazione (C), opzionale (D).

---

## Round 2

*(in corso)*
