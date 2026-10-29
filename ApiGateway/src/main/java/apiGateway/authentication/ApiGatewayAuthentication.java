package apiGateway.authentication;

import java.util.ArrayList;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.userdetails.MapReactiveUserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.client.RestTemplate;

import api.dto.UserDto;

@Configuration
@EnableWebFluxSecurity
public class ApiGatewayAuthentication {

	
	@Bean
	SecurityWebFilterChain filterChain(ServerHttpSecurity http) {
		http
		.csrf(csrf -> csrf.disable())
		.authorizeExchange(exchange -> exchange

.pathMatchers("/currency-exchange").permitAll()
.pathMatchers("/crypto-exchange").permitAll()

.pathMatchers("/trade-service").hasRole("USER")
.pathMatchers("/currency-conversion").hasRole("USER")
.pathMatchers("/crypto-conversion").hasRole("USER")

// CRYPTO WALLET
.pathMatchers(HttpMethod.POST, "/crypto-wallet").hasRole("ADMIN")
.pathMatchers(HttpMethod.PUT, "/crypto-wallet").hasRole("ADMIN")
.pathMatchers(HttpMethod.GET, "/crypto-wallet/**").hasAnyRole("ADMIN", "USER")

// BANK ACCOUNT
.pathMatchers(HttpMethod.POST, "/bank-account").hasRole("ADMIN")
.pathMatchers(HttpMethod.PUT, "/bank-account").hasRole("ADMIN")
.pathMatchers(HttpMethod.GET, "/bank-account/user").hasRole("USER")
.pathMatchers(HttpMethod.GET, "/bank-account/{id}").hasRole("ADMIN")

// USERS
.pathMatchers("/users").hasRole("OWNER")
.pathMatchers("/users/admins").hasRole("OWNER")
.pathMatchers(HttpMethod.POST, "/users/users").hasAnyRole("OWNER", "ADMIN")
.pathMatchers(HttpMethod.PUT, "/users/users").hasAnyRole("OWNER", "ADMIN")
.pathMatchers(HttpMethod.DELETE, "/users/{id}").hasRole("OWNER")


				).httpBasic(Customizer.withDefaults());
		
		return http.build();
	}
	
	@Bean
	MapReactiveUserDetailsService userDetailsService(BCryptPasswordEncoder encoder) {

	    // Adresa UsersService-a
	    // Bez Dockera: http://localhost:8770/users
	    // Sa Dockerom: http://users-service:8770/users

	    String usersServiceUrl = System.getenv().getOrDefault(
	        "USERS_SERVICE_URL",
	        "http://localhost:8770/users"
	    );

	    ResponseEntity<List<UserDto>> response =
	        new RestTemplate().exchange(
	            usersServiceUrl,
	            HttpMethod.GET,
	            null,
	            new ParameterizedTypeReference<List<UserDto>>() {}
	        );

	    List<UserDetails> users = new ArrayList<UserDetails>();

	    for (UserDto user : response.getBody()) {

	        users.add(
	            User.withUsername(user.getEmail())
	                .password(encoder.encode(user.getPassword()))
	                .roles(user.getRole())
	                .build()
	        );
	    }

	    return new MapReactiveUserDetailsService(users);
	}
	
	@Bean
	BCryptPasswordEncoder getEncoder() {
		return new BCryptPasswordEncoder();
	}
}
