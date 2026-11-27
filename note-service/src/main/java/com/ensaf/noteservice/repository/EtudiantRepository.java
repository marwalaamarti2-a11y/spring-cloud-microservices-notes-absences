package com.ensaf.noteservice.repository;

import com.ensaf.noteservice.model.Etudiant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    boolean existsByCne(String cne);
}
