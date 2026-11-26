package dev.alim.habittracker.controller;

import dev.alim.habittracker.dto.authDto.LoginRequestDto;
import dev.alim.habittracker.dto.authDto.LoginResponseDto;
import dev.alim.habittracker.dto.authDto.RegisterRequestDto;
import dev.alim.habittracker.dto.authDto.RegisterResponseDto;
import dev.alim.habittracker.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final static Logger log = LoggerFactory.getLogger(AuthController.class);

    @PostMapping("/register")
    public ResponseEntity<RegisterResponseDto> createRegister(
            @Valid @RequestBody RegisterRequestDto request
            ){
        log.info("Called createRegister");
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(
            @Valid @RequestBody LoginRequestDto request
    ){
        log.info("Called login");
        return ResponseEntity.status(HttpStatus.OK).body(userService.login(request));
    }

}
