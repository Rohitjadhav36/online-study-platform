package com.onlinestudy.user_service.controller;
import com.onlinestudy.user_service.dto.ChangeUserStatusRequest;
import com.onlinestudy.user_service.dto.CreateUserRequest;
import com.onlinestudy.user_service.dto.UpdateUserRequest;
import com.onlinestudy.user_service.dto.UserResponse;
import com.onlinestudy.user_service.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    private UserService userService;
    public UserController(UserService userService)
    {
        this.userService = userService;
    }
    @PostMapping("/")
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody CreateUserRequest createUserRequest)
    {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userService.createUser(createUserRequest));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id)
    {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<UserResponse> getUserByEmail(@PathVariable String email)
    {
        return ResponseEntity.ok(userService.getUserByEmail(email));
    }

    @GetMapping("/students")
    public ResponseEntity<Page<UserResponse>> getAllStudents(Pageable pageable) {

        return ResponseEntity.ok(userService.getStudents(pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUserInfo(@PathVariable Long id, @RequestBody UpdateUserRequest updateUserRequest)
    {
        return ResponseEntity.ok(userService.updateUser(id, updateUserRequest));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<UserResponse> changeUserStatus(@PathVariable Long id, @Valid @RequestBody ChangeUserStatusRequest request) {
        return ResponseEntity.ok(userService.changeUserStatus(id, request));
    }

}
