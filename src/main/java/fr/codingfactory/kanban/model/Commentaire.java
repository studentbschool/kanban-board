package fr.codingfactory.kanban.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.time.LocalDateTime;

@Entity
public class Commentaire {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 1000)
    private String texte;

    @Column(nullable = false)
    private LocalDateTime date;

    @ManyToOne(optional = false)
    @JoinColumn(name = "auteur_id")
    private Utilisateur auteur;

    @ManyToOne(optional = false)
    @JoinColumn(name = "tache_id")
    private Tache tache;

    // Requis par JPA
    protected Commentaire() {
    }

    public Commentaire(String texte, Utilisateur auteur, Tache tache) {
        if (texte == null || texte.isBlank()) {
            throw new IllegalArgumentException("Le texte du commentaire ne peut pas être vide.");
        }
        if (auteur == null) {
            throw new IllegalArgumentException("L'auteur du commentaire est obligatoire.");
        }
        if (tache == null) {
            throw new IllegalArgumentException("La tâche du commentaire est obligatoire.");
        }
        this.texte = texte;
        this.auteur = auteur;
        this.tache = tache;
        this.date = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getTexte() {
        return texte;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public Utilisateur getAuteur() {
        return auteur;
    }

    public Tache getTache() {
        return tache;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Commentaire autre)) {
            return false;
        }
        return id != null && id.equals(autre.id);
    }

    @Override
    public int hashCode() {
        return Commentaire.class.hashCode();
    }

    @Override
    public String toString() {
        return auteur + " : " + texte;
    }
}
