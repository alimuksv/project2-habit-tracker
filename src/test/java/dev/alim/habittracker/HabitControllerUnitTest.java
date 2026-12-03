package dev.alim.habittracker;

import dev.alim.habittracker.config.SecurityConfig;
import dev.alim.habittracker.controller.HabitController;
import dev.alim.habittracker.dto.HabitDto.HabitRequestDto;
import dev.alim.habittracker.dto.HabitDto.HabitResponseDto;
import dev.alim.habittracker.entity.UserEntity;
import dev.alim.habittracker.exception.HabitNotFoundException;
import dev.alim.habittracker.security.AppUserDetails;
import dev.alim.habittracker.security.JwtService;
import dev.alim.habittracker.service.HabitService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Optional;

import static dev.alim.habittracker.service.RecordService.log;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;


@WebMvcTest(HabitController.class)
@Import(SecurityConfig.class)
public class HabitControllerUnitTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private HabitService habitService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserDetailsService userDetailsService;


    @Test
    void getHabitById_WhenExists_returns200() throws Exception{

        Long userId = 15L;
        UserEntity userEntity = new UserEntity(
                "john",
                "john@test.com",
                "PASS_HASH"
        );

        ReflectionTestUtils.setField(userEntity, "id", userId);

        AppUserDetails principal = new AppUserDetails(userEntity);

        HabitResponseDto expected = new HabitResponseDto(
                10L,
                "Пить воду",
                "ок, 2 литра",
                5,
                LocalDate.now(),
                "Гриша"
        );

        when(habitService.getHabitById(10L, userId))
                .thenReturn(expected);


        assertNotNull(principal);
        assertNotNull(principal.getId());
        assertEquals(userId, principal.getId());

        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(
                        principal,
                        null,
                        principal.getAuthorities()
                );

        log.info(
                "TEST principal identity: {}, userId: {}",
                System.identityHashCode(principal),
                principal.getId()
        );

        log.info(
                "AUTH principal identity: {}",
                System.identityHashCode(auth.getPrincipal())
        );

        mockMvc.perform(get("/api/habits/10")
                        .with(authentication(auth)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Пить воду"));

        // Verify
        verify(habitService).getHabitById(10L, userId);
    }


    @Test
    void getHabitById_WhenExists_return404() throws Exception{

        Long userId = 15L;
        UserEntity userEntity = new UserEntity(
                "john",
                "john@test.com",
                "PASS_HASH"
        );

        ReflectionTestUtils.setField(userEntity, "id", userId);

        AppUserDetails principal = new AppUserDetails(userEntity);

        when(habitService.getHabitById(15L, userId))
                .thenThrow(new HabitNotFoundException("Habit not found"));


        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(
                        principal,
                        null,
                        principal.getAuthorities()
                );

        mockMvc.perform(get("/api/habits/15")
                        .with(authentication(auth)))
                .andExpect(status().isNotFound());

        // Verify
        verify(habitService).getHabitById(15L, userId);

    }


    @Test
    void createHabit_And_return201() throws Exception{

        Long userId = 20L;
        UserEntity userEntity = new UserEntity(
                "john",
                "john@test.com",
                "PASS_HASH"
        );

        ReflectionTestUtils.setField(userEntity, "id", userId);

        AppUserDetails principal = new AppUserDetails(userEntity);

        HabitResponseDto expected = new HabitResponseDto(
                101L,
                "name",
                "test",
                1,
                LocalDate.now(),
                "Гриша"
        );

        when(habitService.createHabit(
                any(HabitRequestDto.class),
                eq(userId)
        ))
                .thenReturn(expected);


        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(
                        principal,
                        null,
                        principal.getAuthorities()
                );

        mockMvc.perform(post("/api/habits")
                        .with(authentication(auth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "name",
                                    "description": "test",
                                    "target": 1
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(101))
                .andExpect(jsonPath("$.name").value("name"))
                .andExpect(jsonPath("$.description").value("test"))
                .andExpect(jsonPath("$.target").value(1));

        verify(habitService).createHabit(
                any(HabitRequestDto.class),
                eq(userId)
        );

    }

}
