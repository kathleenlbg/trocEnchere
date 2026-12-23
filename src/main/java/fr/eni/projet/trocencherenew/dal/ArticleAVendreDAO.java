package fr.eni.projet.trocencherenew.dal;

import fr.eni.projet.trocencherenew.bo.ArticleAVendre;

import java.util.List;

public interface ArticleAVendreDAO {

    List<ArticleAVendre> findEnCours(String nom, long idCategorie);
    List<ArticleAVendre> findByVendeur(String vendeur, int status);
    List<ArticleAVendre> findByAcheteur(String acheteur, int status);

    ArticleAVendre findById(long id);

    void create (ArticleAVendre articleAVendre);

    void update (ArticleAVendre articleAVendre);

    void updatePrix (long idArticle, int montant);
  
    void delete (long id);
}
