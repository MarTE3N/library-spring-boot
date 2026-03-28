package pl.hekkert.library.books;

import org.hibernate.Session;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.client.RestTestClient;
import pl.hekkert.library.auth.AuthService;
import pl.hekkert.library.auth.dto.SessionResponse;
import pl.hekkert.library.books.dto.BookResponse;
import pl.hekkert.library.books.dto.UpdateBookRequest;
import pl.hekkert.library.security.UserAccessToken;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class BookControllerTest {

    @LocalServerPort
    private int port;

    @Autowired
    private AuthService authService;

    RestTestClient client;

    String validAccessToken;
    List<String> usersToDelete;

    @BeforeEach
    void setUp() {
        client = RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();

        String username = "testuser" + System.currentTimeMillis();
        String password = "testpass" + System.currentTimeMillis();
        usersToDelete = new ArrayList<>( );
        authService.createUser(username, password);
        usersToDelete.add(username);
        SessionResponse sessionResponse = authService.login(username, password);

        validAccessToken = sessionResponse.accessToken();
    }
    @AfterEach
    void tearDown() {
        usersToDelete.forEach(authService::deleteUserByUsername);
    }

    @Test
    @WithMockUser
    void getAllBooks() {
        var books = getTestCreateBookModels();

        TestPagedModel<BookResponse> response = client.get()
                .uri("/api/v1/books?page=0&size=10")
                .header("Authorization", "Bearer " + validAccessToken)
                .exchange()
                .expectStatus().isOk()
                .expectBody(new ParameterizedTypeReference<TestPagedModel<BookResponse>>(){})
                .returnResult()
                .getResponseBody();

        assertNotNull(response);
        assertNotNull(response.content());
        assertTrue(
                response.content().stream()
                        .anyMatch(book ->
                                books.stream().anyMatch(b ->
                                        b.title().equals(book.title())
                                )
                        )
        );
    }

    private @NonNull List<BookResponse> getTestCreateBookModels() {
        List<TestCreateBookModel> books = List.of(
                new TestCreateBookModel("Test Book 1", "Author 1", "2020-01-01"),
                new TestCreateBookModel("Test Book 2", "Author 2", "2021-01-01")
        );

        List<BookResponse> bookResponseList = new ArrayList<>();

        books.forEach(book -> {
            BookResponse bookResp = client.post()
                    .uri("/api/v1/books")
                    .header("Authorization", "Bearer " + validAccessToken)
                    .body(book)
                    .exchange()
                    .expectStatus().isCreated()
                    .expectBody(BookResponse.class)
                    .returnResult()
                    .getResponseBody();

            assertNotNull(bookResp);
            bookResponseList.add(bookResp);
        });
        return bookResponseList;
    }

    @Test
    void getBook() {
        var book = getTestCreateBookModels().getFirst();

        BookResponse response = client.get()
                .uri("/api/v1/books/" + book.bookId())
                .header("Authorization", "Bearer " + validAccessToken)
                .exchange()
                .expectStatus().isOk()
                .expectBody(BookResponse.class)
                .returnResult()
                .getResponseBody();
        assertNotNull(response);
        assertEquals(book.title(), response.title());
        assertEquals(book.author(), response.author());
        assertEquals(book.publishedDate(), response.publishedDate());
        assertEquals(book.createdAt(), response.createdAt());
        assertEquals(book.isOwner(), response.isOwner());
    }

    @Test
    void createBook() {
        var book = new TestCreateBookModel("Test Book 3", "Author 3", "2022-01-01");
        BookResponse response = client.post()
                .uri("/api/v1/books")
                .header("Authorization", "Bearer " + validAccessToken)
                .body(book)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(BookResponse.class)
                .returnResult()
                .getResponseBody();
        assertNotNull(response);
        assertEquals(book.title(), response.title());
        assertEquals(book.author(), response.author());
        assertEquals(book.publishedDate(), response.publishedDate());
        assertTrue(response.isOwner());
    }

    @Test
    void deleteBook() {
        var book = getTestCreateBookModels().getFirst();

        client.delete()
                .uri("/api/v1/books/" + book.bookId())
                .header("Authorization", "Bearer " + validAccessToken)
                .exchange()
                .expectStatus().isNoContent();
    }

    @Test
    void patchBook() {
        var book = getTestCreateBookModels().getFirst();

        var updateModel = new UpdateBookRequest("Updated Title", null, null);

        BookResponse response = client.patch()
                .uri("/api/v1/books/" + book.bookId())
                .header("Authorization", "Bearer " + validAccessToken)
                .body(updateModel)
                .exchange()
                .expectStatus().isOk()
                .expectBody(BookResponse.class)
                .returnResult()
                .getResponseBody();

        assertNotNull(response);
        assertEquals(updateModel.title(), response.title());
        assertEquals(book.author(), response.author());
    }
}