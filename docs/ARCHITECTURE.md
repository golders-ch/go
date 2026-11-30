# Architektur

## Aktuelle Architektur

Das Projekt besteht aus zwei lokal entwickelten Teilen:

```text
React-Vorlage (Frontend)       Spring-Boot-Anwendung (Backend)
noch ohne API-Aufrufe          Domänenmodell → Service → In-Memory-Repositories
```

### Frontend

- React 19 und TypeScript mit Vite.
- Tailwind CSS und shadcn/ui-Komponenten.
- React Router und React Query sind in der Vorlage eingerichtet.
- Die Startseite kombiniert die Power-Apps-Code-App-Demoseite mit einer
  einfachen Textliste aus drei lokalen Beispielsfahrzeugen. `HomePage` bildet
  die Liste mit `map` auf `VehicleItem`-Komponenten ab; jede Komponente erhält
  ein Fahrzeug und eine Auswahlfunktion als Props. Die Auswahlfunktion setzt
  die Fahrzeug-ID im lokalen State von `HomePage`, wo die ID angezeigt wird.
  Die lokale Auswahl wurde für alle drei Beispiele im Browser überprüft; sie
  ist noch nicht mit dem Backend verbunden.
- Eine Reservierungsansicht und eine Backend-Anbindung fehlen noch.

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
- Das Frontend verwendet die Demo-Vorlage und kommuniziert nicht mit dem
  Backend.
