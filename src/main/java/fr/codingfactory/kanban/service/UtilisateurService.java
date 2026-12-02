package fr.codingfactory.kanban.service;

import fr.codingfactory.kanban.exception.KanbanException;
import fr.codingfactory.kanban.exception.UtilisateurIntrouvableException;
import fr.codingfactory.kanban.model.Utilisateur;
import fr.codingfactory.kanban.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UtilisateurService {
    private final UtilisateurRepository utilisateurs;

    public UtilisateurService(UtilisateurRepository utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    public Utilisateur creer(String nom, String email) {
        if (utilisateurs.existsByEmailIgnoreCase(email)) {
            throw new KanbanException("Email déjà utilisé : " + email);
        }
        return utilisateurs.save(new Utilisateur(nom, email));
    }

    public Utilisateur trouver(Long id) {
        return utilisateurs.findById(id).orElseThrow(() -> new UtilisateurIntrouvableException(id));
    }

    public List<Utilisateur> lister() {
        return utilisateurs.findAll();
    }

    public long compter() {
        return utilisateurs.count();
    }
}
