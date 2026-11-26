package dev.alim.habittracker.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    )throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        //Не возвращаем 401 сразу, чтоб AuthorizationFilter сам разобрался
        if(authHeader == null ||
            !authHeader.startsWith("Bearer ")){

            filterChain.doFilter(request,response);
            return;
        }

        //Достаем токен
        String token = authHeader.substring(7).trim();

        if(token.isEmpty()){
            filterChain.doFilter(request,response);
            return;
        }

        try {

            //Получаем username из Jwt
            String username = jwtService.extractUsername(token);


            //проверка получения username и пользователь еще не аутентифицирован
            if (SecurityContextHolder.getContext().getAuthentication() == null) {

                if(username == null){
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
                    return;
                }

                //Загрузка пользователя из БД
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);


                //тут проверка Jwt
                if (!jwtService.isTokenValid(token, userDetails)) {
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
                    return;
                }

                    //тут создание Authentication
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities()
                            );

                    //сведения о запросе(в документации рекомендуют создавать новый контекст, а не изменять старый)
                    authentication.setDetails(
                            new WebAuthenticationDetailsSource()
                                    .buildDetails(request)
                    );

                    //Само создание нового контекста(как по документации)
                    SecurityContext context =
                            SecurityContextHolder.createEmptyContext();

                    context.setAuthentication(authentication);

                    SecurityContextHolder.setContext(context);


            }
        } catch (JwtException | IllegalArgumentException | UsernameNotFoundException e){
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        //Передаем запрос следующему фильтру
        filterChain.doFilter(request,response);
    }
}
