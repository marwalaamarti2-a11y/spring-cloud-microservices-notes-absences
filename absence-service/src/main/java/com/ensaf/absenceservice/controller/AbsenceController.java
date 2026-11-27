package com.ensaf.absenceservice.controller;

import com.ensaf.absenceservice.model.Absence;
import com.ensaf.absenceservice.service.AbsenceService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/absences")
public class AbsenceController {

    private final AbsenceService service;

    @Value("${server.port}")
    private String port;

    public AbsenceController(AbsenceService service) {
        this.service = service;
    }

    // 201 ; 409 si le cne existe ; 400 si données invalides
    @PostMapping
    public ResponseEntity<Absence> ajouter(@Valid @RequestBody Absence a) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.ajouter(a));
    }

    @GetMapping
    public List<Absence> lister() {
        return service.lister();
    }

    // Utile pour observer la répartition de charge entre plusieurs instances
    @GetMapping("/instance")
    public Map<String, String> instance() {
        return Map.of("service", "absence-service", "port", port);
    }

    @GetMapping("/{id}/taux")
    public double tauxParId(@PathVariable Long id) {
        return service.tauxParId(id);
    }

    // Appelé par le service des notes
    @GetMapping("/cne/{cne}/taux")
    public double tauxParCne(@PathVariable String cne) {
        return service.tauxParCne(cne);
    }

    @PutMapping("/{id}")
    public Absence modifier(@PathVariable Long id, @Valid @RequestBody Absence a) {
        return service.modifier(id, a);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }

    @GetMapping("/listenoire")
    public List<Absence> listeNoire(@RequestParam(defaultValue = "0.5") double seuil) {
        return service.listeNoire(seuil);
    }
}
