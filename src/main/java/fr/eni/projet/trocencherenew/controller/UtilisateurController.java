package fr.eni.projet.trocencherenew.controller;

import fr.eni.projet.trocencherenew.bll.ArticleAVendreService;
import fr.eni.projet.trocencherenew.bll.UtilisateurService;
import fr.eni.projet.trocencherenew.bo.Adresse;
import fr.eni.projet.trocencherenew.bo.ArticleAVendre;
import fr.eni.projet.trocencherenew.bo.Utilisateur;
import fr.eni.projet.trocencherenew.exceptions.BusinessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

@Controller
public class UtilisateurController {

    // Injection du service
    private final UtilisateurService utilisateurService;

    public UtilisateurController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    // Affichage du formulaire d'inscription
    @GetMapping("/inscription")
    public String afficherInscription(Model model) {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setAdresse(new Adresse());
        model.addAttribute("utilisateur", utilisateur);
        return "inscription";
    }

    // Traitement du formulaire d'inscription
    @PostMapping("/inscription")
    public String inscrire(@ModelAttribute("utilisateur") Utilisateur utilisateur,
                           BindingResult bindingResult,
                           @RequestParam(required = false) String confirmation) {
        try {
            utilisateurService.inscrire(utilisateur, confirmation);
            return "redirect:/connexion";
        } catch (BusinessException e) {
            e.getClefsExternalisations().forEach(clef -> {
                ObjectError error = new ObjectError("globalError", clef);
                bindingResult.addError(error);
            });
            return "inscription";
        }
    }

    @GetMapping("/mon_profil")
    public String afficherUtilisateur(Model model, Principal principal){
       Utilisateur u = utilisateurService.readByPseudo(principal.getName());
       model.addAttribute("utilisateur", u);
       return "mon_profil";
    }

    @GetMapping("/edit_profil")
    public String afficherUtilisateurAvecAdresse(Model model, Principal principal){
        Utilisateur u = utilisateurService.readByPseudo(principal.getName());
        model.addAttribute("utilisateur", u);
        return "/edit_profil";
    }

    @GetMapping("/vendeur_profil/{vendeur}")
    public String afficherVendeur(Model model, @PathVariable String vendeur){
        Utilisateur v = utilisateurService.readByPseudo(vendeur);
        model.addAttribute("vendeur", v);
        return "vendeur_profil";
    }

    @PostMapping("/edit_profil")
    public String modifierProfil(@ModelAttribute("utilisateur") Utilisateur utilisateur,
                                 BindingResult bindingResult,
                                 Principal principal) {
        utilisateur.setPseudo(principal.getName());
        try {
            utilisateurService.modifier(utilisateur);
            return "redirect:/mon_profil";
        } catch (BusinessException e) {
                e.getClefsExternalisations().forEach(clef -> {
                ObjectError error = new ObjectError("globalError", clef);
                bindingResult.addError(error);
            });
            return "edit_profil";
        }
    }
}
