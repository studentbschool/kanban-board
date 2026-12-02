package fr.codingfactory.kanban.service;

import fr.codingfactory.kanban.model.Priorite;
import fr.codingfactory.kanban.model.Statut;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.model.Utilisateur;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Statistiques {
    private final List<Tache> taches;

    public Statistiques(Collection<Tache> taches) {
        if (taches == null) {
            throw new IllegalArgumentException("La collection de tâches ne peut pas être null.");
        }
        this.taches = List.copyOf(taches);
    }

    public Map<Statut, Long> nombreParStatut() {
        Map<Statut, Long> comptes = taches.stream()
                .collect(Collectors.groupingBy(Tache::getStatut, Collectors.counting()));
        return Arrays.stream(Statut.values())
                .collect(Collectors.toMap(
                        Function.identity(),
                        statut -> comptes.getOrDefault(statut, 0L),
                        Long::sum,
                        () -> new EnumMap<>(Statut.class)
                ));
    }

    public List<Tache> enRetard() {
        return taches.stream()
                .filter(Tache::estEnRetard)
                .sorted(Comparator.comparing(Tache::getEcheance))
                .toList();
    }

    public Map<Utilisateur, Long> chargeParUtilisateur() {
        return taches.stream()
                .filter(t -> t.getStatut() != Statut.TERMINEE)
                .filter(t -> t.getAssigne() != null)
                .collect(Collectors.groupingBy(Tache::getAssigne, Collectors.counting()));
    }

    public List<Tache> plusPrioritaires(int n) {
        if (n <= 0) {
            return List.of();
        }
        return taches.stream()
                .filter(t -> t.getStatut() != Statut.TERMINEE)
                .sorted()
                .limit(n)
                .toList();
    }

    public double tauxAvancement() {
        if (taches.isEmpty()) {
            return 0.0;
        }
        long terminees = taches.stream()
                .filter(t -> t.getStatut() == Statut.TERMINEE)
                .count();
        return (terminees * 100.0) / taches.size();
    }

    public Set<String> toutesLesEtiquettes() {
        Set<String> etiquettes = taches.stream()
                .flatMap(t -> t.getEtiquettes().stream())
                .collect(Collectors.toCollection(TreeSet::new));
        return Collections.unmodifiableSet(etiquettes);
    }

    public Optional<Tache> prochaineEcheance() {
        LocalDate aujourdHui = LocalDate.now();
        return taches.stream()
                .filter(t -> t.getStatut() != Statut.TERMINEE)
                .filter(t -> t.getEcheance() != null)
                .filter(t -> !t.getEcheance().isBefore(aujourdHui))
                .min(Comparator.comparing(Tache::getEcheance));
    }

    public String resumeParUtilisateur() {
        return taches.stream()
                .filter(t -> t.getAssigne() != null)
                .collect(Collectors.groupingBy(
                        t -> t.getAssigne().getNom(),
                        TreeMap::new,
                        Collectors.mapping(Tache::getTitre, Collectors.joining(", "))
                ))
                .entrySet().stream()
                .map(entry -> entry.getKey() + " : " + entry.getValue())
                .collect(Collectors.joining("\n"));
    }

    // --- Pour aller plus loin ---

    public Map<Boolean, List<Tache>> partitionRetard() {
        return taches.stream()
                .collect(Collectors.partitioningBy(
                        Tache::estEnRetard,
                        Collectors.toUnmodifiableList()
                ));
    }

    public Map<Priorite, Double> delaiMoyenParPriorite() {
        LocalDate aujourdHui = LocalDate.now();
        return taches.stream()
                .filter(t -> t.getEcheance() != null)
                .collect(Collectors.groupingBy(
                        Tache::getPriorite,
                        () -> new EnumMap<>(Priorite.class),
                        Collectors.averagingLong(t -> ChronoUnit.DAYS.between(aujourdHui, t.getEcheance()))
                ));
    }

    // --- Bonus ---

    public List<Tache> trier(Comparator<? super Tache> critere) {
        if (critere == null) {
            throw new IllegalArgumentException("Le comparateur ne peut pas être null.");
        }
        return taches.stream()
                .sorted(critere)
                .toList();
    }

    public List<Tache> rechercher(String motCle) {
        if (motCle == null || motCle.isBlank()) {
            return List.of();
        }
        String recherche = motCle.trim().toLowerCase();
        return taches.stream()
                .filter(t -> t.getTitre().toLowerCase().contains(recherche)
                        || t.getEtiquettes().stream().anyMatch(e -> e.toLowerCase().contains(recherche)))
                .toList();
    }
}
