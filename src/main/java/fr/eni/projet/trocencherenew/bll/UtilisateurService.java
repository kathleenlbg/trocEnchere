package fr.eni.projet.trocencherenew.bll;

import fr.eni.projet.trocencherenew.bo.Utilisateur;

public interface UtilisateurService {

    void inscrire(Utilisateur utilisateur, String confirmation);

    Utilisateur readByPseudo(String pseudo);

    void modifier(Utilisateur utilisateur);
}
