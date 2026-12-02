package fr.codingfactory.kanban.service;

import fr.codingfactory.kanban.model.Commentaire;
import fr.codingfactory.kanban.repository.CommentaireRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentaireService {
    private final CommentaireRepository commentaires;
    private final TacheService tacheService;
    private final UtilisateurService utilisateurService;

    public CommentaireService(CommentaireRepository commentaires, TacheService tacheService,
                              UtilisateurService utilisateurService) {
        this.commentaires = commentaires;
        this.tacheService = tacheService;
        this.utilisateurService = utilisateurService;
    }

    public Commentaire commenter(Long tacheId, Long auteurId, String texte) {
        return commentaires.save(new Commentaire(texte,
                utilisateurService.trouver(auteurId), tacheService.trouver(tacheId)));
    }

    public List<Commentaire> deLaTache(Long tacheId) {
        tacheService.trouver(tacheId); // exception si la tâche n'existe pas
        return commentaires.findByTacheIdOrderByDateAsc(tacheId);
    }

    public long compter() {
        return commentaires.count();
    }
}
