package fr.eni.projet.trocencherenew.controller;

import fr.eni.projet.trocencherenew.bll.EnchereService;
import fr.eni.projet.trocencherenew.exceptions.BusinessCode;
import fr.eni.projet.trocencherenew.exceptions.BusinessException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class EnchereController {

    // Injection du service
    private final EnchereService enchereService;

    public EnchereController(EnchereService enchereService) {
        this.enchereService = enchereService;
    }

    // Traitement du formulaire "Mon enchère" de la page de détail d'une vente
    @PostMapping("/encherir")
    public String encherir(@RequestParam long idArticle, @RequestParam int montant,
                           Principal principal, RedirectAttributes redirectAttributes) {
        try {
            enchereService.encherir(principal.getName(), idArticle, montant);
        } catch (BusinessException e) {
            // Les clés d'erreur survivent à la redirection, puis disparaissent
            redirectAttributes.addFlashAttribute("erreurs", e.getClefsExternalisations());

            // L'article n'existe pas : sa page de détail non plus, on retourne à l'accueil
            if (e.getClefsExternalisations().contains(BusinessCode.VALIDATION_ARTICLE_INCONNU)) {
                return "redirect:/index";
            }
        }
        return "redirect:/detail_ma_vente?id=" + idArticle;
    }
}
