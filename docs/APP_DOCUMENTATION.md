# Anwendungsdokumentation

## Zweck

GO ist ein Lernprojekt für die interne Fahrzeugreservation. Das geplante
System soll Mitarbeitenden ermöglichen, Firmenfahrzeuge zu finden und zu
reservieren sowie Übernahme und Rückgabe abzubilden. Der aktuelle Stand ist
noch ein technisches Grundgerüst und kann diesen Ablauf noch nicht vollständig
ausführen.

## Heute implementiert

### Backend

- Domänenklassen für `Vehicle`, `Employee` und `Reservation` sowie die
  zugehörigen Enums sind vorhanden.
- Repository-Schnittstellen und In-Memory-Implementierungen für Fahrzeuge,
  Mitarbeitende und Reservierungen sind vorhanden.
- `Reservation` lehnt einen Startzeitpunkt nach dem Endzeitpunkt ab. Gleiche
  Start- und Endzeitpunkte werden vom Konstruktor derzeit nicht abgelehnt.
- `ReservationService.reserve(...)` weist zeitliche Überschneidungen für
  dasselbe Fahrzeug zurück. Direkt aneinandergrenzende Reservierungen und
  Reservierungen für verschiedene Fahrzeuge sind erlaubt. Stornierte
  Reservierungen blockieren einen Zeitraum nicht.
- Spring-Kontext- und Service-Tests sind vorhanden. Zuletzt wurden 9 Backend-
  Tests erfolgreich ausgeführt (2026-11-28).

### Frontend

- Die Power-Apps-Code-App-Vorlage startet mit React, Vite und der vorhandenen
  UI-Bibliothek.
- Die Startseite zeigt noch die Power-Apps-/React-Demoinhalte und einen
  Beispielzähler. Zusätzlich definiert sie einen TypeScript-Typ `Vehicle` und
  zeigt drei fest im Frontend eingetragene Beispielsfahrzeuge mit Marke,
  Modell, Kennzeichen und Status als Textliste an. Der Frontend-Build und die
  Darstellung vor Einführung der Auswahl wurden am 2026-11-30 laut Rückmeldung
  überprüft.
- Ein Auswahl-Button je Fahrzeug setzt die ausgewählte ID im lokalen
  React-State; diese wird unter der Liste angezeigt. Laut Rückmeldung wurde die
  Auswahl aller drei Fahrzeuge im Browser geprüft; der aktuelle Frontend-Build
  war am 2026-11-30 erfolgreich. Die Auswahl erstellt keine Reservierung und
  wird nicht dauerhaft gespeichert.
- Es bestehen keine vollständigen Reservierungsabläufe und keine Verbindung zur
  Backend-Anwendung.

## Noch nicht implementiert

- Persistente Datenhaltung: H2, SQL-Schema und JDBC-Repositories.
- REST-Endpunkte und API-Dokumentation mit Swagger/OpenAPI.
- Demo-Fahrzeugdaten für die gesamte lokale Anwendung; bisher existieren nur
  fest im Frontend eingetragene Beispiele.
- Bestätigung, Stornierung, Übernahme und Rückgabe mit geprüften
  Reservierungsstatuswechseln.
- Aktualisierung und Prüfung des Fahrzeugstatus.
- Weitere fachliche Frontend-Ansichten und Backend-Anbindung.

## Einschränkungen

- In-Memory-Daten verschwinden beim Beenden der Anwendung.
- Das Frontend und Backend bilden noch keine zusammenhängende Anwendung.
- Entra-ID-Anmeldung, Dataverse und Azure sind nicht Bestandteil des aktuellen
  vereinfachten Umfangs.

Weitere Architekturdetails und die nächsten Entwicklungsschritte stehen in
[ARCHITECTURE.md](./ARCHITECTURE.md) und [PROJECT_PLAN.md](./PROJECT_PLAN.md).
