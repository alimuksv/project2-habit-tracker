package dev.alim.habittracker.dto.authDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequestDto(

    @NotBlank
    String username,

    @NotBlank
    String password

) { }
