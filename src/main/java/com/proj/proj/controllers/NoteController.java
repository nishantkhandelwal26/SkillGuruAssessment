package com.proj.proj.controllers;

import com.proj.proj.models.Note;
import com.proj.proj.services.NoteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/notes")
public class NoteController {

    private final NoteService service;

    public NoteController(NoteService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Note> createNote(@RequestBody Note note) {
        return ResponseEntity.ok(service.createNote(note));
    }

    @GetMapping
    public ResponseEntity<List<Note>> getAllNotes() {
        return ResponseEntity.ok(service.getAllNotes());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateNote(@PathVariable Long id, @RequestBody Note note) {
        try {
            return ResponseEntity.ok(service.updateNote(id, note));
        } catch (ResponseStatusException e) {
            // Specifically handling the "No Change" logic to return a specific message
            // While usually 200 OK with the object is standard, you asked for a meaningful response
            if (e.getStatusCode().value() == 200) {
                return ResponseEntity.ok("No changes applied: The note content is identical.");
            }
            throw e;
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<Note>> searchNotes(@RequestParam String q) {
        return ResponseEntity.ok(service.searchNotes(q));
    }
}