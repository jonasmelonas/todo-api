package com.example.todo.list.api;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.todo.list.api.models.Todo;
import com.example.todo.list.api.models.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;


@RestController
@RequestMapping("/")
public class TodoController {

    @Autowired
    UserRepository userRepository;
    @Autowired
    TodoRepository todoRepository;
    @Autowired
    JwtUtil jwtUtils;

    @Autowired
    ObjectMapper mapper;
    
    @PostMapping("/register")
    public String registerUser(@RequestBody User user) {
        System.out.println("Debug - Register endpoint reached for email: " + user.getEmail());
        if(userRepository.findById(user.getEmail()).isPresent()){
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, 
                "A user with email " + user.getEmail() + " already exists"
            );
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

    @GetMapping("/todos")
    public ObjectNode getTodos(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestHeader("Authorization") String authHeader
        ) {
        
        String token = authHeader.replace("Bearer ", "").trim();

        String email;
        try {
            email = jwtUtils.validateToken(token);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unauthorized");
        }

        User user = userRepository.findById(email)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "user not found"));

        Pageable pageable = PageRequest.of(page - 1, limit);

        Page<Todo> todoPage = todoRepository.findByUser(user, pageable);

        ObjectNode response = mapper.createObjectNode();
        response.put("page", page);
        response.put("limit", limit);
        response.put("total", (int) todoPage.getTotalElements());
        response.set("data", mapper.valueToTree(todoPage.getContent()));

        return response;
    }

    @PostMapping("/todos")
    public Todo addTodo(
        @RequestBody Todo todo,
        @RequestHeader("Authorization") String authHeader
    ) {
        
        String token = authHeader.replace("Bearer ", "").trim();

        String email;
        try {
            email = jwtUtils.validateToken(token);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unauthorized");
        }

        if(todo == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid todo item");
        }

        User user = userRepository.findById(email)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "user not found"));
        todo.setUser(user);

        return todoRepository.save(todo);
    }
}
