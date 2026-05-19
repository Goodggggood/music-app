package com.music.music_app.repository;

import com.music.music_app.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByPhone(String phone);

    Optional<User> findByPhoneAndStatus(String phone, String status);

    boolean existsByPhone(String phone);
}
