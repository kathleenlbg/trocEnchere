-- Script d'insertion dans la base de données ENCHERES_DB
-- Version SANS variables (@...) : fonctionne même si l'outil exécute
-- les instructions une par une (DBeaver en mode script, Option + X).
-- Même contenu que insert_bd_trocencheres.sql.

-- 0. On vide d'abord les tables (la table ROLES n'est pas touchée)
DELETE FROM ENCHERES;
DELETE FROM ARTICLES_A_VENDRE;
DELETE FROM UTILISATEURS;
DELETE FROM CATEGORIES;
DELETE FROM ADRESSES;

-- 1. Adresses des campus ENI
INSERT INTO ADRESSES (rue, code_postal, ville, adresse_eni) VALUES ('2B RUE BENJAMIN FRANKLIN', '44800', 'SAINT HERBLAIN', 1);
INSERT INTO ADRESSES (rue, code_postal, ville, adresse_eni) VALUES ('3 RUE MICKAËL FARADAY', '44800', 'SAINT HERBLAIN', 1);
INSERT INTO ADRESSES (rue, code_postal, ville, adresse_eni) VALUES ('8 RUE LÉO LAGRANGE', '35131', 'CHARTRES DE BRETAGNE', 1);
INSERT INTO ADRESSES (rue, code_postal, ville, adresse_eni) VALUES ('2 RUE GEORGES PERROS', '29000', 'QUIMPER', 1);
INSERT INTO ADRESSES (rue, code_postal, ville, adresse_eni) VALUES ('19 AVENUE LÉO LAGRANGE', '79000', 'NIORT', 1);

-- 2. Catégories
INSERT INTO CATEGORIES (libelle) VALUES ('Ameublement');
INSERT INTO CATEGORIES (libelle) VALUES ('Informatique');
INSERT INTO CATEGORIES (libelle) VALUES ('Sport & Loisir');
INSERT INTO CATEGORIES (libelle) VALUES ('Vêtement');

-- 3. Utilisateurs de test (mot de passe de tous : Pa$$w0rd, chiffré avec {bcrypt})
INSERT INTO UTILISATEURS (pseudo, nom, prenom, email, mot_de_passe, administrateur, no_adresse)
VALUES ('coach_admin', 'COACH', 'Eni', 'coach@campus-eni.fr',
        '{bcrypt}$2a$10$tKtwPcqKLa6Hw8nnGr96LeN.hxzhjXGzQe1DuN6hjlnRGJgiTqcMu', 1,
        (SELECT no_adresse FROM ADRESSES WHERE rue = '2B RUE BENJAMIN FRANKLIN'));

INSERT INTO UTILISATEURS (pseudo, nom, prenom, email, mot_de_passe, administrateur, no_adresse)
VALUES ('coach_toto', 'Toto', 'Eni', 'toto@campus-eni.fr',
        '{bcrypt}$2a$10$tKtwPcqKLa6Hw8nnGr96LeN.hxzhjXGzQe1DuN6hjlnRGJgiTqcMu', 0,
        (SELECT no_adresse FROM ADRESSES WHERE rue LIKE '3 RUE MICK%'));

INSERT INTO UTILISATEURS (pseudo, nom, prenom, email, mot_de_passe, no_adresse)
VALUES ('coach_titi', 'Titi', 'Eni', 'titi@campus-eni.fr',
        '{bcrypt}$2a$10$tKtwPcqKLa6Hw8nnGr96LeN.hxzhjXGzQe1DuN6hjlnRGJgiTqcMu',
        (SELECT no_adresse FROM ADRESSES WHERE ville = 'CHARTRES DE BRETAGNE'));

INSERT INTO UTILISATEURS (pseudo, nom, prenom, email, mot_de_passe, administrateur, no_adresse)
VALUES ('coach_tata', 'Tata', 'Eni', 'tata@campus-eni.fr',
        '{bcrypt}$2a$10$tKtwPcqKLa6Hw8nnGr96LeN.hxzhjXGzQe1DuN6hjlnRGJgiTqcMu', 0,
        (SELECT no_adresse FROM ADRESSES WHERE rue LIKE '3 RUE MICK%'));

-- 4. Quatre articles de test sans enchère
le de cours', DATEADD(DAY, 1, GETDATE()), DATEADD(DAY, 15, GETDATE()), 1, 'coach_toto',
        (SELECT no_categorie FROM CATEGORIES WHERE libelle = 'Informatique'),
        (SELECT no_adresse FROM ADRESSES WHERE rue LIKE '3 RUE MICK%'));

INSERT INTO ARTICLES_A_VENDRE (nom_article, description, date_debut_encheres, date_fin_encheres, statut_enchere, prix_initial, id_utilisateur, no_categorie, no_adresse_retrait)
VALUES ('Disque Dur', 'Disque dur externe', DATEADD(DAY, -1, GETDATE()), DATEADD(DAY, 20, GETDATE()), 1, 1, 'coach_toto',
        (SELECT no_categorie FROM CATEGORIES WHERE libelle = 'Informatique'),
        (SELECT no_adresse FROM ADRESSES WHERE rue LIKE '3 RUE MICK%'));

INSERT INTO ARTICLES_A_VENDRE (nom_article, description, date_debut_encheres, date_fin_encheres, prix_initial, id_utilisateur, no_categorie, no_adresse_retrait)
VALUES ('PC Gamer pour travailler', 'Un PC de Gamer avec une RAM de 36Go', DATEADD(DAY, 1, GETDATE()), DATEADD(DAY, 15, GETDATE()), 2, 'coach_toto',
        (SELECT no_categorie FROM CATEGORIES WHERE libelle = 'Informatique'),
        (SELECT no_adresse FROM ADRESSES WHERE rue = '2B RUE BENJAMIN FRANKLIN'));

INSERT INTO ARTICLES_A_VENDRE (nom_article, description, date_debut_encheres, date_fin_encheres, statut_enchere, prix_initial, id_utilisateur, no_categorie, no_adresse_retrait)
VALUES ('Baskets blanches (femme)', 'Chaussures pour le sport ou tous les jours', DATEADD(DAY, -1, GETDATE()), DATEADD(DAY, 10, GETDATE()), 1, 1, 'coach_titi',
        (SELECT no_categorie FROM CATEGORIES WHERE libelle LIKE 'V%'),
        (SELECT no_adresse FROM ADRESSES WHERE ville = 'CHARTRES DE BRETAGNE'));

-- 5. Deux enchères sur les baskets
INSERT INTO ENCHERES (id_utilisateur, no_article, date_enchere, montant_enchere)
VALUES ('coach_titi', (SELECT no_article FROM ARTICLES_A_VENDRE WHERE nom_article = 'Baskets blanches (femme)'), DATEADD(DAY, -2, GETDATE()), 2);
UPDATE UTILISATEURS SET credit = credit - 2 WHERE pseudo = 'coach_titi';

INSERT INTO ENCHERES (id_utilisateur, no_article, date_enchere, montant_enchere)
VALUES ('coach_tata', (SELECT no_article FROM ARTICLES_A_VENDRE WHERE nom_article = 'Baskets blanches (femme)'), DATEADD(DAY, -1, GETDATE()), 3);
UPDATE UTILISATEURS SET credit = credit - 3 WHERE pseudo = 'coach_tata';

UPDATE ARTICLES_A_VENDRE SET prix_vente = 3 WHERE nom_article = 'Baskets blanches (femme)';

-- 6. Un article avec enchère clôturée + une enchère faite
INSERT INTO ARTICLES_A_VENDRE (nom_article, description, date_debut_encheres, date_fin_encheres, statut_enchere, prix_initial, prix_vente, id_utilisateur, no_categorie, no_adresse_retrait)
VALUES ('Chaise', 'Chaise de bureau', DATEADD(DAY, -3, GETDATE()), DATEADD(DAY, -1, GETDATE()), 2, 1, 2, 'coach_toto',
        (SELECT no_categorie FROM CATEGORIES WHERE libelle = 'Ameublement'),
        (SELECT no_adresse FROM ADRESSES WHERE rue = '2B RUE BENJAMIN FRANKLIN'));

INSERT INTO ENCHERES (id_utilisateur, no_article, date_enchere, montant_enchere)
VALUES ('coach_titi', (SELECT no_article FROM ARTICLES_A_VENDRE WHERE nom_article = 'Chaise'), DATEADD(DAY, -2, GETDATE()), 2);
UPDATE UTILISATEURS SET credit = credit - 2 WHERE pseudo = 'coach_titi';
UPDATE UTILISATEURS SET credit = credit + 2 WHERE pseudo = 'coach_toto';

-- 7. Un article avec enchère annulée
INSERT INTO ARTICLES_A_VENDRE (nom_article, description, date_debut_encheres, date_fin_encheres, statut_enchere, prix_initial, id_utilisateur, no_categorie, no_adresse_retrait)
VALUES ('Bureau', 'Bureau d''ordinateur', DATEADD(DAY, 2, GETDATE()), DATEADD(DAY, 16, GETDATE()), 100, 1, 'coach_titi',
        (SELECT no_categorie FROM CATEGORIES WHERE libelle = 'Ameublement'),
        (SELECT no_adresse FROM ADRESSES WHERE rue = '2B RUE BENJAMIN FRANKLIN'));