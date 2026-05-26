package com.alaminhossainrifat.fraud_investigator_backend.repository;

//import com.alaminhossainrifat.fraud_investigator_backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import com.alaminhossainrifat.fraud_investigator_backend.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Spring Data JPA auto-generates query from method name
    Optional<User> findByEmail(String email);

    // Checks if email already exists (used in register)
    boolean existsByEmail(String email);
}