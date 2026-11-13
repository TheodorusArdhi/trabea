package com.xacc.trabea.Auth;

import com.xacc.trabea.Auth.jwt.JwtRequestFilter;
import com.xacc.trabea.Auth.userDetails.AuthUserDetailsService;
import com.xacc.trabea.exception.AuthenticationHandler.AuthAccessDeniedHandler;
import com.xacc.trabea.exception.AuthenticationHandler.AuthEntryPointHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class AuthConfiguration {

    private final AuthUserDetailsService authUserDetailsService;
    private final JwtRequestFilter jwtRequestFilter;
    private final AuthEntryPointHandler authEntryPointHandler;
    private final AuthAccessDeniedHandler authAccessDeniedHandler;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(request -> request
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/swagger-ui.html",
                                "/swagger-resources/**",
                                "/webjars/**"
                        ).permitAll()
                        .requestMatchers("/api/v1/auth/**").permitAll()
                        .requestMatchers(HttpMethod.GET,"/api/v1/part-time-employee").hasRole("ADMINISTRATOR")
                        .requestMatchers(HttpMethod.GET,"/api/v1/part-time-employee/education-options").hasRole("ADMINISTRATOR")
                        .requestMatchers(HttpMethod.POST,"/api/v1/part-time-employee").hasRole("ADMINISTRATOR")
                        .requestMatchers(HttpMethod.GET,"/api/v1/part-time-employee/*").hasRole("ADMINISTRATOR")
                        .requestMatchers(HttpMethod.PUT,"/api/v1/part-time-employee/*").hasRole("ADMINISTRATOR")

                        .requestMatchers(HttpMethod.GET,"/api/v1/work-schedule/booking-options").hasRole("PARTTIMER")
                        .requestMatchers(HttpMethod.POST,"/api/v1/work-schedule/*").hasRole("PARTTIMER")
                        .requestMatchers(HttpMethod.GET,"/api/v1/work-schedule").hasAnyRole("PARTTIMER","MANAGER")

                        .requestMatchers(HttpMethod.GET,"/api/v1/work-schedule/employee/*").hasRole("MANAGER")
                        .requestMatchers(HttpMethod.GET,"/api/v1/work-schedule/pending-approval").hasRole("MANAGER")
                        .requestMatchers(HttpMethod.PATCH,"/api/v1/work-schedule/*/approval").hasRole("MANAGER")

                        .requestMatchers(HttpMethod.GET,"/api/v2/work-schedule").hasAnyRole("PARTTIMER","MANAGER")
                        .anyRequest().authenticated()
                )
//                .httpBasic(Customizer.withDefaults())
                .httpBasic(AbstractHttpConfigurer::disable)
                .userDetailsService(authUserDetailsService)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(exceptionHandler -> exceptionHandler
                        .authenticationEntryPoint(authEntryPointHandler)
                        .accessDeniedHandler(authAccessDeniedHandler))
                .cors(corsConfigurer -> corsConfigurer.configurationSource(corsConfigurationSource()));
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        var configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:4200"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE"));
        var source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

}

