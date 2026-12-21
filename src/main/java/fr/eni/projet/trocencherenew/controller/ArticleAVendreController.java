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
    public String afficherArticles(Model model, Principal principal, @RequestParam(required=false) String nom, @RequestParam(defaultValue = "0") long idCategorie) {

        List<ArticleAVendre> articles = articleAVendreService.consulterArticles(nom, idCategorie);
        List<Categorie> categories = articleAVendreService.consulterCategories();

        if (principal != null) {
            Utilisateur u = utilisateurService.readByPseudo(principal.getName());
            model.addAttribute("utilisateur", u);
        }

        //ajout dans le modèle
        model.addAttribute("articles", articles);
        model.addAttribute("categories", categories);
        model.addAttribute("nom", nom);
        model.addAttribute("idCategorie", idCategorie);
        return "index";
    }
}
