package com.music.music_app.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data

public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id ;

    @Column(unique = true, nullable = false, length = 20)
    private String phone;

    @Column(name = "password_hash",length = 255)
    private String passwordHash;

    @Column(length = 50)
    private String nickname;

    @Column(name = "avatar_url",length = 500)
    private String avatarUrl;

    @Column(name = "vip_level")
    private Integer vipLevel= 0;

    @Column(name="vip_expire_at")
    private LocalDateTime vipExpireAt;

    @Column(precision= 10,scale =2)
    private BigDecimal balance = BigDecimal.ZERO;

    private Integer points = 0;
    
    @Column(length = 20)
    private String status = "active";

    @CreationTimestamp 
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

}