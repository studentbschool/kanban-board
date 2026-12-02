package fr.codingfactory.kanban.config;

import fr.codingfactory.kanban.exception.KanbanException;
import fr.codingfactory.kanban.model.Priorite;
import fr.codingfactory.kanban.model.Projet;
import fr.codingfactory.kanban.model.Statut;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.model.Utilisateur;
import fr.codingfactory.kanban.service.CommentaireService;
import fr.codingfactory.kanban.service.ProjetService;
import fr.codingfactory.kanban.service.Statistiques;
import fr.codingfactory.kanban.service.TacheService;
import fr.codingfactory.kanban.service.UtilisateurService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/** Scénario de démonstration joué au démarrage (remplace App du TP 1). */
@Component
public class DemoKanban implements CommandLineRunner {
    private final UtilisateurService utilisateurService;
    private final TacheService tacheService;
    private final ProjetService projetService;
    private final CommentaireService commentaireService;

    public DemoKanban(UtilisateurService utilisateurService, TacheService tacheService,
                      ProjetService projetService, CommentaireService commentaireService) {
        this.utilisateurService = utilisateurService;
        this.tacheService = tacheService;
        this.projetService = projetService;
        this.commentaireService = commentaireService;
    }

    @Override
    public void run(String... args) {
        System.out.println("=== Au démarrage : " + tacheService.compter() + " tâche(s) enregistrée(s) ===");

        // Les données survivent aux redémarrages : on ne crée la démo que sur une base vide
        if (utilisateurService.compter() == 0) {
            System.out.println("Base vide : création des données de démonstration");
            creerDonnees();
            demoSuppressionEnCascade();
        }

        afficher("Toutes les tâches", tacheService.lister());
        for (Statut statut : Statut.values()) {
            afficher("Colonne " + statut.getLibelle(), tacheService.parStatut(statut));
        }
        afficherStatistiques();

        System.out.println("\n--- Une transition interdite ---");
        tenter(() -> tacheService.changerStatut(1L, Statut.TERMINEE));

        System.out.println("\n--- Une tâche inexistante ---");
        tenter(() -> tacheService.trouver(99L));

        System.out.println("\n--- Un email déjà utilisé ---");
        tenter(() -> utilisateurService.creer("Alice bis", "ALICE@codingfactory.fr"));

        afficher("Recherche : priorité CRITIQUE et mot « base »",
                tacheService.rechercher(null, Priorite.CRITIQUE, null, "base", null));
        afficher("Recherche : étiquette « ux »",
                tacheService.rechercher(null, null, null, null, "ux"));
        afficher("Recherche : sans critère (toutes les tâches, même non assignées)",
                tacheService.rechercher(null, null, null, "", ""));
        afficher("Tâches d'Alice (utilisateur 1)", tacheService.assigneesA(1L));

        for (Projet projet : projetService.lister()) {
            afficher(projet.toString(), projetService.taches(projet.getId()));
        }

        System.out.println("\n--- Commentaires de la tâche 2 ---");
        commentaireService.deLaTache(2L).forEach(System.out::println);
    }

    private void creerDonnees() {
        LocalDate aujourdHui = LocalDate.now();

        Utilisateur alice = utilisateurService.creer("Alice", "alice@codingfactory.fr");
        Utilisateur bob = utilisateurService.creer("Bob", "bob@codingfactory.fr");

        Tache maquette = tacheService.creer("Maquetter l'écran d'accueil", "Colonnes et cartes du tableau",
                Priorite.HAUTE, aujourdHui.plusDays(3));
        tacheService.assigner(maquette.getId(), alice.getId());
        tacheService.ajouterEtiquette(maquette.getId(), "ux");
        tacheService.ajouterEtiquette(maquette.getId(), "front");

        Tache base = tacheService.creer("Créer la base de données", "Entités JPA et base H2",
                Priorite.CRITIQUE, aujourdHui.plusDays(1));
        tacheService.assigner(base.getId(), bob.getId());
        tacheService.ajouterEtiquette(base.getId(), "back");
        // Test de persistance : au deuxième lancement, la tâche est toujours EN_COURS
        tacheService.changerStatut(base.getId(), Statut.EN_COURS);

        // Ni assignée, ni étiquetée, ni échéance : cas limite de la recherche
        tacheService.creer("Écrire le README", "Lancement, console H2, schéma des tables",
                Priorite.BASSE, null);

        Projet projet = projetService.creer("KanbanBoard");
        projetService.ajouterTache(projet.getId(), maquette.getId());
        projetService.ajouterTache(projet.getId(), base.getId());

        commentaireService.commenter(base.getId(), alice.getId(), "Pense à vérifier la console H2.");
    }

    /** Un projet jetable : le supprimer supprime sa tâche, qui supprime son commentaire. */
    private void demoSuppressionEnCascade() {
        Projet projet = projetService.creer("Projet jetable");
        Tache tache = tacheService.creer("Tâche jetable", "", Priorite.BASSE, null);
        projetService.ajouterTache(projet.getId(), tache.getId());
        commentaireService.commenter(tache.getId(), 1L, "Commentaire jetable");

        System.out.println("\n--- Suppression en cascade d'un projet ---");
        System.out.println("Avant : " + tacheService.compter() + " tâche(s), "
                + commentaireService.compter() + " commentaire(s)");
        projetService.supprimer(projet.getId());
        System.out.println("Après : " + tacheService.compter() + " tâche(s), "
                + commentaireService.compter() + " commentaire(s)");
    }

    private void afficherStatistiques() {
        Statistiques stats = new Statistiques(tacheService.lister());
        System.out.println("\n--- Statistiques ---");
        System.out.println("Par statut  : " + stats.nombreParStatut());
        System.out.printf(Locale.FRENCH, "Avancement  : %.1f %%%n", stats.tauxAvancement());
        System.out.println("En retard   : " + stats.enRetard());
        System.out.println("Charge      : " + stats.chargeParUtilisateur());
        System.out.println("Étiquettes  : " + stats.toutesLesEtiquettes());
        System.out.println("Proch. éch. : " + stats.prochaineEcheance().map(Tache::toString).orElse("aucune"));
        System.out.println(stats.resumeParUtilisateur());
    }

    private static void afficher(String titre, List<Tache> taches) {
        System.out.println("\n--- " + titre + " ---");
        taches.forEach(System.out::println);
    }

    private static void tenter(Runnable action) {
        try {
            action.run();
        } catch (KanbanException e) {
            System.out.println("Refusé : " + e.getMessage());
        }
    }
}
