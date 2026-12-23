package com.example.theknife.ClientTK.CommonController;

import com.example.theknife.ClientTK.Servizi.InputValidator;
import com.example.theknife.ClientTK.Servizi.RMIClient;
import com.example.theknife.ClientTK.Servizi.SessionManager;
import com.example.theknife.Exceptions.DeleteException;
import com.example.theknife.Exceptions.InsertException;
import com.example.theknife.Common.interfaces.UtenteInterface;
import com.example.theknife.Common.model.Ristorante;
import com.example.theknife.Common.model.Utente;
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

    protected static List<String> TIPI_CUCINA = List.of("Tutti","Mediterranea", "Italiana", "Giapponese",
            "Francese", "Cinese", "Messicana", "Indiana",
            "Pizzeria", "Di carne", "Di pesce", "Trattoria");

    protected static List<String> TIPI_PREZZI = List.of("Tutti","€", "€€","€€€","€€€€");

    protected static final List<String> TIPI_DELIVERY = List.of("Tutti", "Delivery", "No delivery");

    protected static final List<String> TIPI_BOOKING = List.of("Tutti", "Booking", "No booking online");

    protected static final List<String> TIPI_STELLE = List.of("Tutte", "1+ stella", "2+ stelle", "3+ stelle", "4+ stelle", "5 stelle");

    @FXML
    private ListView<Ristorante> listaRistLabel;
    @FXML
    protected TextField cityField;
    @FXML
    protected ComboBox<String> cuisineBox;
    @FXML
    protected ComboBox<String> priceBox;
    @FXML
    protected ComboBox<String> deliveryBox;
    @FXML
    protected ComboBox<String> bookingBox;
    @FXML
    protected ComboBox<String> starsBox;
    @FXML
    protected Button searchButton;

    @FXML
    private void initialize() {
        // Icona lente di ingrandimento
        searchButton.getStyleClass().add("accent-button");
        Image lenteIngrandimento = new Image(getClass().getResource("/com/example/theknife/icone/lenteIngrandimento.png").toExternalForm());
        ImageView iconView = new ImageView(lenteIngrandimento);
        iconView.setFitWidth(24);
        iconView.setFitHeight(24);
        searchButton.setGraphic(iconView);

        SessionManager.pagina = 0;
        cuisineBox.setItems(FXCollections.observableArrayList(TIPI_CUCINA));

        priceBox.setItems(FXCollections.observableArrayList(TIPI_PREZZI));


        deliveryBox.setItems(FXCollections.observableArrayList(TIPI_DELIVERY));

        bookingBox.setItems(FXCollections.observableArrayList(TIPI_BOOKING));

        starsBox.setItems(FXCollections.observableArrayList(TIPI_STELLE));

        // Ripristino dei filtri se si sta tornando indietro
        if (SessionManager.counter == 1) {
            cityField.setText(SessionManager.luogoNomeStatico);
            cuisineBox.setValue(SessionManager.tipoCucinaStatico != null && !SessionManager.tipoCucinaStatico.isBlank()
                    ? SessionManager.tipoCucinaStatico : null);
            priceBox.setValue(SessionManager.prezzoStatico != null && !SessionManager.prezzoStatico.isBlank()
                    ? SessionManager.prezzoStatico : null);
            deliveryBox.setValue(SessionManager.deliveryStatico == null ? null : (SessionManager.deliveryStatico ? "Delivery" : "No delivery"));
            bookingBox.setValue(SessionManager.bookingStatico == null ? null : (SessionManager.bookingStatico ? "Booking" : "No booking online"));
            starsBox.setValue(formatMediaStelle(SessionManager.mediaStelleStatico));
            printListRist(
                    "/com/example/theknife/ClientTK/Common/dettaglioRistSearch.fxml",
                    "/com/example/theknife/ClientTK/Common/recensioneRistSearch.fxml"
            );
            SessionManager.counter = 0;
        } else {
            printListRistTop10(
                    "/com/example/theknife/ClientTK/Common/dettaglioRistSearch.fxml",
                    "/com/example/theknife/ClientTK/Common/recensioneRistSearch.fxml"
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
     * Recupera via RMI e visualizza nella ListView i ristoranti vicini all'indirizzo e alla città
     * salvati nel profilo dell'utente loggato, seguendo lo stesso criterio di cercaRistorante().
     * Se l'indirizzo completo non produce risultati, effettua un fallback sulla sola città del profilo.
     */
    public void printListRistVicini(String pagDettagli, String pagRecensioni) {
        try {
            SessionManager.counter = 0;
            Utente uteLoggato = SessionManager.getInstance().getUtenteLoggato();
            if (uteLoggato == null) {
                printListRistTop10(pagDettagli, pagRecensioni);
                return;
            }

            String indirizzoCompleto = componiDomicilioUtente(uteLoggato);
            String citta = uteLoggato.getCitta() != null ? uteLoggato.getCitta().trim() : "";

            if (indirizzoCompleto.isEmpty() && citta.isEmpty()) {
                printListRistTop10(pagDettagli, pagRecensioni);
                return;
            }

            String indirizzoOrCitta = !indirizzoCompleto.isEmpty() ? indirizzoCompleto : citta;
            List<Ristorante> vicini = uteService.cercaRistorante(indirizzoOrCitta, null, null, null, null, null);

            // Fallback sulla sola città se l'indirizzo completo (via + civico) non viene risolto da Nominatim
            if ((vicini == null || vicini.isEmpty()) && !citta.isEmpty() && !citta.equalsIgnoreCase(indirizzoOrCitta)) {
                vicini = uteService.cercaRistorante(citta, null, null, null, null, null);
            }

            popolaListaRistoranti(vicini, pagDettagli, pagRecensioni, false);
        } catch (RemoteException e) {
            System.err.println("Errore RMI nel recupero dei ristoranti vicini: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Errore imprevisto nel caricamento dei ristoranti vicini: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private String componiDomicilioUtente(Utente u) {
        StringBuilder sb = new StringBuilder();
        if (u.getIndirizzo() != null && !u.getIndirizzo().isBlank()) {
            sb.append(u.getIndirizzo().trim());
        }
        if (u.getnCivico() != null && !u.getnCivico().isBlank()) {
            if (!sb.isEmpty()) sb.append(" ");
            sb.append(u.getnCivico().trim());
        }
        if (u.getCap() != null && !u.getCap().isBlank()) {
            if (!sb.isEmpty()) sb.append(", ");
            sb.append(u.getCap().trim());
        }
        if (u.getCitta() != null && !u.getCitta().isBlank()) {
            if (!sb.isEmpty()) sb.append(", ");
            sb.append(u.getCitta().trim());
        }
        if (u.getStato() != null && !u.getStato().isBlank()) {
            if (!sb.isEmpty()) sb.append(", ");
            sb.append(u.getStato().trim());
        }
        return sb.toString();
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

        Label emptyLabel = new Label("Nessun ristorante trovato");
        emptyLabel.getStyleClass().add("textNormal");
        listaRistLabel.setPlaceholder(emptyLabel);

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
        Image iconaDettaglio = new Image(getClass().getResource("/com/example/theknife/icone/dettaglio.png").toExternalForm());
        Image iconaRecensioni = new Image(getClass().getResource("/com/example/theknife/icone/recensioni.png").toExternalForm());
        Image cuoreVuoto = new Image(getClass().getResource("/com/example/theknife/icone/cuoreVuoto.png").toExternalForm());
        Image cuorePieno = new Image(getClass().getResource("/com/example/theknife/icone/cuorePieno.png").toExternalForm());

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
                    grid.prefWidthProperty().bind(listaRistLabel.widthProperty().subtract(60));
                    grid.maxWidthProperty().bind(listaRistLabel.widthProperty().subtract(60));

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
                            if (salvaContatori) {
                                SessionManager.counter = 1;
                                SessionManager.counter1 = 1;
                                SessionManager.counter2 = 1;
                            }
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
                        prefButton.getStyleClass().add("accent-button");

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

                        ColumnConstraints col1 = new ColumnConstraints(); col1.setPercentWidth(30);
                        ColumnConstraints col2 = new ColumnConstraints(); col2.setPercentWidth(25);
                        ColumnConstraints col3 = new ColumnConstraints(); col3.setPercentWidth(12);
                        ColumnConstraints col4 = new ColumnConstraints(); col4.setPercentWidth(11);
                        ColumnConstraints col5 = new ColumnConstraints(); col5.setPercentWidth(11);
                        ColumnConstraints col6 = new ColumnConstraints(); col6.setPercentWidth(11);
                        grid.add(prefButton, 5, 0);
                        grid.getColumnConstraints().addAll(col1, col2, col3, col4, col5, col6);
                        grid.getStyleClass().add("grid-list");
                        setGraphic(grid);
                    } else if (SessionManager.pagina == 0) {
                        ColumnConstraints col1 = new ColumnConstraints(); col1.setPercentWidth(34);
                        ColumnConstraints col2 = new ColumnConstraints(); col2.setPercentWidth(28);
                        ColumnConstraints col3 = new ColumnConstraints(); col3.setPercentWidth(14);
                        ColumnConstraints col4 = new ColumnConstraints(); col4.setPercentWidth(12);
                        ColumnConstraints col5 = new ColumnConstraints(); col5.setPercentWidth(12);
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
        goTo(event, "/com/example/theknife/ClientTK/Common/loginPage.fxml");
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
        if (InputValidator.confermaAzione(
                "Conferma chiusura",
                "Sei sicuro di voler chiudere l'applicazione?",
                "Eventuali modifiche non salvate andranno perse.")) {
            System.exit(0);
        }
    }

    @FXML
    private void onSearchClicked() {
        SessionManager.counter = 0;
        printListRist(
                "/com/example/theknife/ClientTK/Common/dettaglioRistSearch.fxml",
                "/com/example/theknife/ClientTK/Common/recensioneRistSearch.fxml"
        );
    }

    @FXML
    public List<Ristorante> cercaRist() throws RemoteException {
        String city = cityField.getText() != null ? cityField.getText().trim() : "";
        String cuisine = cuisineBox.getValue();
        if ("Tutti".equals(cuisine)) {
            cuisine = null;
        }
        String price = priceBox.getValue();
        if ("Tutti".equals(price)) {
            price = null;
        }
        String delivery = deliveryBox.getValue();
        Boolean dev = null;
        if ("Delivery".equals(delivery)) {
            dev = Boolean.TRUE;
        } else if ("No delivery".equals(delivery)) {
            dev = Boolean.FALSE;
        }

        String booking = bookingBox.getValue();
        Boolean bok = null;
        if ("Booking".equals(booking)) {
            bok = Boolean.TRUE;
        } else if ("No booking online".equals(booking)) {
            bok = Boolean.FALSE;
        }

        Double mediaStelle = parseMediaStelle(starsBox != null ? starsBox.getValue() : null);

        if (SessionManager.counter == 0) {
            SessionManager.luogoNomeStatico = city;
            SessionManager.tipoCucinaStatico = cuisine;
            SessionManager.prezzoStatico = price;
            SessionManager.deliveryStatico = dev;
            SessionManager.bookingStatico = bok;
            SessionManager.mediaStelleStatico = mediaStelle;
        }

        List<Ristorante> listaRist;
        if (SessionManager.counter == 0) {
            listaRist = uteService.cercaRistorante(city, cuisine, price, dev, bok, mediaStelle);
        } else {
            listaRist = uteService.cercaRistorante(
                    SessionManager.luogoNomeStatico,
                    SessionManager.tipoCucinaStatico,
                    SessionManager.prezzoStatico,
                    SessionManager.deliveryStatico,
                    SessionManager.bookingStatico,
                    SessionManager.mediaStelleStatico
            );
        }

        if (listaRist == null) {
            return new ArrayList<>();
        }
        return listaRist;
    }

    /**
     * Converte l'etichetta selezionata nella ComboBox delle stelle nella soglia minima numerica.
     */
    protected static Double parseMediaStelle(String valore) {
        if (valore == null || valore.isBlank() || "Tutte".equals(valore)) {
            return null;
        }
        return switch (valore) {
            case "1+ stella" -> 1.0;
            case "2+ stelle" -> 2.0;
            case "3+ stelle" -> 3.0;
            case "4+ stelle" -> 4.0;
            case "5 stelle" -> 5.0;
            default -> null;
        };
    }

    /**
     * Converte una soglia numerica di media stelle nell'etichetta corrispondente della ComboBox.
     */
    protected static String formatMediaStelle(Double mediaStelle) {
        if (mediaStelle == null) {
            return null;
        }
        return switch (mediaStelle.intValue()) {
            case 1 -> "1+ stella";
            case 2 -> "2+ stelle";
            case 3 -> "3+ stelle";
            case 4 -> "4+ stelle";
            case 5 -> "5 stelle";
            default -> null;
        };
    }
}