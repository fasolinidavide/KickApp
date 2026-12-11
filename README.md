# KickApp

Applicazione per la gestione di una palestra di kickboxing: atleti, insegnanti, lezioni, prenotazioni, abbonamenti, certificati medici e passaggi di cintura.

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-21-1F6FEB?style=for-the-badge)
![H2](https://img.shields.io/badge/H2-Embedded-0E5A8A?style=for-the-badge)
![JUnit5](https://img.shields.io/badge/JUnit-5-25A162?style=for-the-badge&logo=junit5&logoColor=white)

Progetto per il corso di **Ingegneria del Software** — Anno Accademico 2026/2027
Docenti: Prof. Angelo Gargantini · Dott.ssa Silvia Bonfanti
Università degli Studi di Bergamo

## Indice

- [Panoramica del progetto](#panoramica-del-progetto)
- [Funzionalità principali](#funzionalità-principali)
- [Struttura del repository](#struttura-del-repository)
- [Indice della documentazione](#indice-della-documentazione)
- [Tecnologie e strumenti utilizzati](#tecnologie-e-strumenti-utilizzati)
- [Come compilare ed eseguire](#come-compilare-ed-eseguire)
- [Credenziali demo](#credenziali-demo)
- [Il team](#il-team)

## Panoramica del progetto

KickApp è un'applicazione desktop in Java pensata per una palestra di kickboxing. Serve a sostituire la gestione su carta: gli atleti si registrano e prenotano le lezioni, gli insegnanti gestiscono le lezioni e le presenze, l'amministratore approva gli account e tiene sotto controllo abbonamenti e certificati medici.

Le prenotazioni vengono bloccate in automatico se l'atleta non è in regola, cioè se non ha un abbonamento valido o un certificato medico valido nel giorno della lezione.

L'applicazione non richiede server o database esterni da installare.

## Funzionalità principali

- **Login per ruoli**: amministratore, insegnante e atleta. Dopo il login ognuno vede solo la propria area.
- **Registrazione degli atleti**: un nuovo atleta può registrarsi da solo, ma può accedere solo dopo l'approvazione dell'amministratore.
- **Area atleta**
  - calendario delle lezioni con posti disponibili, prenotazione e disdetta;
  - situazione di abbonamento e certificato medico;
  - "I miei progressi": numero di lezioni frequentate, cintura attuale e storico dei passaggi di cintura.
- **Area insegnante**
  - creazione e cancellazione delle lezioni, con data, ora, durata, disciplina e capienza massima;
  - elenco degli iscritti a ogni lezione;
  - registro presenze, compilabile solo per le lezioni già terminate;
  - registrazione dei passaggi di cintura (solo verso cinture superiori).
- **Area amministratore**
  - approvazione o rifiuto degli account in attesa;
  - registrazione dei certificati medici e rinnovo degli abbonamenti (mensile, trimestrale, annuale);
  - rimozione degli atleti;
  - aggiunta e rimozione degli insegnanti.

## Struttura del repository

```
KickApp/
├── README.md
├── .gitignore                  file generati esclusi (target/, *.class)
├── doc/                        documentazione
│   ├── project plan/
│   ├── diagramma casi d'uso/
│   ├── class diagram/
│   ├── macchina a stati/
│   ├── diagramma di sequenza/
│   ├── diagramma della comunicazione/
│   ├── diagramma di attività/
│   ├── diagramma delle componenti/
│   ├── diagramma package/
│   └── relazione sul testing/
└── codice/
    └── kickapp/                progetto Eclipse / Maven
        ├── .project, .classpath, pom.xml
        ├── src/main/java       sorgenti
        ├── src/main/resources  schermate FXML e configurazione log4j
        └── src/test/java       test JUnit
```

## Indice della documentazione

La documentazione segue i 6 documenti previsti dalle linee guida del corso:

1. **[Project Plan](doc/project%20plan/project_plan_v1.pdf)**: i 14 punti del Software Engineering Management.
2. **Gestione del progetto**: processo seguito (Scrum e MDA), uso di Git e GitHub, organizzazione del team.
3. **Requisiti**: specifica dei requisiti secondo IEEE 830 e qualità del software. 
4. **Design**: diagrammi UML, architettura e design pattern. I diagrammi sono nella cartella [`doc`](doc).
5. **[Testing](doc/relazione%20sul%20testing/Testing_KickApp.pdf)**: strategia di test, descrizione dei casi di test JUnit e copertura del codice con JaCoCo.
6. **Maintenance**: refactoring e qualità del codice.

## Tecnologie e strumenti utilizzati

- **Linguaggio**: Java 21
- **Build e dipendenze**: Apache Maven
- **Interfaccia grafica**: JavaFX 21 con file FXML
- **Database**: H2 embedded
- **Logging**: Apache Log4j 2
- **Test**: JUnit 5
- **Copertura dei test**: JaCoCo
- **IDE**: Eclipse
- **Modellazione UML**: StarUML
- **Versioning e collaborazione**: Git e GitHub (branch, Pull Request, code review)

## Come compilare ed eseguire

### Prerequisiti

- JDK 21 o superiore
- Apache Maven (oppure Eclipse con il supporto Maven integrato)

### Importare il progetto in Eclipse

1. *File → Import… → Maven → Existing Maven Projects*
2. Selezionare la cartella `codice/kickapp` e premere *Finish*.

### Eseguire i test

Dalla cartella `codice/kickapp`:

```
mvn clean test
```

In Eclipse: tasto destro sul progetto → *Run As → Maven build…* → Goals: `clean test`.

Il report di copertura viene generato in `codice/kickapp/target/site/jacoco/index.html`.

### Avviare l'applicazione

Dalla cartella `codice/kickapp`:

```
mvn clean javafx:run
```

In Eclipse: tasto destro sul progetto → *Run As → Maven build…* → Goals: `clean javafx:run`.

> All'avvio l'applicazione carica in automatico alcuni dati di prova (utenti, lezioni e prenotazioni). Per ora i dati restano in memoria: le modifiche fatte durante l'uso si perdono alla chiusura dell'applicazione.

## Credenziali demo

Il login si fa con email e password.

| Ruolo | Email | Password | Note |
|---|---|---|---|
| Amministratore | admin@kickapp.it | admin | |
| Insegnante | marco.ferri@kickapp.it | marco | |
| Insegnante | elena.galli@kickapp.it | elena | |
| Atleta | mario.rossi@mail.it | mario | cintura gialla, ha già una presenza registrata |
| Atleta | luca.bianchi@mail.it | luca | |
| Atleta | anna.conti@mail.it | anna | |
| Atleta | sara.neri@mail.it | sara | certificato medico scaduto: non può prenotare |
| Atleta | giulia.verdi@mail.it | giulia | in attesa di approvazione: non può ancora accedere |
| Atleta | tommaso.greco@mail.it | tommaso | in attesa di approvazione: non può ancora accedere |

## Il team

| Nome e cognome | Matricola | Attività principali | Account GitHub |
|---|---|---|---|
| Davide Fasolini | 1093212 | Project Plan, modellazione UML, progetto Maven, test e documentazione | [@fasolinidavide](https://github.com/fasolinidavide) |
| Francesco Scaburri | 1093019 | Modellazione UML, correzione delle classi generate, interfaccia grafica JavaFX | [@SCABU](https://github.com/SCABU) |
