# Book Wishlist – Backend

Spring Boot / Java 17, Gradle und PostgreSQL. Die Anwendung verwaltet die Bücher
einer persönlichen Wunschliste. Der Controller stellt die HTTP-Schnittstelle
bereit, BookService enthält die Geschäftslogik und WishlistBookRepository
verwaltet die Daten in PostgreSQL.

## Starten

Eine PostgreSQL-Datenbank bereitstellen und die Umgebungsvariablen
`DB_URL` (JDBC-URL), `DB_USERNAME` und `DB_PASSWORD` setzen.
Keine echten Zugangsdaten ins Repository schreiben. Anschließend:

```bash
./gradlew bootRun
```

Auf Render wird der Dockerfile-Build mit Java 17 genutzt. Die Zugangsdaten
bleiben in den Environment Variables des Backend-Dienstes.

## HTTP-Schnittstelle

| Methode | Pfad | Funktion |
| --- | --- | --- |
| GET | /books | Bücher abrufen |
| POST | /books | Buch hinzufügen |
| PUT | /books/{id} | Buch bearbeiten |
| PATCH | /books/{id}/purchased | Kaufstatus ändern |
| DELETE | /books/{id} | Buch löschen |

POST und PUT verarbeiten Titel, Autor, Genre, Priorität und Kaufstatus.
Titel und Autor dürfen nicht leer sein; Priorität ist Hoch, Mittel oder Niedrig.
PATCH erwartet z. B. `{"purchased":true}`. Ein unbekanntes Buch liefert 404.

## Tests

```bash
./gradlew test bootJar
```

Die Integrationstests verwenden eine isolierte H2-In-Memory-Datenbank. Sie
prüfen HTTP-Anfragen, gespeicherte Werte, Fehlerfälle sowie CRUD und Kaufstatus,
ohne die Render-Datenbank zu ändern. GitHub Actions führt sie bei Pushs und
Pull Requests automatisch aus und baut das JAR.
