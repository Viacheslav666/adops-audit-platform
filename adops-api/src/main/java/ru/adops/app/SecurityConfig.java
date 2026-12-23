package ru.adops.app;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.http.HttpStatus;
import java.util.Arrays;

@Configuration
class SecurityConfig {
    // This is an S0 bootstrap identity, not a production identity or tenant role implementation.
    @Bean UserDetailsService devIdentity(Environment env) {
        var profiles=Arrays.asList(env.getActiveProfiles());
        if (profiles.isEmpty() || profiles.stream().anyMatch(p -> !p.equals("dev") && !p.equals("test"))) {
            throw new IllegalStateException("S0 requires dev/test profile; production OIDC is not implemented");
        }
        String user=env.getProperty("ADOPS_DEV_USERNAME","");
        String password=env.getProperty("ADOPS_DEV_PASSWORD","");
        if (user.isBlank() || password.length()<12)
            throw new IllegalStateException("Explicit dev bootstrap username/password required (password minimum 12 characters)");
        var encoder=new BCryptPasswordEncoder();
        return new InMemoryUserDetailsManager(User.withUsername(user)
            .password("{bcrypt}" + encoder.encode(password)).roles("VIEWER").build());
    }

    @Bean SecurityFilterChain web(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
            .requestMatchers("/login","/error","/actuator/health","/actuator/health/**").permitAll()
            .requestMatchers("/api/v1/**").hasRole("VIEWER")
            .anyRequest().denyAll())
            .exceptionHandling(e -> e.defaultAuthenticationEntryPointFor(
                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),new AntPathRequestMatcher("/api/**")))
            .formLogin(f -> f.defaultSuccessUrl("/",true).permitAll())
            .requestCache(c -> c.disable());
        // CSRF protection stays enabled, including the default form-login and logout requests.
        return http.build();
    }
}
