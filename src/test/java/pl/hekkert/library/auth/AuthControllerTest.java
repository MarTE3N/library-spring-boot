package pl.hekkert.library.auth;


import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.web.servlet.client.RestTestClient;
import pl.hekkert.library.auth.dto.AuthRequest;
import pl.hekkert.library.auth.dto.SessionResponse;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class AuthControllerTest {

    @LocalServerPort
    private int port;

    @Autowired
    private AuthService authService;

    RestTestClient client;

    private AuthRequest body;
    private List<String> usersToDelete;

    @BeforeEach
    void setUp() {
        client = RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();

        String randomUsername = "testuser" + System.currentTimeMillis();
        body = new AuthRequest(randomUsername, "testpass");
        usersToDelete = List.of( randomUsername );
    }

    @AfterEach
    void tearDown() {
        usersToDelete.forEach(authService::deleteUserByUsername);
    }

    @Test
    void register() {
        client.post()
                .uri("/api/v1/auth/register")
                .body(body)
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().location("http://localhost:" + port + "/api/v1/auth/login");
    }

    @Test
    void login() {
        authService.createUser(body.username(), body.password());

        SessionResponse rsp = client.post()
                .uri("/api/v1/auth/login")
                .body(body)
                .exchange()
                .expectStatus().isOk()
                .expectBody(SessionResponse.class)
                .returnResult().getResponseBody();

        assertNotNull(rsp);
        assertNotNull(rsp.accessToken());
        assertTrue(new Date().before(new Date(rsp.accessTokenExpiresAt())));

    }

    @Test
    void loginSqlInjectionAttempt() {
        String injectionUsername = "admin' --";
        AuthRequest sqlInjectionBody = new AuthRequest(injectionUsername, "any-password");

        client.post()
                .uri("/api/v1/auth/login")
                .body(sqlInjectionBody)
                .exchange()
                .expectStatus().is4xxClientError();
    }

    @Test
    void registerLongPasswordDdosProtection() {
        String massivePassword = "a".repeat(1024 * 1024);
        AuthRequest dosBody = new AuthRequest("dos_user", massivePassword);

        client.post()
                .uri("/api/v1/auth/register")
                .body(dosBody)
                .exchange()
                .expectStatus().isBadRequest();
    }
}
