/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.ClientTK;

/**
 * Classe di avvio del client TheKnife per l'esecuzione tramite JAR eseguibile.
 * Delega l'inizializzazione a {@link ClientMain} senza estendere direttamente
 * {@code javafx.application.Application}, garantendo il corretto avvio
 * multipiattaforma senza configurazione manuale del module-path JavaFX.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class ClientLauncher {

    /**
     * Avvia l'applicazione client delegando l'esecuzione a {@link ClientMain#main(String[])}.
     *
     * @param args argomenti da riga di comando inoltrati a {@link ClientMain}
     */
    public static void main(String[] args) {
        ClientMain.main(args);
    }
}
