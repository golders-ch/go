# Architektur

## 2026-12-25 – JDBC

Spring injiziert die JDBC-Repositories für Fahrzeuge, Mitarbeitende und Reservierungen. JdbcReservationRepository lädt die beiden zugehörigen Objekte über ihre IDs aus den anderen Repositories. Die In-Memory-Klassen bleiben für Tests verfügbar.


## Aktuelle Architektur

Das Projekt besteht aus zwei lokal entwickelten Teilen:

```text
React-Vorlage (Frontend)       Spring-Boot-Anwendung (Backend)
noch ohne API-Aufrufe          Domänenmodell → Service → In-Memory-Repositories
```

### Frontend

- React 19 und TypeScript mit Vite, Tailwind CSS und der vorhandenen UI-Vorlage.
- HomePage verwaltet die ausgewählte Fahrzeug-ID mit useState. vehicles.find ermittelt das zugehörige Objekt.
- VehicleItem zeigt die auswählbaren Karten in einem scrollbaren Grid. VehicleDetails zeigt das ausgewählte Fahrzeug.
- ReservationForm verwaltet Start und Ende lokal mit useState. Es fehlen noch Zeitraumprüfung, Absenden und die Verbindung zur API.

### Backend

- Java 21, Spring Boot 4.1.2 und Maven.
- `domain`: `Vehicle`, `Employee`, `Reservation`, Enums und
  Repository-Schnittstellen.
- `application`: `ReservationService` koordiniert das Erstellen einer
  Reservierung und prüft zeitliche Überschneidungen.
- `infrastructure`: In-Memory-Repositories speichern Objekte in `HashMap`s.
- Spring registriert Service und Repository-Implementierungen als Beans.
- Es gibt noch kein `api`-Paket mit REST-Controllern, keine Datenbank und keine
  dauerhafte Speicherung. Die `HashMap`-Daten gehen beim Prozessende verloren.

### Datenfluss heute

Ein Test oder aufrufender Code erstellt eine `Reservation` und übergibt sie an
`ReservationService`. Der Service liest bestehende Reservierungen für das
Fahrzeug über `ReservationRepository`, lehnt Überschneidungen ab und speichert
die Reservierung bei Erfolg. Stornierte Reservierungen blockieren den Zeitraum
nicht. Spring stellt die Repository-Implementierung über Konstruktorinjektion
bereit.

## Zielarchitektur nach dem Referenzprojekt `go-2`

```text
React-/TypeScript-Oberfläche
    → HTTP-REST-Aufrufe
    → Spring-Boot-API und Geschäftslogik
    → Spring JDBC / JdbcTemplate
    → lokale H2-Dateidatenbank
```

- Das Frontend zeigt Fahrzeuge, ermöglicht Reservierungen und bietet Aktionen
  für Stornierung, Übernahme und Rückgabe.
- Das Backend stellt Fahrzeug- und Reservierungsoperationen über REST bereit.
- Geschäftsregeln und Statuswechsel bleiben im Backend.
- Spring JDBC und `JdbcTemplate` bilden die Datenzugriffsschicht; das
  Referenzprojekt verwendet hierfür kein Spring Data JPA.
- H2 speichert Daten lokal dauerhaft. Ein SQL-Schema definiert Tabellen,
  Beziehungen und relevante Einschränkungen.
- Swagger UI dokumentiert die API.
- Die Anwendung ist eine lokale Demo ohne echte Authentifizierung. Entra ID,
  Dataverse und Azure gehören nicht zum vereinfachten Projektumfang.

## Architekturdiagramme

- [Backend-Übersicht](./OverviewBackend.puml): implementierte und geplante
  Backend-Komponenten.
- [Fachmodell](./architecture.puml): Fahrzeuge, Mitarbeitende und
  Reservierungen.
- [Repository-Verträge](./repositories.puml): Schnittstellen für die
  Datenhaltung.

## Bekannte Lücken

- Die Repository-Schnittstellen sind implementiert, aber ihre aktuelle
  technische Umsetzung ist nur In-Memory.
- Der Reservierungsservice setzt noch keine Statuswechsel um und aktualisiert
  den Fahrzeugstatus nicht.
- API, Swagger, Datenbankschema, JDBC-Repositories und H2 fehlen.
- Das Frontend verwendet lokale Beispieldaten und kommuniziert nicht mit dem
  Backend.

## 2026-12-27 – Ergänzung zum Ist-Stand

Die älteren Angaben zu ausschliesslich In-Memory-Repositories sind überholt. Spring verwendet JDBC-Repositories mit H2-Dateikonfiguration. Die In-Memory-Implementierungen stehen für Tests zur Verfügung. Der Service unterstützt Stornierung, Bestätigung und Übernahme. Die Rückgabe ist im Domänenmodell vorbereitet und im Service noch offen. Der Fahrzeugstatus umfasst AVAILABLE und RENTED. Die Frontend-Anbindung und REST-API bleiben offen.

### 2026-12-28 – Reservierungs-API

Der ReservationController nimmt HTTP-Anfragen an und nutzt den ReservationService für Buchungen und Statuswechsel. Für die lokale Demo wird die Mitarbeiter-ID als Anfrageparameter übergeben. Authentifizierung und Autorisierung fehlen noch. API-Tests für Reservierungen stehen aus.

### 2026-12-28 – Reservierungsablauf

Der ReservationController delegiert an den ReservationService. Dieser lädt die benötigten Objekte über die Repositories und koordiniert die Buchung. HTTP-Status und Antworten bleiben im Controller.


### 2026-12-30 – Fahrzeugliste im Frontend

HomePage ruft beim Öffnen GET /vehicles auf. Vite leitet diesen Pfad lokal an Spring Boot auf Port 8080 weiter. Liste und Details verwenden dieselbe Antwort. Die Reservierung bleibt im Frontend lokal.


### 2026-12-30 – Demo-Benutzerwahl

Spring Boot führt nach schema.sql die Datei data.sql aus. Die lokale Demo erhält zwei EMPLOYEE-Profile und ein ADMIN-Profil. Die Auswahl im React-State employeeId verwendet dieselben IDs. Die Fahrzeugliste bleibt gemeinsam. Das bestehende Employee-Modell bleibt unverändert.

### 2027-01-01 – Meine Reservationen

Die HomePage lädt GET /reservations mit employeeId beim Start, Profilwechsel und nach erfolgreicher Buchung. Die Effektbereinigung verwirft verspätete Antworten. ReservationItem erhält Reservation und Fahrzeug als Props.

### 2027-01-01 – Confirm

ReservationItem ruft beim Klick auf Confirm die parameterlose Funktion onConfirm auf. Die HomePage bindet die Buchungs-ID beim Erzeugen der Zeile. HomePage sendet PATCH /reservations/{id}/confirm und verwendet dieselbe Aktualisierungsfunktion wie nach einer neuen Buchung.

### 2027-01-01 – Reservationsaktionen

HomePage nutzt updateReservation für die vier PATCH-Endpunkte. Bei Erfolg lädt sie die Reservationen neu, bei Abholung und Rückgabe zusätzlich die Fahrzeuge.

### 2027-01-01 – Ansichtswechsel

HomePage steuert zwei Ansichten über lokalen State ohne neue Route. Navigation und Profilwahl bleiben gemeinsam sichtbar.

### 2027-01-01 – Fahrzeug deaktivieren

PATCH /vehicles/{id}/deactivate?employeeId=… prüft die gespeicherte Demorolle in VehicleService. Buchung und Deaktivierung sperren die Fahrzeugzeile innerhalb ihrer Transaktion. Das bestehende Textfeld speichert INACTIVE. Die frei wählbare Demo-ID ersetzt keine Authentifizierung.
