package fr.eni.projet.trocencherenew.dal;

import fr.eni.projet.trocencherenew.bo.ArticleAVendre;

import java.util.List;

public interface ArticleAVendreDAO {

    List<ArticleAVendre> findEnCours(String nom, long idCategorie);

    ArticleAVendre findById(long id);

    void create (ArticleAVendre articleAVendre);
}
