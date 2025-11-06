package com.example.ticketing.controller;

import com.example.ticketing.model.Comment;
import com.example.ticketing.model.Ticket;
import com.example.ticketing.model.User;
import com.example.ticketing.repository.TicketRepository;
import com.example.ticketing.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {
    private final TicketRepository ticketRepo;
    private final UserRepository userRepo;

    public TicketController(TicketRepository ticketRepo, UserRepository userRepo) {
        this.ticketRepo = ticketRepo;
        this.userRepo = userRepo;
    }

    @PostMapping
    public ResponseEntity<?> createTicket(@RequestBody Map<String,String> body, Authentication auth) {
        User current = (User) auth.getPrincipal();
        Ticket t = new Ticket();
        t.setSubject(body.get("subject"));
        t.setDescription(body.get("description"));
        t.setPriority(body.getOrDefault("priority","MEDIUM"));
        t.setStatus("OPEN");
        t.setCreatedAt(Instant.now());
        t.setCreatedBy(current);
        ticketRepo.save(t);
        return ResponseEntity.ok(t);
    }

    @GetMapping
    public ResponseEntity<?> listMyTickets(Authentication auth) {
        User current = (User) auth.getPrincipal();
        List<Ticket> list = ticketRepo.findByCreatedBy(current);
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getTicket(@PathVariable Long id, Authentication auth){
        Optional<Ticket> opt = ticketRepo.findById(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Ticket t = opt.get();
        User current = (User) auth.getPrincipal();
        // allow admin, assigned, or owner to view
        boolean ok = current.getRoles().contains("ADMIN") ||
                t.getCreatedBy().getId().equals(current.getId()) ||
                (t.getAssignedTo() != null && t.getAssignedTo().getId().equals(current.getId()));
        if (!ok) return ResponseEntity.status(403).body(Map.of("error","Access denied"));
        return ResponseEntity.ok(t);
    }

    @PostMapping("/{id}/comments")
    public ResponseEntity<?> addComment(@PathVariable Long id, @RequestBody Map<String,String> body, Authentication auth){
        Optional<Ticket> opt = ticketRepo.findById(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Ticket t = opt.get();
        User current = (User) auth.getPrincipal();
        Comment c = new Comment(body.get("text"), current);
        t.addComment(c);
        t.setUpdatedAt(Instant.now());
        ticketRepo.save(t);
        return ResponseEntity.ok(t);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> changeStatus(@PathVariable Long id, @RequestBody Map<String,String> body, Authentication auth){
        Optional<Ticket> opt = ticketRepo.findById(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Ticket t = opt.get();
        User current = (User) auth.getPrincipal();
        // only admin or agent or owner (in some flows) can change; here allow AGENT or ADMIN or owner
        boolean allowed = current.getRoles().contains("ADMIN") || current.getRoles().contains("AGENT") || t.getCreatedBy().getId().equals(current.getId());
        if (!allowed) return ResponseEntity.status(403).body(Map.of("error","Access denied"));
        String status = body.get("status");
        t.setStatus(status);
        t.setUpdatedAt(Instant.now());
        ticketRepo.save(t);
        return ResponseEntity.ok(t);
    }

    // Admin endpoint example
    @GetMapping("/all")
    public ResponseEntity<?> allTickets(Authentication auth){
        User current = (User) auth.getPrincipal();
        if (!current.getRoles().contains("ADMIN")) return ResponseEntity.status(403).body(Map.of("error","Admins only"));
        return ResponseEntity.ok(ticketRepo.findAll());
    }
}
