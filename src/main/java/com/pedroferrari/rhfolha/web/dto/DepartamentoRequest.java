package com.pedroferrari.rhfolha.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DepartamentoRequest(@NotBlank @Size(max = 80) String nome) {
}
