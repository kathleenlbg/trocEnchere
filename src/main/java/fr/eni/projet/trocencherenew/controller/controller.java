package fr.eni.projet.trocencherenew.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class controller {

    @GetMapping("/index")
    public String afficherIndex() {
        return "index";
    }

    @GetMapping("/index_logged")
    public String afficherIndexLogged() {
        return "index_logged";
    }

    @GetMapping("/connexion")
    public String afficherConnexion() {
        return "connexion";
    }

    @GetMapping("/inscription")
    public String afficherInscription() {
        return "inscription";
    }

    @GetMapping("/mon_profil")
    public String afficherMonProfil() {
        return "mon_profil";
    }

    @GetMapping("/vendeur_profil")
    public String afficherVendeurProfil() {
        return "vendeur_profil";
    }

    @GetMapping("/edit_profil")
    public String afficherEditProfil() {
        return "edit_profil";
    }

    @GetMapping("/modif_mdp")
    public String afficherModifMdp() {
        return "modif_mdp";
    }

    @GetMapping("/new_vente")
    public String afficherNewVente() {
        return "new_vente";
    }

    @GetMapping("/ajout_photo")
    public String afficherAjoutPhoto() {
        return "ajout_photo";
    }

    @GetMapping("/detail_ma_vente")
    public String afficherMaVente() {
        return "detail_ma_vente";
    }

    @GetMapping("/detail_vente")
    public String afficherDetailVente() {
        return "detail_vente";
    }

    @GetMapping("/vente_remportee")
    public String afficherVenteRemportee() {
        return "vente_remportee";
    }

    @GetMapping("/vente_cloturee")
    public String afficherVenteCloturee() {
        return "vente_cloturee";
    }

    @PostMapping("/vendeur_profil")
    public String enregistrerProfil(){
        return "redirect:/vendeur_profil";
    }

    @PostMapping("/supprimer_compte")
    public String supprimerCompte(){
        return "redirect:/";
    }

    @PostMapping("/annuler_vente")
    public String annulerVente(){
        return "redirect:/";
    }

    @PostMapping("/ajout_photo")
    public String ajoutPhoto(){
        return "redirect:/ajout_photo";
    }

    @PostMapping("/new_photo")
    public String newPhoto(){
        return "redirect:/index_logged";
    }
}