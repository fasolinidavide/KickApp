package it.unibg.kickapp.gui;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import it.unibg.kickapp.model.Abbonamento;
import it.unibg.kickapp.model.Atleta;
import it.unibg.kickapp.model.CertificatoMedico;
import it.unibg.kickapp.model.PassaggioCintura;

public class AtletaController {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String VERDE = "-fx-text-fill: #1b6e2a; -fx-font-weight: bold;";
    private static final String ROSSO = "-fx-text-fill: #a8261b; -fx-font-weight: bold;";

    @FXML
    private Label nomeUtenteLabel;

    @FXML
    private Label abbonamentoTipoLabel;

    @FXML
    private Label abbonamentoDateLabel;

    @FXML
    private Label abbonamentoStatoLabel;

    @FXML
    private Label certificatoDateLabel;

    @FXML
    private Label certificatoStatoLabel;

    @FXML
    private Label statoComplessivoLabel;

    @FXML
    private Label presenzeLabel;

    @FXML
    private Label cinturaLabel;

    @FXML
    private TableView<PassaggioCintura> tabellaCinture;

    @FXML
    private TableColumn<PassaggioCintura, String> colDataCintura;

    @FXML
    private TableColumn<PassaggioCintura, String> colCintura;

    @FXML
    private TableColumn<PassaggioCintura, String> colInsegnante;

    private Atleta atleta;

    @FXML
    private void initialize() {
        atleta = (Atleta) Servizi.AUTENTICAZIONE.getUtenteCorrente();
        nomeUtenteLabel.setText("Atleta · " + atleta.getNome() + " " + atleta.getCognome());

        colDataCintura.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getData().format(FORMATO_DATA)));
        colCintura.setCellValueFactory(c -> new SimpleStringProperty(nomeCintura(c.getValue().getNuovaCintura().name())));
        colInsegnante.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getInsegnante().getNome() + " " + c.getValue().getInsegnante().getCognome()));

        mostraPosizione();
        mostraProgressi();
    }

    private void mostraPosizione() {
        LocalDate oggi = LocalDate.now();

        Abbonamento ab = Servizi.POSIZIONE.getStatoAbbonamento(atleta);
        if (ab == null) {
            abbonamentoTipoLabel.setText("Nessun abbonamento");
            abbonamentoDateLabel.setText("");
            abbonamentoStatoLabel.setText("Mancante");
            abbonamentoStatoLabel.setStyle(ROSSO);
        } else {
            abbonamentoTipoLabel.setText("Tipo: " + nomeCintura(ab.getTipo().name()) + " · " + String.format("%.2f €", ab.getImporto()));
            abbonamentoDateLabel.setText("Dal " + ab.getDataInizio().format(FORMATO_DATA) + " al " + ab.getDataScadenza().format(FORMATO_DATA));
            impostaStato(abbonamentoStatoLabel, ab.isValido(oggi));
        }

        CertificatoMedico c = Servizi.POSIZIONE.getStatoCertificato(atleta);
        if (c == null) {
            certificatoDateLabel.setText("Nessun certificato registrato");
            certificatoStatoLabel.setText("Mancante");
            certificatoStatoLabel.setStyle(ROSSO);
        } else {
            certificatoDateLabel.setText("Rilasciato il " + c.getDataRilascio().format(FORMATO_DATA) + ", scade il " + c.getDataScadenza().format(FORMATO_DATA));
            impostaStato(certificatoStatoLabel, c.isValido(oggi));
        }

        if (atleta.isInRegola(oggi)) {
            statoComplessivoLabel.setText("In regola: puoi prenotare le lezioni");
            statoComplessivoLabel.setStyle(VERDE);
        } else {
            statoComplessivoLabel.setText("Non in regola: le prenotazioni sono bloccate");
            statoComplessivoLabel.setStyle(ROSSO);
        }
    }

    private void mostraProgressi() {
        presenzeLabel.setText(String.valueOf(Servizi.PROGRESSI.getTotalePresenze(atleta)));
        cinturaLabel.setText(nomeCintura(atleta.getCinturaAttuale().name()));
        tabellaCinture.setItems(FXCollections.observableArrayList(Servizi.PROGRESSI.getStoricoCinture(atleta)));
    }

    private void impostaStato(Label label, boolean valido) {
        label.setText(valido ? "Valido" : "Scaduto");
        label.setStyle(valido ? VERDE : ROSSO);
    }

    private String nomeCintura(String nome) {
        return nome.charAt(0) + nome.substring(1).toLowerCase();
    }

    @FXML
    private void esci() {
        Servizi.AUTENTICAZIONE.logout();
        Navigazione.vai("login.fxml");
    }
}