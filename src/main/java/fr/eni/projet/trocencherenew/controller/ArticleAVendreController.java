package fr.eni.projet.trocencherenew.controller;

import fr.eni.projet.trocencherenew.bll.ArticleAVendreService;
import fr.eni.projet.trocencherenew.bll.EnchereService;
import fr.eni.projet.trocencherenew.bll.UtilisateurService;
import fr.eni.projet.trocencherenew.bo.Adresse;
import fr.eni.projet.trocencherenew.bo.ArticleAVendre;
import fr.eni.projet.trocencherenew.bo.Categorie;
import fr.eni.projet.trocencherenew.bo.Utilisateur;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;

@Controller
public class ArticleAVendreController {
    // Injection du service
    private final ArticleAVendreService articleAVendreService;
    private final UtilisateurService utilisateurService;
    private final EnchereService enchereService;

    public ArticleAVendreController(UtilisateurService utilisateurService, ArticleAVendreService articleAVendreService, EnchereService enchereService) {
        this.articleAVendreService = articleAVendreService;
        this.utilisateurService = utilisateurService;
        this.enchereService = enchereService;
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
                    } else if (filtreVentes !=null && filtreVentes.equals("annulees")) {
                        articles = articleAVendreService.consulterArticlesParVendeur(principal.getName(), 100);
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


    //affichage du détail d'une vente en indiquant l'indice de l'article dans l'url
    @GetMapping("/detail_ma_vente")
    public String afficherDetailMaVente(@RequestParam long id, Model model, Principal principal) {
        ArticleAVendre article = articleAVendreService.consulterArticleParId(id);
        model.addAttribute("article", article);
        model.addAttribute("meilleure", enchereService.consulterMeilleureEnchere(id));

        // vérification pour savoir si la personne connectée est le vendeur
        boolean estVendeur = principal != null
                && principal.getName().equals(article.getVendeur().getPseudo());
        model.addAttribute("estVendeur", estVendeur);

       return "detail_vente";
    }

    @GetMapping("/new_vente")
    public String creerVente (@RequestParam(required=false) Long id, Model model, Principal principal){
        //formulaire vierge pour créer une nouvelle vente. Si un id est renseigné dans l'URL, les champs seront remplis des infos de l'article pour pourvoir le modifier
        ArticleAVendre articleAVendre =new ArticleAVendre();
        if (id != null){
            articleAVendre = articleAVendreService.consulterArticleParId(id);

            boolean estVendeur = principal.getName().equals(articleAVendre.getVendeur().getPseudo());
            if (!estVendeur || articleAVendre.getStatut() !=0){
                return "redirect:/detail_ma_vente?id=" + id;
            }
        }
        //identifie la personne connectée pour que son adresse apparaisse par défaut dans la liste déroulante
        Utilisateur utilisateur =utilisateurService.readByPseudo(principal.getName());
        articleAVendre.setCategorie(new Categorie());
        articleAVendre.setRetrait(utilisateur.getAdresse());
        //permet d'avoir accès aux listes déroulantes des catégories d'articles et des adresses enregistrées en base
        List<Categorie> categories = articleAVendreService.consulterCategories();
        List<Adresse> adresses = articleAVendreService.consulterAdressesRetrait();
        model.addAttribute("utilisateur", utilisateur);
        model.addAttribute("article", articleAVendre);
        model.addAttribute("categories", categories);
        model.addAttribute("adresses", adresses);
        return "new_vente";
    }

    @PostMapping("/new_vente")
    public String enregistrerVente (@RequestParam (required =false) Long id, @ModelAttribute("article") ArticleAVendre articleAVendre, Principal principal){
        if (id !=null && id!=0){
            //vérif du statut de la vente et de l'identité du vendeur
            ArticleAVendre venteEnregistree =articleAVendreService.consulterArticleParId(id);
            boolean estVendeur = principal.getName().equals(venteEnregistree.getVendeur().getPseudo());
            //enregistrement des modifs si c'est le bon vendeur et qu'il n'y a eu aucune enchère sur cette vente
            if (estVendeur && venteEnregistree.getStatut() == 0) {
                articleAVendreService.modifierVente(articleAVendre);
            }
            return "redirect:/detail_ma_vente?id=" + id;
        }

        //si pas d'id remonté, c'est une nouvelle vente
        Utilisateur utilisateur =utilisateurService.readByPseudo(principal.getName());
        articleAVendre.setVendeur(utilisateur);
        articleAVendreService.creerVente(articleAVendre);
        return  "redirect:/ajout_photo";
    }

    @PostMapping("/annuler_vente")
    public String annulerVente (@RequestParam long id, Principal principal, RedirectAttributes redirectAttributes){
            ArticleAVendre venteEnregistree = articleAVendreService.consulterArticleParId(id);
            boolean estVendeur = principal.getName().equals(venteEnregistree.getVendeur().getPseudo());

        //seul le vendeur peut annuler, et uniquement si la vente n'a pas débuté
        if (estVendeur && venteEnregistree.getStatut() == 0) {
            articleAVendreService.annulerVente(id);
            redirectAttributes.addFlashAttribute("succes", "vente.annulation.succes");
            return "redirect:/index";
        }

        //annulation refusée : retour au détail avec un message d'erreur
        redirectAttributes.addFlashAttribute("erreurs", List.of("vente.annulation.refusee"));
        return "redirect:/detail_ma_vente?id=" + id;
        }

    }

