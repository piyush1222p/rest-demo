package com.engineering.digest.rest_demo.services;

import com.engineering.digest.rest_demo.DTO.UserDTO;
import com.engineering.digest.rest_demo.DTO.UserListResponse;
import com.engineering.digest.rest_demo.DTO.UserPatchDTO;
import com.engineering.digest.rest_demo.DTO.UserResponse;
import com.engineering.digest.rest_demo.configuration.RabbitMQConfiguration;
import com.engineering.digest.rest_demo.exception.ResourceNotFoundException;
import com.engineering.digest.rest_demo.mapper.UserMapper;
import com.engineering.digest.rest_demo.model.User;
import com.engineering.digest.rest_demo.repository.UserJPARepository;
import com.engineering.digest.rest_demo.security.AccessControl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserService {
    private final UserMapper userMapper;
    private final UserJPARepository userRepository;
    private final PasswordEncoder  passwordEncoder;
    private final AccessControl accessControl;
    private final RabbitTemplate rabbitTemplate;

    @Cacheable(value = "users", key = "'all'")
    public UserListResponse getAllUsers() {
        accessControl.allowOnlyAdmin();
        log.info("Fetching all users");
        List<User> users = userRepository.findAll();
        log.info("Total users found: {}", users.size());
        List<UserResponse> responseUsers = new ArrayList<>(
                users.stream().map(userMapper::toResponse).toList()
        );
        return new UserListResponse(responseUsers);
    }
    @Cacheable(value = "user",key = "#userId")
    public UserResponse getUserById(int userId) {
        accessControl.allowSameUserOrAdmin(userId);
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            log.warn("User not found with id: {}", userId);
            throw new ResourceNotFoundException(
                    "User with id " + userId + " not found");
        }
        log.info("User found: {}", user.getName());
        return userMapper.toResponse(user);
    }

    public UserResponse createUser(UserDTO userRequest) {
        log.info("Creating new user with name: {}", userRequest.getName());
        User user = userMapper.toUser(userRequest);
        user.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        user.setRole("USER");
        UserResponse response = userMapper.toResponse(userRepository.save(user));
        log.info("User created successfully with id: {}", response.getId());

        String event = "USER CREATED | id= "+response.getId()+" | name= "+response.getName();
        rabbitTemplate.convertAndSend(RabbitMQConfiguration.EXCHANGE,"user.created",event);
        log.info("Published 'user.created' event to exchange '{}'", RabbitMQConfiguration.EXCHANGE);

        return response;
    }

    @CacheEvict(key = "#id", value = "user")
    public UserResponse replaceUser(int id, UserDTO userRequest) {
        accessControl.allowSameUserOrAdmin(id);
        log.info("Replacing user with id: {}", id);
        User user = userMapper.toUser(userRequest);
        user.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        user.setId(id);
        return userMapper.toResponse(userRepository.save(user));
    }

    @CacheEvict(key = "#id", value = "user")
    public UserResponse updateUser(int id, UserPatchDTO userRequest) {
        accessControl.allowSameUserOrAdmin(id);
        log.info("Updating user with id: {}", id);
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User with id " + id + " not found"));
        User newUser = userMapper.toUser(userRequest);
        if (newUser.getAge() > 0) {
            existingUser.setAge(newUser.getAge());
        }
        if (newUser.getName() != null && !newUser.getName().isBlank()) {
            existingUser.setName(newUser.getName());
        }
        if(newUser.getPassword() != null && !newUser.getPassword().isBlank()) {
            existingUser.setPassword(passwordEncoder.encode(newUser.getPassword()));
        }
        return userMapper.toResponse(userRepository.save(existingUser));
    }

    @CacheEvict(key = "#id", value = "user")
    public void deleteUser(int id) {
        accessControl.allowOnlyAdmin();
        log.info("Deleting user with id: {}", id);

        String event = "USER DELETED | id= "+id;
        rabbitTemplate.convertAndSend(RabbitMQConfiguration.EXCHANGE, "user.deleted", event);
        log.info("Deleted user with id: {}", id);

        userRepository.deleteById(id);
    }

    public List<User> searchUsers(String name) {
        accessControl.allowOnlyAdmin();
        log.info("Searching users with name containing: {}", name);
        return userRepository.findByNameContainingIgnoreCase(name);
    }
}
