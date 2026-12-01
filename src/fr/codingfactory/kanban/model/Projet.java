package fr.codingfactory.kanban.model;

import fr.codingfactory.kanban.repository.Identifiable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Projet implements Identifiable<Long> {
    private final Long id;
    private String nom;
    private final List<Tache> taches;

    public Projet(Long id, String nom) {
        if (id == null) {
            throw new IllegalArgumentException("L'identifiant du projet ne peut pas être null.");
        }
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom du projet ne peut pas être vide.");
        }
        this.id = id;
        this.nom = nom;
        this.taches = new ArrayList<>();
    }

    @Override
    public Long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom du projet ne peut pas être vide.");
        }
        this.nom = nom;
    }

    public boolean ajouterTache(Tache tache) {
        if (tache == null) {
            throw new IllegalArgumentException("La tâche ne peut pas être null.");
        }
        if (taches.contains(tache)) {
            return false;
        }
        return taches.add(tache);
    }

    public boolean retirerTache(Long id) {
        if (id == null) {
            return false;
        }
        return taches.removeIf(t -> t.getId().equals(id));
    }

    public List<Tache> getTaches() {
        return List.copyOf(taches);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Projet autre)) {
            return false;
        }
        return Objects.equals(id, autre.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Projet #" + id + " : " + nom + " (" + taches.size() + " tâches)";
    }
}
