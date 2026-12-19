package it.unibg.kickapp.gui;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.time.ZoneId;
import it.unibg.kickapp.model.Abbonamento;
import it.unibg.kickapp.model.Atleta;
import it.unibg.kickapp.model.CertificatoMedico;
import it.unibg.kickapp.model.Insegnante;
import it.unibg.kickapp.model.Utente;
import it.unibg.kickapp.model.enums.StatoAccount;
import it.unibg.kickapp.model.enums.TipoAbbonamento;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import it.unibg.kickapp.model.Lezione;
import it.unibg.kickapp.model.Prenotazione;
import it.unibg.kickapp.model.enums.Stato;

public class AdminController {

    private static final String VERDE = "-fx-text-fill: #1b6e2a;";
    private static final String ROSSO = "-fx-text-fill: #a8261b;";

    @FXML
    private Label nomeUtenteLabel;

    @FXML
    private TableView<Atleta> tabellaRichieste;

    @FXML
    private TableColumn<Atleta, String> colRichiestaNome;

    @FXML
    private TableColumn<Atleta, String> colRichiestaEmail;

    @FXML
    private TableColumn<Atleta, String> colRichiestaNascita;

    @FXML
    private Label messaggioRichieste;

    @FXML
    private TableView<Atleta> tabellaAtleti;

    @FXML
    private TableColumn<Atleta, String> colAtletaNome;

    @FXML
    private TableColumn<Atleta, String> colAtletaEmail;

    @FXML
    private TableColumn<Atleta, String> colAtletaStato;

    @FXML
    private TableColumn<Atleta, String> colAtletaAbbonamento;

    @FXML
    private TableColumn<Atleta, String> colAtletaCertificato;

    @FXML
    private DatePicker scadenzaCertificato;

    @FXML
    private ComboBox<TipoAbbonamento> tipoAbbonamento;

    @FXML
    private TextField importoAbbonamento;

    @FXML
    private Label messaggioAtleti;

    @FXML
    private TableView<Insegnante> tabellaInsegnanti;

    @FXML
    private TableColumn<Insegnante, String> colInsegnanteNome;

    @FXML
    private TableColumn<Insegnante, String> colInsegnanteEmail;

    @FXML
    private TextField nuovoNome;

    @FXML
    private TextField nuovoCognome;

    @FXML
    private TextField nuovaEmail;

    @FXML
    private TextField nuovaPassword;

    @FXML
    private Label messaggioInsegnanti;

    @FXML
    private void initialize() {
        Utente admin = Servizi.AUTENTICAZIONE.getUtenteCorrente();
        nomeUtenteLabel.setText("Amministratore · " + admin.getNome() + " " + admin.getCognome());

        colRichiestaNome.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomeCompleto()));
        colRichiestaEmail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        colRichiestaNascita.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDataNascita().toString()));

        colAtletaNome.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomeCompleto()));
        colAtletaEmail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        colAtletaStato.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStato().toString()));
        colAtletaAbbonamento.setCellValueFactory(c -> new SimpleStringProperty(statoAbbonamento(c.getValue())));
        colAtletaCertificato.setCellValueFactory(c -> new SimpleStringProperty(statoCertificato(c.getValue())));

        colInsegnanteNome.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomeCompleto()));
        colInsegnanteEmail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));

        tipoAbbonamento.setItems(FXCollections.observableArrayList(TipoAbbonamento.values()));
        tipoAbbonamento.setValue(TipoAbbonamento.MENSILE);

        aggiornaTabelle();
    }

    private void aggiornaTabelle() {
        List<Atleta> inAttesa = new ArrayList<>();
        List<Atleta> atleti = new ArrayList<>();
        List<Insegnante> insegnanti = new ArrayList<>();

        for (Utente u : Servizi.ACCOUNT.getUtenti()) {
            if (u instanceof Atleta a) {
                atleti.add(a);
                if (a.getStato() == StatoAccount.IN_ATTESA) {
                    inAttesa.add(a);
                }
            } else if (u instanceof Insegnante i) {
                insegnanti.add(i);
            }
        }

        tabellaRichieste.setItems(FXCollections.observableArrayList(inAttesa));
        tabellaAtleti.setItems(FXCollections.observableArrayList(atleti));
        tabellaInsegnanti.setItems(FXCollections.observableArrayList(insegnanti));
        tabellaRichieste.refresh();
        tabellaAtleti.refresh();
        tabellaInsegnanti.refresh();
    }

    @FXML
    private void accetta() {
        Atleta a = tabellaRichieste.getSelectionModel().getSelectedItem();
        if (a == null) {
            mostra(messaggioRichieste, "Seleziona una richiesta", ROSSO);
            return;
        }
        Servizi.ACCOUNT.accettaAtleta(a);
        aggiornaTabelle();
        mostra(messaggioRichieste, a.getNome() + " è stato accettato", VERDE);
    }

    @FXML
    private void rifiuta() {
        Atleta a = tabellaRichieste.getSelectionModel().getSelectedItem();
        if (a == null) {
            mostra(messaggioRichieste, "Seleziona una richiesta", ROSSO);
            return;
        }
        Servizi.ACCOUNT.rifiutaAtleta(a);
        aggiornaTabelle();
        mostra(messaggioRichieste, a.getNome() + " è stato rifiutato", VERDE);
    }

    @FXML
    private void registraCertificato() {
        Atleta a = tabellaAtleti.getSelectionModel().getSelectedItem();
        LocalDate scadenza = scadenzaCertificato.getValue();
        if (a == null || scadenza == null) {
            mostra(messaggioAtleti, "Seleziona un atleta e la data di scadenza", ROSSO);
            return;
        }
        try {
            Servizi.POSIZIONE.registraCertificato(a, LocalDate.now(ZoneId.systemDefault()), scadenza);
            aggiornaTabelle();
            mostra(messaggioAtleti, "Certificato registrato per " + a.getNome(), VERDE);
        } catch (IllegalArgumentException e) {
            mostra(messaggioAtleti, e.getMessage(), ROSSO);
        }
    }

    @FXML
    private void rinnovaAbbonamento() {
        Atleta a = tabellaAtleti.getSelectionModel().getSelectedItem();
        TipoAbbonamento tipo = tipoAbbonamento.getValue();
        if (a == null || tipo == null) {
            mostra(messaggioAtleti, "Seleziona un atleta e il tipo di abbonamento", ROSSO);
            return;
        }
        try {
            double importo = Double.parseDouble(importoAbbonamento.getText().trim().replace(',', '.'));
            
            // quando veniva inserito un non numero o un importo negativo il programma continuava ad andare
            if (!Double.isFinite(importo) || importo <= 0) {
                mostra(messaggioAtleti, "L'importo deve essere maggiore di zero", ROSSO);
                return;
            }
            
            Servizi.POSIZIONE.rinnovaAbbonamento(a, tipo, LocalDate.now(ZoneId.systemDefault()), importo);
            aggiornaTabelle();
            mostra(messaggioAtleti, "Abbonamento rinnovato per " + a.getNome(), VERDE);
        } catch (NumberFormatException e) {
            mostra(messaggioAtleti, "Importo non valido", ROSSO);
        }
    }

    @FXML
    private void rimuoviAtleta() {
        Atleta a = tabellaAtleti.getSelectionModel().getSelectedItem();
        if (a == null) {
            mostra(messaggioAtleti, "Seleziona un atleta", ROSSO);
            return;
        }
        // testando, eliminando l'atleta le sue prenotazioni non venivano eliminate
        for (Prenotazione p : a.getPrenotazioni()) {
            if (p.isAttiva() && !p.getLezione().isTerminata()) {
                Servizi.PRENOTAZIONI.disdici(p);
            }
        }
        
        Servizi.ACCOUNT.rimuoviAtleta(a);
        aggiornaTabelle();
        mostra(messaggioAtleti, a.getNome() + " è stato rimosso", VERDE);
    }

    @FXML
    private void aggiungiInsegnante() {
        String nome = nuovoNome.getText().trim();
        String cognome = nuovoCognome.getText().trim();
        String email = nuovaEmail.getText().trim();
        String password = nuovaPassword.getText();
        if (nome.isEmpty() || cognome.isEmpty() || email.isEmpty() || password.isEmpty()) {
            mostra(messaggioInsegnanti, "Compila tutti i campi", ROSSO);
            return;
        }
        
        // si poteva inseire anche una non mail
        if (!email.contains("@")) {
            mostra(messaggioInsegnanti, "Email non valida", ROSSO);
            return;
        }
        
        for (Utente u : Servizi.ACCOUNT.getUtenti()) {
            if (u.getEmail().equalsIgnoreCase(email)) {
                mostra(messaggioInsegnanti, "Email già usata", ROSSO);
                return;
            }
        }
        Servizi.ACCOUNT.aggiungiInsegnante(nome, cognome, email, password);
        aggiornaTabelle();
        mostra(messaggioInsegnanti, "Insegnante aggiunto", VERDE);
        nuovoNome.clear();
        nuovoCognome.clear();
        nuovaEmail.clear();
        nuovaPassword.clear();
    }

    @FXML
    private void rimuoviInsegnante() {
        Insegnante i = tabellaInsegnanti.getSelectionModel().getSelectedItem();
        if (i == null) {
            mostra(messaggioInsegnanti, "Seleziona un insegnante", ROSSO);
            return;
        }
        // testando, eliminando l'insegnante le sue lezionis non venivano eliminate
        for (Lezione l : i.getLezioni()) {
            if (l.getStato() == Stato.PROGRAMMATA && !l.isTerminata()) {
                Servizi.LEZIONI.cancellaLezione(l);
            }
        }
        
        Servizi.ACCOUNT.rimuoviInsegnante(i);
        aggiornaTabelle();
        mostra(messaggioInsegnanti, i.getNome() + " è stato rimosso", VERDE);
    }

    @FXML
    private void esci() {
        Servizi.AUTENTICAZIONE.logout();
        Navigazione.vai("login.fxml");
    }

    private String statoAbbonamento(Atleta a) {
        Abbonamento ab = Servizi.POSIZIONE.getStatoAbbonamento(a);
        if (ab == null) {
            return "Nessuno";
        }
        return ab.isValido(LocalDate.now(ZoneId.systemDefault())) ? "Valido" : "Scaduto";
    }

    private String statoCertificato(Atleta a) {
        CertificatoMedico c = Servizi.POSIZIONE.getStatoCertificato(a);
        if (c == null) {
            return "Nessuno";
        }
        return c.isValido(LocalDate.now(ZoneId.systemDefault())) ? "Valido" : "Scaduto";
    }

    private void mostra(Label label, String testo, String stile) {
        label.setStyle(stile);
        label.setText(testo);
    }
}