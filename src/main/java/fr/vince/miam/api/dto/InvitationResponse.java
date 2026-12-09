package fr.vince.miam.api.dto;

import java.time.Instant;

public record InvitationResponse(String code, Instant expireLe) {
}