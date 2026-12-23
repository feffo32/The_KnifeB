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
 * Classe principale dell'applicazione JavaFX "The_Knife".
 * <p>
 * Questa classe estende {@link javafx.application.Application} e rappresenta il punto di ingresso
 * per l'avvio dell'interfaccia grafica. Carica la scena iniziale da un file FXML e configura lo stage principale.
 * </p>
 */
public class ClientMain extends Application {
    /**
     * Metodo chiamato automaticamente all'avvio dell'applicazione JavaFX.
     * <p>
     * Carica l'interfaccia grafica definita in {@code startPage.fxml}, imposta la dimensione della finestra,
     * il titolo, e disabilita il ridimensionamento manuale e la massimizzazione automatica.
     * </p>
     *
     * @param stage lo stage principale fornito da JavaFX all'avvio dell'app
     * @throws IOException se si verifica un errore nel caricamento del file FXML
     */

    private static final String SERVER_HOST = "localhost"; // o IP del server / args[0]
    private static final int SERVER_PORT = 9999;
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
     * Metodo main che avvia l'applicazione JavaFX.
     * <p>
     * Questo metodo richiama {@link javafx.application.Application#launch(String...)} per iniziare
     * il ciclo di vita dell'applicazione.
     * </p>
     *
     * @param args eventuali argomenti da riga di comando (non usati)
     */
    public static void main(String[] args) {
        launch();
    }
}