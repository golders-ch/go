# Projektplan GO

## Projektziel

Firmeninternes Fahrzeugvermietungssystem für Golders.ch. Mitarbeitende können
Firmenfahrzeuge finden, reservieren, übernehmen und zurückgeben.

- Semesterprojekt
- Zielarchitektur: lokal ausgeführte Power Apps Code App → Spring-Boot-API →
  H2-Datenbank
- Die gesamte Geschäftslogik liegt im Spring-Boot-Backend
- Ursprünglich geplant: Power Apps Code App, Spring-Boot-API, Dataverse,
  Azure Container Apps und Microsoft Entra ID
- Wegen des zu grossen Zeitaufwands auf lokale Ausführung und H2 reduziert;
  Azure-Bereitstellung, Dataverse und Entra-ID-Integration sind nicht Teil des
  aktuellen Projektumfangs
- Das Referenzprojekt `go-2` wurde als Soll-Zustand berücksichtigt. Es ist eine
  vereinfachte Lern- und Abgabeversion, keine Pflicht zur identischen Übernahme
  jedes Implementierungsdetails.

## Soll-/Ist-Abgleich mit `go-2`

Das Referenzprojekt liefert den wichtigsten aktuellen Soll-Zustand:

- Die Anwendung soll lokal mit React/TypeScript/Vite, einer Spring-Boot-API und
  einer persistenten H2-Dateidatenbank funktionieren.
- Das Backend soll Fahrzeugliste, Reservierungsformular, Stornierung,
  Übernahme und Rückgabe über REST anbieten.
- Für lokale Persistenz verwendet `go-2` Spring JDBC und `JdbcTemplate` mit
  einem SQL-Schema, nicht Spring Data JPA.
- Reservierungen werden beim Erstellen bestätigt, auf Überschneidungen geprüft,
  nach Statuswechseln kontrolliert und gegen gleichzeitige Fahrzeugbuchungen
  abgesichert.
- Das Frontend verwendet `fetch` und React-Hooks statt eines zusätzlichen
  React-Query-Layers. Die vorhandene Power-Apps-Code-App-Vorlage bleibt als
  technische Basis, wird aber fachlich durch Fahrzeuge und Reservierungen ersetzt.
- Swagger UI, Demo-Daten, Unit- und API-Tests sowie eine lokale Startanleitung
  gehören zum vorgesehenen Abgabestand.
- Dataverse, Entra ID und Azure werden im Referenzprojekt bewusst nicht umgesetzt.

Bislang fehlen im aktuellen Projekt insbesondere H2, SQL-Schema und JDBC-
Repositories, REST-Controller, Swagger, Demo-Daten, Statuswechsel sowie die
fachlichen Frontend-Ansichten.

## Aktueller Stand (2026-11-28)

- ✅ Projektstruktur initialisiert (Frontend, Backend, Dokumentation)
- ✅ Fachmodell definiert: `Vehicle`, `Employee`, `Reservation`
  (siehe `architecture.puml`)
- ✅ Power-Apps-Code-App-Vorlage eingerichtet (React 19, Vite, Tailwind,
  shadcn/ui, Router, React Query); die Startseite zeigt weiterhin die Vorlage
- ✅ Backend-Grundgerüst eingerichtet (Spring Boot 4.1.2, Java 21, Maven)
- ✅ **Domänenmodell implementiert**:
  - Klassen: `Vehicle`, `Employee`, `Reservation`
  - Aufzählungstypen: `VehicleStatus`, `FuelType`, `Role`, `ReservationStatus`
  - Paketstruktur: `ch.golders.backend.domain`
  - Unveränderliche Felder mit `final` (ausser Status)
- ✅ **Mitarbeiterklasse auf `entraId` und `role` beschränkt**;
  eine Entra-ID-Anbindung oder Authentifizierung existiert noch nicht
- ✅ Repository-Schnittstellen in `domain` umgesetzt
- ✅ In-Memory-Implementierungen für Fahrzeuge, Mitarbeiter und Reservierungen
  in `infrastructure` vorhanden
- ✅ Reservierungszeiträume werden beim Erstellen validiert: Der Startzeitpunkt
  darf nicht nach dem Endzeitpunkt liegen
- ✅ `ReservationService.reserve(...)` prüft auf zeitliche Überschneidungen und
  speichert eine Reservierung über das Repository
- ✅ Die Überschneidungsprüfung berücksichtigt:
  vollständige und teilweise Überlappungen, direkt anschliessende Reservierungen,
  Reservierungen für verschiedene Fahrzeuge und stornierte Reservierungen
- ✅ Die Reservierungsservice-Logik und der Spring-Kontext sind testabgedeckt;
  am 2026-11-28 laufen 9 Backend-Tests erfolgreich
- ✅ Reservierungsservice und In-Memory-Reservierungsrepository sind als
  Spring-Beans verdrahtet
- ✅ In-Memory-Mitarbeiter- und Fahrzeugrepository sind als Spring-Beans
  registriert
- ⬜ Abgeschlossene Reservierungen fachlich klassifizieren und bei Überschneidungen
  eindeutig berücksichtigen
- ⬜ Fahrzeugstatus bei Reservierungen prüfen und aktualisieren
- ⬜ Stornierung, Übernahme, Rückgabe und zulässige Statuswechsel umsetzen
- ⬜ REST-API für die Kernfunktionen bereitstellen
- ⬜ Swagger/OpenAPI ergänzen
- ⬜ H2-Abhängigkeit und Datenbankkonfiguration hinzufügen
- ⬜ In-Memory-Repositories durch H2-Persistenz ersetzen
- ⬜ Frontend um Fachansichten und Backend-Anbindung erweitern

## Aktuelle Priorität: Frontend und Prüfungsvorbereitung

Für die bevorstehende React-Prüfung wird die H2-Arbeit vorübergehend
pausiert. Als nächster Schritt entsteht eine einfache Fahrzeugübersicht mit
lokalen Beispieldaten. Dabei werden TypeScript-Typen und anschliessend
React-Komponenten, JSX und die Darstellung von Listen geübt.

Die Beispieldaten sind vorläufig: Eine Backend-API existiert noch nicht.
Persistenz und Geschäftsregeln bleiben Aufgaben des Backends.

**Verifikation:** Die Fahrzeugübersicht im Browser prüfen und das Frontend
mit den vorhandenen Projektbefehlen auf Typ- und Buildfehler prüfen.

## Pausierte Aufgabe: H2-Datenhaltung vorbereiten

**Gewünschtes Ergebnis:** Die Reservierungsdaten sollen lokal persistent in H2
gespeichert werden, während die bestehende Geschäftslogik unverändert bleibt.

**Warum:** Die In-Memory-Implementierungen verlieren Daten beim Neustart und sind
daher nur als Entwicklungs- und Testbasis geeignet.

**Relevantes Konzept:** Spring JDBC trennt Fachlogik von der technischen
Persistenz. Die bestehenden Repository-Schnittstellen bleiben unverändert,
während `JdbcTemplate` die SQL-Zugriffe in der Infrastruktur übernimmt. Dieser
Ansatz entspricht dem Referenzprojekt `go-2` und ist für das überschaubare
Schulprojekt einfacher als Spring Data JPA.

**Abhängigkeiten:** Domänenmodell, Repository-Schnittstellen und Reservierungs-
service sind vorhanden. Vor der eigentlichen Migration sollte der aktuelle
Persistenzbedarf mit einem kleinen Datenbankschema festgelegt werden.

**Abschlusskriterien:**
- Die Anwendung startet mit einer lokalen H2-Datenbank.
- Fahrzeuge, Mitarbeiter und Reservierungen werden über Spring JDBC persistent gespeichert.
- Die bestehenden Reservierungsservice-Tests bleiben erfolgreich.
- JDBC-Repositories werden von Spring für die Anwendung verwendet;
  In-Memory-Repositories können für isolierte Tests erhalten bleiben.

**Verifikation:** Maven-Testlauf, Neustart der Anwendung und überprüfbare
Persistenzdaten über H2-Konsole oder Repository-Tests.

## Nächste Schritte

1. **Frontend: Fahrzeugübersicht und React-Grundlagen**
   - Fahrzeugtyp und vorläufige Beispieldaten erstellen
   - Fahrzeuge schrittweise mit React-Komponenten und Listen darstellen
   - Interaktion und Formulare passend zu den Prüfungsinhalten ergänzen
2. **Backend: H2-Datenhaltung (pausiert)**
   - Spring JDBC- und H2-Abhängigkeiten ergänzen
   - Datenbankkonfiguration und `schema.sql` für lokale Entwicklung festlegen
   - JDBC-Implementierungen der bestehenden Repository-Schnittstellen erstellen
   - In-Memory-Repositories schrittweise ablösen und durch Tests absichern
3. **Backend: Geschäftslogik vervollständigen**
   - Verhalten abgeschlossener Reservierungen festlegen
   - Fahrzeugstatus bei Reservierung, Übernahme und Rückgabe berücksichtigen
   - Stornierung, Übernahme, Rückgabe und zulässige Statuswechsel implementieren
   - Statuswechsel fachlich testen
4. **Backend: REST-API**
   - Controller für Fahrzeug-, Mitarbeiter- und Reservierungsoperationen ergänzen
   - Swagger/OpenAPI-Abhängigkeit ergänzen und API dokumentieren
5. **Frontend: Backend-Anbindung**
   - Fahrzeugliste und Reservierungsablauf verbinden
   - API-Aufrufmodell festlegen und die Vorlage durch echte Fachansichten ersetzen

## Mögliche Erweiterungen (Aufgabenliste)

- Vermietbarkeit pro Abteilung einschränken (Idee aus der Regelsammlung,
  vorerst bewusst nicht umgesetzt – YAGNI)
- Entra-ID-Authentifizierung und Autorisierung
- Azure-Bereitstellung
- Dataverse-Anbindung

## Meilensteine

| Meilenstein                              | Status                    |
| ---------------------------------------- | ------------------------- |
| Projektstruktur und Fachmodell           | ✅ abgeschlossen           |
| Backend: Domänenmodell                   | ✅ abgeschlossen           |
| Backend: In-Memory-Repositories          | ✅ abgeschlossen           |
| Backend: Reservierungsservice            | 🔄 teilweise umgesetzt     |
| Backend: Geschäftslogik mit Tests        | 🔄 teilweise umgesetzt     |
| Backend: lokale Datenhaltung mit H2      | ⬜ offen                   |
| Backend: REST-API                        | ⬜ offen                   |
| Frontend: Kernfunktionen                 | ⬜ offen                   |
