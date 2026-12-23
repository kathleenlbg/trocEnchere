package fr.eni.projet.trocencherenew.bll;

import fr.eni.projet.trocencherenew.bo.Enchere;

public interface EnchereService {

    void encherir(String pseudo, long idArticle, int montant);

    Enchere consulterMeilleureEnchere(long idArticle);
}
