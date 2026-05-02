package com.codveda.library.controller;

import com.codveda.library.entity.User;
import com.codveda.library.service.LibraryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final LibraryService service;

    @PostMapping
    public ResponseEntity<User> addUser(@RequestBody Map<String,String> body) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.addUser(body.get("name"), body.get("email")));
    }

    @GetMapping
    public List<User> getAllUsers() { return service.getAllUsers(); }

    @GetMapping("/{id}")
    public User getUser(@PathVariable Long id) { return service.getUser(id); }
}
