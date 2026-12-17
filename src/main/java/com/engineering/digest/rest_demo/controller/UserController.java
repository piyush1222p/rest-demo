package com.engineering.digest.rest_demo.controller;

import com.engineering.digest.rest_demo.DTO.UserDTO;
import com.engineering.digest.rest_demo.DTO.UserPatchDTO;
import com.engineering.digest.rest_demo.DTO.UserResponse;
import com.engineering.digest.rest_demo.exception.ResourceNotFoundException;
import com.engineering.digest.rest_demo.mapper.UserMapper;
import com.engineering.digest.rest_demo.model.User;
import com.engineering.digest.rest_demo.repository.UserJDBCRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "USER API's Description",description = "API Calls for User Management")
public class UserController {
    private final UserMapper userMapper;
    private final UserJDBCRepository userJDBCRepository;
    @Autowired
    public UserController(UserMapper userMapper, UserJDBCRepository userJDBCRepository) {
        this.userMapper = userMapper;
        this.userJDBCRepository = userJDBCRepository;
    }

    @GetMapping("/users")
    @Operation(summary = "Fetch All Users", description = "This API endpoint returns all the users")
    public ResponseEntity<List<User>> getUsers(){
        return ResponseEntity.ok().body(userJDBCRepository.findAllUsers());
    }

    @GetMapping("/users/{id}")
    @Operation(summary = "Returns a single asked user", description = "This API endpoint returns the single asked user")
    public ResponseEntity<User> getUser(@PathVariable int id){
        if(userJDBCRepository.findUserById(id) == null){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok().body(userJDBCRepository.findUserById(id));
    }

    @PostMapping("/createUser")
    @Operation(summary = "Create a User",description = "This API endpoint creates a new user")
    public ResponseEntity<UserResponse> createUser(@RequestBody @Valid UserDTO userDTO){
        User user = userMapper.toUser(userDTO);
        UserResponse response = userMapper.toResponse(userJDBCRepository.saveUser(user));
        return ResponseEntity.ok().header("something","true").body(response);
    }

    @DeleteMapping("/deleteUser/{id}")
    @Operation(summary = "Deletes a User",description = "This API endpoint deletes a user")
    public ResponseEntity<Void> deleteUser(@PathVariable int id){
        if(userJDBCRepository.findUserById(id) == null){
            return ResponseEntity.notFound().build();
        }
        userJDBCRepository.deleteUserById(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/updateUser")
    @Operation(summary = "Update details of User",description = "This API endpoint updates quant details of User")
    public ResponseEntity<Void> updateUser(@RequestBody UserPatchDTO user, @RequestParam Integer id){
        if(userJDBCRepository.findUserById(id) == null){
            throw new ResourceNotFoundException("User not found");
        }
        User currentUser = userJDBCRepository.findUserById(id);
        User newUser = userMapper.toUser(user);

        if(newUser.getAge() > 0){
            currentUser.setAge(newUser.getAge());
        }
        if(newUser.getName() != null && !newUser.getName().isEmpty()){
            currentUser.setName(newUser.getName());
        }
        userJDBCRepository.updateUser(currentUser);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/replaceUser/{id}")
    @Operation(summary = "Replaces the whole USER",description = "Replaces or Modifies the whole User entity with requested User")
    public ResponseEntity<Void> putUser(@RequestBody UserDTO user, @PathVariable int id){
        if(userJDBCRepository.findUserById(id) == null){
            return ResponseEntity.notFound().header("metadatacustom","true").build();
        }
        User updateUser = userMapper.toUser(user);
        updateUser.setId(id);
        userJDBCRepository.updateUser(updateUser);
        return ResponseEntity.noContent().build();
    }
}
