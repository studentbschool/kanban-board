package fr.codingfactory.kanban;

import fr.codingfactory.kanban.exception.TacheIntrouvableException;
import fr.codingfactory.kanban.exception.TransitionInvalideException;
import fr.codingfactory.kanban.model.Priorite;
import fr.codingfactory.kanban.model.Projet;
import fr.codingfactory.kanban.model.Statut;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.model.Utilisateur;
import fr.codingfactory.kanban.repository.InMemoryRepository;
import fr.codingfactory.kanban.repository.Repository;
import fr.codingfactory.kanban.service.Statistiques;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class App {
    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM");

    public static void main(String[] args) {
        // Une seule classe générique InMemoryRepository pour les trois entités
        Repository<Utilisateur, Long> utilisateurRepo = new InMemoryRepository<>();
        Repository<Tache, Long> tacheRepo = new InMemoryRepository<>();
        Repository<Projet, Long> projetRepo = new InMemoryRepository<>();

        // --- Utilisateurs ---
        Utilisateur alice = utilisateurRepo.save(new Utilisateur(1L, "Alice", "alice@codingfactory.fr"));
        Utilisateur bob = utilisateurRepo.save(new Utilisateur(2L, "Bob", "bob@codingfactory.fr"));
        Utilisateur chloe = utilisateurRepo.save(new Utilisateur(3L, "Chloé", "chloe@codingfactory.fr"));

        // --- Projet ---
        Projet projet = projetRepo.save(new Projet(1L, "KanbanBoard"));

        // --- 12 tâches réalistes couvrant tous les statuts, priorités, retards et non-assignées ---
        LocalDate aujourdHui = LocalDate.now();

        Tache t1 = creerTache(1L, "Initialiser le dépôt Git", "Structure Maven/Java et .gitignore",
                Priorite.BASSE, aujourdHui.minusDays(5), alice, Statut.TERMINEE, "devops", "setup");
        Tache t2 = creerTache(2L, "Écrire la page de connexion", "Formulaire d'authentification et validation",
                Priorite.HAUTE, aujourdHui.plusDays(2), bob, Statut.A_FAIRE, "front", "securite");
        Tache t3 = creerTache(3L, "Créer le modèle métier", "Statut, Priorite, Utilisateur, Tache, Projet",
                Priorite.HAUTE, aujourdHui.minusDays(2), alice, Statut.TERMINEE, "back", "modele");
        Tache t4 = creerTache(4L, "Mettre à jour la doc", "Compléter le README et les schémas UML",
                Priorite.BASSE, aujourdHui.minusDays(3), chloe, Statut.A_FAIRE, "doc");
        Tache t5 = creerTache(5L, "Implémenter le repository générique", "Interface Repository et InMemoryRepository",
                Priorite.HAUTE, aujourdHui.minusDays(1), bob, Statut.TERMINEE, "back", "generiques");
        Tache t6 = creerTache(6L, "Concevoir la maquette Kanban", "Colonnes et cartes responsive",
                Priorite.MOYENNE, aujourdHui.plusDays(4), chloe, Statut.EN_COURS, "front", "ui");
        Tache t7 = creerTache(7L, "Corriger la fuite mémoire", "Fuite détectée dans le cache des sessions",
                Priorite.CRITIQUE, aujourdHui.plusDays(1), alice, Statut.A_FAIRE, "back", "urgent", "perf");
        Tache t8 = creerTache(8L, "Développer le service Statistiques", "Requêtes streams et Collectors",
                Priorite.HAUTE, aujourdHui.plusDays(3), alice, Statut.EN_COURS, "back", "streams");
        Tache t9 = creerTache(9L, "Revue du module paiement", "Audit sécurité et gestion des erreurs",
                Priorite.CRITIQUE, aujourdHui.minusDays(1), chloe, Statut.EN_REVUE, "back", "securite", "urgent");
        Tache t10 = creerTache(10L, "Ajouter les filtres de recherche", "Filtrage par étiquette et mot-clé",
                Priorite.MOYENNE, aujourdHui.plusDays(6), bob, Statut.EN_COURS, "front", "streams");
        Tache t11 = creerTache(11L, "Configurer le pipeline CI", "Compilation automatique et tests JUnit",
                Priorite.MOYENNE, null, null, Statut.A_FAIRE, "devops");
        Tache t12 = creerTache(12L, "Relire les exceptions métier", "Vérifier les messages et transitions",
                Priorite.BASSE, aujourdHui.plusDays(5), null, Statut.EN_REVUE, "back", "qualite");

        List<Tache> toutesLesTaches = List.of(t1, t2, t3, t4, t5, t6, t7, t8, t9, t10, t11, t12);
        for (Tache t : toutesLesTaches) {
            tacheRepo.save(t);
            projet.ajouterTache(t);
        }

        // =========================================================================
        // 1. Afficher le tableau Kanban, colonne par colonne
        // =========================================================================
        System.out.println("==========================================");
        System.out.println("  TABLEAU KANBAN — " + projet.getNom());
        System.out.println("==========================================\n");

        for (Statut statut : Statut.values()) {
            List<Tache> colonne = tacheRepo.findAll(t -> t.getStatut() == statut).stream()
                    .sorted()
                    .toList();
            System.out.println("=== " + statut.getLibelle().toUpperCase(Locale.FRENCH)
                    + " (" + colonne.size() + ") ===");
            for (Tache t : colonne) {
                String echeance = t.getEcheance() != null
                        ? "échéance " + t.getEcheance().format(FORMAT_DATE)
                        : "sans échéance";
                String assigne = t.getAssigne() != null ? t.getAssigne().nom() : "(non assignée)";
                String retard = t.estEnRetard() ? " [EN RETARD]" : "";
                System.out.printf("  #%-2d [%-8s] %-38s %-15s %s%s%n",
                        t.getId(), t.getPriorite(), t.getTitre(), echeance, assigne, retard);
            }
            System.out.println();
        }

        // =========================================================================
        // 2. Afficher toutes les statistiques de la partie 4
        // =========================================================================
        Statistiques stats = new Statistiques(projet.getTaches());

        System.out.println("==========================================");
        System.out.println("  STATISTIQUES DU PROJET");
        System.out.println("==========================================");
        System.out.println("Par statut   : " + stats.nombreParStatut());
        System.out.printf(Locale.FRENCH, "Avancement   : %.1f %%%n", stats.tauxAvancement());

        String enRetardStr = stats.enRetard().stream()
                .map(t -> "#" + t.getId() + " " + t.getTitre())
                .collect(Collectors.joining(", "));
        System.out.println("En retard    : " + (enRetardStr.isEmpty() ? "aucune" : enRetardStr));
        System.out.println("Charge       : " + stats.chargeParUtilisateur());
        System.out.println("Top 3 prio.  : " + stats.plusPrioritaires(3));
        System.out.println("Étiquettes   : " + stats.toutesLesEtiquettes());
        System.out.println("Proch. éch.  : " + stats.prochaineEcheance()
                .map(Tache::toString)
                .orElse("aucune"));

        System.out.println("\nRésumé par utilisateur :");
        System.out.println(stats.resumeParUtilisateur());

        Map<Boolean, List<Tache>> partition = stats.partitionRetard();
        System.out.println("\nPartition retard :");
        System.out.println("  En retard : " + partition.get(true).size() + " tâche(s) -> " + partition.get(true));
        System.out.println("  À temps   : " + partition.get(false).size() + " tâche(s)");

        System.out.println("\nDélai moyen par priorité (en jours) :");
        stats.delaiMoyenParPriorite().forEach((prio, jours) ->
                System.out.printf(Locale.FRENCH, "  %-8s : %.1f jours%n", prio, jours));

        System.out.println("\nBonus — Recherche mot-clé \"urgent\" : " + stats.rechercher("urgent"));
        System.out.println("Bonus — Tri par titre (3 premières) : "
                + stats.trier(Comparator.comparing(Tache::getTitre)).stream().limit(3).toList());

        // =========================================================================
        // 3. Rechercher une tâche inexistante et intercepter proprement l'exception
        // =========================================================================
        System.out.println("\n==========================================");
        System.out.println("  TESTS DES EXCEPTIONS MÉTIER");
        System.out.println("==========================================");
        try {
            tacheRepo.findById(99L).orElseThrow(() -> new TacheIntrouvableException(99L));
        } catch (TacheIntrouvableException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        // =========================================================================
        // 4. Tenter des transitions interdites et afficher les messages d'erreur
        // =========================================================================
        try {
            t2.changerStatut(Statut.TERMINEE); // A_FAIRE -> TERMINEE interdit
        } catch (TransitionInvalideException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        try {
            t1.changerStatut(Statut.A_FAIRE); // TERMINEE -> A_FAIRE interdit
        } catch (TransitionInvalideException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    private static Tache creerTache(Long id, String titre, String description, Priorite priorite,
                                    LocalDate echeance, Utilisateur assigne, Statut statutCible,
                                    String... etiquettes) {
        Tache t = new Tache(id, titre, description, priorite, echeance);
        t.assigner(assigne);
        for (String etiquette : etiquettes) {
            t.ajouterEtiquette(etiquette);
        }
        // Respecte les règles de transition (A_FAIRE -> EN_COURS -> EN_REVUE -> TERMINEE)
        if (statutCible == Statut.EN_COURS) {
            t.changerStatut(Statut.EN_COURS);
        } else if (statutCible == Statut.EN_REVUE) {
            t.changerStatut(Statut.EN_COURS);
            t.changerStatut(Statut.EN_REVUE);
        } else if (statutCible == Statut.TERMINEE) {
            t.changerStatut(Statut.EN_COURS);
            t.changerStatut(Statut.EN_REVUE);
            t.changerStatut(Statut.TERMINEE);
        }
        return t;
    }
}
