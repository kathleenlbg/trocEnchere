package fr.eni.projet.trocencherenew.dal;

import fr.eni.projet.trocencherenew.bo.Enchere;

import java.util.List;

public interface EnchereDAO {

    void create(Enchere enchere);

    Enchere findMeilleure(long idArticle);
}
