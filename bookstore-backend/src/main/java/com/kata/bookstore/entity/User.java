package com.kata.bookstore.entity;

import com.kata.bookstore.enumeration.UserRole;
import com.kata.bookstore.exception.BusinessException;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(
    name = "Users",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_user_email",
        columnNames = "email"
    )
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 150)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserRole role = UserRole.CUSTOMER;

    public static User create(String name, String email, String encodedPassword) {

        if (name == null || name.isBlank()
                || email == null || email.isBlank()
                || encodedPassword == null || encodedPassword.isBlank()) {
            throw new BusinessException("User details are required");
        }

        User user = new User();
        user.name = name.trim();
        user.email = email.trim().toLowerCase();
        user.password = encodedPassword;

        return user;
    }
}