package fr.eni.projet.trocencherenew.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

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

    @GetMapping("/profil")
    public String afficherProfil() {
        return "profil";
    }
}
