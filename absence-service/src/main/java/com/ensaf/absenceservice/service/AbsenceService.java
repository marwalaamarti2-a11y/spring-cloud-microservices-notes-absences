package com.ensaf.absenceservice.service;

import com.ensaf.absenceservice.model.Absence;
import com.ensaf.absenceservice.repository.AbsenceRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;

@Service
public class AbsenceService {

    private final AbsenceRepository repository;

    // Volume horaire total (40 h par défaut), configurable via absence.volume-horaire
    @Value("${absence.volume-horaire:40}")
    private double volumeHoraire;

    public AbsenceService(AbsenceRepository repository) {
        this.repository = repository;
    }

    public Absence ajouter(Absence a) {
        if (repository.existsByCne(a.getCne())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Le CNE existe déjà : " + a.getCne());
        }
        a.setId(null);
        return repository.save(a);
    }

    public List<Absence> lister() {
        return repository.findAll();
    }

    public double tauxParId(Long id) {
        return taux(trouver(id));
    }

    public double tauxParCne(String cne) {
        Absence a = repository.findByCne(cne).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "CNE inconnu : " + cne));
        return taux(a);
    }

    public Absence modifier(Long id, Absence nouveau) {
        Absence a = trouver(id);
        if (repository.existsByCneAndIdNot(nouveau.getCne(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Le CNE existe déjà : " + nouveau.getCne());
        }
        a.setCne(nouveau.getCne());
        a.setNom(nouveau.getNom());
        a.setPrenom(nouveau.getPrenom());
        a.setNiveau(nouveau.getNiveau());
        a.setHeuresAbsence(nouveau.getHeuresAbsence());
        return repository.save(a);
    }

    public void supprimer(Long id) {
        repository.delete(trouver(id));
    }

    // Étudiants dont le taux >= seuil, triés par heures décroissantes puis par nom
    public List<Absence> listeNoire(double seuil) {
        return repository.findAll().stream()
                .filter(a -> taux(a) >= seuil)
                .sorted(Comparator.comparing(Absence::getHeuresAbsence).reversed()
                        .thenComparing(Absence::getNom))
                .toList();
    }

    // taux = heures / volume horaire, ramené à 1 s'il le dépasse
    private double taux(Absence a) {
        return Math.min(1.0, a.getHeuresAbsence() / volumeHoraire);
    }

    private Absence trouver(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Étudiant inconnu : id " + id));
    }
}
