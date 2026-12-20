package io.github.ikersanje10.reservationslab.interfaces.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record EventRequest(@NotBlank String name, @Min(1) int capacity) {

}
