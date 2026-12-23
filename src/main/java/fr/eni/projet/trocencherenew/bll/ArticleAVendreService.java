package fr.eni.projet.trocencherenew.bll;

import fr.eni.projet.trocencherenew.bo.Adresse;
import fr.eni.projet.trocencherenew.bo.ArticleAVendre;
import fr.eni.projet.trocencherenew.bo.Categorie;

import java.util.List;

public interface ArticleAVendreService {

    List<ArticleAVendre> consulterArticles(String nom, long idCategorie);
    List<Categorie> consulterCategories();
    List<ArticleAVendre> consulterArticlesParVendeur(String vendeur, int status);
    List<ArticleAVendre> consulterArticlesParAcheteur(String acheteur, int status);


    ArticleAVendre consulterArticleParId(long id);

    List<Adresse> consulterAdressesRetrait();

    void creerVente(ArticleAVendre articleAVendre);

    void modifierVente(ArticleAVendre articleAVendre);

    void annulerVente(long id);

}
