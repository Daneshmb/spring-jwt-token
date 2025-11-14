package com.jc.entity;

import jakarta.persistence.*;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Builder
@Entity
@Table(name = "tbl_user")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "u_name",nullable = false)
    private String name;
    @Column(name = "u_email",nullable = false, unique = true)
    private String email;
    @Column(name = "u_pwd",nullable = false)
    private String password;
    @Column(name = "u_role",nullable = false)
    private String roles;
}
