package com.pravat.e_commerce.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.pravat.e_commerce.dto.UserDto;
import com.pravat.e_commerce.enums.Role;
import com.pravat.e_commerce.model.User;
import com.pravat.e_commerce.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Transactional
    public User registerUser(UserDto userDto) {
        try {
            if (userRepository.existsByEmail(userDto.getEmail())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
            } else {
                User user = new User();
                user.setEmail(userDto.getEmail());
                user.setName(userDto.getName());
                user.setPhone(userDto.getPhone());
                user.setRole(userDto.getRole());
                user.setPassword(passwordEncoder.encode(userDto.getPassword()));

                String formattedRole = user.getRole().toString().toUpperCase();
                user.setRole(Role.valueOf(formattedRole));
                return userRepository.save(user);
            }
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid role selected");
        }
    }

    @Transactional(readOnly = true)
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated"));
    }

    @Transactional
    public User updateUser(String email, User updatedUser) {
        User existingUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        existingUser.setName(updatedUser.getName());
        existingUser.setPassword(passwordEncoder.encode(updatedUser.getPassword()));
        existingUser.setRole(updatedUser.getRole());
        return userRepository.save(existingUser);
    }

    @Transactional
    public Boolean deleteUser(String email) {
        User existingUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        userRepository.delete(existingUser);
        return true;
    }
}
