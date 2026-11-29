package com.hospital.repository;
import com.hospital.model.AppUser;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface UserRepository extends JpaRepository<AppUser, Long> {
 Optional<AppUser> findByEmail(String email);
 Optional<AppUser> findByGoogleSubject(String googleSubject);
 boolean existsByEmail(String email);
}