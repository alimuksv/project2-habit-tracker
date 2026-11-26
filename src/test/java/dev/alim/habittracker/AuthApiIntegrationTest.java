package dev.alim.habittracker;


import dev.alim.habittracker.dto.HabitDto.HabitRequestDto;
import dev.alim.habittracker.dto.HabitDto.HabitResponseDto;
import dev.alim.habittracker.dto.authDto.LoginRequestDto;
import dev.alim.habittracker.dto.authDto.LoginResponseDto;
import dev.alim.habittracker.dto.authDto.RegisterRequestDto;
import dev.alim.habittracker.entity.Habit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)

@AutoConfigureTestRestTemplate
@ActiveProfiles("test")
public class AuthApiIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void loginWithIncorrectPasswordReturns401Test(){

        RegisterRequestDto registerRequest = new RegisterRequestDto(
                "john_test",
                "john_test@test.com",
                "secret123"
        );

        restTemplate.postForEntity(
                "/api/auth/register",
                registerRequest,
                String.class
                );

        LoginRequestDto loginRequest =
                new LoginRequestDto(
                        "john_test",
                        "wrongPassword"
                );

        ResponseEntity<String> response =
                restTemplate.postForEntity(
                        "/api/auth/login",
                        loginRequest,
                        String.class
                );

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());

    }

    @Test
    void getHabitsWithoutTokenReturn401Test(){

        ResponseEntity<String> response =
                restTemplate.getForEntity(
                        "/api/habits",
                        String.class
                );

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                response.getStatusCode()
        );
    }

    @Test
    void aliceCannotSeeBobsHabitsTest(){

        String suffix = UUID.randomUUID()
                .toString()
                .substring(0, 8);

        String aliceUsername = "alice_" + suffix;
        String bobUsername = "bob_" + suffix;

        RegisterRequestDto registerAlice = new RegisterRequestDto(
                aliceUsername,
                aliceUsername + "@test.com",
                "alice212"
        );

        RegisterRequestDto registerBob = new RegisterRequestDto(
                bobUsername,
                bobUsername + "@test.com",
                "bobik100"
        );

        restTemplate.postForEntity(
                "/api/auth/register",
                registerAlice,
                String.class
        );

        restTemplate.postForEntity(
                "/api/auth/register",
                registerBob,
                String.class
        );

        ResponseEntity<LoginResponseDto> aliceLogin =
                restTemplate.postForEntity(
                        "/api/auth/login",
                        new LoginRequestDto(aliceUsername, "alice212"),
                        LoginResponseDto.class
                );

        String aliceToken = aliceLogin.getBody().token();

        ResponseEntity<LoginResponseDto> bobLogin =
                restTemplate.postForEntity(
                        "/api/auth/login",
                        new LoginRequestDto(bobUsername, "bobik100"),
                        LoginResponseDto.class
                );

        String bobToken = bobLogin.getBody().token();

        ///alice
        HttpHeaders aliceHeaders = new HttpHeaders();
        aliceHeaders.setBearerAuth(aliceToken);

        HabitRequestDto aliceHabit = new HabitRequestDto(
                "Learn java",
                "Every day",
                1
        );

        HttpEntity<HabitRequestDto> aliceRequest =
                new HttpEntity<>(aliceHabit, aliceHeaders);

        restTemplate.postForEntity(
                "/api/habits",
                aliceRequest,
                HabitResponseDto.class
        );

        ///bob
        HttpHeaders bobHeaders = new HttpHeaders();
        bobHeaders.setBearerAuth(bobToken);

        HabitRequestDto bobHabit = new HabitRequestDto(
                "Learn Python",
                "every evening",
                2
        );

        HttpEntity<HabitRequestDto> bobRequest =
                new HttpEntity<>(bobHabit, bobHeaders);

        restTemplate.postForEntity(
                "/api/habits",
                bobRequest,
                HabitResponseDto.class
        );

        HttpEntity<Void> aliceGetRequest =
                new HttpEntity<>(aliceHeaders);

        ResponseEntity<List<HabitResponseDto>> response =
                restTemplate.exchange(
                        "/api/habits",
                        HttpMethod.GET,
                        aliceGetRequest,
                        new ParameterizedTypeReference<List<HabitResponseDto>>() {
                        }
                );

        assertEquals(HttpStatus.OK, response.getStatusCode());

        List<HabitResponseDto> habits = response.getBody();
        assertNotNull(habits);
        assertEquals(1, habits.size());
        assertEquals("Learn java", habits.getFirst().name());

    }
}
