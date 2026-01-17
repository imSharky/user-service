package com.scaler.userservice.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SpringSecurity {

	//by default spring security starts authenticate all the api but I don't want to do so create this class
//so in the above method we make what to authenticate & what not to
// so proper def is Object that handles what all api endpoints should be authenticated vs
//what all should not be authenticated
	@Bean
	public SecurityFilterChain filteringCriteria(HttpSecurity http) throws Exception {
//		http.cors().disable();
//		http.csrf().disable();
////		http.authorizeHttpRequests(authorize -> authorize.anyRequest()
////														 .permitAll());
//		http.authorizeHttpRequests(authorize -> authorize.requestMatchers("/auth/logout")
//														 .authenticated().anyRequest().permitAll()); //only authenticated user will allow /auth/logout

		http.csrf(csrf -> csrf.disable())
			.cors(cors -> cors.disable())
			.headers(headers -> headers.frameOptions(frame -> frame.sameOrigin())) // 👈 allow H2 console frames
			.authorizeHttpRequests(auth -> auth
					.requestMatchers("/h2-console/**").permitAll()   //  allow H2 console
					.requestMatchers("/auth/logout").permitAll()
					.anyRequest().permitAll()
			);
		return http.build();
	}

	@Bean
	public BCryptPasswordEncoder bCryptPasswordEncoder(){
		return new BCryptPasswordEncoder();
	}
}