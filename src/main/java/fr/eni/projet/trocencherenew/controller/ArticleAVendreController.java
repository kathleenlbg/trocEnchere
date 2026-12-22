package fr.eni.projet.trocencherenew.controller;

import fr.eni.projet.trocencherenew.bll.ArticleAVendreService;
import fr.eni.projet.trocencherenew.bll.UtilisateurService;
import fr.eni.projet.trocencherenew.bo.ArticleAVendre;
import fr.eni.projet.trocencherenew.bo.Categorie;
import fr.eni.projet.trocencherenew.bo.Utilisateur;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.List;

@Controller
public class ArticleAVendreController {
    // Injection du service
    private final ArticleAVendreService articleAVendreService;
    private final UtilisateurService utilisateurService;

    public ArticleAVendreController(UtilisateurService utilisateurService, ArticleAVendreService articleAVendreService) {
        this.articleAVendreService = articleAVendreService;
        this.utilisateurService = utilisateurService;
    }

    @GetMapping({"/", "/index"})
    public String afficherArticles(Model model, Principal principal, @RequestParam(required=false) String nom, @RequestParam(defaultValue = "0") long idCategorie, @RequestParam(defaultValue ="achats") String type, @RequestParam(required=false) String filtreAchats, @RequestParam(required = false) String filtreVentes) {

        List<ArticleAVendre> articles = articleAVendreService.consulterArticles(nom, idCategorie);
        List<Categorie> categories = articleAVendreService.consulterCategories();

        if (principal != null) {
            Utilisateur u = utilisateurService.readByPseudo(principal.getName());
            model.addAttribute("utilisateur", u);

            switch (type) {
                case "ventes" -> {
                    if (filtreVentes !=null && filtreVentes.equals("non-debutees")) {
                        articles = articleAVendreService.consulterArticlesParVendeur(principal.getName(), 0);
                    } else if (filtreVentes !=null && filtreVentes.equals("terminees")) {
                        articles = articleAVendreService.consulterArticlesParVendeur(principal.getName(), 2);
                    } else {
                        articles = articleAVendreService.consulterArticlesParVendeur(principal.getName(), 1);
                    }

                }
                case "achats" -> {
                    if (filtreAchats != null && filtreAchats.equals("en-cours")) {
                        articles = articleAVendreService.consulterArticlesParAcheteur(principal.getName(), 1);
                    } else if (filtreAchats != null && filtreAchats.equals("remportees")) {
                        articles = articleAVendreService.consulterArticlesParAcheteur(principal.getName(), 2);
                    } else {
                        articles = articleAVendreService.consulterArticles(nom, idCategorie);
                    }
                }
            }
        }


        //ajout dans le modèle
        model.addAttribute("articles", articles);
        model.addAttribute("categories", categories);
        model.addAttribute("nom", nom);
        model.addAttribute("idCategorie", idCategorie);
        model.addAttribute("type", type);
        model.addAttribute("filtreAchats", filtreAchats);
        model.addAttribute("filtreVentes", filtreVentes);
        return "index";
    }


    //afichage du détail d'une vente en indiquant l'indice de l'article dans l'url
    @GetMapping("/detail_ma_vente")
    public String afficherDetailMaVente(@RequestParam long id, Model model, Principal principal) {
        ArticleAVendre article = articleAVendreService.consulterArticleParId(id);
        model.addAttribute("article", article);

        // vérification pour savoir si la personne connectée est le vendeur
        boolean estVendeur = principal != null
                && principal.getName().equals(article.getVendeur().getPseudo());
        model.addAttribute("estVendeur", estVendeur);

        if (estVendeur) {
            return "detail_ma_vente";
        }
        return "detail_vente";
    }
}
