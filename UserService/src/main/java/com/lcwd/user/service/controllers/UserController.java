package com.lcwd.user.service.controllers;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lcwd.user.service.entities.User;
import com.lcwd.user.service.services.UserService;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;

/*import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;*/

@RestController
@RequestMapping("/users")
public class UserController {
	
	Logger logger = LoggerFactory.getLogger(UserController.class);

	@Autowired
	private UserService userService;
	
	int retryCount = 1;
	
	@PostMapping
	public ResponseEntity<User> createUser(@RequestBody User user) {
		
		User _user = userService.saveUser(user);
		return ResponseEntity.status(HttpStatus.CREATED).body(_user);
	}
	
	/*
	 * @GetMapping("/{userId}") // @CircuitBreaker(name = "ratingHotelBreaker",
	 * fallbackMethod = "ratingHotelFallback")
	 * 
	 * @Retry(name = "ratingHotelService", fallbackMethod = "ratingHotelFallback")
	 * public ResponseEntity<User> getSingleUSer(@PathVariable String userId) { User
	 * user = userService.getUser(userId); return ResponseEntity.ok(user); }
	 * 
	 * // creating fall back method for circuitbreaker public ResponseEntity<User>
	 * ratingHotelFallback(String userId, Exception exc) { System.out.
	 * println("Fallback is executed because service is down and retry count: " +
	 * retryCount); retryCount++; User user = new User("12345", "Dummy",
	 * "dummy@gmail.com",
	 * "This user is created dummy because some service is down");
	 * exc.printStackTrace(); return new ResponseEntity<>(user, HttpStatus.OK); }
	 */
	
	@GetMapping("/{userId}")
	//@CircuitBreaker(name = "ratingHotelBreaker", fallbackMethod = "ratingHotelFallback")
	@Retry(name = "ratingHotelService", fallbackMethod = "ratingHotelFallback")
	public ResponseEntity<User> getSingleUSer(@PathVariable String userId) {
		logger.info("Get single uselr handler: UserController");
		logger.info("Retry count: {}", retryCount);
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		Object obj = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		logger.info(username);
		retryCount++;
		User user = userService.getUser(userId); 
		return ResponseEntity.ok(user);
	}
	
	@GetMapping
	public ResponseEntity<List<User>> getAllUSer() {
		List<User> users = userService.getAllUser();
		return ResponseEntity.ok(users);
	}
	
	// creating fallback method of circuitbreaker
	public ResponseEntity<User> ratingHotelFallback(String userId, Exception ex) {
		logger.info("Fallback is executed because service is down: ", ex.getMessage());
		User user = new User();
		user.setUserId("12345");
		user.setName("dummy");
		user.setEmail("dummy@gmail.com");
		user.setAbout("Service is down");
		return new ResponseEntity<>(user, HttpStatus.OK);
	}
}
