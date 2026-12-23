package fr.eni.projet.trocencherenew.dal;

import fr.eni.projet.trocencherenew.bo.Utilisateur;

public interface UtilisateurDAO {

    void create(Utilisateur utilisateur);

    boolean pseudoExiste(String pseudo);

    boolean emailExiste(String email);

    Utilisateur readByPseudo(String pseudo);

    void update (Utilisateur utilisateur);

    void updateCredit (String pseudo, int points);

}
