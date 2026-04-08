package com.foodshare.repository;

import com.foodshare.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByEmail(String email);
    List<User> findByRole(User.Role role);
    List<User> findByStatus(User.Status status);
    List<User> findByRoleAndStatus(User.Role role, User.Status status);
}
