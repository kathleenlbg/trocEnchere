package fr.eni.projet.trocencherenew.controller;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.security.Principal;

@ControllerAdvice
public class EnteteController {

    @ModelAttribute("pseudoConnecte")
    public String ajouterPseudoCOnnecte (Principal principal){
        if (principal==null) {
            return null;
        }
        return principal.getName();
    }
}

