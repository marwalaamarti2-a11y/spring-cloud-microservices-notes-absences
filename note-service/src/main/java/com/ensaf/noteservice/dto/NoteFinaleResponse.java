package com.ensaf.noteservice.dto;

// moyenne = M, tauxAbsence = T (entre 0 et 1), noteFinale = N = M - T x M
public record NoteFinaleResponse(Long etudiantId,
                                 String cne,
                                 double moyenne,
                                 double tauxAbsence,
                                 double noteFinale) {
}
