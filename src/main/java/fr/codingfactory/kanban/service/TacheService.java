package fr.codingfactory.kanban.service;

import fr.codingfactory.kanban.exception.TacheIntrouvableException;
import fr.codingfactory.kanban.model.Priorite;
import fr.codingfactory.kanban.model.Statut;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.repository.TacheRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

@Service
public class TacheService {
    private final TacheRepository taches;
    private final UtilisateurService utilisateurService;

    public TacheService(TacheRepository taches, UtilisateurService utilisateurService) {
        this.taches = taches;
        this.utilisateurService = utilisateurService;
    }

    public Tache creer(String titre, String description, Priorite priorite, LocalDate echeance) {
        return taches.save(new Tache(titre, description, priorite, echeance));
    }

    public Tache trouver(Long id) {
        return taches.findById(id).orElseThrow(() -> new TacheIntrouvableException(id));
    }

    public List<Tache> lister() {
        return taches.findAll().stream().sorted().toList();
    }

    public long compter() {
        return taches.count();
    }

    public Tache modifier(Long id, String titre, String description, Priorite priorite, LocalDate echeance) {
        Tache t = trouver(id);
        t.setTitre(titre);
        t.setDescription(description);
        t.setPriorite(priorite);
        t.setEcheance(echeance);
        return taches.save(t);
    }

    public Tache changerStatut(Long id, Statut nouveauStatut) {
        Tache t = trouver(id);
        t.changerStatut(nouveauStatut);
        return taches.save(t);
    }

    public Tache assigner(Long id, Long utilisateurId) {
        Tache t = trouver(id);
        t.assigner(utilisateurService.trouver(utilisateurId));
        return taches.save(t);
    }

    public Tache ajouterEtiquette(Long id, String etiquette) {
        Tache t = trouver(id);
        t.ajouterEtiquette(etiquette);
        return taches.save(t);
    }

    public void supprimer(Long id) {
        if (!taches.existsById(id)) {
            throw new TacheIntrouvableException(id);
        }
        taches.deleteById(id);
    }

    public List<Tache> parStatut(Statut statut) {
        return taches.findByStatut(statut).stream().sorted().toList();
    }

    public List<Tache> assigneesA(Long utilisateurId) {
        utilisateurService.trouver(utilisateurId); // exception si l'utilisateur n'existe pas
        return taches.findByAssigneId(utilisateurId).stream().sorted().toList();
    }

    /** Recherche multicritère : un critère null (ou une chaîne vide) est ignoré. */
    public List<Tache> rechercher(Statut statut, Priorite priorite, Long assigneId, String mot, String etiquette) {
        String etiquetteCherchee = videEnNull(etiquette);
        if (etiquetteCherchee != null) {
            etiquetteCherchee = etiquetteCherchee.toLowerCase(Locale.ROOT);
        }
        return taches.rechercher(statut, priorite, assigneId, videEnNull(mot), etiquetteCherchee).stream()
                .sorted()
                .toList();
    }

    private static String videEnNull(String texte) {
        return texte == null || texte.isBlank() ? null : texte.trim();
    }
}
