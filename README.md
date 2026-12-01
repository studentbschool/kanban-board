# TP 1 — Le socle du Kanban (`KanbanBoard`)

Socle Java moderne (JDK 17+) pour l'application **KanbanBoard** : modèle métier, repository générique en mémoire, exceptions métier et statistiques avec les streams.

## Membres de l'équipe

- Ivan Besevic

## Structure du projet

```text
TP1/
├── .gitignore
├── README.md
└── src/
    └── fr/codingfactory/kanban/
        ├── App.java
        ├── model/
        │   ├── Statut.java
        │   ├── Priorite.java
        │   ├── Utilisateur.java
        │   ├── Tache.java
        │   └── Projet.java
        ├── repository/
        │   ├── Identifiable.java
        │   ├── Repository.java
        │   └── InMemoryRepository.java
        ├── exception/
        │   ├── KanbanException.java
        │   ├── TacheIntrouvableException.java
        │   ├── UtilisateurIntrouvableException.java
        │   └── TransitionInvalideException.java
        └── service/
            └── Statistiques.java
```

## Compilation et exécution

Depuis le dossier `TP1` :

```bash
javac -d out $(find src -name "*.java")
java -cp out fr.codingfactory.kanban.App
```

---

## Réponses aux questions (Q1 à Q5)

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
