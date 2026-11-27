package com.ensaf.noteservice.client;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class AbsenceClient {

    private final RestClient restClient;

    public AbsenceClient(RestClient.Builder builder) {
        this.restClient = builder.build();
    }

    // Renvoie le taux d'absence (entre 0 et 1) ; 0 si l'étudiant n'est pas enregistré dans absence-service
    public double tauxParCne(String cne) {
        try {
            Double taux = restClient.get()
                    .uri("http://absence-service/api/absences/cne/{cne}/taux", cne)
                    .retrieve()
                    .body(Double.class);
            return taux == null ? 0.0 : taux;
        } catch (HttpClientErrorException.NotFound e) {
            return 0.0;
        } catch (RestClientException | IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "absence-service est injoignable", e);
        }
    }
}
