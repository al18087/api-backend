package com.example.taskmanagement.users.application;

import com.example.taskmanagement.common.domain.Page;
import com.example.taskmanagement.users.domain.User;
import com.example.taskmanagement.users.domain.UserNotFoundException;
import com.example.taskmanagement.users.domain.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public User createUser(final String name, final String email) {
        return userRepository.create(name, email);
    }

    @Transactional(readOnly = true)
    public User getUser(long id) {
        return userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
    }

    @Transactional
    public User updateUser(final long id, final String name, final String email) {
        return userRepository.update(id, name, email).orElseThrow(() -> new UserNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public Page<User> listUsers(final int page, final int size) {
        return new Page<>(userRepository.listUsers(page, size), page, size, userRepository.count());
    }
}
