
TheKnife - Applicazione Client/Server per la ricerca e gestione ristoranti
Laboratorio Interdisciplinare B - Università degli Studi dell'Insubria


1. STRUTTURA DEL REPOSITORY

- src/: codice sorgente Java (ClientTK, ServerTK, Common, Exceptions)
                  e risorse grafiche JavaFX (FXML, CSS, icone)
- bin/: eseguibili JAR separati (ServerTK.jar e ClientTK.jar)
- doc/: documentazione del progetto (Manuale Utente, Manuale Tecnico,
                  diagrammi UML/ER, script SQL (in doc/sql) e JavaDoc in doc/javadoc/)
- pom.xml : configurazione Maven (compilazione, packaging JAR e JavaDoc)
- mvnw / mvnw.cmd : Maven Wrapper multipiattaforma (non richiede mvn nel PATH)
- autori.txt : elenco autori (cognome, nome, matricola, sede) e link GitHub
- README.txt : istruzioni di installazione, compilazione ed esecuzione


2. PREREQUISITI

- Java JDK 23 (o versione compatibile) con comando `java` disponibile nel PATH.
- PostgreSQL attivo (porta predefinita 5432) con database denominato `TheKnife`
  inizializzato con le tabelle del progetto (Utente, Ristorante, Recensione,
  Prenotazione, AddPref) puoi trovare i due file 01_schema_ddl.sql e 02_popolamento_db.sql nella cartella doc/sql.
- Connessione Internet attiva per il geocoding tramite OpenStreetMap
  Nominatim durante l'inserimento/modifica indirizzi e la ricerca per luogo.
- Maven non è necessario a livello di sistema: è possibile utilizzare il Maven
  Wrapper incluso nella radice del progetto (`.\mvnw.cmd` su Windows, `./mvnw`
  su Linux e macOS).


3. LIBRERIE ESTERNE

Tutte le dipendenze sono gestite automaticamente tramite Maven in `pom.xml`:
- JavaFX 23.0.2 (`javafx-controls`, `javafx-fxml`, `javafx-graphics`)
- PostgreSQL JDBC Driver 42.7.4 (`org.postgresql:postgresql`)
- Jackson 2.17.0 (`jackson-databind`, `jackson-annotations`)
- jBCrypt 0.4 (`org.mindrot:jbcrypt`)


4. ESECUZIONE DELL'APPLICAZIONE (WINDOWS, LINUX, MACOS)

I due moduli (ServerTK.jar e ClientTK.jar) devono essere avviati in quest'ordine dalla radice del progetto:

Passo 1 - Avvio del Server (da terminale):
    java -jar bin/ServerTK.jar

All'avvio il server richiede in console:
  - Host DB     (es. localhost)
  - Username DB (es. postgres)
  - Password DB (password dell'utente PostgreSQL)

Verificata la connessione al database `TheKnife`, il server pubblica i servizi
RMI sulla porta 9999 e resta in ascolto delle connessioni dei client.

Passo 2 - Avvio del Client (uno o più terminali separati):
    java -jar bin/ClientTK.jar

È possibile avviare più istanze del client in parallelo per testare l'accesso
concorrente al server.
(Su Windows `bin/ClientTK.jar` può essere avviato anche con doppio click; il
server va invece avviato sempre da terminale essendo un'applicazione console.)
