# Projet JEE / JPA – Boutique de DVD

**Mohamed El Fadel BADJI** – DIC2 Génie Informatique et Télécommunications – EPT 2026/2027
Enseignant : Dr Samba SIDIBE

## 📄 Rapport : [Rapport_Projet_JPA_Mohamed_El_Fadel_Badji.pdf](Rapport_Projet_JPA_Mohamed_El_Fadel_Badji.pdf)

## Contenu du dépôt

| Dossier / fichier | Contenu |
|---|---|
| `Rapport_Projet_JPA_Mohamed_El_Fadel_Badji.pdf` | rapport du projet |
| `01_schema.sql`, `02_data.sql` | sauvegarde de la base fournie (structure puis données) |
| `TestJpa/` | Partie I : projet JPA standalone (EclipseLink), entités générées depuis la base et programme `ListActeur` |
| `GestionBoutiques/` | Partie II : projet Spring Boot avec le nouveau modèle multi-boutiques |
| `schema/` | Partie II-4 : schéma de la nouvelle base (PNG et PDF) |
| `rapport/` | source HTML du rapport |

## Lancer les projets

**Restaurer la base (Partie I)**
```bash
mysql -u root -p < 01_schema.sql
mysql -u root -p < 02_data.sql
```

**TestJpa** : ouvrir le dossier dans IntelliJ, puis lancer `sn.edu.ept.ListActeur`.

**GestionBoutiques** : ouvrir le dossier dans IntelliJ, puis lancer `GestionBoutiquesApplication` (la base `gestion_boutiques` et ses tables sont créées automatiquement).

![Schéma de la base gestion_boutiques](schema/schema_gestion_boutiques.png)
