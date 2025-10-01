package com.manel.users.restControllers;

import java.util.Collections;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.manel.exception.EmailAlreadyExistsException;
import com.manel.exception.ExpiredTokenException;
import com.manel.exception.InvalidTokenException;
import com.manel.register.RegistationRequest;
import com.manel.users.entities.User;
import com.manel.users.service.UserService;

@RestController
@CrossOrigin(origins = "*")
public class UserRestController {
	@Autowired
	UserService userService;

	@GetMapping("all")
	public List<User> getAllUsers() {
		return userService.findAllUsers();
	}

	/*@PostMapping("/register")
	public User register(@RequestBody RegistationRequest request) {
		return userService.registerUser(request);
	}*/
	
	@PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegistationRequest request) {
        try {
            User user = userService.registerUser(request);
            return ResponseEntity.ok(user);
        } catch (EmailAlreadyExistsException e) {
            return ResponseEntity
                .badRequest()
                .body(Collections.singletonMap("message", e.getMessage()));
        }
    }
	
	/*@GetMapping("/verifyEmail/{token}")
	 public User verifyEmail(@PathVariable("token") String token){
	return userService.validateToken(token);
	 }*/
	@GetMapping("/verifyEmail/{token}")
	public ResponseEntity<?> verifyEmail(@PathVariable("token") String token) {
	    try {
	        User user = userService.validateToken(token);
	        return ResponseEntity.ok(user);
	    } catch (InvalidTokenException e) {
	        return ResponseEntity
	            .status(HttpStatus.BAD_REQUEST)
	            .body(Collections.singletonMap("message", e.getMessage()));
	    } catch (ExpiredTokenException e) {
	        return ResponseEntity
	            .status(HttpStatus.GONE) // 410 Gone pour un token expiré
	            .body(Collections.singletonMap("message", e.getMessage()));
	    }
	}

}