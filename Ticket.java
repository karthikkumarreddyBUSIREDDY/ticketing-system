package com.example.ticketing.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="tickets")
public class Ticket {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String subject;
    @Column(columnDefinition="TEXT")
    private String description;
    private String priority; // LOW, MEDIUM, HIGH, URGENT
    private String status; // OPEN, IN_PROGRESS, RESOLVED, CLOSED
    private Instant createdAt;
    private Instant updatedAt;

    @ManyToOne
    @JoinColumn(name="created_by_id")
    private User createdBy;

    @ManyToOne
    @JoinColumn(name="assigned_to_id")
    private User assignedTo;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name="ticket_id")
    private List<Comment> comments = new ArrayList<>();

    public Ticket(){this.createdAt=Instant.now(); this.status="OPEN";}
    // getters & setters...
    public Long getId(){return id;}
    // other getters/setters omitted for brevity — include in real file
    public String getSubject(){return subject;}
    public void setSubject(String s){this.subject=s;}
    public String getDescription(){return description;}
    public void setDescription(String d){this.description=d;}
    public String getPriority(){return priority;}
    public void setPriority(String p){this.priority=p;}
    public String getStatus(){return status;}
    public void setStatus(String s){this.status=s;}
    public Instant getCreatedAt(){return createdAt;}
    public void setCreatedAt(Instant t){this.createdAt=t;}
    public Instant getUpdatedAt(){return updatedAt;}
    public void setUpdatedAt(Instant t){this.updatedAt=t;}
    public User getCreatedBy(){return createdBy;}
    public void setCreatedBy(User u){this.createdBy=u;}
    public User getAssignedTo(){return assignedTo;}
    public void setAssignedTo(User u){this.assignedTo=u;}
    public List<Comment> getComments(){return comments;}
    public void setComments(List<Comment> c){this.comments=c;}
    public void addComment(Comment c){this.comments.add(c);}
}
