# Anwendungsdokumentation

## 2026-12-25 – JDBC

Die drei Repositories speichern lokal in H2. Backend-Tests verwenden separate Datenbanken. Vor einer Reservierung müssen Fahrzeug und Mitarbeiter vorhanden sein. Die Oberfläche war zu diesem Zeitpunkt noch nicht angebunden.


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

### Frontend (2026-12-30)

- Spring Boot auf Port 8080 starten, dann im Ordner `frontend` den Befehl `npm run dev` ausführen. Die von Vite angezeigte URL öffnen. Die Startseite lädt die Fahrzeugkarten über `GET /vehicles`. Nach Änderungen in Swagger die Seite neu laden.
- Die Auswahl speichert die Fahrzeug-ID im React-State. Im zweiten Bereich erscheinen das Formular für Start und Ende sowie die Fahrzeugdetails.
- Das Formular prüft den Zeitraum lokal. Die Erfolgsmeldung speichert keine Reservierung.
- Am 2026-12-21 waren TypeScript-Prüfung und Vite-Produktions-Build erfolgreich. ESLint meldete drei Fehler in Vorlagendateien. Eine Browserprüfung dieses Stands steht aus.

#### Was bringt die Power Apps Code Apps Startervorlage mit?

GO nutzt die [Startervorlage von Microsoft](https://github.com/microsoft/PowerAppsCodeApps/blob/main/templates/starter/README.md).
Die Auswahl der Werkzeuge gilt für diese Vorlage und ist für andere Power Apps freiwillig.
Im Ordner `frontend` installiert `npm install` die in [package.json](../frontend/package.json) aufgeführten Pakete.

- **React und TypeScript** bilden die Grundlage der Oberfläche. React setzt die Seite aus Komponenten zusammen. TypeScript prüft etwa, ob die Fahrzeugdaten im Code zum Typ `Vehicle` passen.
- **Vite** startet mit `npm run dev` den lokalen Entwicklungsserver und erstellt beim Build die Dateien für die Auslieferung.
- **Tailwind CSS** gestaltet die [Fahrzeugansicht](../frontend/src/pages/home.tsx) direkt über Klassen wie `grid` und `rounded-2xl`.
- **shadcn/ui** liefert bearbeitbaren [Komponentencode](../frontend/src/components/ui) im Projekt. [components.json](../frontend/components.json) legt unter anderem die Pfade dafür fest.
- **React Router** ordnet der Startseite die Fahrzeugansicht zu. Die [404-Seite von GO](../frontend/src/pages/not-found.tsx) entspricht der [offiziellen 404-Seite](https://github.com/microsoft/PowerAppsCodeApps/blob/main/templates/starter/src/pages/not-found.tsx). Ihr shadcn/ui-Button „Go home“ enthält einen Link zurück zur Startseite.

Die Vorlage richtet auch TanStack Query für Datenabfragen und Sonner für Benachrichtigungen ein.
Für die Fahrzeugliste verwendet GO direkt `fetch` und React-Hooks. Weitere Pakete wie TanStack Table für Tabellen, Zustand für gemeinsamen Anwendungszustand und Recharts für Diagramme sind installiert, werden für die Fahrzeugliste aber nicht benötigt.

## Frühere offene Punkte (Stand vor der JDBC- und REST-Umsetzung)

- Persistente Datenhaltung: H2, SQL-Schema und JDBC-Repositories.
- REST-Endpunkte und API-Dokumentation mit Swagger/OpenAPI.
- Bestätigung, Stornierung, Übernahme und Rückgabe mit geprüften
  Reservierungsstatuswechseln.
- Aktualisierung und Prüfung des Fahrzeugstatus.
- Weitere fachliche Frontend-Ansichten und Backend-Anbindung.

## Einschränkungen

- In-Memory-Daten verschwinden beim Beenden der Anwendung.
- Ist das Backend unerreichbar, erscheint eine Fehlermeldung. Nach dem Backend-Start die Seite neu laden.
- Entra-ID-Anmeldung, Dataverse und Azure sind nicht Bestandteil des aktuellen
  vereinfachten Umfangs.

Weitere Architekturdetails und die nächsten Entwicklungsschritte stehen in
[ARCHITECTURE.md](./ARCHITECTURE.md) und [PROJECT_PLAN.md](./PROJECT_PLAN.md).

Lokaler Datenbankzugriff mit der H2-Shell ist in [H2_DATABASE_GUIDE.md](./H2_DATABASE_GUIDE.md) beschrieben.


### 2026-12-30 – Demo-Benutzerwahl

Im Kopfbereich ersetzt ein Dropdown den Admin-Button. Die Beschriftung „Demo user“ ist nur für Screenreader vorgesehen. Nach dem Laden ist Employee 1 aktiv. Ein Wechsel zu Employee 2 oder Admin setzt Fahrzeugwahl, Zeitraum und Validierung zurück. Spring Boot ergänzt beim Start fehlende Profile aus data.sql. Der Wechsel simuliert die Identität lokal. Er aktiviert noch keine Fahrzeugverwaltung.

### 2027-01-01 – Meine Reservationen

Unter My Reservations erscheinen die Buchungen des im Dropdown gewählten Demoprofils. Nach erfolgreicher Buchung wird die Liste neu geladen. Die Aktionsknöpfe der einzelnen Zeilen haben noch keine Funktion.
Die Reservationszeile zeigt Start und Ende im Schweizer Datumsformat mit Uhrzeit. Auf schmalen Bildschirmen stehen die Aktionen in einer eigenen Zeile.

### 2027-01-01 – Confirm

Unter My Reservations bestätigt Confirm eine provisorische Buchung. Während der Anfrage sind die Bestätigungsknöpfe gesperrt. Cancel, Pick Up und Return sind noch ohne Funktion.

### 2027-01-01 – Reservationsaktionen

Provisorische Buchungen lassen sich mit Confirm bestätigen oder mit Cancel stornieren. Bestätigte Buchungen erlauben Pick Up oder Cancel. Nach Abholung steht Return zur Verfügung. Abgeschlossene und stornierte Buchungen zeigen keine Aktionen.
2027-01-01 – My Reservations zeigt den Status als Text mit farbigem Hintergrund. Gold steht für provisorisch, Grün für bestätigt, Blau für aktiv, Grau für abgeschlossen und Altrosa für storniert.

### 2027-01-01 – Ansichtswechsel

New Reservation zeigt beim Öffnen Formular und Fahrzeuge. My Reservations zeigt die persönlichen Buchungen. Beim Hin- und Herwechseln bleiben Profil, Zeitraum und Fahrzeugauswahl erhalten.

### 2027-01-01 – Fahrzeug deaktivieren

Im Profil Admin unter New Reservation rechts neben dem Treibstoff Deactivate wählen und bestätigen. Vermietete Fahrzeuge und Fahrzeuge mit offenen Buchungen sind gesperrt. Das Fahrzeug verschwindet aus der Auswahl, frühere Buchungen bleiben sichtbar. Keine Reaktivierung im UI.
