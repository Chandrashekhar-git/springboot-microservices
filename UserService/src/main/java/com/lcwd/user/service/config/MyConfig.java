package com.lcwd.user.service.config;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.client.RestTemplate;

@Configuration
public class MyConfig {

	@Bean
	@LoadBalanced
	public RestTemplate restTemplate() {
		return new RestTemplateBuilder()
	            .additionalInterceptors((req, body, ex) -> {

	                Authentication auth =
	                        SecurityContextHolder.getContext()
	                                .getAuthentication();

	                if (auth != null) {
	                    req.getHeaders().add(
	                            "Authorization",
	                            "Bearer " + auth.getCredentials().toString()
	                    );
	                }

	                return ex.execute(req, body);
	            })
	            .build();
	}
}
