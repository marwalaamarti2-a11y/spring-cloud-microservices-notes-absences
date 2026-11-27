package com.ensaf.noteservice.controller;

import com.ensaf.noteservice.dto.NoteFinaleResponse;
import com.ensaf.noteservice.model.Etudiant;
import com.ensaf.noteservice.model.Note;
import com.ensaf.noteservice.service.EtudiantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/etudiants")
public class EtudiantController {

    private final EtudiantService service;

    public EtudiantController(EtudiantService service) {
        this.service = service;
    }

    // 201 ; 409 si le cne existe
    @PostMapping
    public ResponseEntity<Etudiant> ajouter(@Valid @RequestBody Etudiant e) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.ajouter(e));
    }

    @GetMapping
    public List<Etudiant> lister() {
        return service.lister();
    }

    // 204 ; 404 si inconnu
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }

    // --- Opérations complémentaires (non détaillées dans l'énoncé fourni) ---

    @GetMapping("/{id}")
    public Etudiant parId(@PathVariable Long id) {
        return service.trouver(id);
    }

    @PostMapping("/{id}/notes")
    public Etudiant ajouterNote(@PathVariable Long id, @Valid @RequestBody Note note) {
        return service.ajouterNote(id, note);
    }

    @GetMapping("/{id}/moyenne")
    public double moyenne(@PathVariable Long id) {
        return service.moyenne(id);
    }

    @GetMapping("/{id}/note-finale")
    public NoteFinaleResponse noteFinale(@PathVariable Long id) {
        return service.noteFinale(id);
    }
}
