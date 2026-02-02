package com.proj.proj.repos;

import com.proj.proj.models.Note;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NoteRepository extends JpaRepository<Note, Long> {
    // Handles: Case-insensitive search in title OR content
    List<Note> findByTitleContainingIgnoreCaseOrContentContainingIgnoreCase(String title, String content);

    // Handles: Sorting by most recently updated
    List<Note> findAllByOrderByUpdatedAtDesc();
}