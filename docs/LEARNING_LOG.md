# Lernjournal

## 2026-12-25 – JDBC

Zum gemeinsamen Durchgehen offen bleiben die Konstruktorinjektion, die Umwandlung der Fremdschlüssel in Objekte und MERGE zum Anlegen und Aktualisieren.


## 2026-12-22 – Repository und Anwendungsschichten

- Die Rollen von Domain, Application und Infrastructure wurden am Reservierungsablauf besprochen. Die Application koordiniert den Ablauf über Repository-Interfaces und fachliche Regeln.
- Der Unterschied zwischen Interface und Repository wurde besprochen. Das Interface beschreibt die Methoden, ein Repository übernimmt den Zugriff auf gespeicherte Fachobjekte.
- Der Lernende hat erklärt, dass InMemoryVehicleRepository eine konkrete Klasse mit einer HashMap ist und die im VehicleRepository vorgegebenen Methoden zum Speichern, Finden und Löschen umsetzt.
- Als nächstes anhand von JdbcVehicleRepository üben, wie derselbe Vertrag mit H2 und JdbcTemplate umgesetzt wird. Die JDBC-Implementierung und ihre Tests stehen noch aus.


## 2026-12-21 – Bedingte Darstellung in React

- vehicles.find sucht anhand der ausgewählten ID das erste passende Fahrzeug und liefert sonst undefined.
- selectedVehicle && (...) zeigt die Details nur an, wenn ein Fahrzeugobjekt vorhanden ist.
- Die bedingte Anzeige wurde im Code geprüft. Weiteres Lernziel ist, das Verhalten von && und den Datenfluss im Browser zu erklären.


## 2026-11-30 – React-Props praktisch angewendet

- **Projektkontext:** Die Fahrzeugliste übergibt jedes Fahrzeug an
  `VehicleItem`; die Komponente zeigt unter anderem dessen Status an.
- **Bisher verstanden:** Das Fahrzeugobjekt kann als Prop übergeben und in der
  Komponente über seine Eigenschaften verwendet werden. Die Umbenennung von
  Schleifenvariable und Prop wurde selbst vorgenommen und laut Rückmeldung
  mit Build und Browser überprüft.
- **Weiter üben:** Props als Eingabeobjekt und Destructuring erklären; React-State
  für Interaktionen einsetzen.
- **Aktueller Lernschritt:** `useState`, ein Prop für eine Funktion und
  `onClick` wurden anhand der Fahrzeugauswahl eingeführt. Den Datenfluss und
  die Unterscheidung zwischen Typbeschreibung und Funktion weiter üben. Laut
  Rückmeldung funktioniert die Auswahl aller drei Fahrzeuge im Browser; der
  Frontend-Build war erfolgreich.

## 2026-11-29 – React-Liste und Funktionen

- **Projektkontext:** Eine Fahrzeugliste mit lokalen Beispieldaten wird mit
  `map` und einer `VehicleItem`-Komponente dargestellt.
- **Bisher verstanden:** Eine Arrow Function kann einer Konstante zugewiesen
  werden und Parameter als Eingaben entgegennehmen. `map` sammelt die
  Rückgabewerte der einzelnen Durchläufe in einem neuen Array; `forEach`
  führt stattdessen Aktionen aus, ohne ein Ergebnis-Array zurückzugeben.
- **Weiter üben:** React-Props als Eingabeobjekt und das Herauslösen einer
  Eigenschaft mittels Destructuring sind noch nicht sicher verstanden.

## 2026-11-23 – Projektumfang und Datenbankwahl

- Die geplante Azure- und Dataverse-Anbindung würde den Projektaufwand zu stark
  erhöhen.
- Eine bewusste Begrenzung des Umfangs ist eine wichtige Projektentscheidung:
  Die Anwendung wird lokal entwickelt und soll H2 verwenden, statt Azure und
  Dataverse anzubinden.
- Entra ID wird vorerst nicht integriert. Das Mitarbeiter-Modell behält
  `entraId` und `role`, damit eine Anmeldung später ergänzt werden kann;
  aktuell gibt es keine Entra-Authentifizierung.

## 2026-11-23 – Spring-Verdrahtung und Tests

- `@Repository` und `@Service` markieren Klassen, die Spring beim
  Component-Scan als Beans registriert und standardmässig beim Start erstellt.
  Eine Bean wird standardmässig pro Spring-Kontext einmal angelegt.
- Der Konstruktor des `ReservationService` fordert ein
  `ReservationRepository` an; Spring übergibt die passende Implementierung.
  `@Autowired` in einem Test stellt dem Test Beans zur Verfügung.
- Die In-Memory-Repositories speichern weiterhin in einer `HashMap`;
  `@Repository` macht daraus keine Datenbank. Beim Neustart gehen die Daten
  verloren.
- Fachliche Tests können Service und Repository ohne Spring selbst erstellen.
  Ein `@SpringBootTest` lädt den Kontext und prüft ergänzend die
  Zusammenarbeit der Spring-Beans. Der Test `reservationIsSaved` wurde
  erfolgreich ausgeführt.
- Lokale Variablen innerhalb einer Methode haben keinen Zugriffsmodifizierer
  wie `private`. Bei Feldern auf Klassenebene kann `private` verwendet werden.
- `assertEquals` vergleicht Werte; `assertSame` prüft, ob zwei Referenzen
  dasselbe Objekt bezeichnen.

## 2026-10-31 – Java-Domänenmodell

### Das habe ich gelernt

**Paketstruktur in Java:**

- Der Verzeichnispfad muss genau dem Paketnamen entsprechen.
- `package ch.golders.backend.domain;` → Die Datei liegt in
  `ch/golders/backend/domain/`.
- Ohne Paketdeklaration befindet sich eine Klasse im Standardpaket und kann
  nicht importiert werden.

**Aufzählungstypen (Enums):**

- Enums eignen sich für kleine, bekannte Wertemengen, die das System steuern
  (Status, Rollen, Typen).
- Veränderliche oder von Benutzern eingegebene Daten sollten keine Enums sein
  (zum Beispiel Marken und Modelle).
- Beispiel: `FuelType` als Enum ✅, `make` als Zeichenkette ✅

**Unveränderlichkeit mit `final`:**

- Felder, die sich nie ändern, als `final` deklarieren.
- Das verhindert versehentliche Änderungen.
- Der Code wird dadurch verständlicher und threadsicherer.
- Beispiel: `private final String id;` – der Wert kann nur im Konstruktor
  gesetzt werden.

**Kapselung:**

- Felder immer als `private` deklarieren.
- Zugriff nur über Getter erlauben.
- Keine Setter für Felder bereitstellen, die sich nicht ändern sollen.
- Später sprechende Methoden statt Setter verwenden (zum Beispiel `rent()`
  statt `setStatus()`).

**Bidirektionale Beziehungen vermeiden:**

- `Employee` enthält keine `List<Reservation>`.
- Beziehungen werden über Repositories abgebildet.
- Das ist einfacher, flexibler und weniger fehleranfällig.

**Moderne Datums-API:**

- `java.time.LocalDate` statt der veralteten Klasse `java.util.Date` verwenden.
- Ein Datum ohne Uhrzeit und Zeitzone eignet sich zum Beispiel für Geburtstage
  und Reservierungszeiträume.

**Maven:**

- `mvnw.cmd compile` kompiliert den Code.
- Der Maven Wrapper lädt automatisch die passende Maven-Version herunter.
- Die Kompilierung erfolgt dateiweise; neu kompiliert werden nur geänderte
  Dateien.
- Bytecode-Dateien (`.class`) laufen überall dort, wo eine JVM verfügbar ist.

**Git-Commit-Nachrichten:**

- Conventional Commits verwenden: `feat:`, `fix:`, `docs:`, `chore:` usw.
- Die erste Zeile kurz halten (höchstens 50–72 Zeichen).
- Einzelheiten in den Nachrichtentext schreiben.

## 2026-11-09 – Repository-Schnittstellen in Java

### Das habe ich gelernt

**Schnittstellen als Verträge:**

- Eine Schnittstelle legt Methodensignaturen fest, aber keine Implementierung.
- Methoden sind implizit `public`; der Sichtbarkeitsmodifizierer kann
  weggelassen werden.
- Die Geschäftslogik hängt nur von der Schnittstelle ab, nicht von der
  konkreten Umsetzung (Dependency Inversion). Das ermöglicht unterschiedliche
  technische Implementierungen; aktuell ist lokale Persistenz mit H2 geplant.

**Fallstrick beim Standardpaket:**

- Ohne `package`-Deklaration befindet sich eine Klasse im unbenannten
  Standardpaket.
- Klassen in benannten Paketen können Klassen aus dem Standardpaket nicht
  importieren.
- Typische Fehlermeldung: „cannot find symbol“ für eine eigentlich vorhandene
  Klasse.

## 2026-11-09 – Repository-Muster: Schnittstelle und Implementierung

### Das habe ich gelernt

**Trennung von Schnittstelle (`domain`) und Klasse (`infrastructure`):**

- Die Schnittstelle in `domain` ist der **Vertrag** (Steckdose): Sie enthält
  Signaturen, aber keine Logik.
- Die Klasse in `infrastructure` ist die **Umsetzung** (Stecker): Sie enthält
  die tatsächliche Logik, zum Beispiel mit einer `HashMap`.
- Mit `implements` wird dem Compiler zugesichert, dass alle Methoden der
  Schnittstelle bereitgestellt werden.
- `@Override` kennzeichnet Methoden aus der Schnittstelle; der Compiler kann
  so vor Tippfehlern warnen.

**Vorteile:**

- Eine andere Umsetzung kann ergänzt werden, ohne die Geschäftslogik an eine
  konkrete Datenhaltung zu koppeln.
- Der Service kennt nur die Schnittstelle. Beim Wechsel der Umsetzung sind
  daher **keine Änderungen** am Service nötig.
- Abhängigkeiten zeigen nach innen in Richtung `domain` (Dependency Inversion).

**Auch intern über Schnittstellen programmieren:**

- `Map<String, Vehicle> vehicles = new HashMap<>()` statt
  `HashMap<...> vehicles`.
- Dasselbe Prinzip gilt also auch eine Ebene tiefer.

## 2026-11-09 – In-Memory-Repositories umgesetzt

### Das habe ich gelernt

**`HashMap` als „Datenbank“:**

- Bei `HashMap<String, Vehicle>` ist der Schlüssel die ID und der Wert das
  Objekt.
- `put(key, value)` entspricht INSERT/UPDATE, `get(key)` entspricht SELECT und
  `values()` liefert alle Einträge.
- `findAll()` gibt `new ArrayList<>(map.values())` zurück (defensive Kopie –
  Aufrufer können die interne Map nicht verändern).

**Filtern mit Schleifen:**

- Über `map.values()` iterieren, mit `if` filtern und passende Einträge in
  einer Ergebnisliste sammeln.
- Beziehungen anhand von **ID-Vergleichen** statt anhand von Objektverweisen
  prüfen:
  `reservation.getVehicle().getId().equals(vehicle.getId())`

**Methodenverkettung:**

- Bei `reservation.getVehicle().getId()` liefert jeder Getter ein Objekt
  zurück, auf dem anschliessend der nächste Getter aufgerufen wird.
- `Reservation` speichert Objekte (`Vehicle`, `Employee`), nicht deren IDs.

**Häufige Fehlerquellen:**

- Die Methodensignatur bei `implements` muss **exakt** mit der Schnittstelle
  übereinstimmen (Name, Parametertypen und Rückgabetyp). Andernfalls meldet der
  Compiler, dass eine abstrakte Methode nicht umgesetzt wurde.
- Java unterscheidet Gross- und Kleinschreibung: `entraId` ≠ `entraID`.
  Bei „cannot find symbol“ sollte oft die Schreibweise geprüft werden.
- Methoden, die nicht in der Schnittstelle deklariert sind, dürfen kein
  `@Override` tragen.

## 2026-11-12 – Service und Überschneidungsprüfung

- `domain` beschreibt das Fachmodell und die Repository-Verträge;
  `application` koordiniert Anwendungsfälle; `infrastructure` setzt technische
  Zugriffe um. Je nach Zuständigkeit können Fachregeln auch im Modell liegen.
- Ein Service implementiert das Repository nicht selbst. Er erhält ein
  Repository-Objekt über seinen Konstruktor und verwendet es über den
  Schnittstellentyp. Eine Schnittstelle erzeugt kein Objekt; Spring übernimmt
  inzwischen die Verdrahtung für den Reservierungsservice und das
  In-Memory-Reservierungsrepository.
- Jede In-Memory-Repository-Instanz besitzt eine eigene Map. Beim Neustart der
  Anwendung gehen die darin gespeicherten Daten verloren.
- Zwei gültige Zeiträume überschneiden sich, wenn jeder vor dem Ende des
  anderen beginnt. Direkt aneinandergrenzende Zeiträume überschneiden sich
  nicht.
- Enum-Werte werden als Enums verglichen, nicht als Text.

## 2026-11-21 – Reservierungsservice

- Der Konstruktor von `Reservation` prüft, dass der Startzeitpunkt nicht nach
  dem Endzeitpunkt liegt.
- `ReservationService.reserve(...)` prüft auf Überschneidungen mit bestehenden
  Reservierungen und speichert die neue Reservierung über das Repository.
- Der Spring-Kontext-Test prüft, ob die Anwendung startet. Fachliche Tests für
  den Reservierungsservice fehlen noch.

### Nächste Lernziele

- (Zum Stand vom 2026-11-21) Den Reservierungsservice und das Repository in
  Spring verdrahten.
- Das Verhalten bei abgeschlossenen Reservierungen festlegen.
- Gültige Zeiträume und relevante Reservierungsstatus fachlich testen.
- Weitere Unit-Tests mit JUnit schreiben.
- Statuswechsel mit Validierung umsetzen.

**Fortschritt (2026-11-23):** Die Spring-Verdrahtung wurde ergänzt und mit
einem Spring-Kontexttest geprüft. Mehrere Tests decken inzwischen
Überschneidungen, direkt anschliessende Zeiträume, stornierte Reservierungen
und verschiedene Fahrzeuge ab. Das Verhalten abgeschlossener Reservierungen
und Statuswechsel sind weiterhin offen.

## 2026-11-22 – Erster Test für den Reservierungsservice

- Eine JUnit-Testmethode führt eine Aktion aus und prüft das Ergebnis mit
  einer Assertion. Ein grüner Test ohne Assertion beweist nicht, dass die
  Reservierung gespeichert wurde.
- Für den Test erhält der Service ein konkretes In-Memory-Repository über
  seinen Konstruktor. Ein nicht initialisiertes Repository-Feld ist `null`
  und führt beim Methodenaufruf zu einer `NullPointerException`.
- Der erste Test speichert eine Reservierung, ruft sie über ihre ID ab und
  prüft mit `assertSame`, ob es dasselbe Objekt ist.
- `findById` ruft das gespeicherte Objekt ab; erst die Assertion prüft das
  Ergebnis. Ein erfolgreicher Methodenaufruf allein beweist nicht, dass
  gespeichert wurde. `assertSame` prüft Objektidentität, nicht gleiche Werte;
  bei einer späteren Datenbankanbindung kann ein Wertevergleich sinnvoll sein.
- Ein weiterer Test prüft, dass eine überschneidende Reservierung abgelehnt
  wird: `assertThrows` ist erfolgreich, wenn die erwartete Ausnahme auftritt.
  Ohne Ausnahme oder bei einem anderen Ausnahmetyp schlägt der Test fehl.
- Ein einfaches `try`/`catch` reicht dafür nicht aus, wenn der Test bei einer
  ausbleibenden Ausnahme nicht ausdrücklich fehlschlägt.
- Direkt aneinandergrenzende Reservierungen sind erlaubt. Feste Zeitpunkte
  stellen sicher, dass der Test tatsächlich denselben Grenzzeitpunkt prüft.
- Eine bereits stornierte Reservierung blockiert denselben Zeitraum nicht.
  Sie wird zur Testvorbereitung direkt im Repository gespeichert; danach
  prüft der Test die neue Reservierung über den Service.
- Eine teilweise Überschneidung desselben Fahrzeugs wird in beiden
  zeitlichen Richtungen abgelehnt. Verschiedene Fahrzeuge können dagegen
  zur gleichen Zeit reserviert werden.
- Weitere Fälle für Zeiträume und Reservierungsstatus sind noch offen; siehe
  den aktuellen Stand im Projektplan.

Beispiele: [ReservationServiceTest](../backend/src/test/java/ch/golders/backend/application/ReservationServiceTest.java).

## 2026-12-21 – Fahrzeugkarte wiederverwenden

- VehicleItem wird für die Fahrzeugliste und die Anzeige des ausgewählten Fahrzeugs verwendet. Das vermeidet doppelte Darstellung.
- Als nächster Schritt wurde ein separates Reservierungsformular mit Start- und Endzeit vorgeschlagen. Die Eingaben sollen in React-State verwaltet werden.
- Die Wiederverwendung wurde im Code geprüft. Die Umsetzung des Formulars und die Browserprüfung stehen aus.

## 2026-12-21 – Reservierungsansicht prüfen

- VehicleItem dient der Auswahl, VehicleDetails zeigt die Details. ReservationForm hält die beiden Eingaben im lokalen State.
- Als Nächstes die Reihenfolge der Zeitpunkte prüfen und erklären, wann die Eingaben beim Fahrzeugwechsel erhalten bleiben.
- TypeScript und Vite-Build erfolgreich. Neun Backend-Tests in einer Arbeitskopie erfolgreich. ESLint meldet drei Fehler in Vorlagendateien. Browserprüfung steht aus.

## 2026-12-21 – Zeitraumprüfung im Frontend

- Die Eingaben haben min- und max-Grenzen. Eine bedingte Meldung prüft, ob der Start nach dem Ende liegt. Gleiche Zeitpunkte und leere Eingaben sind noch offen.
- Nächster Lernschritt: Strenge Reihenfolge prüfen und den Reservierungsbutton mit den Eingaben verbinden.
- TypeScript und Vite-Build erfolgreich. ESLint meldet weiterhin drei Fehler in Vorlagendateien.

## 2026-12-21 – State zwischen Komponenten

- HomePage verwaltet beide Zeitpunkte. ReservationForm erhält Werte und Setter als Props und aktualisiert sie bei Eingaben. Der Reservierungsbutton liest dieselben Werte.
- TypeScript wurde erfolgreich geprüft. Die Erfolgsanzeige speichert weiterhin keine Reservierung.

## 2026-12-21 – Feldbezogene Validierung

- Fehlende Eingaben werden nach einem Reservierungsversuch am jeweiligen Feld angezeigt. Eine falsche Reihenfolge wird beim Endfeld gemeldet.
- Der gemeinsame State steuert die Anzeige. Der Erfolgshinweis bleibt eine Simulation. TypeScript wurde erfolgreich geprüft.

## 2026-12-22 – SQL-Schema und H2

Besprochen wurden die H2-Verbindung über Spring Boot, die Initialisierung mit schema.sql sowie Primärschlüssel, Fremdschlüssel, NOT NULL und UNIQUE. Als nächstes die Beziehungen zwischen den drei Tabellen gemeinsam erklären und den Start prüfen. Das Verständnis ist noch nicht bestätigt.

## 2026-12-22 – H2-Shell

Besprochen wurden der Java-Start der H2-Shell, die Verbindung zur lokalen Datenbank und die Abfrage der Tabellennamen. Die Abfrage lieferte die drei erwarteten Tabellen. Eine Anleitung steht in H2_DATABASE_GUIDE.md.

## JDBC-Repository – nächstes Lernziel

Die Methoden findById, findAll und delete sowie die Umwandlung eines ResultSet in Vehicle sind nun implementiert und getestet. Als nächstes gemeinsam die Zuordnung der Spalten, die Suche ohne Treffer und die Übergabe des Fahrzeugstatus erklären. Verständnis dieser neuen Methoden ist noch nicht bestätigt.

### Spring-Registrierung des Fahrzeug-Repository

Im Fahrzeug-Repository wurde @Repository ergänzt. Beim nächsten Einstieg kann die Erstellung durch Spring und die Übergabe des JdbcTemplate gemeinsam besprochen werden.

## 2026-12-25 – Konstruktor-Injektion bei Reservierungen

Die zusätzliche VehicleRepository-Injektion wurde entfernt. JdbcTemplate ermöglicht das Lesen von Fahrzeug- und Mitarbeiterdaten über SQL JOIN. Verständnis noch nicht bestätigt.

## 2026-12-26 – Stornierungsregeln besprochen

Die Statuswerte PROVISIONAL, CONFIRMED, ACTIVE, COMPLETED und CANCELLED wurden im Zusammenhang mit der Stornierung besprochen. Der Lernende schlug vor, nur provisorische und bestätigte Reservierungen stornieren zu lassen. Die Umsetzung im ReservationService und die Tests stehen aus. Das Verständnis der Implementierung ist noch nicht bestätigt.

## 2026-12-26 – Stornierung im Objekt umgesetzt und gelesen

Der gespeicherte Code prüft CANCELLED, ACTIVE und COMPLETED in Reservation.cancel und setzt danach den Status. Der Service ruft cancel auf und speichert anschließend. Der Umgang mit einem fehlenden Status ist noch offen. Tests wurden bei dieser Durchsicht nicht ausgeführt; Verständnis der Implementierung noch nicht bestätigt.

## 2026-12-26 – Pflichtwerte im Reservation-Konstruktor

Der gespeicherte Konstruktor weist fehlenden Status, fehlendes Fahrzeug und fehlenden Mitarbeiter mit IllegalArgumentException zurück. Die Prüfungen wurden im Code durchgesehen. Null-Werte für Start und Ende werden vor der Zeitprüfung noch nicht gesondert geprüft. Tests wurden bei dieser Durchsicht nicht ausgeführt; das Verständnis ist noch nicht bestätigt.

## 2026-12-26 – Reihenfolge der Konstruktorprüfungen

ID, Nummer und Zeitwerte haben nun Prüfungen. Der Zeitvergleich steht noch vor den Null-Prüfungen und kann deshalb bei fehlenden Zeitwerten eine NullPointerException auslösen. Als nächstes die Null-Prüfungen vorziehen. isEmpty akzeptiert weiterhin reine Leerzeichen. Tests nicht ausgeführt.

## 2026-12-26 – Reihenfolge erneut geprüft

Die ID wird jetzt mit isBlank geprüft. Die Startzeit wird vor dem Vergleich geprüft, die Endzeit noch danach. Nächster Schritt ist, den Zeitvergleich hinter beide Null-Prüfungen zu verschieben. Die Nummer nutzt weiterhin isEmpty. Tests nicht ausgeführt.

## 2026-12-26 – Konstruktorprüfungen korrigiert

Im gespeicherten Code werden ID und Reservierungsnummer auf null und Leerraum geprüft. Beide Zeitwerte werden vor ihrem Vergleich auf null geprüft. Die Reihenfolge wurde im Code kontrolliert. Tests wurden nicht ausgeführt; das Verständnis wurde nicht gesondert geprüft.

## 2026-12-26 – Erster Reservation-Konstruktor-Test

Der gespeicherte Test erzeugt Fahrzeug, Mitarbeiter und eine gültige Reservierung und prüft sie mit assertNotNull. Die Testklasse liegt noch im Infrastruktur-Paket. Als nächstes die Zuordnung zum Domain-Testpaket besprechen. Testlauf und Verständnisbestätigung stehen aus.

## 2026-12-26 – ReservationTest im Domain-Paket

Der gespeicherte Test liegt nun im Domain-Testpaket. Package und Ordner stimmen überein. Die Domänenklassen sind ohne zusätzliche Imports erreichbar. Testlauf und Verständnisbestätigung stehen aus.

## 2026-12-26 – Test für leere Reservierungs-ID

Der gespeicherte Domain-Test erstellt gültige Fahrzeug- und Mitarbeiterdaten und erwartet beim Konstruktoraufruf mit leerer ID eine IllegalArgumentException über assertThrows. Der Fall wurde im Code geprüft. Ein Testlauf und eine Bestätigung des Verständnisses stehen aus.

## 2026-12-26 – Gemeinsames Test-Setup geprüft

ReservationTest erzeugt Fahrzeug und Mitarbeiter in einer BeforeEach-Methode. Der Test für eine leere ID erwartet weiterhin eine IllegalArgumentException über assertThrows. Im Code durchgesehen; kein Testlauf durchgeführt.

## 2026-12-26 – ID-Testfälle durchgesehen

Leere und blanke Reservierungs-IDs werden passend getestet. Zwei weitere Tests wiederholen dieselben Eingaben trotz anderer Namen. Die Tests zu Fahrzeug- und Mitarbeiter-IDs erwarten derzeit Ausnahmen, die die gelesenen Konstruktoren nicht auslösen. Als nächstes die Validierung in Vehicle und Employee sowie getrennte Tests dafür besprechen. Keine Tests ausgeführt.

## 2026-12-26 – ReservationTest vervollständigt

Die Testklasse enthält gültige Konstruktion, einzelne ungültige Pflichtwerte und Zeiträume sowie erlaubte und abgelehnte Stornierungen. Maven führte 19 Tests erfolgreich aus. Fahrzeug- und Mitarbeiter-ID-Validierung gehören in eigene Klassen und sind hier nicht geprüft. Die gemeinsame Durchsicht steht aus; Verständnis der neuen Tests ist noch nicht bestätigt.

## 2026-12-26 – Service-Stornierungstest geprüft

Der neue Test speichert eine provisorische Reservierung, ruft den Service zum Stornieren auf und prüft den gefundenen Status. Alle acht Service-Tests liefen erfolgreich. Da das In-Memory-Repository dieselbe Objektinstanz hält, beweist die Statusprüfung allein keinen erneuten save-Aufruf. Ein gezielter Aufruf- oder Persistenztest bleibt sinnvoll. Verständnis noch nicht gesondert bestätigt.

## 2026-12-26 – Service-Test für aktive Reservierungen geprüft

Der neue Test verwendet eine eigene aktive Reservierung, erwartet beim Stornieren eine IllegalStateException und prüft den unveränderten Status. Im Code geprüft; bei dieser Durchsicht kein Testlauf.

## 2026-12-26 – Bestätigung geprüft

Die neue confirm-Methode wurde gelesen. CONFIRMED, CANCELLED und COMPLETED werden abgewiesen; ACTIVE fällt noch durch und würde fälschlich bestätigt. Nächster Schritt ist die Beschränkung auf PROVISIONAL. Tests bei dieser Durchsicht nicht ausgeführt.

### Bestätigung auf erlaubten Übergang begrenzt

Die gespeicherte confirm-Methode erlaubt nur PROVISIONAL nach CONFIRMED. Bereits bestätigte Reservierungen erhalten eine eigene Ausnahme, alle übrigen Status eine allgemeine Ausnahme. Code geprüft, Tests bei dieser Durchsicht nicht ausgeführt.

### Service-Bestätigungstest durchgesehen

Der neue Test bestätigt eine provisorische Reservierung über den Service und prüft den gefundenen Status. Die Service-Methode delegiert an die Reservierung und speichert danach. Die Statusprüfung allein belegt beim In-Memory-Repository keinen separaten save-Aufruf. Bei dieser Durchsicht keine Tests ausgeführt.

### Service-Bestätigungsfälle geprüft

Die Tests decken PROVISIONAL sowie die Ablehnung von CONFIRMED, ACTIVE, COMPLETED und CANCELLED ab. Alle 14 Service-Tests liefen erfolgreich. Bei Ablehnung wird auch der unveränderte Status geprüft. Die In-Memory-Statusprüfung belegt keinen separaten Speicheraufruf.

### Aktivierung im Domain-Test geprüft

Der neue Test erstellt eine bestätigte Reservierung, ruft activate direkt auf und prüft deren Status ACTIVE. Code durchgesehen; kein Testlauf bei dieser Durchsicht.

### Aktivierungstests geprüft

ReservationTest prüft den erfolgreichen Wechsel von CONFIRMED nach ACTIVE sowie die Ablehnung von PROVISIONAL, ACTIVE, COMPLETED und CANCELLED bei unverändertem Status. Alle 24 Domain-Tests liefen erfolgreich. Die Übernahme des Fahrzeugs im Service bleibt separat zu ergänzen.

### 2026-12-27 – Frontend-Prüfung und Anforderungen

Der Fahrzeugtyp wurde an die Backend-Statuswerte angepasst. Die Unterschiede zwischen Lint, Build und Unit-Tests wurden besprochen. ESLint läuft im Frontend ohne Meldungen. Die Projektfolie fordert Unit-Tests für die Logik und bewertet sie mit 15 %. Ein Frontend-Testframework ist dort nicht ausdrücklich verlangt. Verständnis wurde noch nicht gesondert überprüft.

### 2026-12-28 – Vereinfachung des Controllers

Besprochen wurden die Aufgaben von API, Service und Repository. Die Suche wurde in den Service verschoben. Als nächster Lernschritt ist der neue Buchungsablauf gemeinsam durchzugehen.


### 2026-12-30 – Fahrzeugliste im Frontend

useEffect startet den Abruf mit fetch. response.ok zeigt an, ob der HTTP-Aufruf erfolgreich war. setVehicles speichert die Liste im React-State und React aktualisiert die Karten. Offene Lernfrage – warum unterscheiden wir Ladezustand, leere Antwort und Fehler?

### 2026-12-30 – Lernpunkt für den Schulvortrag zur Startervorlage

Die 404-Seite mit dem shadcn/ui-Button „Go home“ stammt aus der Microsoft-Vorlage. Für die Fahrzeugkarte `VehicleItem` in `home.tsx` nutzt GO direkt Tailwind-Klassen. Daran lässt sich zeigen, wie man fertige Komponenten übernimmt und eigene Oberflächen mit denselben CSS-Werkzeugen gestaltet.

**So prüfe ich die Herkunft** – Ich vergleiche die lokale `not-found.tsx` mit dem [Original von Microsoft](https://github.com/microsoft/PowerAppsCodeApps/blob/main/templates/starter/src/pages/not-found.tsx) und folge dem Import von `Button` zur lokalen Datei `src/components/ui/button.tsx`. Die Paketliste allein zeigt nicht, welche Komponente eine Seite verwendet.

**Was habe ich gelernt?** Ich kann am Quellcode erkennen, welche Komponenten aus der Vorlage stammen und wie ich eigene Fahrzeugkarten mit Tailwind gestalte.

Laut `07_Semesterprojekt.pdf` (Seite 7) sind für die Präsentation ca. 15 Minuten vorgesehen. Sie umfasst eine Demo, die Struktur und Highlights des Quellcodes sowie eine individuelle Reflexion. Für Fragen ist keine Dauer angegeben.

### 2026-12-30 – Offene Pendenz für den Schulvortrag

- [ ] Soll ich die manuelle Tastaturbedienung von `VehicleItem` in [home.tsx](../frontend/src/pages/home.tsx) beibehalten, vereinfachen oder entfernen? Für Rückfragen der Dozentin möchte ich erklären können, wie `role`, `tabIndex`, `onKeyDown`, `preventDefault()` und `onSelect()` zusammenspielen. Als mögliche Vereinfachung prüfen, ob ein natives `<button>` mit eingebauter Bedienung per Enter und Leertaste passt.


### 2026-12-30 – Demo-Benutzerwahl

Ein kontrolliertes Auswahlfeld verbindet den angezeigten Eintrag mit dem React-State. Beim Wechsel werden die bisherigen Formulareingaben zurückgesetzt. Offene Lernfrage: Warum reicht eine im Browser gewählte Mitarbeiter-ID für die Demo, aber nicht für die Prüfung von Zugriffsrechten?

### 2027-01-01 – Meine Reservationen

Die HomePage erzeugt mit map je eine Zeile und sucht mit find das Fahrzeug zur vehicleId. Das Ergebnis kann undefined sein, solange die Fahrzeuge noch laden.

### 2027-01-01 – Confirm

Eine Zeile meldet die Aktion über einen Callback. Die HomePage ergänzt die ID der jeweiligen Buchung und löst nach Erfolg das Neuladen aus.
2027-01-01 – Separate Button-Props: onConfirm benötigt keinen Aktionsparameter. Die Pfeilfunktion merkt sich die ID der jeweiligen Reservation und übergibt sie erst beim Klick.

### 2027-01-01 – Reservationsaktionen

Je Button eine eigene parameterlose Funktion als Prop. Vier benannte Funktionen der HomePage teilen die HTTP- und Fehlerbehandlung.

### 2027-01-01 – Ansichtswechsel

Die beiden Buttons ändern activeView. Der ternäre Ausdruck im JSX wählt den sichtbaren Bereich. Formulardaten bleiben im übergeordneten State erhalten.

### 2027-01-01 – Fahrzeug deaktivieren

Für die Auswahl wird die Fahrzeugliste gefiltert. Die vollständige Liste liefert weiterhin die Fahrzeugnamen zur Buchungshistorie. Der separate Button löst keine Zeilenauswahl aus.
