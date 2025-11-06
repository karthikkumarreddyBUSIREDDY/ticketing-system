package com.example.ticketing.model;

import jakarta.persistence.*;
import java.util.Set;
import java.util.HashSet;

@Entity
@Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false, unique=true)
    private String email;
    @Column(nullable=false)
    private String password;
    private String name;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name="user_roles", joinColumns=@JoinColumn(name="user_id"))
    @Column(name="role")
    private Set<String> roles = new HashSet<>();

    // constructors, getters, setters
    public User() {}
    public User(String email, String password, String name, Set<String> roles) {
        this.email = email; this.password = password; this.name = name; this.roles = roles;
    }
    // getters & setters...
    // (omitted for brevity in this snippet — include all standard getters/setters)
    public Long getId(){return id;}
    public void setId(Long id){this.id=id;}
    public String getEmail(){return email;}
    public void setEmail(String e){this.email=e;}
    public String getPassword(){return password;}
    public void setPassword(String p){this.password=p;}
    public String getName(){return name;}
    public void setName(String n){this.name=n;}
    public Set<String> getRoles(){return roles;}
    public void setRoles(Set<String> r){this.roles=r;}
}
