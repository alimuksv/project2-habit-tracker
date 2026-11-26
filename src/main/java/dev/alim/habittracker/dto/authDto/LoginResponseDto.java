package dev.alim.habittracker.dto.authDto;

public record LoginResponseDto(
        String token,
        String username
) { }
