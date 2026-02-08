package com.book.bookai.service;

import com.book.bookai.entity.User;
import com.book.bookai.repository.UserRepository;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    public List<User> findAll() {
        return repository.findAll();
    }

    public User findById(Long id) {
        return repository.findById(id).orElseThrow();
    }

    public User save(User user) {
        return repository.save(user);
    }

    @Transactional
    public User update(Long id, User user) {
        User existing = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        existing.setName(user.getName());
        existing.setEmail(user.getEmail());
        try {
            return repository.save(existing);
        } catch (ObjectOptimisticLockingFailureException e) {
            // Entity was modified by another transaction, refresh and retry
            existing = findById(id);
            existing.setName(user.getName());
            existing.setEmail(user.getEmail());
            return repository.save(existing);
        }
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}
