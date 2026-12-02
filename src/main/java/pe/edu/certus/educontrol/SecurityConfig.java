package pe.edu.certus.educontrol;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/css/**", "/js/**", "/images/**").permitAll()
                
                // Solo el ADMIN gestiona Alumnos y Cursos
                .requestMatchers("/alumnos/**", "/cursos/**").hasRole("ADMIN")
                
                // ADMIN y DOCENTE pueden acceder a Asistencias
                .requestMatchers("/asistencias/**").hasAnyRole("ADMIN", "DOCENTE")
                
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/panel", true)
                .permitAll()
            )
            .logout(logout -> logout
                    .logoutRequestMatcher(new org.springframework.security.web.util.matcher.AntPathRequestMatcher("/logout", "GET")) // Permitir cierre por GET
                    .logoutSuccessUrl("/login") // Redirigir al login
                    .invalidateHttpSession(true)
                    .deleteCookies("JSESSIONID")
                    .permitAll()
                );
           
        return http.build();
    }

    @Bean
    public InMemoryUserDetailsManager userDetailsService() {
        // Usuarios de prueba
        UserDetails admin = User.withUsername("admin")
                .password(passwordEncoder().encode("admin123"))
                .roles("ADMIN").build();

        UserDetails docente = User.withUsername("docente")
                .password(passwordEncoder().encode("docente123"))
                .roles("DOCENTE").build();

        UserDetails alumno = User.withUsername("alumno")
                .password(passwordEncoder().encode("alumno123"))
                .roles("ALUMNO").build();

        return new InMemoryUserDetailsManager(admin, docente, alumno);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}