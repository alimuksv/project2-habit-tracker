package dev.alim.habittracker.security;

import dev.alim.habittracker.entity.UserEntity;
import dev.alim.habittracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class CustomUserDetailsService
            implements UserDetailsService {

    private final UserRepository userRepository;


    @Override
    public UserDetails loadUserByUsername(String username){

        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "User not found: " + username
                        )
                );
        return new AppUserDetails(user);    //Возвращаем не UserEntity, а UserDetails т.к SpringSecurity работает
                                            //через собственный интерфейс, а UserEntity чисто с БД
    }


}
