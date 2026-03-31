package ru.ithub.shoerecommender.service;

import ru.ithub.shoerecommender.model.User;

import java.util.List;
import java.util.Optional;

public interface UserService {

    User registerUser(User user);

    Optional<User> findByEmail(String email);

    Optional<User> findById(Long id);

    List<User> findAll();

    void deleteById(Long id);

    User save(User user);
}
