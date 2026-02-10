package com.lcwd.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.stereotype.Component;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {
	
	@Value("${security.auth.type}")
    private String authType;

	@Bean
	public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity httpSecurity) {
		httpSecurity.csrf(csrf -> csrf.disable())
				.authorizeExchange(exchange -> exchange.pathMatchers("/eureka/**")
				.permitAll()
				.anyExchange().authenticated()
		);
		
		if (authType.equals("oauth2")) {
			// 🔐 OAuth2 Login (redirect to Keycloak)
			httpSecurity.oauth2Login(Customizer.withDefaults());

	        // 🔐 Resource Server (validate Keycloak JWT)
	        httpSecurity.oauth2ResourceServer(oauth ->
	                oauth.jwt(Customizer.withDefaults())
	        );
		}
		
		return httpSecurity.build();
	}
}
