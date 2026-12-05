package dev.alim.habittracker.service;

import dev.alim.habittracker.dto.authDto.LoginRequestDto;
import dev.alim.habittracker.dto.authDto.LoginResponseDto;
import dev.alim.habittracker.dto.authDto.RegisterRequestDto;
import dev.alim.habittracker.dto.authDto.RegisterResponseDto;
import dev.alim.habittracker.entity.UserEntity;
import dev.alim.habittracker.exception.UserAlreadyExistsException;
import dev.alim.habittracker.repository.HabitRepository;
import dev.alim.habittracker.repository.UserRepository;
import dev.alim.habittracker.security.AppUserDetails;
import dev.alim.habittracker.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final HabitRepository habitRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    private final static Logger log = LoggerFactory.getLogger(UserService.class);

    @Transactional
    public RegisterResponseDto register(
            RegisterRequestDto request
    ){

        //1 Проверяем есть ли уже пользователь по username
        String username = request.username().trim();
        if(userRepository.existsByUsername(username)){
            throw new UserAlreadyExistsException("User already exists");
        }
        log.info("Successfully checked username is not exists before ");

        //2 Проверяем есть ли уже email, перед эти приводим к валидному типу
        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        if(userRepository.existsByEmail(email)){
            throw new UserAlreadyExistsException("Email already exists");
        }
        log.info("Successfully checked email is not exists before ");

        //3 Хешируем пароль
        String passwordHash = passwordEncoder.encode(request.password());

        //4 Создаем пользователя
        UserEntity user = new UserEntity(
                request.username().trim(),
                email,
                passwordHash
        );
        log.info("Successfully create new user");

        ///проверка на первого юзера для присвоения уже существующих привычек
        boolean firstUser = userRepository.count() == 0;

        //5 Сохраняем в БД
        UserEntity savedUser = userRepository.save(user);
        log.info("Successfully saved new user");

        ///продолжение проверки уже после соззданиея(для доступа уже к созданному юзеру)
        if(firstUser){
            int assigned = habitRepository.assignUnownedHabitsToUser(
                    savedUser.getId()
            );
            log.info(
                    "Assigned {} legacy habits to first user id = {}",
                    assigned,
                    savedUser.getId()
            );
        }

        //6 возврат Dto
        return new RegisterResponseDto(savedUser.getUsername());

    }

    @Transactional(readOnly = true)
    public LoginResponseDto login(
            LoginRequestDto request){

        //Получаем первое состояние токена
        Authentication authenticationRequest =
                new UsernamePasswordAuthenticationToken(
                        request.username(),
                        request.password()
                );

        log.info("Successfully get the initial token state");


        //Получаем второе состояние
        Authentication authenticationResult =
                authenticationManager.authenticate(authenticationRequest);

        log.info("Successfully get the second token state");

        //Спросить на счет этого
        AppUserDetails userDetails =
                (AppUserDetails) authenticationResult.getPrincipal();
        log.info("Successfully get User");

        //Остается создать JWT и вернуть результат
        String token = jwtService.generateToken(userDetails);
        log.info("Create Jwt token");

        return new LoginResponseDto(
                token,
                userDetails.getUsername()
        );
    }


}
