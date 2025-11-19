package com.example.usercrud.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "user_email")
public class UserEmail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    private String gmail;

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getGmail() { return gmail; }
    public void setGmail(String gmail) { this.gmail = gmail; }
}
