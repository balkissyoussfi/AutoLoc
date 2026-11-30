package tn.esprit.autoloc.web.dto;

public record AgenceDto(Long idAgence, String nom, String ville, String adresse,
                        String telephone, Integer effectif) {
}
