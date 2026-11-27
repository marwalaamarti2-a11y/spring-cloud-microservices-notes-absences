package com.ensaf.absenceservice.repository;

import com.ensaf.absenceservice.model.Absence;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AbsenceRepository extends JpaRepository<Absence, Long> {

    boolean existsByCne(String cne);

    boolean existsByCneAndIdNot(String cne, Long id);

    Optional<Absence> findByCne(String cne);
}
