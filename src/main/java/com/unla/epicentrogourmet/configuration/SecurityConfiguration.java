package com.unla.epicentrogourmet.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.Customizer;

import com.unla.epicentrogourmet.services.implementation.UserService;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfiguration {

	private final UserService userService;

	public SecurityConfiguration(UserService userService) {
		this.userService = userService;
	}

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{
		return http
				.csrf(AbstractHttpConfigurer::disable)
				.cors(AbstractHttpConfigurer::disable)
				.authorizeHttpRequests(auth -> {
					// Recursos estáticos y páginas públicas (visitante sin sesión)
					auth.requestMatchers("/css/**", "/imgs/**", "/js/**", "/vendor/**").permitAll();
					// "/login" explícito: permitAll() del formLogin solo libera las URLs exactas (con su query),
					// y sin esto /login?disabled o /login?error volverían a redirigir a /login sin el mensaje
					auth.requestMatchers("/", "/index", "/login", "/registro/**", "/error/**").permitAll();
					// Cada rol tiene su prefijo de rutas. hasRole('ADMIN') busca la autoridad ROLE_ADMIN
					auth.requestMatchers("/admin/**").hasRole("ADMIN");
					auth.requestMatchers("/responsable/**").hasRole("RESPONSABLE");
					auth.requestMatchers("/empleado/**").hasRole("EMPLEADO");
					auth.requestMatchers( "/css/*","/img/*","/js/*",
							"/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**", "/v3/api-docs.yaml").permitAll();
					auth.requestMatchers("/api/v1/responsable/**").hasRole("RESPONSABLE");
					auth.anyRequest().authenticated();
				})
				.formLogin(login -> {
					login.loginPage("/login");
					login.loginProcessingUrl("/loginprocess");
					login.usernameParameter("username");
					login.passwordParameter("password");
					// true: después del login siempre pasa por /loginsuccess, que redirige según el rol
					login.defaultSuccessUrl("/loginsuccess", true);
					// Un usuario dado de baja (enabled = false) ve un mensaje distinto al de credenciales inválidas
					login.failureHandler((request, response, exception) ->
							response.sendRedirect(exception instanceof DisabledException ? "/login?disabled" : "/login?error"));
					login.permitAll();
				})
				.logout(logout -> {
					logout.logoutUrl("/logout");
					logout.logoutSuccessUrl("/login?logout");
					logout.permitAll();
				})
				.httpBasic(Customizer.withDefaults())
				.build();
	}

	@Bean
	AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
		return authenticationConfiguration.getAuthenticationManager();
	}

	@Bean
	AuthenticationProvider authenticationProvider(){
		DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
		provider.setPasswordEncoder(passwordEncoder());
		provider.setUserDetailsService(userService);
		return provider;
	}

	@Bean
	PasswordEncoder passwordEncoder(){
		return new BCryptPasswordEncoder();
	}
}
