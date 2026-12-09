package dev.alim.habittracker;

import dev.alim.habittracker.config.SecurityConfig;
import dev.alim.habittracker.controller.RecordController;
import dev.alim.habittracker.dto.recordDto.RecordResponseDto;
import dev.alim.habittracker.entity.UserEntity;
import dev.alim.habittracker.security.AppUserDetails;
import dev.alim.habittracker.security.JwtService;
import dev.alim.habittracker.service.RecordService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

@WebMvcTest(RecordController.class)
@Import(SecurityConfig.class)
public class RecordControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RecordService recordService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserDetailsService userDetailsService;


    @Test
    void postRecordWithoutBodyTest() throws Exception{

        Long habitId = 5L;
        Long userId = 10L;

        UserEntity user = new UserEntity(
                "john",
                "john@test.com",
                "PASS_HASH"
        );

        user.setId(userId);

        AppUserDetails principal = new AppUserDetails(user);

        RecordResponseDto responseDto = new RecordResponseDto(
                1L,
                habitId,
                LocalDate.now()
        );

        when(recordService.createRecord(habitId, userId))
                .thenReturn(responseDto);

        // Act
        mockMvc.perform(
                        post("/api/habits/{habitId}/records", habitId)
                                .with(user(principal))
                )

                // Assert
                .andExpect(status().isCreated());

        verify(recordService).createRecord(habitId, userId);

    }


}
