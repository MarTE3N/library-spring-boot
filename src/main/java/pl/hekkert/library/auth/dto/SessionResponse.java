package pl.hekkert.library.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record SessionResponse(
        @JsonProperty("access_token")
        String accessToken,

        @JsonProperty("access_token_expires_at")
        long accessTokenExpiresAt
) {}
