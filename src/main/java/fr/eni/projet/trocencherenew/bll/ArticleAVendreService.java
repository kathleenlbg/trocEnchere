package fr.eni.projet.trocencherenew.bll;

import fr.eni.projet.trocencherenew.bo.ArticleAVendre;
import fr.eni.projet.trocencherenew.bo.Categorie;

import java.util.List;

public interface ArticleAVendreService {

    List<ArticleAVendre> consulterArticles(String nom, long idCategorie);
    List<Categorie> consulterCategories();
    List<ArticleAVendre> consulterArticlesParVendeur(String vendeur, int status);
    List<ArticleAVendre> consulterArticlesParAcheteur(String acheteur, int status);

    ArticleAVendre consulterArticlesParId(long id);
    ArticleAVendre consulterArticleParId(long id);
}
