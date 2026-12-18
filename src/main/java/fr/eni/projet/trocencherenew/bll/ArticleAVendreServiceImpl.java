package fr.eni.projet.trocencherenew.bll;

import fr.eni.projet.trocencherenew.bo.ArticleAVendre;
import fr.eni.projet.trocencherenew.bo.Categorie;
import fr.eni.projet.trocencherenew.dal.ArticleAVendreDAO;
import fr.eni.projet.trocencherenew.dal.CategorieDAO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ArticleAVendreServiceImpl implements ArticleAVendreService{
    //Injection des Repository
    private final ArticleAVendreDAO articleAVendreDAO;
    private final CategorieDAO categorieDAO;

    //Constructeur

    public ArticleAVendreServiceImpl(ArticleAVendreDAO articleAVendreDAO, CategorieDAO categorieDAO) {
        this.articleAVendreDAO = articleAVendreDAO;
        this.categorieDAO = categorieDAO;
    }

    @Override
    public List<ArticleAVendre> consulterArticles(String nom, long idCategorie) {
        //On remonte la liste des articles
        return articleAVendreDAO.findEnCours(nom, idCategorie );
    }

    @Override
    public List<Categorie> consulterCategories() {
        //On remonte la liste des catégories
        return categorieDAO.findAll();
    }
}
