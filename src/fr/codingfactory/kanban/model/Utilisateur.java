package fr.codingfactory.kanban.model;

import fr.codingfactory.kanban.repository.Identifiable;

public record Utilisateur(Long id, String nom, String email) implements Identifiable<Long> {
    public Utilisateur {
        if (id == null) {
            throw new IllegalArgumentException("L'identifiant de l'utilisateur ne peut pas être null.");
        }
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de l'utilisateur ne peut pas être vide.");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("L'email de l'utilisateur doit contenir '@'.");
        }
    }

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public String toString() {
        return nom;
    }
}
