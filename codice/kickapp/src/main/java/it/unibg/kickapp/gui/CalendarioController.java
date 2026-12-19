package it.unibg.kickapp.gui;
import java.time.ZoneId;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import it.unibg.kickapp.model.Atleta;
import it.unibg.kickapp.model.Lezione;
import it.unibg.kickapp.model.Prenotazione;
import it.unibg.kickapp.model.enums.Stato;
import it.unibg.kickapp.service.PrenotazioneObserver;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

public class CalendarioController implements PrenotazioneObserver {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("EEE dd/MM");

    @FXML
    private DatePicker dalPicker;

    @FXML
    private DatePicker alPicker;

    @FXML
    private TableView<Lezione> tabellaLezioni;

    @FXML
    private TableColumn<Lezione, String> colData;

    @FXML
    private TableColumn<Lezione, String> colOra;

    @FXML
    private TableColumn<Lezione, String> colDisciplina;

    @FXML
    private TableColumn<Lezione, String> colInsegnante;

    @FXML
    private TableColumn<Lezione, String> colPosti;

    @FXML
    private TableColumn<Lezione, String> colPrenotato;

    @FXML
    private Label messaggioLabel;

    private Atleta atleta;

    @FXML
    private void initialize() {
        atleta = (Atleta) Servizi.AUTENTICAZIONE.getUtenteCorrente();

        colData.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getData().format(FORMATO_DATA)));
        colOra.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getOraInizio().toString()));
        colDisciplina.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDisciplina()));
        colInsegnante.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getInsegnante().getNome() + " " + c.getValue().getInsegnante().getCognome()));
        colPosti.setCellValueFactory(c -> new SimpleStringProperty(testoPosti(c.getValue())));
        colPrenotato.setCellValueFactory(c -> new SimpleStringProperty(
                trovaPrenotazione(c.getValue()) != null ? "Sì" : "No"));

        dalPicker.setValue(LocalDate.now(ZoneId.systemDefault()));
        alPicker.setValue(LocalDate.now().plusDays(7));
        Servizi.PRENOTAZIONI.addObserver(this);
        mostra();
    }

    @FXML
    private void mostra() {
        LocalDate dal = dalPicker.getValue();
        LocalDate al = alPicker.getValue();
        if (dal == null || al == null || al.isBefore(dal)) {
            mostraErrore("Scegli un periodo valido");
            return;
        }
        List<Lezione> lezioni = Servizi.LEZIONI.getCalendario(dal, al);
        lezioni.sort(Comparator.comparing(Lezione::getData).thenComparing(Lezione::getOraInizio));
        tabellaLezioni.setItems(FXCollections.observableArrayList(lezioni));
        messaggioLabel.setText("");
    }

    @FXML
    private void prenota() {
        Lezione l = tabellaLezioni.getSelectionModel().getSelectedItem();
        if (l == null) {
            mostraErrore("Seleziona una lezione");
            return;
        }
        if (l.isTerminata()) {
            mostraErrore("La lezione è già terminata");
            return;
        }
        try {
            Servizi.PRENOTAZIONI.prenota(atleta, l);
            mostraConferma("Prenotazione effettuata");
        } catch (IllegalStateException e) {
            mostraErrore(e.getMessage());
        }
    }

    @FXML
    private void disdici() {
        Lezione l = tabellaLezioni.getSelectionModel().getSelectedItem();
        if (l == null) {
            mostraErrore("Seleziona una lezione");
            return;
        }
        
        // la lezione già terminata non può essere disdetta 
        if (l.isTerminata()) {
            mostraErrore("La lezione è già terminata");
            return;
        }
        
        Prenotazione p = trovaPrenotazione(l);
        if (p == null) {
            mostraErrore("Non sei prenotato a questa lezione");
            return;
        }
        Servizi.PRENOTAZIONI.disdici(p);
        mostraConferma("Prenotazione disdetta");
    }

    @Override
    public void onPrenotazioneModificata(Prenotazione p) {
        tabellaLezioni.refresh();
    }

    private Prenotazione trovaPrenotazione(Lezione l) {
        for (Prenotazione p : l.getPrenotazioni()) {
            if (p.getAtleta() == atleta && p.isAttiva()) {
                return p;
            }
        }
        return null;
    }

    private String testoPosti(Lezione l) {
        if (l.getStato() == Stato.CANCELLATA) {
            return "Cancellata";
        }
        return l.postiDisponibili() + " / " + l.getCapienzaMassima();
    }

    private void mostraErrore(String testo) {
        messaggioLabel.setStyle("-fx-text-fill: #a8261b;");
        messaggioLabel.setText(testo);
    }

    private void mostraConferma(String testo) {
        messaggioLabel.setStyle("-fx-text-fill: #1b6e2a;");
        messaggioLabel.setText(testo);
    }
}