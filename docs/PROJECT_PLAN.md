# Projektplan GO

## 2026-12-25 – JDBC

Alle drei JDBC-Repositories sind aktiv. 13 Backend-Tests erfolgreich, einschliesslich Filtern, Aktualisieren und erneutem Öffnen einer temporären H2-Datei. Ein kompletter Anwendungsneustart wurde nicht getestet. Offen bleiben die Statuswechsel und die REST-API.


### 2026-12-21 – Stand der Reservierungsansicht

Fahrzeugliste, Detailkarte und lokale Datumsfelder sind im Frontend vorhanden. TypeScript und Vite-Build waren erfolgreich. ESLint meldet drei Fehler in Vorlagendateien. Die Browserprüfung steht aus. Als Nächstes folgen Zeitraumprüfung und lokale Bestätigung, danach die Backend-Anbindung.

Die Zeitraumprüfung in Reservation lehnt nun auch gleiche Zeitpunkte ab. Neun bestehende Backend-Tests liefen in einer Arbeitskopie erfolgreich. Ein eigener Test für gleiche Zeitpunkte fehlt noch.

### 2026-12-21 – Fahrzeugdetails bei Auswahl

Die Startseite ermittelt das ausgewählte Fahrzeug mit find und zeigt seine
Details bedingt an. Die Implementierung wurde im Code geprüft. Formular,
Backend-Anbindung und Browserprüfung dieses Schritts stehen noch aus.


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

## Aktueller Stand (2026-11-30)

### Erledigte Arbeitsschritte

Die Daten bezeichnen den belegten Commit- oder Prüfungsstand; sie müssen nicht
dem genauen Abschlussdatum der Arbeit entsprechen. „Spätestens“ bedeutet, dass
der Stand im angegebenen Commit bereits vorhanden war.

| Datum | Erledigter Arbeitsschritt | Beleg / Einschränkung |
| --- | --- | --- |
| 2026-10-25 | Projektstruktur mit Backend-Grundgerüst und Power-Apps-Code-App-Vorlage eingerichtet | Commit `1e7614f`; die Startseite zeigt weiterhin Demo-Inhalte. |
| 2026-10-31 | Fachmodell und Java-Domänenklassen für Fahrzeuge, Mitarbeitende und Reservierungen mit Enums erstellt | Commit `7a30e88`; die heutigen Namen sind `Vehicle`, `Employee` und `Reservation`. Die meisten Felder sind `final`, Statusfelder ausgenommen. |
| 2026-11-01 | Reservierungszeiträume auf Datum und Uhrzeit umgestellt | Commit `817c691`; verwendet wird `LocalDateTime`. |
| 2026-11-09 | Repository-Schnittstellen und In-Memory-Implementierungen erstellt; Mitarbeiterklasse auf Identifikator und Rolle beschränkt | Commit `ee8aee9`; heute `entraId` und `role`, ohne aktive Entra-ID-Anbindung. |
| Spätestens 2026-11-21 | Zeitraumsvalidierung und Erstellen von Reservierungen mit Überschneidungsprüfung vorhanden | Stand in Commit `fae01f1`: Start nach Ende wird abgelehnt; gleiche Zeitpunkte werden derzeit zugelassen. Stornierte Reservierungen blockieren nicht. |
| 2026-11-22 | Tests für Reservierungsservice und verschiedene Überschneidungsfälle ergänzt | Commits `9c2947c`, `ac49ae1` und `761b249`; darunter angrenzende Zeiträume und unterschiedliche Fahrzeuge. |
| 2026-11-23 | Service und In-Memory-Repositories für die Verwendung als Spring-Beans verdrahtet | Commit `14c1db2`; auch ein Spring-Kontexttest wurde ergänzt. |
| 2026-11-28 | Backend-Teststand überprüft | 9 Tests liefen gemäss dokumentiertem Teststand erfolgreich; dies ist ein Prüfdatum, kein Abschlussdatum der gesamten Geschäftslogik. |
| 2026-11-29 | Einfache Fahrzeugliste mit lokalen Beispieldaten und `VehicleItem` begonnen | Drei Fahrzeuge werden im Code mit `map` und einem Komponenten-Prop dargestellt. |
| 2026-11-30 | Fahrzeugstatus in der Liste ergänzt und Frontend überprüft | Laut Rückmeldung laufen der Frontend-Build und die Darstellung im Browser. Die Daten bleiben lokale Beispiele. |
| 2026-11-30 | Lokale Fahrzeugübersicht und Auswahl überprüft | Laut Rückmeldung zeigen alle drei Auswahl-Buttons die richtige ID; der Frontend-Build läuft erfolgreich. Die Daten bleiben lokale Beispiele. |

### Noch offene Arbeiten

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
pausiert. Eine einfache Fahrzeugübersicht mit drei lokalen Beispieldaten und
einer `VehicleItem`-Komponente ist begonnen. Dabei werden TypeScript-Typen,
React-Komponenten, JSX und die Darstellung von Listen geübt.

Die Beispieldaten sind vorläufig: Eine Backend-API existiert noch nicht.
Persistenz und Geschäftsregeln bleiben Aufgaben des Backends.

Die Power-Apps-/React-Demoelemente wurden aus der Startseite entfernt. Ein
Seitentitel ist ergänzt; die Fahrzeuge erscheinen aber weiterhin als einfache
Textzeilen.

**Nächster Schritt:** `VehicleItem` als übersichtliche Fahrzeugkarte gestalten
und die vorhandenen Fahrzeugangaben lesbar gliedern. Die Auswahl bleibt dabei
erhalten. Erst danach folgt das Reservierungsformular.

**Verifikation:** Die Auswahl aller drei Beispielsfahrzeuge wurde laut
Rückmeldung am 30. November im Browser geprüft; der aktuelle Frontend-Build
war erfolgreich. Eine Anbindung an das Backend wird dadurch nicht geprüft.

## Planungshistorie

Wichtige Änderungen der Prioritäten und ihres Grundes werden hier datiert
festgehalten. Der aktuelle Plan darüber bleibt auf dem neuesten Stand; die
Historie dokumentiert frühere Entscheidungen knapp und wird nicht bei jeder
Planänderung überschrieben. Die Einträge bis und mit 28. November wurden
nachträglich aus Git-Commits, früheren Planständen und dem
[Entscheidungslog](./DECISIONS.md) rekonstruiert. Daten bezeichnen bei
Commit-Belegen den dokumentierten Stand, nicht zwingend den Tag der
ursprünglichen Entscheidung.

- **2026-10-31 – Ausgangsplan und Backend zuerst:** Vorgesehen waren eine
  Power Apps Code App, eine Spring-Boot-API und Dataverse, ergänzt um Entra ID
  und Azure Container Apps. Der Plan ordnete Domänenmodell, Geschäftslogik und
  Tests vor API, Datenanbindung, fachlichem Frontend und Deployment ein.
  Beleg: Planstand im Commit `7a30e88`.
- **2026-10-31 bis 2026-11-01 – Fundament vor Datenanbindung:** Das
  Domänenmodell wurde umgesetzt; als nächster Schritt wurden Repository-
  Schnittstellen und zunächst eine In-Memory-Implementierung eingeplant. So
  konnte die Geschäftslogik vor der damals vorgesehenen Dataverse-Anbindung
  entwickelt und getestet werden. Belege: Commits `7a30e88`, `817c691` und
  [Entscheidungslog](./DECISIONS.md).
- **2026-11-01 – Stundenweise Reservierungen berücksichtigen:** Der
  Reservierungszeitraum wurde auf Datum und Uhrzeit umgestellt, weil Fahrzeuge
  auch für wenige Stunden benötigt werden. Die Änderung erfolgte vor
  Datenhaltung, API und Frontend und sollte spätere Anpassungen vermeiden.
  Beleg: Commit `817c691` und Entscheidungslog.
- **2026-11-09 bis 2026-11-12 – Datenhaltung und Fachregeln trennen:**
  Repository-Schnittstellen und In-Memory-Implementierungen wurden umgesetzt;
  anschliessend begann die Arbeit am Reservierungsservice. Die
  Verfügbarkeitsprüfung wurde als Geschäftslogik im Service statt im Repository
  vorgesehen, damit sie unabhängig von der Datenhaltung testbar bleibt.
  Belege: Commits `ee8aee9`, `d4b2dff` und Entscheidungslog.
- **2026-11-22 bis 2026-11-23 – Reservierungslogik absichern:** Der
  Reservierungsservice wurde durch Tests zu Überschneidungen und anschliessend
  durch Spring-Verdrahtung ergänzt. Weitere Statuswechsel und die API blieben
  offen. Belege: Commits `9c2947c`, `ac49ae1`, `761b249` und `14c1db2`.
- **2026-11-23 – Projektumfang reduzieren:** Azure, Dataverse und Entra ID
  wurden vorerst aus dem Umfang genommen; stattdessen wurde lokale Ausführung
  mit H2 geplant. Grund war der zu grosse Integrations- und
  Bereitstellungsaufwand für das Projekt. Beleg: Commit `6c26a86` und
  Entscheidungslog.
- **2026-11-28 – Zielbild mit `go-2` abgleichen:** Das Referenzprojekt wurde
  als Orientierung für den vereinfachten Abgabestand berücksichtigt. Für die
  lokale Persistenz wurde Spring JDBC mit `JdbcTemplate` statt Spring Data JPA
  vorgesehen; anschliessend sollte die H2-Datenhaltung vorbereitet werden.
  Beleg: datierter Abgleich im Entscheidungslog und Planstand in Commit
  `6a06ad6` vom 29. November.
- **2026-11-29 – Frontend vorübergehend priorisieren:** Die H2-Arbeit wurde
  pausiert, um die Vorbereitung auf die bevorstehende React-Prüfung mit der
  Projektarbeit zu verbinden. Die Fahrzeugübersicht beginnt mit Beispieldaten;
  API und persistente Datenhaltung bleiben Teil des Projektziels.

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
   - Fahrzeugtyp, vorläufige Beispieldaten und Listendarstellung sind im Code vorhanden
   - Überprüfte lokale Fahrzeugauswahl für das Reservierungsformular nutzen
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

### Geschätzter Gesamtfortschritt: 34 % (Stand 2026-11-30)

Die Prozentzahl ist eine **Planungsschätzung**, keine Messung der tatsächlich
aufgewendeten oder noch benötigten Zeit. Die Gewichte verteilen 100 % auf die
Meilensteine anhand ihres grob erwarteten Aufwands für den aktuellen
Projektumfang. Optionale Erweiterungen zählen nicht mit.

Innerhalb eines Meilensteins zählen seine Teilziele gleich viel. Ein Teilziel
zählt erst, wenn es umgesetzt und angemessen überprüft ist; begonnenes, aber
nicht abgeschlossenes zählt noch nicht. Berechnung:

`Gesamtfortschritt = Summe aus Gewicht × (erledigte Teilziele / alle Teilziele)`

| Meilenstein | Gewicht | Erledigte Teilziele | Beitrag | Status |
| --- | ---: | ---: | ---: | --- |
| Projektgrundlagen | 10 % | 1 / 1 | 10 % | ✅ abgeschlossen |
| Backend: Modell und Repository-Grundlagen | 15 % | 2 / 2 | 15 % | ✅ abgeschlossen |
| Backend: Geschäftslogik | 20 % | 1 / 5 | 4 % | 🔄 teilweise umgesetzt |
| Backend: H2-Datenhaltung | 15 % | 0 / 4 | 0 % | ⏸️ pausiert |
| Backend: REST-API | 15 % | 0 / 3 | 0 % | ⬜ offen |
| Frontend: Kernfunktionen | 20 % | 1 / 4 | 5 % | 🔄 teilweise umgesetzt |
| Gesamtprüfung und Abgabe | 5 % | 0 / 3 | 0 % | ⬜ offen |
| **Gesamt** | **100 %** | | **34 %** | |

### Teilziele und Abschlusskriterien

**Projektgrundlagen (1/1):**
- ✅ Frontend- und Backend-Grundgerüst sowie grundlegendes Fachmodell vorhanden.

**Backend: Modell und Repository-Grundlagen (2/2):**
- ✅ Domänenklassen und Enums für Fahrzeuge, Mitarbeitende und Reservierungen
  vorhanden.
- ✅ Repository-Schnittstellen und In-Memory-Implementierungen vorhanden und
  für die Anwendung mit Spring verdrahtet.

**Backend: Geschäftslogik (1/5):**
- ✅ Reservierung speichern und bestehende Überschneidungsregeln durch Service-
  und Spring-Kontexttests absichern. Gleichzeitige Buchungen sind damit noch
  nicht abgesichert.
- ⬜ Behandlung abgeschlossener Reservierungen festlegen und testen.
- ⬜ Stornierung und zulässige Statuswechsel implementieren und testen.
- ⬜ Übernahme, Rückgabe und dazugehörige Fahrzeugstatusregeln implementieren
  und testen.
- ⬜ Gleichzeitige Reservierungen für dasselbe Fahrzeug gegen
  Doppelbuchungen absichern und überprüfen.

**Backend: H2-Datenhaltung (0/4):**
- ⬜ Spring JDBC und H2 konfigurieren und die Anwendung mit H2 starten.
- ⬜ SQL-Schema für Fahrzeuge, Mitarbeitende und Reservierungen erstellen.
- ⬜ JDBC-Repositories anstelle der In-Memory-Repositories für die Anwendung
  verdrahten.
- ⬜ Persistenz über einen Neustart und bestehende Service-Tests überprüfen.

**Backend: REST-API (0/3):**
- ⬜ Fahrzeugoperationen über REST bereitstellen und testen.
- ⬜ Reservierungsoperationen einschliesslich Statusaktionen über REST
  bereitstellen und testen.
- ⬜ Swagger/OpenAPI für die bereitgestellte API ergänzen und prüfen.

**Frontend: Kernfunktionen (1/4):**
- ✅ Fahrzeugübersicht mit lokalen Beispieldaten darstellen und auswählen.
- ⬜ Reservierungsformular bereitstellen.
- ⬜ Stornierung, Übernahme und Rückgabe in der Oberfläche ermöglichen.
- ⬜ Fachansichten mit der Backend-API verbinden und die Abläufe überprüfen.

**Gesamtprüfung und Abgabe (0/3):**
- ⬜ Demo-Fahrzeugdaten für die lokale Anwendung bereitstellen und prüfen.
- ⬜ Anwendung als Ganzes mit den wesentlichen Benutzerabläufen überprüfen.
- ⬜ Lokale Startanleitung und Abgabedokumentation fertigstellen und prüfen.

Gewichte und Teilziele werden bei Änderungen des Projektumfangs überprüft; die
Prozentzahl kann dadurch auch rückwirkend sinken oder steigen. Die
Planungshistorie hält wesentliche solche Änderungen fest.

## Tagesstand 2026-12-21 – Reservierungsformular

Fahrzeugauswahl und Datumsfelder sind vorhanden. Erste Zeitraumhinweise sind umgesetzt. Gleichheit und Pflichtfelder sowie die Prüfung beim Absenden fehlen noch. Der Button zeigt derzeit eine Meldung ohne Speicherung. TypeScript und Vite-Build waren erfolgreich.

### Tagesstand – Gemeinsamer Formular-State

Die Zeitpunkte werden in HomePage verwaltet und ans Formular weitergegeben. Der Button prüft leere und falsch geordnete Zeiträume. Die Erfolgsmeldung ist vorläufig. Browserprüfung und Backend-Anbindung bleiben offen.

### Tagesstand – Feldvalidierung korrigiert

Fehlende Start- und Endwerte erhalten eigene Meldungen. Die Reihenfolge wird am Endfeld geprüft. Der Button reagiert nur bei gültigem Zeitraum. TypeScript erfolgreich; Browserprüfung steht aus.

## 2026-12-22 – H2-Schema vorbereitet

JDBC und H2 in der POM ergänzt und die lokale Dateidatenbank konfiguriert. Das SQL-Schema enthält Tabellen für Fahrzeuge, Mitarbeitende und Reservierungen inklusive Fremdschlüsseln. Datentypen und eindeutige Schlüssel wurden mit dem Domänenmodell abgeglichen. Der Start mit H2 und die Datenbanktests stehen noch aus.

### H2-Start und Tabellen geprüft

Die lokale H2-Datei wurde angelegt. Die manuelle Abfrage in der H2-Shell zeigte VEHICLE, EMPLOYEE und RESERVATION. Spalten und Fremdschlüssel wurden noch nicht separat geprüft. Nächster Schritt ist die JDBC-Implementierung des VehicleRepository mit Tests.

### 2026-12-22 – Nächster Schritt Fahrzeug-Repository

Die Rollen von VehicleRepository und InMemoryVehicleRepository wurden besprochen. Als nächstes JdbcVehicleRepository mit demselben Interface und JdbcTemplate schrittweise umsetzen. Danach die Spring-Verdrahtung auf die JDBC-Implementierung umstellen und das Speichern sowie Auslesen testen. Die Umsetzung ist noch offen.

### JDBC-Fahrzeug speichern vorbereitet

Die save-Methode in JdbcVehicleRepository verwendet nun ein INSERT mit allen elf Spalten des Schemas und den zugehörigen Fahrzeugwerten. findById, findAll und delete sowie die Spring-Verdrahtung und Tests stehen noch aus. INSERT allein ersetzt vorhandene Datensätze mit gleicher ID noch nicht.

### JDBC-Fahrzeug-Repository ergänzt

FindById, findAll und delete sowie die Abbildung von Datenbankzeilen auf Vehicle sind implementiert. Ein zusätzlicher Vehicle-Konstruktor übernimmt den gespeicherten Status. Ein isolierter H2-Test prüft Speichern, Lesen, Status und Löschen. Der Maven-Testlauf war erfolgreich, 10 Tests bestanden. Die Spring-Verdrahtung und das Verhalten von save bei bereits vorhandenen IDs sind noch offen.

### Fahrzeug-Repository bei Spring registriert

JdbcVehicleRepository ist mit @Repository registriert. Die In-Memory-Fahrzeugklasse bleibt ohne Spring-Registrierung. Der Maven-Testlauf war erfolgreich (10 Tests). Weitere Repositories und die Fachlogik wurden nicht umgestellt.

### Fortschrittsschätzung 2026-12-22

Mit den bisherigen Gewichten ergibt sich grob 47 % statt der früheren 34 %. H2-Konfiguration und Start sowie das SQL-Schema zählen nun als 2 von 4 H2-Teilzielen (zusätzlich 7,5 Prozentpunkte). Das lokale Reservierungsformular zählt als zweites von 4 Frontend-Teilzielen (zusätzlich 5 Prozentpunkte); Browserprüfung und API-Anbindung stehen noch aus. Die Fahrzeug-JDBC-Implementierung ist registriert und isoliert getestet, die vollständige Umstellung aller Repositories und der Persistenztest über einen Neustart stehen noch aus. Die übrigen Meilensteine bleiben unverändert. Die Zahl ist eine Planungsschätzung.

## Rückwärtsplanung – Stand 2026-12-24

**Internes Fertigstellungsziel: 3. Januar 2027.** Bis dahin soll GO im reduzierten Projektumfang vollständig funktionieren, getestet und dokumentiert sein. **Abgabe: 7. Januar 2027**, vom Lernenden als verbindlicher Termin genannt. Das Jahr 2027 ist aus dem heutigen Datum (24. Dezember 2026) abgeleitet. Die Schulwebsite konnte nicht überprüft werden. Weitere Abgabevorgaben sind daher nicht bestätigt.

Die folgenden Zeitfenster sind Planungsvorschläge. Vom 4. bis 7. Januar bleiben vier Tage Reserve für letzte Kontrolle und Abgabe. Der Plan berücksichtigt keine zusätzlichen Schulvorgaben.

| Zeitraum | Priorität und Ergebnis |
| --- | --- |
| 24.–26. Dezember | P1: H2 vervollständigen. JDBC für Mitarbeitende und Reservierungen ergänzen und verdrahten. Zusammen mit dem vorhandenen Fahrzeug-Repository Speichern, Lesen und Persistenz prüfen. Das Schema und der H2-Start sind bereits dokumentiert. |
| 27.–29. Dezember | P1: Reservierungslogik für Stornierung, Übernahme, Rückgabe und zulässige Fahrzeug- und Reservierungsstatus ergänzen. Abgeschlossene Reservierungen und Doppelbuchungen berücksichtigen. Statusregeln und gleichzeitige Buchungen gezielt testen. Die Datenhaltung muss die gewählte Absicherung unterstützen. |
| 30.–31. Dezember | P1: REST-Endpunkte für Fahrzeuge und Reservierungen inklusive Statusaktionen ergänzen und testen. Danach Swagger/OpenAPI prüfen und das vorhandene Formular sowie die Fahrzeugansicht mit der API verbinden. |
| 1.–2. Januar | P1: Stornierung, Übernahme und Rückgabe im Frontend anbinden. Demo-Daten, Fehlerfälle und Browserabläufe prüfen. Maven-Tests, TypeScript, Frontend-Build und Lint ausführen. Zeit für Fehlerbehebung einplanen. Startanleitung und Abgabedokumentation parallel vervollständigen. |
| 3. Januar | Interner Abschluss. Lokalen Start, Daten nach Neustart und den vollständigen Reservierungsablauf prüfen. Dokumentation und Abgabeumfang kontrollieren. Offene Fehler nach Auswirkung priorisieren und den tatsächlichen Prüfstand festhalten. |
| 4.–7. Januar | Reserve für letzte Kontrolle, nötige Korrekturen und Abgabe bis 7. Januar. Keine neuen Funktionen einplanen. |

**Bei Zeitdruck:** Kernabläufe, korrekte Buchungsregeln und lokale Persistenz zuerst sichern. Azure, Dataverse, Entra ID und optionale Erweiterungen bleiben ausserhalb des vereinbarten Umfangs. Falls ein Kernschritt länger dauert, den nächsten Abschnitt neu priorisieren und den Test- und Dokumentationspuffer bis zum 3. Januar möglichst erhalten. Die bisherigen Fortschrittswerte bleiben Schätzungen und belegen keinen Abschluss der geplanten Arbeiten.

### 2026-12-25 – JDBC-Reservierungs-Repository

Der Konstruktor erhält nur JdbcTemplate. Fahrzeug und Mitarbeitende sollen über SQL JOIN gelesen werden. Der Mapper bleibt unverändert. Weitere Methoden und Tests stehen aus.

### 2026-12-26 – Reservation-Domänentests ergänzt

ReservationTest deckt Konstruktorvalidierung und Statuswechsel bei der Stornierung ab. 19 Tests erfolgreich ausgeführt. Die gemeinsame Durchsicht und Tests für Service-Speicherung sowie Fahrzeug- und Mitarbeiter-ID-Validierung bleiben offen.

### 2026-12-26 – Gesamter Backend-Testlauf

Maven test: 32 Tests in 6 Testklassen erfolgreich, keine Fehler oder übersprungenen Tests.

### 2026-12-26 – Restplan für heute nach der Pause

**Zeitbudget:** etwa 90 Minuten konzentrierte Arbeit. Ziel ist ein erster abgeschlossener Übernahme-Ablauf mit Tests. Rund 60 % Gesamtfortschritt sind eine grobe Orientierung und werden nach der Umsetzung neu eingeschätzt.

| Zeit | Schritt |
| --- | --- |
| 15 Min. | Stornierung im Service abrunden: Ablehnung für aktive, abgeschlossene und bereits stornierte Reservierungen prüfen. |
| 10 Min. | Übernahmeregeln gemeinsam festlegen: Nur bestätigte Reservierungen und verfügbare Fahrzeuge zulassen. |
| 20 Min. | Passende Statusmethoden in Reservation und Vehicle gemeinsam erarbeiten. Bestätigt wird aktiv, verfügbar wird vermietet. |
| 25 Min. | Übernahme im ReservationService ergänzen. Beide Zustände vor Änderungen prüfen und beide Änderungen möglichst gemeinsam in einer Datenbanktransaktion speichern. |
| 15 Min. | Erfolgsfall und Ablehnungen testen, insbesondere keine Teiländerung bei einem Konflikt. Backend-Tests ausführen. |
| 5 Min. | Projektplan und Lernprotokoll nach dem tatsächlich geprüften Stand aktualisieren. |

**Vorgehen:** Code in kleinen Schritten zeigen und gemeinsam erarbeiten. Falls der Block länger dauert, die Übernahme sauber abschließen und die verbleibenden Tests terminieren. Rückgabe, REST-API, Frontend-Anbindung und Swagger bleiben für spätere Arbeitseinheiten. Mockito-Spies sind vorerst nicht vorgesehen.

## Tagesplan 2026-12-27 – Rückgabe und Statuswechsel

**Zeitbudget:** 210 Minuten geplante Arbeit und 30 Minuten Puffer für Rückfragen oder Fehlerbehebung, insgesamt etwa 4 Stunden. Ziel sind ungefähr zehn zusätzliche Prozentpunkte am Gesamtprojekt, sofern die Teilziele umgesetzt und überprüft werden. Die Einträge vom 26. Dezember bleiben als Historie erhalten.

**Ausgangspunkt:** Stornierung, Bestätigung und Übernahme sind im Service vorhanden. Ein erster Übernahmetest prüft den Reservierungsstatus. Die Prüfung des Fahrzeugstatus und der Ablehnungsfälle steht noch aus. Rückgabe und Abschluss fehlen im Code. Alle drei JDBC-Repositories sind als Spring-Repositories registriert; ein Neustart der gesamten Anwendung wurde noch nicht überprüft. Der bisher dokumentierte Testlauf mit 32 Tests stammt vom 26. Dezember.

**Zielbild:** `go-2` dient als vereinfachte lokale Referenz mit Spring Boot, H2 und React. REST-API und Frontend-Anbindung bleiben nächste Arbeitsschritte.

| Zeit / Priorität | Arbeit und erwartetes Ergebnis | Abschlusskriterium |
| --- | --- | --- |
| 20 Min. / P1 | Übernahme gemeinsam durchgehen. Zulässige Zustände und Reihenfolge der Prüfungen erklären. | Lernender kann CONFIRMED → ACTIVE und AVAILABLE → RENTED anhand des Codes nachvollziehen. |
| 45 Min. / P1 | Rückgabe in kleinen Schritten erarbeiten. Nur aktive Reservierungen und vermietete Fahrzeuge zulassen. Reservierung auf COMPLETED und Fahrzeug auf AVAILABLE setzen; beide Änderungen gemeinsam speichern. | Gültige Rückgabe ändert beide Zustände. Ungültige Zustände werden vor Änderungen abgelehnt. Speicherung möglichst in einer Transaktion absichern. |
| 45 Min. / P1 | Übernahme absichern. Erfolg und Ablehnung bei falschem Reservierungs- oder Fahrzeugstatus gemeinsam testen. Gespeicherten Fahrzeugstatus mitprüfen. | Beide Zustände sind im Erfolgsfall geprüft. Bei Ablehnung bleiben sie unverändert. Transaktionsgrenzen und mögliche Teiländerungen bei Speicherfehlern prüfen. |
| 40 Min. / P1 | Rückgabe- und Statustests ergänzen. Abgeschlossene Reservierungen bei Überschneidungen fachlich einordnen und Verhalten prüfen. Maven-Tests ausführen. | Erfolg, unzulässige Rückgabe und unveränderte Zustände bei Ablehnung sind getestet. Behandlung abgeschlossener Reservierungen ist festgelegt und getestet oder als offen vermerkt. Testergebnis tatsächlich festhalten. |
| 35 Min. / P2 | Wenn die Kernschritte abgeschlossen sind, Anwendung mit lokaler H2-Datei starten, Testdaten speichern, beenden und erneut starten. Daten und Status wieder auslesen. | Fahrzeuge, Mitarbeitende und Reservierungen sind nach Neustart mit erwarteten Werten lesbar. Bei Zeitmangel Prüfung ausdrücklich offen lassen. Keine vorhandenen Daten löschen. |
| 25 Min. / P1 | Ergebnisse im Plan und bei Bedarf im Lernprotokoll sowie in der relevanten Dokumentation festhalten. Fortschritt neu berechnen und nächste Schritte priorisieren. | Nur überprüfte Teilziele zählen. Offene Fehler und nächste Schritte sind datiert dokumentiert. |

**Fortschrittsschätzung:** Mit den vorhandenen Gewichten liegt der Ausgangspunkt grob bei 50–55 %. Bei 2/4 H2-Teilzielen zusätzlich zur JDBC-Verdrahtung (3/4), 2/4 Frontend-Teilzielen und 1–2/5 Geschäftslogik-Teilzielen ergibt die Rechnung 25 + 4–8 + 11,25 + 10 = 50,25–54,25 %. Die höhere Zahl setzt die vollständige Prüfung des zweiten Geschäftslogik-Teilziels voraus. Die JDBC-Verdrahtung ist im Code sichtbar, die vollständige Prüfung bleibt zu bestätigen.

Zehn weitere Prozentpunkte sind anspruchsvoll. Ein zusätzlich abgeschlossenes Geschäftslogik-Teilziel bringt 4 Punkte, ein weiteres ebenfalls 4. Der vollständige Neustart- und Service-Test kann das letzte H2-Teilziel mit 3,75 Punkten abschliessen. Zusammen wären das bis zu 11,75 zusätzliche Punkte, sofern diese Teilziele am Ausgangspunkt noch nicht gezählt wurden. Übernahme und Rückgabe gehören gemeinsam zu einem Teilziel. Gleichzeitige Buchungen bleiben separat offen, solange ihre Absicherung nicht überprüft ist. Keine Punkte für angefangene Arbeiten vergeben.

**Bei Zeitdruck:** Rückgabe und Zustandsprüfungen zuerst abschliessen, danach Tests. Neustartprüfung bei Bedarf verschieben und als offen dokumentieren. Code und Tests in kleinen Schritten gemeinsam erarbeiten und Änderungen erklären.

## 2026-12-27 – Prüfung des aktuellen Stands

- Backend in einer separaten Projektkopie mit Maven (offline, Mockito als Java-Agent) geprüft. 54 Tests erfolgreich, 0 Fehler, 0 übersprungen.
- Frontend in der Kopie mit npm run build (inklusive TypeScript) erfolgreich geprüft. npm run lint meldet drei Fehler der Regel react-refresh/only-export-components in badge.tsx, button.tsx und theme-provider.tsx.
- VehicleStatus enthält AVAILABLE und RENTED. Beide Verweise im JDBC-Test sind angepasst. Der Frontend-Typ enthält noch MAINTENANCE und sollte gemeinsam geprüft werden.
- complete und returnVehicle sind im Domänenmodell vorhanden und getestet. Die Rückgabe im Service, die Behandlung abgeschlossener Reservierungen bei Überschneidungen sowie die Prüfung der dauerhaften Speicherung nach Neustart bleiben offen.
- Keine Anwendungscode- oder Teständerungen bei dieser Prüfung. Kein neuer Gesamtfortschrittswert allein aus den Tests abgeleitet.

### 2026-12-27 – Tagesziele nach Zwischenstand

- Backend in separater Kopie geprüft. 58 Tests erfolgreich, keine Fehler oder übersprungenen Tests.
- Rückgabe ist im Service mit Statusprüfung und Transaktion implementiert. Erfolgsfall und Ablehnung einer nicht aktiven Reservierung sind im Service-Test vorhanden. Die Ablehnung eines nicht vermieteten Fahrzeugs und die Prüfung beider Zustände bei Übernahme bleiben zu ergänzen.
- Frontend-Fahrzeugtyp an Backend angepasst. ESLint im gesamten Frontend zuletzt erfolgreich. Der frühere Build war erfolgreich, nach den letzten Änderungen wurde er noch nicht erneut ausgeführt.
- Die Aufgabenfolie verlangt Unit-Tests für die Logik. Diese zählen 15 % der Bewertung. Ein separates Frontend-Testframework ist auf der Folie nicht vorgeschrieben.

**Nächste Schritte für heute, vorgeschlagene Reihenfolge**

1. Einen Service-Test für die Rückgabe mit aktivem Reservierungsstatus und verfügbarem Fahrzeug ergänzen. Ausnahme und unveränderte Zustände prüfen.
2. Übernahme mit vermietetem Fahrzeug sowie erfolgreicher Übernahme auf beide Zustände prüfen. Backend-Tests erneut ausführen.
3. Umgang mit abgeschlossenen Reservierungen bei Überschneidungen fachlich entscheiden und testen.
4. H2-Dateipersistenz nach Neustart prüfen, sofern Zeit bleibt. Anschliessend REST-API und Frontend-Anbindung priorisieren.
5. Frontend-Build erneut prüfen und Ergebnisse dokumentieren. Keine zusätzlichen Fortschrittspunkte ohne Prüfung vergeben.

### 2026-12-27 – H2-Prüfung wiederholt

JdbcReservationRepositoryTest und BackendApplicationTests in separater Kopie erneut ausgeführt. 4 Tests erfolgreich. Der JDBC-Test öffnet die temporäre H2-Datei erneut und prüft gespeicherte Werte. Der Spring-Kontexttest nutzt eine In-Memory-Datenbank. Ein vollständiger Neustart der Anwendung mit derselben H2-Datei bleibt offen.


### 2026-12-27 – Tagesziel REST-API

**Ziel:** Fahrzeug- und Reservierungs-API inklusive Statusaktionen sowie Swagger/OpenAPI umsetzen und prüfen. Der bisherige Stand enthält Spring Web MVC und die Geschäftslogik, aber noch keine Controller.

1. Fahrzeugliste als GET-Endpunkt bereitstellen. Antwortformat prüfen und mit einem API-Test absichern.
2. Reservierungen erstellen und lesen sowie Stornierung, Übernahme und Rückgabe über Endpunkte anbieten. Vorhandenen Service verwenden, Eingaben und wichtige Fehlerantworten prüfen.
3. Swagger/OpenAPI ergänzen und die Endpunkte dokumentieren. API-Tests und Maven-Gesamttest ausführen, Dokumentation aktualisieren.

Die Referenz `go-2` dient als Orientierung. Code und Tests in kleinen Schritten gemeinsam erarbeiten. Bei Zeitdruck offene Punkte festhalten. Die 15 Prozentpunkte für die REST-API zählen erst nach Abschluss und Prüfung aller drei Teilziele.

### 2026-12-27 – Fahrzeugdaten aktualisieren

Das VehicleRepository hat eine zusätzliche Update-Methode. JDBC aktualisiert nur Fahrzeugdetails und lässt den Status unverändert. Die In-Memory-Implementierung erhält den bisherigen Status ebenfalls. Der Controller verwendet vorerst weiterhin save. Die Umstellung auf update und gezielte Tests für Statuserhalt und unbekannte IDs bleiben offen. In einer separaten Kopie liefen 58 bestehende Backend-Tests erfolgreich.

### 2026-12-27 – PUT an Repository-Update angeschlossen

Der Fahrzeug-Controller nutzt jetzt die Update-Methode. Ein fehlender Datensatz führt zu 404; der gespeicherte Status bleibt beim SQL-Update erhalten. Alle 58 bestehenden Backend-Tests liefen in einer separaten Kopie erfolgreich. Gezielte Tests für Status-Erhalt und unbekannte IDs sowie eine manuelle PUT-Prüfung bleiben offen.

### 2026-12-28 – Fahrzeug-API-Tests

VehicleControllerTest prüft GET, POST, PUT und DELETE mit MockMvc und einer separaten H2-In-Memory-Datenbank. PUT prüft zusätzlich den Statuserhalt und eine unbekannte ID, DELETE die wiederholte Löschung. Testtransaktionen werden zurückgerollt. In einer separaten Projektkopie liefen alle 62 Backend-Tests erfolgreich. Die Reservierungs-API und OpenAPI-Dokumentation bleiben offen.

### 2026-12-28 – Reservierungs-API begonnen

ReservationRequest enthält Fahrzeug-ID, Start- und Endzeit. Der ReservationController und seine API-Tests stehen noch aus. Für diese kleine Ergänzung wurde kein neuer Testlauf ausgeführt.

### 2026-12-28 – ReservationController ergänzt

Der Controller bietet POST und GET für Reservierungen sowie PATCH für Bestätigung, Stornierung, Übernahme und Rückgabe. Er verwendet den bestehenden ReservationService für die Geschäftsregeln. Für die lokale Demo wird die Entra-ID der mitarbeitenden Person als employeeId-Parameter übergeben; eine Anmeldung und Rechteprüfung sind noch offen. Die bestehenden 62 Backend-Tests liefen in einer separaten Projektkopie erfolgreich. Eigene API-Tests für Reservierungen fehlen noch. Als Nächstes den POST-Ablauf gemeinsam durchgehen und die Endpunkte mit MockMvc prüfen. OpenAPI bleibt offen.

### 2026-12-28 – Reservierungs-Controller vereinfacht

Der Controller verwendet nur noch den ReservationService. Der Service lädt Fahrzeug und Mitarbeitende und sucht Reservierungen. Zwei neue Service-Testfälle prüfen das Anlegen und fehlende Referenzen. In einer separaten Projektkopie liefen 64 Backend-Tests erfolgreich. Eigene Reservierungs-API-Tests und OpenAPI bleiben offen.


### 2026-12-30 – Fahrzeugliste im Frontend

Die Startseite lädt die Fahrzeugliste über GET /vehicles. TypeScript, Vite-Build und ESLint für die beiden geänderten Dateien erfolgreich. Der Vite-Proxy lieferte HTTP 200. In Edge zeigten beide Karten nach Auswahl die passenden Details. Offen sind die Browserprüfung mit leerer Liste und bei API-Fehlern sowie die separate Reservierungsanbindung.


### 2026-12-30 – Demo-Benutzerwahl

Die drei Demoprofile und die Auswahl im Header sind implementiert. Ein zweimaliger SQL-Test in separatem H2 ergab genau drei Profile. Als Nächstes die gewählte ID für Buchung und persönliche Liste verwenden. Admin-Funktionen und Rechteprüfung bleiben offen.

### 2027-01-01 – Meine Reservationen

Buchung und persönliche Liste sind im Frontend verbunden. TypeScript und ESLint bestanden. Offen bleiben der Browsercheck und die Aktionen der einzelnen Buchungen.

### 2027-01-01 – Confirm

Confirm ist angebunden. TypeScript, ESLint und isolierte Prüfungen mit simulierten Antworten bestanden. Browserprüfung, Cancel, Pick Up und Return bleiben offen.

### 2027-01-01 – Reservationsaktionen

Alle vier Aktionen angebunden. TypeScript, ESLint und simulierte Klicks für fünf Status inklusive HTTP-Fehler, Netzfehler und laufender Anfrage geprüft. Browsercheck mit echtem Backend offen.

### 2027-01-01 – Ansichtswechsel

Ansichten getrennt. TypeScript, ESLint und simulierter Wechsel mit Profil und Datumswerten geprüft. Visuelle Kontrolle im Browser offen.

### 2027-01-01 – Fahrzeug deaktivieren

Deaktivierung umgesetzt. 91 Backend-Tests bestanden, TypeScript und ESLint ohne Fehler. Rollenwechsel, Filter und Klickablauf simuliert. Browserprüfung nach Backend-Neustart offen.
