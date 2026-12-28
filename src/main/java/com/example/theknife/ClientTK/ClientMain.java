/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.ClientTK;

import com.example.theknife.ClientTK.Servizi.RMIClient;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Punto di ingresso del client JavaFX della piattaforma TheKnife.
 * Stabilisce la connessione al server RMI tramite {@link RMIClient} e avvia
 * l'interfaccia grafica caricando la schermata iniziale {@code startPage.fxml}.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class ClientMain extends Application {

    private static final String SERVER_HOST = "localhost"; // o IP del server / args[0]
    private static final int SERVER_PORT = 9999;

    /**
     * Avvia l'interfaccia grafica JavaFX connettendosi prima al registro RMI del server
     * e caricando poi la scena iniziale {@code startPage.fxml} sullo stage principale.
     *
     * @param stage stage principale fornito da JavaFX all'avvio
     * @throws IOException se si verifica un errore nel caricamento del file FXML
     */
    @Override
    public void start(Stage stage) throws IOException {

        try {
            RMIClient.connect(SERVER_HOST, SERVER_PORT);
        } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Errore di connessione");
            alert.setHeaderText("Impossibile connettersi al server TheKnife");
            alert.setContentText("Verifica che il server sia avviato su " + SERVER_HOST + ":" + SERVER_PORT);
            alert.showAndWait();
            Platform.exit();
            return;
        }


        FXMLLoader fxmlLoader = new FXMLLoader(ClientMain.class.getResource("/com/example/theknife/ClientTK/Common/startPage.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 900, 750);
        stage.setTitle("The_Knife");
        stage.setScene(scene);
        stage.setResizable(false); // Impedisce il resize manuale
        stage.setMaximized(false); // Impedisce l'avvio in modalità massimizzata
        stage.show();
    }

    /**
     * Avvia l'applicazione client richiamando il ciclo di vita JavaFX.
     *
     * @param args argomenti da riga di comando (non utilizzati)
     */
    public static void main(String[] args) {
        launch();
    }
}