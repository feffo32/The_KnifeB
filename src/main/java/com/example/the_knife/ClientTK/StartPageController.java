package com.example.the_knife.ClientTK;

import com.example.the_knife.Exceptions.DeleteException;
import com.example.the_knife.Exceptions.InsertException;
import com.example.the_knife.common.interfaces.UtenteInterface;
import com.example.the_knife.common.model.Ristorante;
import com.example.the_knife.common.model.Utente;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.rmi.RemoteException;
import java.util.*;

/**
 * Controller della schermata iniziale dell'applicazione.
 * Si occupa dell'inizializzazione dell'interfaccia, della gestione dei filtri e della ricerca dei ristoranti tramite RMI.
 */
public class StartPageController {

    protected UtenteInterface uteService = RMIClient.getUtenteService();

    @FXML
    private ListView<Ristorante> listaRistLabel;
    @FXML
    private TextField cityField;
    @FXML
    private ComboBox<String> cuisineBox;
    @FXML
    private ComboBox<String> priceBox;
    @FXML
    private ComboBox<String> deliveryBox;
    @FXML
    private ComboBox<String> bookingBox;
    @FXML
    private Button searchButton;

    @FXML
    private void initialize() {
        // Icona lente di ingrandimento
        searchButton.getStyleClass().add("accent-button");
        Image lenteIngrandimento = new Image(getClass().getResource("/com/example/the_knife/icone/lenteIngrandimento.png").toExternalForm());
        ImageView iconView = new ImageView(lenteIngrandimento);
        iconView.setFitWidth(24);
        iconView.setFitHeight(24);
        searchButton.setGraphic(iconView);

        SessionManager.pagina = 0;
        cuisineBox.setItems(FXCollections.observableArrayList(
                "Mediterranea", "Italiana", "Giapponese",
                "Francese", "Cinese", "Messicana", "Indiana"));
        cuisineBox.setMaxWidth(60);

        priceBox.setItems(FXCollections.observableArrayList(
                "€", "€€", "€€€", "€€€€"));
        priceBox.setMaxWidth(60);

        deliveryBox.setItems(FXCollections.observableArrayList(
                "Delivery", "No delivery"));
        deliveryBox.setMaxWidth(60);

        bookingBox.setItems(FXCollections.observableArrayList(
                "Booking", "No booking online"));
        bookingBox.setMaxWidth(60);

        // Ripristino dei filtri se si sta tornando indietro
        if (SessionManager.counter == 1) {
            cityField.setText(SessionManager.luogoNomeStatico);
            cuisineBox.setValue(SessionManager.tipoCucinaStatico);
            priceBox.setValue(SessionManager.prezzoStatico);
            deliveryBox.setValue(SessionManager.deliveryStatico ? "Delivery" : "No delivery");
            bookingBox.setValue(SessionManager.bookingStatico ? "Booking" : "No booking online");
            printListRist(
                    "/com/example/the_knife/ClientTK/dettaglioRistoranteSearch.fxml",
                    "/com/example/the_knife/ClientTK/recensioneRistoranteSearch.fxml"
            );
        } else {
            deliveryBox.getSelectionModel().selectFirst();
            bookingBox.getSelectionModel().selectFirst();
            printListRistTop10(
                    "/com/example/the_knife/ClientTK/dettaglioRistoranteSearch.fxml",
                    "/com/example/the_knife/ClientTK/recensioneRistoranteSearch.fxml"
            );
        }
    }

    /**
     * Recupera via RMI e visualizza nella ListView i 10 ristoranti migliori.
     * Mantiene la firma a 2 parametri per compatibilità con le dashboard figlie.
     */
    public void printListRistTop10(String pagDettagli, String pagRecensioni) {
        try {
            SessionManager.counter = 0;
            List<Ristorante> top10 = uteService.cercaTop10();
            popolaListaRistoranti(top10, pagDettagli, pagRecensioni, false);
        } catch (RemoteException e) {
            System.err.println("Errore RMI nel recupero della Top 10 ristoranti: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Errore imprevisto nel caricamento della Top 10: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Popola la ListView con i ristoranti filtrati ottenuti tramite RMI.
     */
    public void printListRist(String pagDettagli, String pagRecensioni) {
        try {
            List<Ristorante> mieiRistoranti = cercaRist();
            popolaListaRistoranti(mieiRistoranti, pagDettagli, pagRecensioni, true);
        } catch (RemoteException e) {
            System.err.println("Errore RMI nella ricerca dei ristoranti: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Errore imprevisto durante la ricerca: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Metodo helper comune per evitare di duplicare la CellFactory tra Top 10 e ricerca filtrata.
     */
    private void popolaListaRistoranti(List<Ristorante> ristoranti, String pagDettagli, String pagRecensioni, boolean salvaContatori) {
        if (ristoranti == null) {
            ristoranti = Collections.emptyList();
        }
        listaRistLabel.setItems(FXCollections.observableArrayList(ristoranti));

        // Recupero i preferiti dell'utente UNA SOLA VOLTA prima di disegnare le celle
        Utente uteLoggato = SessionManager.getInstance().getUtenteLoggato();
        Set<Integer> preferitiIds = new HashSet<>();
        if ((SessionManager.pagina == 1 || SessionManager.pagina == 2) && uteLoggato != null) {
            try {
                List<Ristorante> prefList = uteService.prefUte(uteLoggato.getIdUtente());
                if (prefList != null) {
                    for (Ristorante pref : prefList) {
                        preferitiIds.add(pref.getIdRistorante());
                    }
                }
            } catch (RemoteException e) {
                System.err.println("Errore RMI nel recupero dei preferiti: " + e.getMessage());
                e.printStackTrace();
            }
        }

        // Carico le icone una sola volta invece che ad ogni cella
        Image iconaDettaglio = new Image(getClass().getResource("/com/example/the_knife/icone/dettaglio.png").toExternalForm());
        Image iconaRecensioni = new Image(getClass().getResource("/com/example/the_knife/icone/recensioni.png").toExternalForm());
        Image cuoreVuoto = new Image(getClass().getResource("/com/example/the_knife/icone/cuoreVuoto.png").toExternalForm());
        Image cuorePieno = new Image(getClass().getResource("/com/example/the_knife/icone/cuorePieno.png").toExternalForm());

        if (!listaRistLabel.getStyleClass().contains("list-rist3")) {
            listaRistLabel.getStyleClass().add("list-rist3");
        }

        listaRistLabel.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Ristorante ristorante, boolean empty) {
                super.updateItem(ristorante, empty);
                if (empty || ristorante == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    GridPane grid = new GridPane();
                    grid.setHgap(10);
                    grid.setVgap(5);
                    grid.setPadding(new Insets(5));

                    Label nomeLabel = new Label(ristorante.getNome());
                    nomeLabel.getStyleClass().add("textNormal");

                    Label cucinaLabel = new Label(ristorante.getTipoCucina());
                    cucinaLabel.getStyleClass().add("textNormal");

                    Label ratingLabel = new Label(String.valueOf(ristorante.getMediaRecensioni()));
                    ratingLabel.getStyleClass().add("textNormal");

                    // Bottone Dettaglio
                    Button dettaglioButton = new Button();
                    dettaglioButton.getStyleClass().add("accent-button");
                    ImageView iconView3 = new ImageView(iconaDettaglio);
                    iconView3.setFitWidth(24);
                    iconView3.setFitHeight(24);
                    dettaglioButton.setGraphic(iconView3);
                    dettaglioButton.setOnAction(e -> {
                        try {
                            SessionManager.getInstance().setRistoranteSelezionato(ristorante);
                            if (salvaContatori) {
                                SessionManager.counter = 1;
                                SessionManager.counter1 = 1;
                                SessionManager.counter2 = 1;
                            }
                            goTo(e, pagDettagli);
                        } catch (IOException ex) {
                            throw new RuntimeException(ex);
                        }
                    });

                    // Bottone Recensioni
                    Button recensioneButton = new Button();
                    recensioneButton.getStyleClass().add("accent-button");
                    ImageView iconView4 = new ImageView(iconaRecensioni);
                    iconView4.setFitWidth(24);
                    iconView4.setFitHeight(24);
                    recensioneButton.setGraphic(iconView4);
                    recensioneButton.setOnAction(e -> {
                        try {
                            SessionManager.getInstance().setRistoranteSelezionato(ristorante);
                            goTo(e, pagRecensioni);
                        } catch (IOException ex) {
                            throw new RuntimeException(ex);
                        }
                    });

                    grid.add(nomeLabel, 0, 0);
                    grid.add(cucinaLabel, 1, 0);
                    grid.add(ratingLabel, 2, 0);
                    grid.add(dettaglioButton, 3, 0);
                    grid.add(recensioneButton, 4, 0);

                    if ((SessionManager.pagina == 2 || SessionManager.pagina == 1) && uteLoggato != null) {
                        Button prefButton = new Button();
                        prefButton.getStyleClass().add("cuore-button");

                        boolean isPref = preferitiIds.contains(ristorante.getIdRistorante());
                        ImageView iconView2 = new ImageView(isPref ? cuorePieno : cuoreVuoto);
                        iconView2.setFitWidth(24);
                        iconView2.setFitHeight(24);
                        prefButton.setGraphic(iconView2);

                        prefButton.setOnAction(e -> {
                            try {
                                int idUtente = uteLoggato.getIdUtente();
                                if (preferitiIds.contains(ristorante.getIdRistorante())) {
                                    uteService.removePrefe(ristorante, idUtente);
                                    preferitiIds.remove(ristorante.getIdRistorante());
                                    iconView2.setImage(cuoreVuoto);
                                } else {
                                    uteService.addPrefe(ristorante, idUtente);
                                    preferitiIds.add(ristorante.getIdRistorante());
                                    iconView2.setImage(cuorePieno);
                                }
                            } catch (RemoteException | DeleteException | InsertException ex) {
                                ex.printStackTrace();
                            }
                        });

                        ColumnConstraints col1 = new ColumnConstraints(); col1.setPercentWidth(35);
                        ColumnConstraints col2 = new ColumnConstraints(); col2.setPercentWidth(35);
                        ColumnConstraints col3 = new ColumnConstraints(); col3.setPercentWidth(20);
                        ColumnConstraints col4 = new ColumnConstraints(); col4.setPercentWidth(25);
                        ColumnConstraints col5 = new ColumnConstraints(); col5.setPercentWidth(25);
                        ColumnConstraints col6 = new ColumnConstraints(); col6.setPercentWidth(25);
                        grid.add(prefButton, 5, 0);
                        grid.getColumnConstraints().addAll(col1, col2, col3, col4, col5, col6);
                        grid.getStyleClass().add("grid-list");
                        setGraphic(grid);
                    } else if (SessionManager.pagina == 0) {
                        ColumnConstraints col1 = new ColumnConstraints(); col1.setPercentWidth(35);
                        ColumnConstraints col2 = new ColumnConstraints(); col2.setPercentWidth(35);
                        ColumnConstraints col3 = new ColumnConstraints(); col3.setPercentWidth(25);
                        ColumnConstraints col4 = new ColumnConstraints(); col4.setPercentWidth(35);
                        ColumnConstraints col5 = new ColumnConstraints(); col5.setPercentWidth(35);
                        grid.getColumnConstraints().addAll(col1, col2, col3, col4, col5);
                        grid.getStyleClass().add("grid-list");
                        setGraphic(grid);
                    }
                }
            }
        });
    }

    @FXML
    private void goToLogin(ActionEvent event) throws IOException {
        goTo(event, "/com/example/the_knife/ClientTK/loginPage.fxml");
    }

    @FXML
    public void goTo(ActionEvent event, String location) throws IOException {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(location));
            Scene scene = new Scene(loader.load(), 900, 750);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("The_Knife");
            stage.setResizable(false);
            stage.setMaximized(false);
            stage.show();
        } catch (IOException e) {
            System.err.println("Errore nel caricamento del file FXML: " + location);
            e.printStackTrace();
        } catch (NullPointerException e) {
            System.err.println("Il path al file FXML è nullo o errato: " + location);
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Errore imprevisto:");
            e.printStackTrace();
        }
    }

    @FXML
    public void closeProgram(ActionEvent event) {
        System.exit(0);
    }

    @FXML
    private void onSearchClicked() {
        SessionManager.counter = 0;
        printListRist(
                "/com/example/the_knife/ClientTK/dettaglioRistoranteSearch.fxml",
                "/com/example/the_knife/ClientTK/recensioneRistoranteSearch.fxml"
        );
    }

    public void ordinaRist(List<Ristorante> risultati) {
        if (risultati != null && risultati.size() > 1) {
            quickSort(risultati, 0, risultati.size() - 1);
        }
    }

    private void quickSort(List<Ristorante> lista, int low, int high) {
        if (low < high) {
            int pivotIndex = partition(lista, low, high);
            quickSort(lista, low, pivotIndex - 1);
            quickSort(lista, pivotIndex + 1, high);
        }
    }

    private int partition(List<Ristorante> lista, int low, int high) {
        Ristorante pivot = lista.get(high);
        int i = low - 1;

        for (int j = low; j < high; j++) {
            Ristorante current = lista.get(j);
            if (current.getMediaRecensioni() > pivot.getMediaRecensioni() ||
                    (current.getMediaRecensioni() == pivot.getMediaRecensioni() && current.getNumRecensioni() > pivot.getNumRecensioni())) {
                i++;
                Collections.swap(lista, i, j);
            }
        }
        Collections.swap(lista, i + 1, high);
        return i + 1;
    }

    @FXML
    public List<Ristorante> cercaRist() throws RemoteException {
        String city = cityField.getText() != null ? cityField.getText().trim() : "";
        String cuisine = cuisineBox.getValue();
        String price = priceBox.getValue();
        String delivery = deliveryBox.getValue();
        String booking = bookingBox.getValue();
        boolean dev = "Delivery".equals(delivery);
        boolean bok = "Booking".equals(booking);

        if (SessionManager.counter == 0) {
            SessionManager.luogoNomeStatico = city;
            SessionManager.tipoCucinaStatico = cuisine;
            SessionManager.prezzoStatico = price;
            SessionManager.deliveryStatico = dev;
            SessionManager.bookingStatico = bok;
        }

        List<Ristorante> listaRist;
        if (SessionManager.counter == 0) {
            listaRist = uteService.cercaRistorante(city, cuisine, price, dev, bok);
        } else {
            listaRist = uteService.cercaRistorante(
                    SessionManager.luogoNomeStatico,
                    SessionManager.tipoCucinaStatico,
                    SessionManager.prezzoStatico,
                    SessionManager.deliveryStatico,
                    SessionManager.bookingStatico
            );
        }

        if (listaRist == null) {
            return new ArrayList<>();
        }
        if (!listaRist.isEmpty()) {
            ordinaRist(listaRist);
        }
        return listaRist;
    }
}