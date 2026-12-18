package fr.eni.projet.trocencherenew.controller;

import fr.eni.projet.trocencherenew.bll.ArticleAVendreService;
import fr.eni.projet.trocencherenew.bo.ArticleAVendre;
import fr.eni.projet.trocencherenew.bo.Categorie;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class ArticleAVendreController {
    // Injection du service
    private final ArticleAVendreService articleAVendreService;

    public ArticleAVendreController(ArticleAVendreService articleAVendreService) {
        this.articleAVendreService = articleAVendreService;
    }

    @GetMapping({"/", "/index"})
    public String afficherArticles(Model model, @RequestParam(required=false) String nom, @RequestParam(defaultValue = "0") long idCategorie) {

        List<ArticleAVendre> articles = articleAVendreService.consulterArticles(nom, idCategorie);
        List<Categorie> categories = articleAVendreService.consulterCategories();

        //ajout dans le modèle
        model.addAttribute("articles", articles);
        model.addAttribute("categories", categories);
        model.addAttribute("nom", nom);
        model.addAttribute("idCategorie", idCategorie);
        return "index";
    }
}
