package fr.codingfactory.kanban.model;

import fr.codingfactory.kanban.exception.TransitionInvalideException;
import fr.codingfactory.kanban.repository.Identifiable;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

public class Tache implements Identifiable<Long>, Comparable<Tache> {
    private static final Comparator<Tache> ORDRE_PRIORITE = Comparator
            .comparing(Tache::getPriorite).reversed()
            .thenComparing(Tache::getEcheance, Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(Tache::getId);

    private final Long id;
    private String titre;
    private String description;
    private Statut statut;
    private Priorite priorite;
    private LocalDate echeance;
    private Utilisateur assigne;
    private final Set<String> etiquettes;

    public Tache(Long id, String titre, String description, Priorite priorite, LocalDate echeance) {
        if (id == null) {
            throw new IllegalArgumentException("L'identifiant de la tâche ne peut pas être null.");
        }
        if (titre == null || titre.isBlank()) {
            throw new IllegalArgumentException("Le titre de la tâche est obligatoire.");
        }
        if (priorite == null) {
            throw new IllegalArgumentException("La priorité de la tâche ne peut pas être null.");
        }
        this.id = id;
        this.titre = titre;
        this.description = description != null ? description : "";
        this.statut = Statut.A_FAIRE;
        this.priorite = priorite;
        this.echeance = echeance;
        this.etiquettes = new LinkedHashSet<>();
    }

    public Tache(Long id, String titre, Priorite priorite, LocalDate echeance) {
        this(id, titre, "", priorite, echeance);
    }

    @Override
    public Long getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        if (titre == null || titre.isBlank()) {
            throw new IllegalArgumentException("Le titre de la tâche est obligatoire.");
        }
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description != null ? description : "";
    }

    public Statut getStatut() {
        return statut;
    }

    public Priorite getPriorite() {
        return priorite;
    }

    public void setPriorite(Priorite priorite) {
        if (priorite == null) {
            throw new IllegalArgumentException("La priorité de la tâche ne peut pas être null.");
        }
        this.priorite = priorite;
    }

    public LocalDate getEcheance() {
        return echeance;
    }

    public void setEcheance(LocalDate echeance) {
        this.echeance = echeance;
    }

    public Utilisateur getAssigne() {
        return assigne;
    }

    public Set<String> getEtiquettes() {
        return Collections.unmodifiableSet(etiquettes);
    }

    public void assigner(Utilisateur utilisateur) {
        this.assigne = utilisateur;
    }

    public void changerStatut(Statut nouveauStatut) {
        if (nouveauStatut == null) {
            throw new IllegalArgumentException("Le nouveau statut ne peut pas être null.");
        }
        if (this.statut == Statut.TERMINEE && nouveauStatut == Statut.A_FAIRE) {
            throw new TransitionInvalideException(this.statut, nouveauStatut);
        }
        if (this.statut == Statut.A_FAIRE && nouveauStatut == Statut.TERMINEE) {
            throw new TransitionInvalideException(this.statut, nouveauStatut);
        }
        this.statut = nouveauStatut;
    }

    public boolean ajouterEtiquette(String etiquette) {
        if (etiquette == null || etiquette.isBlank()) {
            throw new IllegalArgumentException("L'étiquette ne peut pas être vide.");
        }
        return etiquettes.add(etiquette.trim());
    }

    public boolean estEnRetard() {
        return echeance != null
                && echeance.isBefore(LocalDate.now())
                && statut != Statut.TERMINEE;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Tache autre)) {
            return false;
        }
        return Objects.equals(id, autre.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public int compareTo(Tache autre) {
        return ORDRE_PRIORITE.compare(this, autre);
    }

    @Override
    public String toString() {
        return "#" + id + " [" + priorite + "] " + titre + " (" + statut + ")";
    }
}
