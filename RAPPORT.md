# Projet JEE / JPA – Boutique de DVD

**DIC2 – Génie Informatique et Télécommunications – EPT 2026/2027**
**Enseignant : Dr Samba SIDIBE**

## Organisation du dépôt

| Dossier / fichier | Contenu |
|---|---|
| `01_schema.sql`, `02_data.sql` | sauvegarde de la base fournie (structure puis données) |
| `TestJpa/` | Partie I : projet JPA standalone (EclipseLink) avec les entités générées et `ListActeur` |
| `GestionBoutiques/` | Partie II : nouveau projet Spring Boot avec le nouveau modèle |
| `schema/` | Partie II-4 : schéma de la nouvelle base en PNG et PDF |

Environnement utilisé : MySQL 9.5, Java 25, IntelliJ IDEA 2025.3, EclipseLink 5.0.2 (partie I), Spring Boot 4.2 / Hibernate (partie II).

---

# Partie I

## I-1) Restauration de la base de données du client

La sauvegarde est composée de deux scripts SQL qu'il faut exécuter dans cet ordre :

1. `01_schema.sql` : crée les trois schémas (`client`, `boutique`, `stock`), les tables, les clés étrangères, les vues et les triggers ;
2. `02_data.sql` : insère les données dans les tables.

L'ordre est important : si on lance d'abord les données, les `INSERT` échouent car les tables n'existent pas encore.

Commandes exécutées dans le terminal (l'utilisateur `root` n'a pas de mot de passe sur notre machine, on appuie donc sur Entrée quand il est demandé) :

```bash
mysql -u root -p < 01_schema.sql
mysql -u root -p < 02_data.sql
```

Remarque : cette commande se tape dans le terminal et non dans le client `mysql>`. Dans le client MySQL, l'équivalent est `source chemin/01_schema.sql`.

**Vérification :**

```sql
show databases;                        -- client, boutique et stock apparaissent
select count(*) from stock.film;       -- 1000
select count(*) from stock.actor;      -- 200
select count(*) from client.customer;  -- 599
select count(*) from boutique.rental;  -- 16044
```

| Schéma | Table | Nombre de lignes |
|---|---|---|
| stock | film | 1000 |
| stock | film_text | 1000 |
| stock | actor | 200 |
| stock | inventory | 4581 |
| client | customer | 599 |
| client | address | 603 |
| boutique | store | 2 |
| boutique | staff | 2 |
| boutique | rental | 16044 |
| boutique | payment | 16044 |

Les 7 vues (`customer_list`, `film_list`, `nicer_but_slower_film_list`, `staff_list`, `sales_by_store`, `sales_by_film_category`, `actor_info`) et les 6 triggers ont aussi été restaurés. La base est donc complètement récupérée.

## I-2) Insertion d'un nouveau film dans `stock.film`

```sql
INSERT INTO stock.film (title, description, release_year, language_id, length, rating)
VALUES ('FADEL''S FANTASTIC DREAM', 'Le reve fantastique de Fadel', 2026, 5, 110, 'PG-13');
```

Explications :
- `film_id` n'est pas donné car il est en `AUTO_INCREMENT` : MySQL lui attribue l'identifiant **1001** ;
- `title` et `language_id` sont obligatoires (`NOT NULL`). `language_id = 5` correspond au français dans la table `stock.language` (c'est une clé étrangère, il faut donc une valeur existante) ;
- `rental_rate`, `rental_duration`, `replacement_cost` et `last_update` prennent leur valeur par défaut (4.99, 3, 19.99 et la date courante) ;
- l'apostrophe du titre est doublée (`''`) pour ne pas fermer la chaîne de caractères.

Vérification :

```sql
select film_id, title from stock.film where film_id = 1001;
-- 1001 | FADEL'S FANTASTIC DREAM
```

## I-3) Pourquoi le nouveau film est présent dans `film_list` et `film_text` ?

On a inséré le film uniquement dans `stock.film`, pourtant il apparaît aussi dans `film_list` et dans `film_text` :

```sql
select * from stock.film_text where film_id = 1001;
-- 1001 | FADEL'S FANTASTIC DREAM | Le reve fantastique de Fadel
select FID, title, price from stock.film_list where FID = 1001;
-- 1001 | FADEL'S FANTASTIC DREAM | 4.99
```

Les deux raisons sont différentes.

**`film_list` est une vue.** Une vue est une requête `SELECT` enregistrée sous un nom. Elle ne stocke aucune donnée : à chaque fois qu'on l'interroge, MySQL exécute la requête sur les vraies tables. La vue `film_list` est définie dans `01_schema.sql` par une requête qui lit `stock.film` (avec des jointures vers `category` et `actor`) :

```sql
CREATE VIEW stock.film_list AS
SELECT film.film_id AS FID, film.title AS title, ..., film.rental_rate AS price, ...
FROM stock.film LEFT JOIN stock.film_category ... LEFT JOIN stock.actor ...
GROUP BY film.film_id, category.name;
```

Comme elle relit la table `film` à chaque appel, le nouveau film y apparaît automatiquement. Les `LEFT JOIN` font qu'il apparaît même s'il n'a pas encore de catégorie ni d'acteur.

**`film_text` est une vraie table, remplie par un trigger.** Un trigger est un code qui s'exécute automatiquement lors d'un événement sur une table. Le script contient le trigger `ins_film` :

```sql
CREATE TRIGGER stock.ins_film AFTER INSERT ON stock.film FOR EACH ROW BEGIN
    INSERT INTO stock.film_text (film_id, title, description)
        VALUES (new.film_id, new.title, new.description);
END;
```

Après chaque `INSERT` dans `film`, il copie l'identifiant, le titre et la description du nouveau film dans `film_text`. Il existe aussi `upd_film` (mise à jour) et `del_film` (suppression) qui gardent les deux tables synchronisées. Nous l'avons vérifié : en supprimant un film de test, il a aussi disparu de `film_text` grâce à `del_film`.

| | `film_list` | `film_text` |
|---|---|---|
| Nature | vue | table |
| Stocke des données ? | non | oui |
| Pourquoi le film y est | elle relit `film` à chaque appel | le trigger `ins_film` l'y a copié |

## I-4) Création du projet TestJpa

Le projet `TestJpa` est un projet Maven Java standalone (sans Spring) qui utilise EclipseLink comme implémentation JPA.

**Configuration :**
- `pom.xml` : dépendances `eclipselink`, `mysql-connector-j` et `lombok` ;
- `src/main/resources/META-INF/persistence.xml` : persistence unit `testJpaPU`, connexion à `jdbc:mysql://localhost:3306/` avec `root`.

Deux points de configuration importants :
- on **n'active pas** la génération des tables (`ddl-generation`) car la base existe déjà : JPA doit seulement la lire ;
- on n'indique pas de base dans l'URL car les tables sont réparties sur trois schémas ; chaque entité précise son schéma (`@Table(name = "actor", schema = "stock")`).

**Génération des entités :** on a connecté IntelliJ à MySQL (panneau *Database*, source *MySQL*, schémas `client`, `boutique` et `stock`), puis utilisé *New → JPA Entities from DB* sur le package `sn.edu.ept`.

**Problèmes rencontrés :**
1. La première connexion avait été créée avec le type « Amazon Aurora MySQL » : l'option *JPA Entities from DB* n'apparaissait pas. Il a fallu recréer la connexion en type MySQL.
2. L'outil a généré 4 classes vides avec seulement un commentaire `TODO` (`Address`, `Country`, `Language`, `Rental`) et a oublié plusieurs relations (`City → Country`, `Film → Language`, `Payment → Staff`, etc.). Nous les avons complétées à la main à partir du script `01_schema.sql`.
3. La colonne `film.release_year` est de type `YEAR` : le driver MySQL la renvoie par défaut comme une date, ce qui fait planter la lecture des films. On a ajouté `?yearIsDateType=false` à l'URL.
4. La colonne `address.location` (type `GEOMETRY`) n'est pas mappée car JPA n'a pas de type standard pour les données géographiques.
5. Avec EclipseLink sans Spring, il faut déclarer chaque entité dans `persistence.xml` avec une balise `<class>`.

Au final, 16 entités (plus 2 classes de clé composée `FilmActorId` et `FilmCategoryId`) ont été vérifiées en lisant chaque table :

| Entité | Lignes | Entité | Lignes |
|---|---|---|---|
| Actor | 200 | Inventory | 4581 |
| Address | 603 | Language | 6 |
| Category | 16 | Payment | 16044 |
| City | 600 | Rental | 16044 |
| Country | 109 | Staff | 2 |
| Customer | 599 | Store | 2 |
| Film | 1001 | FilmText | 1001 |
| FilmActor | 5462 | FilmCategory | 1000 |

## I-5) Programme ListActeur

```java
public class ListActeur {
    public static void main(String[] args) {
        // 1) connexion a la base avec la persistence unit
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("testJpaPU");
        EntityManager em = emf.createEntityManager();

        // 2) requete JPQL sur l'entite Actor
        List<Actor> acteurs = em.createQuery("select a from Actor a", Actor.class).getResultList();

        // 3) affichage
        for (Actor a : acteurs) {
            System.out.println(a.getFirstName() + " " + a.getLastName());
        }

        // 4) fermeture
        em.close();
        emf.close();
    }
}
```

La requête est écrite en JPQL : on interroge la classe `Actor` et non la table `stock.actor`. EclipseLink la traduit en `SELECT actor_id, first_name, last_name, last_update FROM stock.actor`. Le programme affiche les 200 acteurs, par exemple :

```
PENELOPE GUINESS
NICK WAHLBERG
ED CHASE
...
```

---

# Partie II

## II-1) Limites du modèle existant

Le modèle actuel a été conçu pour une boutique avec deux magasins. Si le propriétaire veut ouvrir d'autres boutiques avec le même SGBD, plusieurs problèmes apparaissent.

**1. Des types de clés trop petits.** `store_id` et `staff_id` sont des `TINYINT UNSIGNED`, ce qui limite à 255 boutiques et 255 employés au total. `payment_id` est un `SMALLINT UNSIGNED` (maximum 65 535), alors qu'on a déjà plus de 16 000 paiements avec seulement deux boutiques. Avec plus de boutiques, cette limite sera vite atteinte et on ne pourra plus enregistrer de paiements.

**2. Un client est rattaché à une seule boutique.** Dans `customer`, chaque client a un `store_id`. Pourtant, dans les données, les 599 clients ont tous déjà loué des films dans l'autre boutique. Le modèle ne correspond donc pas à la réalité. Avec plusieurs boutiques, un client devrait être reconnu dans tout le réseau.

**3. Un employé est rattaché à une seule boutique.** Un employé ne peut travailler que dans une boutique, et chaque boutique n'a qu'un seul gérant (`manager_staff_id` est unique). Il n'y a pas non plus de notion de rôle (gérant, vendeur, administrateur), nécessaire pour gérer les droits dans une application Spring Boot / Angular.

**4. Les prix sont les mêmes partout.** `rental_rate` et `rental_duration` sont dans la table `film`, donc toutes les boutiques ont les mêmes prix. On ne peut pas faire de promotion dans une seule boutique ni adapter les prix à la ville ou au pays.

**5. Un découpage en schémas peu utile.** Les tables sont réparties sur trois schémas, mais ils dépendent fortement les uns des autres à cause des clés étrangères (par exemple `rental` référence `client.customer` et `stock.inventory`). On ne peut donc pas les gérer séparément. Ce découpage complique surtout le mapping JPA, comme on l'a vu en partie I.

**6. De la logique cachée dans la base.** Une partie du fonctionnement est gérée par MySQL avec des triggers (copie de `film` vers `film_text`) et des vues. Cette logique est invisible pour l'application Java, donc difficile à maintenir et à tester. La table `film_text` est en plus une duplication des données de `film`.

**7. Une sécurité insuffisante.** Les mots de passe des employés sont stockés en SHA-1 sans sel (par exemple `8cb2237d…` correspond à `12345`), un algorithme qui n'est plus considéré comme sûr. Il faudrait utiliser BCrypt.

**Conclusion :** le modèle existant fonctionne pour deux boutiques mais n'est pas adapté à la gestion de plusieurs boutiques. Il faut proposer un nouveau modèle plus souple.

## II-2) Solution proposée : projet Spring Boot `GestionBoutiques`

Nous avons créé un nouveau projet Spring Boot (Spring Data JPA, MySQL, Lombok) et un nouveau modèle dans une base séparée `gestion_boutiques`, pour ne pas toucher à l'ancienne base.

**Correspondance entre les limites et les choix du nouveau modèle :**

| Limite (II-1) | Solution dans le nouveau modèle |
|---|---|
| Types de clés trop petits | tous les identifiants sont des `Long` (`BIGINT`), via une classe mère `BaseEntity` |
| Client lié à une boutique | `Client` appartient au réseau ; `boutiqueInscription` est seulement facultative |
| Employé lié à une boutique, un seul gérant | entité `Affectation` (employé, boutique, rôle, date de début, date de fin) et énumération `Role` |
| Prix identiques partout | entité `TarifFilm` : un prix et une durée de location par couple (boutique, film) |
| Boutique de la location difficile à retrouver | `Location` et `Paiement` contiennent directement la boutique |
| Montant limité à 999.99, sans devise | `DECIMAL(10,2)` et une colonne `devise` |
| Triggers, vues, `film_text` | supprimés : la logique sera dans les services Spring |
| `ENUM` / `SET` MySQL | énumérations Java (`Classification`, `Bonus`), `Bonus` dans une table `film_bonus` |
| 3 schémas liés entre eux | un seul schéma cohérent |
| SHA-1 | mots de passe hachés en BCrypt (colonne de 60 caractères) |

**Entités :**

| Entité | Rôle |
|---|---|
| `BaseEntity` | classe mère (`@MappedSuperclass`) : `id` en `Long`, `dateCreation` et `dateModification` remplies par `@PrePersist` / `@PreUpdate` |
| `Pays`, `Ville` | localisation |
| `Adresse` | classe intégrée (`@Embeddable`) utilisée par `Boutique`, `Employe` et `Client` |
| `Boutique` | une boutique du réseau, avec sa devise |
| `Employe` | employé avec login unique et mot de passe BCrypt |
| `Affectation` | lien employé ↔ boutique avec un rôle et une période |
| `Client` | client du réseau |
| `Langue`, `Categorie`, `Acteur` | catalogue |
| `Film` | film, avec `@ManyToMany` vers `Acteur` et `Categorie`, `@ElementCollection` pour les bonus |
| `TarifFilm` | prix d'un film dans une boutique (contrainte unique boutique + film) |
| `Exemplaire` | DVD physique d'une boutique (ancien `inventory`), avec un état |
| `Location` | location d'un exemplaire par un client, dans une boutique, par un employé |
| `Paiement` | paiement avec montant, devise et mode (espèces, carte, mobile money) |

Chaque entité a un repository Spring Data (`JpaRepository<Entite, Long>`).

## II-3) Génération automatique des schémas

Dans `application.yaml` :

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/gestion_boutiques?createDatabaseIfNotExist=true
    username: root
    password:
  jpa:
    hibernate:
      ddl-auto: create
```

`createDatabaseIfNotExist=true` crée la base si elle n'existe pas, et `ddl-auto: create` demande à Hibernate de créer les tables à partir des entités à chaque démarrage. Au lancement, Hibernate a généré **17 tables** :

`acteur`, `affectation`, `boutique`, `categorie`, `client`, `employe`, `exemplaire`, `film`, `film_acteur`, `film_bonus`, `film_categorie`, `langue`, `location`, `paiement`, `pays`, `tarif_film`, `ville`.

Les tables `film_acteur` et `film_categorie` viennent des `@ManyToMany`, et `film_bonus` vient de l'`@ElementCollection`.

Pour vérifier que le modèle répond bien aux limites, la classe `DonneesTest` insère un petit jeu de données au démarrage :

```
>>> Donnees de test inserees : 2 boutiques, 2 locations, 2 paiements
```

```sql
select b.nom, t.prix_location, t.duree_location from tarif_film t join boutique b on b.id = t.boutique_id;
-- DVD Plus Dakar | 1500.00 | 3
-- DVD Plus Thies | 1000.00 | 5      -> meme film, prix different selon la boutique

select e.prenom, b.nom, a.role from affectation a join employe e on e.id = a.employe_id join boutique b on b.id = a.boutique_id;
-- Fatou | DVD Plus Dakar | GERANT
-- Fatou | DVD Plus Thies | VENDEUR  -> un employe dans deux boutiques avec deux roles
```

Le client Moussa loue un DVD dans chacune des deux boutiques, ce qui était impossible à représenter proprement dans l'ancien modèle. Le mot de passe de l'employé est bien stocké en BCrypt (`$2a$10$…`).

## II-4) Affichage et export du schéma

MySQL Workbench n'étant pas installé sur notre machine, nous avons utilisé un autre outil : **Graphviz**. Le script `schema/generer_schema.py` lit les tables, les colonnes et les clés étrangères dans `information_schema` (comme le fait le *Reverse Engineering* de Workbench), puis Graphviz dessine le diagramme :

```bash
python3 schema/generer_schema.py gestion_boutiques schema.dot
dot -Tpng -Gdpi=130 schema.dot -o schema/schema_gestion_boutiques.png
dot -Tpdf schema.dot -o schema/schema_gestion_boutiques.pdf
```

Sur le diagramme, la clé indique la clé primaire, la flèche `→` une clé étrangère, et le lien part de la clé étrangère (côté « plusieurs ») vers l'`id` de la table référencée.

![Schéma de la base gestion_boutiques](schema/schema_gestion_boutiques.png)

Fichiers : `schema/schema_gestion_boutiques.png` et `schema/schema_gestion_boutiques.pdf`.

---

# Conclusion

Dans la partie I, nous avons restauré la base de la boutique à partir de la sauvegarde, observé le rôle des vues et des triggers, puis généré les entités JPA à partir de la base existante (reverse engineering). Cette étape a montré que l'outil de génération n'est pas parfait sur une base répartie sur plusieurs schémas : il a fallu compléter des classes et des relations à la main.

Dans la partie II, nous avons analysé les limites de l'ancien modèle pour une gestion multi-boutiques et proposé un nouveau modèle, créé « from scratch » avec Spring Boot. Cette fois, ce sont les entités Java qui génèrent la base (forward engineering). Le nouveau modèle permet d'avoir des clients et des employés communs à plusieurs boutiques, des prix propres à chaque boutique, des identifiants sans limite pratique et des mots de passe sécurisés. Il pourra servir de base à l'application Spring Boot / Angular demandée par le propriétaire.
