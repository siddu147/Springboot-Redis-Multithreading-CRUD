package com.example.usercrud.controller;

import com.example.usercrud.dto.UserDetailsDTO;
import com.example.usercrud.entity.User;
import com.example.usercrud.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.ExecutionException;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) { this.userService = userService; }

    @PostMapping("/")
    public ResponseEntity<User> createUser(@RequestBody User user) {
        User created = userService.createUser(user);
        return ResponseEntity.ok(created);
    }

    @GetMapping("/all-sync")
    public List<UserDetailsDTO> getAllUserDetailsSync() {
        return userService.getAllUserDetailsSync();
    }

    @GetMapping("/all-async")
    public List<UserDetailsDTO> getAllUserDetailsAsync() throws InterruptedException, ExecutionException {
        return userService.getAllUserDetailsAsync();
    }
}
