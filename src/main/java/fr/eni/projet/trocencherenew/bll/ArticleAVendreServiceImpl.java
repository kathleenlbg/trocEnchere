package fr.eni.projet.trocencherenew.bll;

import fr.eni.projet.trocencherenew.bo.Adresse;
import fr.eni.projet.trocencherenew.bo.ArticleAVendre;
import fr.eni.projet.trocencherenew.bo.Categorie;
import fr.eni.projet.trocencherenew.dal.AdresseDAO;
import fr.eni.projet.trocencherenew.dal.ArticleAVendreDAO;
import fr.eni.projet.trocencherenew.dal.CategorieDAO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ArticleAVendreServiceImpl implements ArticleAVendreService{
    //Injection des Repository
    private final ArticleAVendreDAO articleAVendreDAO;
    private final CategorieDAO categorieDAO;
    private final AdresseDAO adresseDAO;

    //Constructeur

    public ArticleAVendreServiceImpl(ArticleAVendreDAO articleAVendreDAO, CategorieDAO categorieDAO, AdresseDAO adresseDAO) {
        this.articleAVendreDAO = articleAVendreDAO;
        this.categorieDAO = categorieDAO;
        this.adresseDAO = adresseDAO;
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
    //permet de retourner l'article complet (id, catégorie et adresse de retrait)


    //Permet de retourner les articles appartenant à un vendeur
    @Override
    public List<ArticleAVendre> consulterArticlesParVendeur(String vendeur, int status) {
        return articleAVendreDAO.findByVendeur(vendeur, status);
    }

    //Permet de retourner les articles en fonction des enchères effectuées par un acheteur
    @Override
    public List<ArticleAVendre> consulterArticlesParAcheteur(String acheteur, int status) {
        return articleAVendreDAO.findByAcheteur(acheteur, status);
    }

    @Override
    public ArticleAVendre consulterArticleParId(long id) {
        // On remonte l'article depuis la BDD
        ArticleAVendre article = articleAVendreDAO.findById(id);
        // L'article ne connaît que le numéro de sa catégorie :
        // on va chercher la catégorie complète (id + libellé) e tl'associe à l'article
        Categorie categorie = categorieDAO.findById(article.getCategorie().getId());
        article.setCategorie(categorie);
        // idem pour l'adresse qu'on associe à l'article
        Adresse retrait = adresseDAO.findById(article.getRetrait().getId());
        article.setRetrait(retrait);
        //retour de l'article complet
        return article;
    }

    @Override
    public List<Adresse> consulterAdressesRetrait() {
        return adresseDAO.findAdressesENI();
    }

    @Override
    public void creerVente (ArticleAVendre articleAVendre){
        articleAVendreDAO.create(articleAVendre);
    }

    @Override
    public void modifierVente(ArticleAVendre articleAVendre) {
        articleAVendreDAO.update(articleAVendre);
    }

    @Override
    public void annulerVente(long id) {
        articleAVendreDAO.delete(id);
    }


}
