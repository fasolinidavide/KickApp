package it.unibg.kickapp.gui;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.time.ZoneId;
import it.unibg.kickapp.model.Atleta;
import it.unibg.kickapp.model.Insegnante;
import it.unibg.kickapp.model.Lezione;
import it.unibg.kickapp.model.Prenotazione;
import it.unibg.kickapp.model.enums.Cintura;
import it.unibg.kickapp.model.enums.Stato;
import it.unibg.kickapp.model.enums.StatoAccount;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

public class InsegnanteController {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("EEE dd/MM");
    private static final String VERDE = "-fx-text-fill: #1b6e2a;";
    private static final String ROSSO = "-fx-text-fill: #a8261b;";

    @FXML
    private Label nomeUtenteLabel;

    @FXML
    private TableView<Lezione> tabellaLezioni;

    @FXML
    private TableColumn<Lezione, String> colData;

    @FXML
    private TableColumn<Lezione, String> colOra;

    @FXML
    private TableColumn<Lezione, String> colDisciplina;

    @FXML
    private TableColumn<Lezione, String> colIscritti;

    @FXML
    private TableColumn<Lezione, String> colStato;

    @FXML
    private Label iscrittiTitolo;

    @FXML
    private ListView<String> listaIscritti;

    @FXML
    private DatePicker nuovaData;

    @FXML
    private TextField nuovaOra;

    @FXML
    private TextField nuovaDurata;

    @FXML
    private TextField nuovaDisciplina;

    @FXML
    private TextField nuovaCapienza;

    @FXML
    private Label messaggioLezioni;

    @FXML
    private ComboBox<Lezione> comboLezioniTerminate;

    @FXML
    private VBox listaPresenze;

    @FXML
    private Label messaggioPresenze;

    @FXML
    private TextField campoCerca;

    @FXML
    private TableView<Atleta> tabellaAtleti;

    @FXML
    private TableColumn<Atleta, String> colAtleta;

    @FXML
    private TableColumn<Atleta, String> colEmail;

    @FXML
    private TableColumn<Atleta, String> colCinturaAttuale;

    @FXML
    private TableColumn<Atleta, String> colPresenze;

    @FXML
    private ComboBox<Cintura> comboCintura;

    @FXML
    private Label messaggioCintura;

    private Insegnante insegnante;

    @FXML
    private void initialize() {
        insegnante = (Insegnante) Servizi.AUTENTICAZIONE.getUtenteCorrente();
        nomeUtenteLabel.setText("Insegnante · " + insegnante.getNomeCompleto());

        colData.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getData().format(FORMATO_DATA)));
        colOra.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getOraInizio().toString()));
        colDisciplina.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDisciplina()));
        colIscritti.setCellValueFactory(c -> new SimpleStringProperty(
                (c.getValue().getCapienzaMassima() - c.getValue().postiDisponibili()) + " / " + c.getValue().getCapienzaMassima()));
        colStato.setCellValueFactory(c -> new SimpleStringProperty(testoStato(c.getValue())));

        colAtleta.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomeCompleto()));
        colEmail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        colCinturaAttuale.setCellValueFactory(c -> new SimpleStringProperty(nomeCintura(c.getValue().getCinturaAttuale())));
        colPresenze.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().contaPresenza())));

        comboLezioniTerminate.setConverter(new StringConverter<Lezione>() {
            @Override
            public String toString(Lezione l) {
                if (l == null) {
                    return "";
                }
                return l.getData().format(FORMATO_DATA) + " " + l.getOraInizio() + " – " + l.getDisciplina();
            }

            @Override
            public Lezione fromString(String s) {
                return null;
            }
        });

        comboCintura.setItems(FXCollections.observableArrayList(Cintura.values()));
        comboCintura.setConverter(new StringConverter<Cintura>() {
            @Override
            public String toString(Cintura c) {
                return c == null ? "" : nomeCintura(c);
            }

            @Override
            public Cintura fromString(String s) {
                return null;
            }
        });

        aggiornaLezioni();
    }

    private void aggiornaLezioni() {
        List<Lezione> lezioni = new ArrayList<>(insegnante.getLezioni());
        lezioni.sort(Comparator.comparing(Lezione::getData).thenComparing(Lezione::getOraInizio));
        tabellaLezioni.setItems(FXCollections.observableArrayList(lezioni));
        tabellaLezioni.refresh();

        List<Lezione> terminate = new ArrayList<>();
        for (Lezione l : lezioni) {
            if (l.isTerminata() && l.getStato() == Stato.PROGRAMMATA) {
                terminate.add(l);
            }
        }
        comboLezioniTerminate.setItems(FXCollections.observableArrayList(terminate));
    }

    @FXML
    private void aggiorna() {
        aggiornaLezioni();
        iscrittiTitolo.setText("");
        listaIscritti.getItems().clear();
        messaggioLezioni.setText("");
    }

    @FXML
    private void vediIscritti() {
        Lezione l = tabellaLezioni.getSelectionModel().getSelectedItem();
        if (l == null) {
            mostra(messaggioLezioni, "Seleziona una lezione", ROSSO);
            return;
        }
        List<String> nomi = new ArrayList<>();
        for (Atleta a : Servizi.LEZIONI.getIscritti(l)) {
            nomi.add(a.getNomeCompleto());
        }
        iscrittiTitolo.setText("Iscritti – " + l.getData().format(FORMATO_DATA) + " " + l.getOraInizio() + " (" + nomi.size() + ")");
        listaIscritti.setItems(FXCollections.observableArrayList(nomi));
    }

    @FXML
    private void cancellaLezione() {
        Lezione l = tabellaLezioni.getSelectionModel().getSelectedItem();
        if (l == null) {
            mostra(messaggioLezioni, "Seleziona una lezione", ROSSO);
            return;
        }
        if (l.getStato() == Stato.CANCELLATA) {
            mostra(messaggioLezioni, "La lezione è già cancellata", ROSSO);
            return;
        }
        
        // una lezione già terminata non può essere cancellata
        if (l.isTerminata()) {
            mostra(messaggioLezioni, "La lezione è già terminata", ROSSO);
            return;
        }


        Alert conferma = new Alert(Alert.AlertType.CONFIRMATION);
        conferma.setTitle("Cancella lezione");
        conferma.setHeaderText(null);
        conferma.setContentText("Vuoi cancellare la lezione? Le prenotazioni verranno disdette.");
        Optional<ButtonType> scelta = conferma.showAndWait();

        if (scelta.isPresent() && scelta.get() == ButtonType.OK) {
            Servizi.LEZIONI.cancellaLezione(l);
            aggiornaLezioni();
            mostra(messaggioLezioni, "Lezione cancellata", VERDE);
        }
    }

    @FXML
    private void creaLezione() {
        LocalDate data = nuovaData.getValue();
        String disciplina = nuovaDisciplina.getText().trim();
        if (data == null || disciplina.isEmpty() || nuovaOra.getText().isBlank()
                || nuovaDurata.getText().isBlank() || nuovaCapienza.getText().isBlank()) {
            mostra(messaggioLezioni, "Compila tutti i campi", ROSSO);
            return;
        }
        if (data.isBefore(LocalDate.now(ZoneId.systemDefault()))) {
            mostra(messaggioLezioni, "La data non può essere nel passato", ROSSO);
            return;
        }

        try {
            LocalTime ora = LocalTime.parse(nuovaOra.getText().trim());
            
        	if (LocalDateTime.of(data, ora).isBefore(LocalDateTime.now(ZoneId.systemDefault()))) {
        	    mostra(messaggioLezioni, "L'orario è già passato", ROSSO);
        	    return;
        	}
        	
            int durata = Integer.parseInt(nuovaDurata.getText().trim());
            int capienza = Integer.parseInt(nuovaCapienza.getText().trim());

            Servizi.LEZIONI.creaLezione(insegnante, data, ora, durata, disciplina, capienza);
            aggiornaLezioni();
            mostra(messaggioLezioni, "Lezione creata", VERDE);

            nuovaData.setValue(null);
            nuovaOra.clear();
            nuovaDurata.clear();
            nuovaDisciplina.clear();
            nuovaCapienza.clear();
        } catch (DateTimeParseException e) {
            mostra(messaggioLezioni, "Ora non valida, usa il formato HH:mm", ROSSO);
        } catch (NumberFormatException e) {
            mostra(messaggioLezioni, "Durata e capienza devono essere numeri", ROSSO);
        } catch (IllegalArgumentException e) {
            mostra(messaggioLezioni, e.getMessage(), ROSSO);
        }
    }

    @FXML
    private void caricaPrenotati() {
        listaPresenze.getChildren().clear();
        messaggioPresenze.setText("");

        Lezione l = comboLezioniTerminate.getValue();
        if (l == null) {
            return;
        }

        for (Prenotazione p : l.getPrenotazioni()) {
            if (p.isAttiva()) {
                Atleta a = p.getAtleta();
                CheckBox check = new CheckBox(a.getNome() + " " + a.getCognome());
                check.setSelected(p.isPresente());
                check.setUserData(a);

                HBox riga = new HBox(8, check);
                if (!a.isInRegola(l.getData())) {
                    Label avviso = new Label("non in regola");
                    avviso.setStyle(ROSSO + " -fx-font-size: 12px;");
                    riga.getChildren().add(avviso);
                }
                listaPresenze.getChildren().add(riga);
            }
        }

        if (listaPresenze.getChildren().isEmpty()) {
            listaPresenze.getChildren().add(new Label("Nessun atleta prenotato"));
        }
    }

    @FXML
    private void confermaPresenze() {
        Lezione l = comboLezioniTerminate.getValue();
        if (l == null) {
            mostra(messaggioPresenze, "Scegli una lezione", ROSSO);
            return;
        }

        List<Atleta> presenti = new ArrayList<>();
        int totale = 0;
        for (var nodo : listaPresenze.getChildren()) {
            if (nodo instanceof HBox riga && riga.getChildren().get(0) instanceof CheckBox check) {
                totale++;
                if (check.isSelected()) {
                    presenti.add((Atleta) check.getUserData());
                }
            }
        }

        try {
            Servizi.PRENOTAZIONI.registraPresenze(l, presenti);
            mostra(messaggioPresenze, "Presenze registrate: " + presenti.size() + " presenti, "
                    + (totale - presenti.size()) + " assenti", VERDE);
        } catch (IllegalStateException e) {
            mostra(messaggioPresenze, e.getMessage(), ROSSO);
        }
    }

    @FXML
    private void cercaAtleti() {
        List<Atleta> attivi = new ArrayList<>();
        for (Atleta a : Servizi.ACCOUNT.cercaAtleta(campoCerca.getText().trim())) {
            if (a.getStato() == StatoAccount.ATTIVO) {
                attivi.add(a);
            }
        }
        tabellaAtleti.setItems(FXCollections.observableArrayList(attivi));
        messaggioCintura.setText("");
    }

    @FXML
    private void registraPassaggio() {
        Atleta a = tabellaAtleti.getSelectionModel().getSelectedItem();
        Cintura c = comboCintura.getValue();
        if (a == null || c == null) {
            mostra(messaggioCintura, "Seleziona un atleta e una cintura", ROSSO);
            return;
        }
        try {
            Servizi.PROGRESSI.registraPassaggioCintura(a, c, insegnante);
            tabellaAtleti.refresh();
            mostra(messaggioCintura, a.getNome() + " ora è cintura " + nomeCintura(c), VERDE);
        } catch (IllegalArgumentException e) {
            mostra(messaggioCintura, e.getMessage(), ROSSO);
        }
    }

    @FXML
    private void esci() {
        Servizi.AUTENTICAZIONE.logout();
        Navigazione.vai("login.fxml");
    }

    private String testoStato(Lezione l) {
        if (l.getStato() == Stato.CANCELLATA) {
            return "Cancellata";
        }
        return l.isTerminata() ? "Terminata" : "Programmata";
    }

    private String nomeCintura(Cintura c) {
        String nome = c.name();
        return nome.charAt(0) + nome.substring(1).toLowerCase();
    }

    private void mostra(Label label, String testo, String stile) {
        label.setStyle(stile);
        label.setText(testo);
    }
}