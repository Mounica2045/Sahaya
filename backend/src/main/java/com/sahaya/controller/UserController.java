package com.sahaya.controller;

import com.sahaya.dto.ApiDtos;
import com.sahaya.mapper.ApiMapper;
import com.sahaya.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService users;

    public UserController(UserService users) {
        this.users = users;
    }

    @GetMapping
    public ApiDtos.PageResponse<ApiDtos.UserResponse> list(
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        return ApiMapper.toPage(users.list(pageable), value -> value);
    }

    @GetMapping("/{id}")
    public ApiDtos.UserResponse get(@PathVariable UUID id) {
        return users.get(id);
    }

    @PostMapping
    public ResponseEntity<ApiDtos.UserResponse> create(@Valid @RequestBody ApiDtos.UserRequest request) {
        ApiDtos.UserResponse created = users.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ApiDtos.UserResponse update(@PathVariable UUID id,
                                       @Valid @RequestBody ApiDtos.UserRequest request) {
        return users.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        users.delete(id);
        return ResponseEntity.noContent().build();
    }
}
