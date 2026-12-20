package com.engineering.digest.rest_demo.controller;

import com.engineering.digest.rest_demo.DTO.UserDTO;
import com.engineering.digest.rest_demo.DTO.UserListResponse;
import com.engineering.digest.rest_demo.DTO.UserPatchDTO;
import com.engineering.digest.rest_demo.DTO.UserResponse;
import com.engineering.digest.rest_demo.model.User;
import com.engineering.digest.rest_demo.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "USER API's Description",description = "API Calls for User Management")
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserControllerJPA {
    private final UserService userService;

    @GetMapping("/user")
    @Operation(summary = "Fetch All Users", description = "This API endpoint returns all the users")
    public ResponseEntity<UserListResponse> getUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/user/{id}")
    @Operation(summary = "Returns a single asked user", description = "This API endpoint returns the single asked user")
    public ResponseEntity<UserResponse> getUser(@PathVariable int id){
        return  ResponseEntity.ok(userService.getUserById(id));
    }

    @PostMapping("/createUsers")
    @Operation(summary = "Create a User",description = "This API endpoint creates a new user")
    public ResponseEntity<UserResponse> createUser(@RequestBody @Valid UserDTO userDTO){
        return  ResponseEntity.ok(userService.createUser(userDTO));
    }

    @DeleteMapping("/deleteUsers/{id}")
    @Operation(summary = "Deletes a User",description = "This API endpoint deletes a user")
    public ResponseEntity<Void> deleteUser(@PathVariable int id){
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/updateUsers")
    @Operation(summary = "Update details of User",description = "This API endpoint updates quant details of User")
    public ResponseEntity<UserResponse> updateUser(@RequestBody UserPatchDTO user, @RequestParam Integer id){
        return ResponseEntity.ok().body(userService.updateUser(id,user));
    }

    @PutMapping("/replaceUsers/{id}")
    @Operation(summary = "Replaces the whole USER",description = "Replaces or Modifies the whole User entity with requested User")
    public ResponseEntity<UserResponse> putUser(@RequestBody UserDTO user, @PathVariable int id){
        return ResponseEntity.ok().body(userService.replaceUser(id,user));
    }

    @GetMapping("/users/search")
    @Operation(summary = "Searches for asked USER",description = "This API endpoint look-up for required ")
    public List<User> searchUsers(@RequestParam String name){
        return userService.searchUsers(name);
    }
}
