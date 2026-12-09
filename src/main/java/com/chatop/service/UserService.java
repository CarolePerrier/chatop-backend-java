package com.chatop.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chatop.dto.UserResponse;
import com.chatop.entity.User;
import com.chatop.exception.ResourceNotFoundException;
import com.chatop.mapper.UserMapper;
import com.chatop.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserService(
        UserRepository userRepository,
        UserMapper userMapper) {

        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    public UserResponse getUserById(Integer id) {

        User user = userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
            "Utilisateur introuvable"));

        return userMapper.toResponse(user);
    }
}
