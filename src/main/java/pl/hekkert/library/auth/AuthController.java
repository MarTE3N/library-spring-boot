package pl.hekkert.library.auth;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pl.hekkert.library.auth.dto.AuthRequest;
import pl.hekkert.library.auth.dto.SessionResponse;
import pl.hekkert.library.exception.BadRequestException;
import pl.hekkert.library.exception.InternalServerErrorException;

import java.net.URI;

@RestController
@RequestMapping("/auth")
public class AuthController {

    AuthService authService;

    @Autowired
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/register")
    public ResponseEntity<Void> register(
        @Valid @RequestBody AuthRequest body
    ) {
        authService.createUser(body.username(), body.password());

        URI location = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/auth/login")
                .build().toUri();

        return ResponseEntity.created(location).build();
    }


    @PostMapping("/login")
    public SessionResponse login(
            @Valid @RequestBody AuthRequest body
    ) {
        return authService.login(body.username(), body.password());
    }
}
