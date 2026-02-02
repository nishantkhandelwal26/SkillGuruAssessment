package com.proj.proj.services;

import com.proj.proj.models.Note;
import com.proj.proj.repos.NoteRepository;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class NoteService {

    private final NoteRepository repository;

    private final Map<String, Integer> requestCounts = new ConcurrentHashMap<>();
    private final Map<String, LocalDateTime> requestWindow = new ConcurrentHashMap<>();

    public NoteService(NoteRepository repository) {
        this.repository = repository;
    }

    public Note createNote(Note note) {
        checkRateLimit("global_user");

        String cleanedTitle = cleanString(note.getTitle());
        String cleanedContent = cleanString(note.getContent());

        if (cleanedTitle.isEmpty() || cleanedContent.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title and Content cannot be empty or whitespace only.");
        }

        note.setTitle(cleanedTitle);
        note.setContent(cleanedContent);

        return repository.save(note);
    }

    public List<Note> getAllNotes() {
        return repository.findAllByOrderByUpdatedAtDesc();
    }

    public Note updateNote(Long id, Note incomingUpdate) {
        Note existing = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found"));

        String newTitle = incomingUpdate.getTitle() != null ? cleanString(incomingUpdate.getTitle()) : existing.getTitle();
        String newContent = incomingUpdate.getContent() != null ? cleanString(incomingUpdate.getContent()) : existing.getContent();

        boolean isTitleSame = existing.getTitle().equals(newTitle);
        boolean isContentSame = existing.getContent().equals(newContent);

        if (isTitleSame && isContentSame) {
            throw new ResponseStatusException(HttpStatus.OK, "No changes detected. Note is already up to date.");
        }

        existing.setTitle(newTitle);
        existing.setContent(newContent);

        return repository.save(existing);
    }

    public List<Note> searchNotes(String query) {
        if (query == null || cleanString(query).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Search query cannot be empty");
        }
        String q = cleanString(query);
        return repository.findByTitleContainingIgnoreCaseOrContentContainingIgnoreCase(q, q);
    }

    private String cleanString(String input) {
        return input == null ? "" : input.trim();
    }

    private void checkRateLimit(String key) {
        LocalDateTime now = LocalDateTime.now();
        requestWindow.putIfAbsent(key, now);

        if (requestWindow.get(key).plusMinutes(1).isBefore(now)) {
            requestWindow.put(key, now);
            requestCounts.put(key, 0);
        }

        int count = requestCounts.getOrDefault(key, 0);
        if (count >= 5) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Rate limit exceeded: Max 5 notes per minute.");
        }
        requestCounts.put(key, count + 1);
    }
}
