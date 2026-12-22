# Mit der lokalen H2-Datenbank verbinden

Diese Anleitung gilt für die lokale GO-Demo unter Windows mit PowerShell und Java 21.
Die Datenbankdatei liegt bei einem Start aus dem Backend-Ordner unter `backend/data/go.mv.db`.

## 1. Backend bei Bedarf starten

Im Ordner `backend` ausführen:

```powershell
.\mvnw.cmd spring-boot:run
```

Spring Boot verbindet sich mit H2 und führt beim Start `schema.sql` aus.
Für den Zugriff mit der separaten H2-Shell das Backend zuerst mit `Ctrl+C` beenden.
Die eingebettete Datenbank kann nur von einem Prozess gleichzeitig geöffnet werden.

## 2. H2-Shell öffnen

Im Ordner `backend` ausführen:

```powershell
java -cp "$env:USERPROFILE\.m2\repository\com\h2database\h2\2.4.240\h2-2.4.240.jar" org.h2.tools.Shell
```

Der Pfad verwendet die bei der Einrichtung vorhandene H2-Version. Falls Maven später eine andere Version verwendet, den Pfad entsprechend anpassen. Die JAR-Dateien liegen unter `%USERPROFILE%\.m2\repository\com\h2database\h2`.

## 3. Verbindung herstellen

Die Eingaben einzeln bestätigen.

| Abfrage | Eingabe |
| --- | --- |
| URL | `jdbc:h2:file:./data/go;IFEXISTS=TRUE` |
| Driver | Enter für den Standardwert |
| User | `sa` |
| Password | Enter für das leere lokale Passwort |

`IFEXISTS=TRUE` verhindert, dass bei einem falschen Pfad versehentlich eine neue Datenbank erstellt wird.
Der relative Pfad bezieht sich auf den Ordner, aus dem die Shell gestartet wurde.

## 4. Tabellen prüfen

Erst nach `Connected` und am `sql>`-Prompt diese Abfrage in einer Zeile eingeben:

```sql
SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = 'PUBLIC';
```

Erwartet werden `VEHICLE`, `EMPLOYEE` und `RESERVATION`.
Die Abfrage zeigt die vorhandenen Tabellen, sie prüft noch keine gespeicherten Datensätze.

## 5. Shell beenden

Am `sql>`-Prompt `exit` eingeben. Danach kann das Backend wieder gestartet werden.

## Häufige Fehler

- **Datenbank nicht gefunden** – Prüfen, ob das Terminal im Backend-Ordner steht und `data/go.mv.db` existiert.
- **Datenbank bereits in Benutzung** – Das laufende Backend oder eine andere H2-Shell zuerst beenden.
- **Klasse nicht gefunden** – Prüfen, ob die H2-JAR am angegebenen Pfad liegt. SQL-Abfragen erst am `sql>`-Prompt eingeben.

Die leeren Zugangsdaten sind nur für die lokale Demo vorgesehen. Die Datenbankdatei nicht mit echten Daten ins Repository einchecken.
