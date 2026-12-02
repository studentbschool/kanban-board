# KanbanBoard — Sprint 1 : la persistance

Application Kanban en Java 17 et Spring Boot 4. Le socle du TP 1 (modèle, exceptions, statistiques) est désormais enregistré dans une base H2 avec Spring Data JPA (TP 2).

## Membres de l'équipe

- Ivan Besevic

## Lancer l'application

Ouvrir dans IntelliJ le dossier qui contient `pom.xml`, charger le projet Maven, puis lancer `KanbanApplication` (▶). Ou, si Maven est installé :

```bash
mvn spring-boot:run
```

Le scénario `DemoKanban` s'affiche dans la console. Au premier lancement, il crée les données ; aux suivants, il les retrouve (« Au démarrage : 3 tâche(s) enregistrée(s) »). Pour repartir d'une base neuve : arrêter l'application et supprimer le dossier `data/`.

## Ouvrir la console H2

Pendant que l'application tourne : <http://localhost:8080/h2-console>

| Champ | Valeur |
|---|---|
| JDBC URL | `jdbc:h2:file:./data/kanban` |
| User Name | `sa` |
| Password | *(vide)* |

## Structure du projet

```text
src/main/java/fr/codingfactory/kanban/
├── KanbanApplication.java
├── config/       DemoKanban (scénario de démonstration)
├── model/        Tache, Utilisateur, Projet, Commentaire (entités), Statut, Priorite
├── repository/   TacheRepository, UtilisateurRepository, ProjetRepository, CommentaireRepository
├── service/      TacheService, UtilisateurService, ProjetService, CommentaireService, Statistiques
└── exception/    KanbanException et ses sous-classes
```

## Schéma des tables

| Table | Colonnes |
|---|---|
| `utilisateur` | `id` (PK), `nom`, `email` (unique) |
| `projet` | `id` (PK), `nom` |
| `tache` | `id` (PK), `titre`, `description`, `statut`, `priorite`, `echeance`, `assigne_id` (FK utilisateur), `projet_id` (FK projet) |
| `tache_etiquettes` | `tache_id` (FK tache), `etiquette` |
| `commentaire` | `id` (PK), `texte`, `date`, `auteur_id` (FK utilisateur), `tache_id` (FK tache) |

Supprimer un projet supprime ses tâches ; supprimer une tâche supprime ses commentaires.

## TP 2 — Questions sur la recherche

### Pourquoi `left join` et pas `join` ?

Un `join` ne garde que les tâches qui ont une correspondance. Avec `join t.assigne a`, les tâches non assignées (comme « Écrire le README ») disparaîtraient de tous les résultats, même sans filtre sur l'utilisateur. Même raison pour les étiquettes.

### Pourquoi `distinct` ?

La jointure produit une ligne par étiquette : sans `distinct`, une tâche à deux étiquettes pourrait apparaître deux fois.

---

## TP 1 — Réponses aux questions (Q1 à Q5)

> Ces réponses portent sur le code du TP 1 : depuis le TP 2, `Utilisateur` est une entité et le repository en mémoire est remplacé par Spring Data JPA.

### Q1. Pourquoi un `record` pour `Utilisateur` mais pas pour `Tache` ?

Un `record` Java est **immuable** : tous ses champs sont `final` et ne peuvent plus être modifiés après la construction.

- **`Utilisateur`** est une entité dont les attributs (`id`, `nom`, `email`) ne changent pas au cours du cycle de vie dans notre modèle : un `record` évite le code répétitif (constructeur, accesseurs, `equals`, `hashCode`, `toString`) tout en garantissant l'immuabilité.
- **`Tache`** est au contraire **mutable** par nature : son statut évolue (`A_FAIRE` -> `EN_COURS` -> `EN_REVUE` -> `TERMINEE`), on peut lui assigner un autre utilisateur, modifier sa priorité ou son échéance, et lui ajouter des étiquettes. Une classe classique est donc nécessaire.

---

### Q2. Que se passerait-il dans un `HashSet<Tache>` si `equals` utilisait aussi le statut, et qu'on changeait le statut d'une tâche après l'avoir ajoutée ?

Si `equals` (et donc `hashCode`, pour respecter le contrat) dépendait de `statut` :

1. Lors de `set.add(t)`, le `HashSet` calcule `t.hashCode()` (avec `statut = A_FAIRE`) et range `t` dans le seau (*bucket*) correspondant.
2. Si l'on appelle ensuite `t.changerStatut(Statut.EN_COURS)`, le `hashCode()` de `t` **change**, mais l'objet reste physiquement dans l'ancien seau du `HashSet`.
3. Conséquences :
   - `set.contains(t)` renvoie **`false`** alors que `t` est bien dans le set (le `HashSet` cherche dans le nouveau seau !).
   - `set.remove(t)` échoue (renvoie **`false`**) : l'objet devient impossible à supprimer.
   - `set.add(t)` ajoute un **doublon** de la même tâche dans le nouveau seau.

C'est pourquoi `equals` et `hashCode` doivent s'appuyer uniquement sur des attributs **immuables**, ici l'identifiant `final Long id`.

---

### Q3. Pourquoi `getTaches()` ne renvoie-t-il pas directement la liste interne ?

Si `getTaches()` renvoyait directement la référence `this.taches`, n'importe quel appelant pourrait écrire :

```java
projet.getTaches().clear();
projet.getTaches().add(tacheEnDoublon);
projet.getTaches().add(null);
```

Cela **briserait l'encapsulation** et contournerait toutes les règles métier garanties par `Projet` (refus de `null`, interdiction d'ajouter deux fois la même tâche). En renvoyant une vue/copie non modifiable (`List.copyOf(taches)` ou `Collections.unmodifiableList(taches)`), toute modification directe lève une `UnsupportedOperationException` et oblige à passer par `ajouterTache` et `retirerTache`.

---

### Q4. Pourquoi la borne `T extends Identifiable<ID>` est-elle nécessaire dans `InMemoryRepository` ?

Dans `InMemoryRepository`, la méthode `save(T entite)` doit ranger l'entité dans la `Map<ID, T>` en utilisant son identifiant comme clé :

```java
stockage.put(entite.getId(), entite);
```

Sans la borne `T extends Identifiable<ID>`, le compilateur ne sait rien sur `T` (hormis que c'est un `Object`) et refuserait l'appel `entite.getId()` à la compilation. La borne garantit que tout type stocké dans le repository possède bien une méthode `ID getId()`.

---

### Q5. Pourquoi `Predicate<? super T>` plutôt que `Predicate<T>` ? Donner un exemple d'appel qui ne compilerait pas sans le joker.

C'est l'application de la règle **PECS** (*Producer Extends, Consumer Super*) : le prédicat **consomme** des éléments de type `T` pour les tester. Un prédicat capable de tester n'importe quel **super-type** de `T` (par exemple `Identifiable<Long>` ou `Object`) est forcément capable de tester un `T`.

**Exemple qui ne compilerait pas avec `Predicate<T>` :**

```java
// Prédicat générique valable pour n'importe quel Identifiable<Long>
Predicate<Identifiable<Long>> idPair = e -> e.getId() % 2 == 0;

Repository<Tache, Long> tacheRepo = new InMemoryRepository<>();

// Compile grâce à Predicate<? super T> (Identifiable<Long> est un super-type de Tache)
// Ne compilerait PAS si la signature était findAll(Predicate<T> filtre)
List<Tache> tachesPaires = tacheRepo.findAll(idPair);
```

Sans `? super T`, `Predicate<Identifiable<Long>>` serait refusé là où `Predicate<Tache>` est attendu, car les génériques en Java sont **invariants**.
