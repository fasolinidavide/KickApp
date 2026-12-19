package it.unibg.kickapp.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;


import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import it.unibg.kickapp.model.Atleta;
import it.unibg.kickapp.model.Insegnante;
import it.unibg.kickapp.model.enums.StatoAccount;

/**
 * Test di unità per {@link AccountService}: creazione, accettazione,
 * ricerca e rimozione degli account.
 */
class AccountTest {
	private AccountService service;
    private Atleta mario;
    @BeforeEach
    void setUp() {
        service = new AccountService();
        mario = service.creaAccount("Mario", "Rossi", "mario@gmail.com", "123", LocalDate.of(2000, 5, 1));
    }

    @Test
    void nuovoUtenteInAttesa() {
    	setUp();
        assertEquals(StatoAccount.IN_ATTESA, mario.getStato());
        assertTrue(service.getUtenti().contains(mario));
    }

    @Test
    void accettaAtleta() {
    	setUp();
    	service.accettaAtleta(mario);
    	assertEquals(StatoAccount.ATTIVO, mario.getStato());
    }

    @Test
    void rifiutaAtleta() {
    	setUp();
    	service.rifiutaAtleta(mario);
    	assertEquals(StatoAccount.RIFIUTATO, mario.getStato());
    }

    @Test
    void cercaAtletaMaiuscole() {
    	setUp();
    	assertEquals(List.of(mario), service.cercaAtleta("MAR"));
        assertEquals(List.of(mario), service.cercaAtleta("rossi"));
    }

    @Test
    void modificaAtletaAggiornaIDati() {
    	setUp();
        service.modificaAtleta(mario, "Marco", "blu", "marco@gmail.com");
        assertEquals("Marco", mario.getNome());
        assertEquals("blu", mario.getCognome());
        assertEquals("marco@gmail.com", mario.getEmail());
    }

    @Test
    void rimuoviAtleta() {
    	setUp();
        service.rimuoviAtleta(mario);
        assertFalse(service.getUtenti().contains(mario));
    }
    @Test
    void aggiungiInsegnanteConEmailValida() {
        Insegnante luca = service.aggiungiInsegnante("Luca", "bianchi", "marco@gmail.com", "123");
        assertTrue(service.getUtenti().contains(luca));
    }

    @Test
    void aggiungiInsegnanteConEmailNonValidaDaErrore() {
        boolean errore = false;
        try {
            service.aggiungiInsegnante("luca", "bianchi", "ciao", "123");
        } catch (IllegalArgumentException e) {
            errore = true;
        }
        assertTrue(errore);
        assertEquals(1, service.getUtenti().size());
    }
    
}
