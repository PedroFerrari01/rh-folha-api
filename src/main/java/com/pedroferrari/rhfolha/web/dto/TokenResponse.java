package com.pedroferrari.rhfolha.web.dto;

public record TokenResponse(String token, String tipo, long expiraEmSegundos) {
}
