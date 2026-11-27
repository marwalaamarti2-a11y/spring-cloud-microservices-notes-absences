package com.ensaf.noteservice.service;

import com.ensaf.noteservice.client.AbsenceClient;
import com.ensaf.noteservice.dto.NoteFinaleResponse;
import com.ensaf.noteservice.model.Etudiant;
import com.ensaf.noteservice.model.Note;
import com.ensaf.noteservice.repository.EtudiantRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EtudiantService {

    private final EtudiantRepository repository;
    private final AbsenceClient absenceClient;

    public EtudiantService(EtudiantRepository repository, AbsenceClient absenceClient) {
        this.repository = repository;
        this.absenceClient = absenceClient;
    }

    public Etudiant ajouter(Etudiant e) {
        if (repository.existsByCne(e.getCne())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Le CNE existe déjà : " + e.getCne());
        }
        e.setId(null);
        return repository.save(e);
    }

    public List<Etudiant> lister() {
        return repository.findAll();
    }

    public Etudiant trouver(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Étudiant inconnu : id " + id));
    }

    public void supprimer(Long id) {
        repository.delete(trouver(id));
    }

    public Etudiant ajouterNote(Long id, Note note) {
        Etudiant e = trouver(id);
        e.getNotes().add(note);
        return repository.save(e);
    }

    // M = somme(note x coef) / somme(coef)
    public double moyenne(Long id) {
        return calculerMoyenne(trouver(id));
    }

    // N = M - T x M, avec T fourni par absence-service (T = 0 si l'étudiant n'y est pas enregistré)
    public NoteFinaleResponse noteFinale(Long id) {
        Etudiant e = trouver(id);
        double m = calculerMoyenne(e);
        double t = absenceClient.tauxParCne(e.getCne());
        double n = m - t * m;
        return new NoteFinaleResponse(e.getId(), e.getCne(), arrondir(m), arrondir(t), arrondir(n));
    }

    private double calculerMoyenne(Etudiant e) {
        double somme = 0;
        double coefs = 0;
        for (Note n : e.getNotes()) {
            somme += n.getValeur() * n.getCoefficient();
            coefs += n.getCoefficient();
        }
        return coefs == 0 ? 0 : somme / coefs;
    }

    private double arrondir(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
