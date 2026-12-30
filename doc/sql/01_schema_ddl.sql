CREATE DATABASE "TheKnife";

CREATE TABLE Utente (
    IdUtente SERIAL PRIMARY KEY,
    Nome VARCHAR(50) NOT NULL,
    Cognome VARCHAR(50) NOT NULL,
    Email VARCHAR(254) NOT NULL,
    Username VARCHAR(30) NOT NULL,
    Password VARCHAR(100) NOT NULL,
    DataNascita DATE NOT NULL,
    Telefono VARCHAR(20) NOT NULL,
    Citta VARCHAR(50) NOT NULL,
    Indirizzo VARCHAR(150) NOT NULL,
    Ncivico VARCHAR(10) NOT NULL,
    Cap VARCHAR(5) NOT NULL,
    Ruolo VARCHAR(20) NOT NULL CHECK (Ruolo IN ('Cliente', 'Ristoratore')),
    Stato VARCHAR(50) NOT NULL,
    CONSTRAINT utente_username_key UNIQUE (Username),
    CONSTRAINT utente_email_key UNIQUE (Email)
);

CREATE TABLE Ristorante (
    IdRistorante SERIAL PRIMARY KEY,
    IdRistoratore INT NOT NULL,
    Nome VARCHAR(100) NOT NULL,
    Citta VARCHAR(50) NOT NULL,
    Indirizzo VARCHAR(150) NOT NULL,
    Ncivico VARCHAR(10) NOT NULL,
    Cap VARCHAR(5) NOT NULL,
    Latitudine NUMERIC(9, 6) NOT NULL,
    Longitudine NUMERIC(9, 6) NOT NULL,
    Email VARCHAR(254) NOT NULL,
    Telefono VARCHAR(20) NOT NULL,
    WebsiteUrl VARCHAR(255),
    Descrizione TEXT,
    Servizi TEXT,
    NumeroStelle SMALLINT CHECK (NumeroStelle BETWEEN 0 AND 5),
    FasciaPrezzi VARCHAR(4) CHECK (FasciaPrezzi IN (
        '€', '€€', '€€€', '€€€€',
        '$', '$$', '$$$', '$$$$',
        '£', '££', '£££', '££££'
    )),
    TipoCucina VARCHAR(30),
    Delivery BOOLEAN DEFAULT FALSE,
    PrenotazioneOnline BOOLEAN DEFAULT FALSE,
    Stato VARCHAR(50) NOT NULL,
    NumeroPosti INT NOT NULL,
    MediaRecensioni NUMERIC NOT NULL DEFAULT 0.0,
    NumRecensioni INT NOT NULL DEFAULT 0,
    CONSTRAINT ristorante_email_key UNIQUE (Email),
    CONSTRAINT fk_ristorante_utente FOREIGN KEY (IdRistoratore)
        REFERENCES Utente(IdUtente)
        ON UPDATE CASCADE ON DELETE CASCADE
);

CREATE TABLE Recensione (
    IdRecensione SERIAL PRIMARY KEY,
    IdCliente INT NOT NULL,
    IdRistorante INT NOT NULL,
    TestoRecensione TEXT NOT NULL,
    Valutazione SMALLINT NOT NULL CHECK (Valutazione BETWEEN 0 AND 5),
    DataRecensione DATE NOT NULL,
    TestoRisposta TEXT,
    CONSTRAINT uq_recensione_cliente_ristorante UNIQUE (IdCliente, IdRistorante),
    CONSTRAINT fk_utente_recensione FOREIGN KEY (IdCliente)
        REFERENCES Utente(IdUtente)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_recensione_ristorante FOREIGN KEY (IdRistorante)
        REFERENCES Ristorante(IdRistorante)
        ON UPDATE CASCADE ON DELETE CASCADE
);

CREATE TABLE Prenotazione (
    IdPrenotazione SERIAL PRIMARY KEY,
    IdCliente INT NOT NULL,
    IdRistorante INT NOT NULL,
    Data DATE NOT NULL,
    Ora TIME NOT NULL,
    Nominativo VARCHAR(30) NOT NULL,
    Telefono VARCHAR(20) NOT NULL,
    InfoAggiuntive TEXT,
    FasciaOraria VARCHAR(10) NOT NULL CHECK (FasciaOraria IN ('Pranzo', 'Cena')),
    NumeroPersone INT NOT NULL DEFAULT 1,
    CONSTRAINT uq_prenotazione_cliente_data_fascia UNIQUE (IdCliente, Data, FasciaOraria),
    CONSTRAINT fk_utente_prenotazione FOREIGN KEY (IdCliente)
        REFERENCES Utente(IdUtente)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_prenotazione_ristorante FOREIGN KEY (IdRistorante)
        REFERENCES Ristorante(IdRistorante)
        ON UPDATE CASCADE ON DELETE CASCADE
);

CREATE TABLE AddPref (
    IdCliente INT NOT NULL,
    IdRistorante INT NOT NULL,
    PRIMARY KEY (IdCliente, IdRistorante),
    CONSTRAINT fk_addpref_utente FOREIGN KEY (IdCliente)
        REFERENCES Utente(IdUtente)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_addpref_ristorante FOREIGN KEY (IdRistorante)
        REFERENCES Ristorante(IdRistorante)
        ON UPDATE CASCADE ON DELETE CASCADE
);
