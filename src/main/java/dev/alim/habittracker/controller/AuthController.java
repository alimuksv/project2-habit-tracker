package dev.alim.habittracker.controller;

import dev.alim.habittracker.dto.authDto.LoginRequestDto;
import dev.alim.habittracker.dto.authDto.LoginResponseDto;
import dev.alim.habittracker.dto.authDto.RegisterRequestDto;
import dev.alim.habittracker.dto.authDto.RegisterResponseDto;
import dev.alim.habittracker.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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


@Tag(
        name = "Authentication",
        description = "Authentication management API"
)
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final static Logger log = LoggerFactory.getLogger(AuthController.class);


    @Operation(
            summary = "Registration",
            description = "Create new registration to user"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Account successfully created"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request to create account"
            )
    })
    @PostMapping("/register")
    public ResponseEntity<RegisterResponseDto> createRegister(
            @Valid @RequestBody RegisterRequestDto request
            ){
        log.info("Called createRegister");
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.register(request));
    }


    @Operation(
            summary = "Login",
            description = "Log in to account"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Log in successfully completed"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "User is not authenticated"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request to log in"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Invalid username or password"
            )
    })
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(
            @Valid @RequestBody LoginRequestDto request
    ){
        log.info("Called login");
        return ResponseEntity.status(HttpStatus.OK).body(userService.login(request));
    }

}
