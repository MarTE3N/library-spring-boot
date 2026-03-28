package pl.hekkert.library.security;

import org.apache.tomcat.util.http.parser.Authorization;
import org.jspecify.annotations.Nullable;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import pl.hekkert.library.exception.UnauthorizedException;

import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

public class UserIdAuthentication extends AbstractAuthenticationToken {
    private final UUID userId;

    public UserIdAuthentication(UUID userId) {
        super(Collections.emptyList());
        this.userId = userId;
        setAuthenticated(true);
    }

    @Override
    public @Nullable Object getCredentials() {
        return null;
    }

    @Override
    public UUID getPrincipal() {
        return userId;
    }

    public static Optional<UUID> getUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null) return Optional.empty();

        Object principal = auth.getPrincipal();

        if (principal instanceof UUID) return Optional.of((UUID) principal);

        return Optional.empty();
    }

    public static UUID requireUserId() {
        return getUserId().orElseThrow(() -> new UnauthorizedException("User is not authenticated"));
    }
}
