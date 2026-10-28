package api.services;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import api.dto.UserDto;

public interface UsersService {

	@GetMapping("/users")
	List<UserDto> getUsers();
	
	@PostMapping("/users/admins")
	ResponseEntity<?> createAdmin(@RequestBody UserDto dto);
	
	@PutMapping("/users/admins")
	ResponseEntity<?> updateAdmin(@RequestBody UserDto dto);
	
	@PostMapping("/users/users")
	ResponseEntity<?> createUser(@RequestBody UserDto dto) throws Exception;
	
	@PutMapping("/users/users")
	ResponseEntity<?> updateUser(@RequestBody UserDto dto);
	
	@DeleteMapping("/users/{id}")
	ResponseEntity<?> deleteUser(@PathVariable int id) throws Exception;
}
