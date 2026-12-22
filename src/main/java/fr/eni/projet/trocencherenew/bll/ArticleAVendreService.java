package fr.eni.projet.trocencherenew.bll;

import fr.eni.projet.trocencherenew.bo.Adresse;
import fr.eni.projet.trocencherenew.bo.ArticleAVendre;
import fr.eni.projet.trocencherenew.bo.Categorie;

import java.util.List;

public interface ArticleAVendreService {

    List<ArticleAVendre> consulterArticles(String nom, long idCategorie);
    List<Categorie> consulterCategories();



    ArticleAVendre consulterArticleParId(long id);

    List<Adresse> consulterAdressesRetrait();

    void creerVente(ArticleAVendre articleAVendre);
}
