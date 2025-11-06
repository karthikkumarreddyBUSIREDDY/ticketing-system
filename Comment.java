package com.example.ticketing.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="comments")
public class Comment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(columnDefinition="TEXT")
    private String text;
    private Instant createdAt;

    @ManyToOne
    @JoinColumn(name="author_id")
    private User author;

    public Comment(){ this.createdAt = Instant.now(); }
    public Comment(String text, User author){ this.text = text; this.author = author; this.createdAt = Instant.now(); }

    // getters & setters...
    public Long getId(){return id;}
    public String getText(){return text;}
    public void setText(String t){this.text=t;}
    public Instant getCreatedAt(){return createdAt;}
    public void setCreatedAt(Instant at){this.createdAt = at;}
    public User getAuthor(){return author;}
    public void setAuthor(User a){this.author=a;}
}
