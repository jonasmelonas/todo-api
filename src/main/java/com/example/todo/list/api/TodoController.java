package com.example.todo.list.api;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.todo.list.api.models.User;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;


@RestController
@RequestMapping("/")
public class TodoController {

    @Autowired
    UserRepository userRepository;
    @Autowired
    JwtUtil jwtUtils;
    
    @PostMapping("/register")
    public String registerUser(@RequestBody User user) {
        if(userRepository.findById(user.getEmail()).isPresent()){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }

        userRepository.save(user);

        return jwtUtils.generateToken(user.getEmail());
    }
    
    @PostMapping("/login")
    public String signIn(@RequestBody User user) {
        var dbUser = userRepository.findById(user.getEmail());
        if(dbUser.isEmpty() || !dbUser.get().getPassword().equals(user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
        return jwtUtils.generateToken(user.getEmail());
    }
    
    @GetMapping("/validate")
    public boolean validateToken(@RequestParam String token) {
        try {
            jwtUtils.validateToken(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
