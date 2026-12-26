# Anwendungsdokumentation

## 2026-12-25 – JDBC

Die drei Repositories speichern lokal in H2. Backend-Tests verwenden separate Datenbanken. Vor einer Reservierung müssen Fahrzeug und Mitarbeiter vorhanden sein. Die Oberfläche ist noch nicht angebunden.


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
- `Reservation` verlangt einen Startzeitpunkt vor dem Endzeitpunkt. Gleiche
  Start- und Endzeitpunkte werden vom Konstruktor abgelehnt.
- `ReservationService.reserve(...)` weist zeitliche Überschneidungen für
  dasselbe Fahrzeug zurück. Direkt aneinandergrenzende Reservierungen und
  Reservierungen für verschiedene Fahrzeuge sind erlaubt. Stornierte
  Reservierungen blockieren einen Zeitraum nicht.
- Spring-Kontext- und Service-Tests sind vorhanden. Zuletzt wurden 9 Backend-
  Tests erfolgreich ausgeführt (2026-11-28).

### Frontend

- Die Startseite zeigt drei lokale Beispielsfahrzeuge als auswählbare Karten in einer scrollbaren Liste.
- Die Auswahl speichert die Fahrzeug-ID im React-State. Im zweiten Bereich erscheinen das Formular für Start und Ende sowie die Fahrzeugdetails.
- Die Datumsfelder werden lokal im State gehalten. Prüfung, Absenden und Backend-Anbindung fehlen noch.
- Am 2026-12-21 waren TypeScript-Prüfung und Vite-Produktions-Build erfolgreich. ESLint meldete drei Fehler in Vorlagendateien. Eine Browserprüfung dieses Stands steht aus.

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

Lokaler Datenbankzugriff mit der H2-Shell ist in [H2_DATABASE_GUIDE.md](./H2_DATABASE_GUIDE.md) beschrieben.
