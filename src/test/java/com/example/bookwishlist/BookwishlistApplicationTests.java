package com.example.bookwishlist;

import com.example.bookwishlist.model.WishlistBook;
import com.example.bookwishlist.repository.WishlistBookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class BookwishlistApplicationTests {
    @LocalServerPort
    private int port;
    @Autowired
    private WishlistBookRepository repository;
    private final HttpClient client = HttpClient.newHttpClient();

    @BeforeEach
    void reset() {
        repository.deleteAll();
    }

    @Test
    void createReadEditPurchaseAndDelete() throws Exception {
        var created = send("POST", "/books",
                """
                {"title":"Schuld und Sühne","author":"Dostojewski","genre":"Roman","priority":"Hoch","purchased":false}
                """);
        assertEquals(200, created.statusCode());
        WishlistBook book = repository.findAll().get(0);
        Long id = book.getId();
        assertTrue(send("GET", "/books", null).body().contains("Schuld und Sühne"));

        var edited = send("PUT", "/books/" + id,
                """
                {"title":"Neuer Titel","author":"Neuer Autor","genre":"Krimi","priority":"Niedrig","purchased":false}
                """);
        assertEquals(200, edited.statusCode());
        book = repository.findById(id).orElseThrow();
        assertEquals("Neuer Titel", book.getTitle());
        assertEquals("Neuer Autor", book.getAuthor());
        assertEquals("Krimi", book.getGenre());
        assertEquals("Niedrig", book.getPriority());
        assertEquals(1, repository.count());

        assertEquals(200, send("PATCH", "/books/" + id + "/purchased", "{\"purchased\":true}").statusCode());
        assertTrue(repository.findById(id).orElseThrow().isPurchased());
        assertEquals(200, send("PATCH", "/books/" + id + "/purchased", "{\"purchased\":false}").statusCode());
        assertFalse(repository.findById(id).orElseThrow().isPurchased());

        assertEquals(204, send("DELETE", "/books/" + id, null).statusCode());
        assertFalse(repository.existsById(id));
        assertEquals(404, send("DELETE", "/books/" + id, null).statusCode());
    }

    @Test
    void rejectsInvalidInputAndUnknownBook() throws Exception {
        assertEquals(400, send("POST", "/books", "{\"title\":\" \",\"author\":\"Autor\"}").statusCode());
        assertEquals(400, send("POST", "/books", "{\"title\":\"Buch\",\"author\":\"Autor\",\"priority\":\"Andere\"}").statusCode());
        assertEquals(0, repository.count());
        assertEquals(404, send("PUT", "/books/999999", "{\"title\":\"Buch\",\"author\":\"Autor\"}").statusCode());
        assertEquals(404, send("PATCH", "/books/999999/purchased", "{\"purchased\":true}").statusCode());
    }

    @Test
    void invalidEditDoesNotChangeStoredBook() throws Exception {
        WishlistBook book = repository.save(new WishlistBook(null, "Alt", "Autor", "Roman", "Hoch", false));
        assertEquals(400, send("PUT", "/books/" + book.getId(), "{\"title\":\"Neu\",\"author\":\"\"}").statusCode());
        assertEquals("Alt", repository.findById(book.getId()).orElseThrow().getTitle());
        assertEquals(400, send("PATCH", "/books/" + book.getId() + "/purchased", "{}").statusCode());
    }

    private HttpResponse<String> send(String method, String path, String body) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
        if (body != null) builder.header("Content-Type", "application/json");
        return client.send(builder.method(method, body == null
                ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body)).build(),
                HttpResponse.BodyHandlers.ofString());
    }
}
