package dev.alim.habittracker;


import dev.alim.habittracker.dto.authDto.LoginRequestDto;
import dev.alim.habittracker.dto.authDto.LoginResponseDto;
import dev.alim.habittracker.dto.authDto.RegisterRequestDto;
import dev.alim.habittracker.entity.UserEntity;
import dev.alim.habittracker.repository.UserRepository;
import dev.alim.habittracker.security.JwtService;
import dev.alim.habittracker.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.security.core.AuthenticationException;

import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class UserServiceTest {

    @Autowired
    private UserService userService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private JwtService jwtService;

    @Test
    void registerUserTest(){

        RegisterRequestDto request = new RegisterRequestDto(
                "john",
                "john@test.com",
                "secret123"
        );

        userService.register(request);

        UserEntity savedUser = userRepository.findByUsername("john")
                .orElseThrow();

        assertNotEquals("secret123", savedUser.getPasswordHash());

        assertTrue(
                passwordEncoder.matches(
                        "secret123",
                        savedUser.getPasswordHash()
                )
        );


    }

    @Test
    void loginWithCorrectPasswordTest(){

        userService.register(
                new RegisterRequestDto(
                        "john",
                        "john@test.com",
                        "secret123"
                )
        );

        LoginResponseDto response = userService.login(
                new LoginRequestDto("john", "secret123")
        );

        assertNotNull(response.token());
        assertFalse(response.token().isBlank());

        assertEquals("john", response.username());

        assertEquals(
                "john",
                jwtService.extractUsername(response.token())
        );

    }

    @Test
    void loginWithIncorrectPassword(){

        userService.register(
                new RegisterRequestDto(
                        "john",
                        "john@test.com",
                        "secret123"
                )
        );


        assertThrows(AuthenticationException.class,
                () -> userService.login(
                    new LoginRequestDto("john", "WRONG_PASSWORD")
                )
        );

    }

}
