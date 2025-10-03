package br.com.felipevalboeno.front_gestao_vagas.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;


@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    
    @Bean
SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
        .csrf(csrf -> csrf.disable()) // 👈 adiciona isso
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/candidate/login", "/candidate/create", "/company/create", "/company/login", "/candidate/signIn", "/company/signIn", "/candidate/job/applied", "/company/jobs/delete").permitAll()
            .anyRequest().authenticated()
        )
        .formLogin(form -> form.loginPage("/candidate/login"));

    return http.build();
}
}
