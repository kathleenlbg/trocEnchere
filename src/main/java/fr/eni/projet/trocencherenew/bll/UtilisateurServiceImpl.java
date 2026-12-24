package fr.eni.projet.trocencherenew.bll;

import fr.eni.projet.trocencherenew.bo.Adresse;
import fr.eni.projet.trocencherenew.bo.Utilisateur;
import fr.eni.projet.trocencherenew.dal.AdresseDAO;
import fr.eni.projet.trocencherenew.dal.UtilisateurDAO;
import fr.eni.projet.trocencherenew.exceptions.BusinessCode;
import fr.eni.projet.trocencherenew.exceptions.BusinessException;
import org.springframework.dao.DataAccessException;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.zip.DataFormatException;

@Service
public class UtilisateurServiceImpl implements UtilisateurService{
    //Injection des Repository
    private final UtilisateurDAO utilisateurDAO;
    private final AdresseDAO adresseDAO;
    //Credit initial correspondant à la valeur par défaut de la base.
    private static final int CREDIT_INITIAL = 10;
    //Pseudo : lettres, chiffres et _ uniquement, de 1 à 30 caractères
    private static final String FORMAT_PSEUDO = "^\\w{1,30}$";
    //Mot de passe : 8 à 20 caractères, avec au moins une majuscule, un chiffre et un caractère spécial
    private static final String FORMAT_MDP = "^(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,20}$";
    //Encoder pour le MDP
    private final PasswordEncoder encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();

    public UtilisateurServiceImpl(UtilisateurDAO utilisateurDAO, AdresseDAO adresseDAO){
        this.utilisateurDAO = utilisateurDAO;
        this.adresseDAO = adresseDAO;
    }


  //Inscrit un nouvel utilisateur : validation des données, préparation du compte, puis enregistrement en base.

    @Override
    //Transactional : si l'enregistrement de l'utilisateur échoue, celui de son adresse est annulé aussi
    @Transactional
    public void inscrire(Utilisateur utilisateur, String confirmation) {

        //Contient toutes les erreurs trouvées, pour les afficher en une seule fois
        BusinessException businessException = new BusinessException();
        boolean isValid = true;

        //Sans utilisateur, on s'arrête tout de suite
        isValid &= validerUtilisateur(utilisateur, businessException);
        if (!isValid) {
            throw businessException;
        }

        //&= : toutes les validations sont exécutées, et une seule erreur et isValid reste à false
        isValid &= validerChampsObligatoires(utilisateur, businessException);
        isValid &= validerLongueurs(utilisateur, businessException);
        isValid &= validerPseudo(utilisateur.getPseudo(), businessException);
        isValid &= validerEmail(utilisateur.getEmail(), businessException);
        isValid &= validerMotDePasse(utilisateur.getMotDePasse(), confirmation, businessException);

        if(isValid) {
            utilisateur.setCredit(CREDIT_INITIAL);
            utilisateur.setAdmin(false);
            //Le mot de passe est chiffré : il n'est jamais enregistré en clair
            utilisateur.setMotDePasse(encoder.encode(utilisateur.getMotDePasse()));
            //L'adresse d'abord
            adresseDAO.create(utilisateur.getAdresse());
            utilisateurDAO.create(utilisateur);
        } else {
            throw businessException;
        }

    }

    //Vérifie que l'utilisateur existe.
    private boolean validerUtilisateur(Utilisateur u, BusinessException businessException) {
        if (u == null) {
            businessException.add(BusinessCode.VALIDATION_UTILISATEUR_NULL);
            return false;
        }
        return true;
    }

    //Vérifie que les champs obligatoires sont remplis (le téléphone est facultatif)
    private boolean validerChampsObligatoires(Utilisateur u, BusinessException businessException) {
        Adresse a = u.getAdresse();
        if (estVide(u.getNom()) || estVide(u.getPrenom()) || estVide(u.getEmail())
                || a == null || estVide(a.getRue()) || estVide(a.getCodePostal()) || estVide(a.getVille())) {
            businessException.add(BusinessCode.VALIDATION_CHAMPS_OBLIGATOIRES);
            return false;
        }
        return true;
    }

    //Vérifie qu'aucun champ ne dépasse la taille de sa colonne en base (pour l'INSERT)
    private boolean validerLongueurs(Utilisateur u, BusinessException businessException) {
        Adresse a = u.getAdresse();
        boolean tropLong = depasse(u.getNom(), 40) || depasse(u.getPrenom(), 50)
                || depasse(u.getEmail(), 100) || depasse(u.getTelephone(), 15);
        if (a != null) {
            tropLong = tropLong || depasse(a.getRue(), 100) || depasse(a.getCodePostal(), 10) || depasse(a.getVille(), 50);
        }
        if (tropLong) {
            businessException.add(BusinessCode.VALIDATION_CHAMPS_LONGUEUR);
            return false;
        }
        return true;
    }

    //true si le texte est absent, vide ou composé uniquement d'espaces
    private boolean estVide(String texte) {
        return texte == null || texte.isBlank();
    }

    //true si le texte dépasse la longueur maximale autorisée
    private boolean depasse(String texte, int max) {
        return texte != null && texte.length() > max;
    }

    //Vérifie le format du pseudo
    private boolean validerPseudo(String pseudo, BusinessException businessException){
        if (pseudo == null || !pseudo.matches(FORMAT_PSEUDO)) {
            businessException.add(BusinessCode.VALIDATION_PSEUDO_FORMAT);
            return false;
        }
        if (utilisateurDAO.pseudoExiste(pseudo)) {
            businessException.add(BusinessCode.VALIDATION_PSEUDO_EXISTANT);
            return false;
        }
        return true;
    }

    //Vérifie que l'email n'est pas déjà associé à un compte.
    private boolean validerEmail(String email, BusinessException businessException){
        if (utilisateurDAO.emailExiste(email)) {
            businessException.add(BusinessCode.VALIDATION_EMAIL_EXISTANT);
            return false;
        }
        return true;
    }

    //Vérifie le format du mot de passe, puis que les deux saisies sont identiques.
    //À appeler avant l'encodage : ces règles portent sur le mot de passe en clair.
    private boolean validerMotDePasse(String motDePasse, String confirmation, BusinessException businessException) {
        if (motDePasse == null || !motDePasse.matches(FORMAT_MDP)) {
            businessException.add(BusinessCode.VALIDATION_MDP_FORMAT);
            return false;
        }
        if (!motDePasse.equals(confirmation)) {
            businessException.add(BusinessCode.VALIDATION_MDP_CONFIRMATION);
            return false;
        }
        return true;
    }

    @Override
    public Utilisateur readByPseudo(String pseudo){
        Utilisateur u = utilisateurDAO.readByPseudo(pseudo);
        return u;
    }

    @Override
    @Transactional
    public void modifier(Utilisateur utilisateurModifie){
        Utilisateur existant = utilisateurDAO.readByPseudo(utilisateurModifie.getPseudo());

        //Si changement de mail, on vérifie qu'il n'est pas déjà utilisé
        if (!existant.getEmail().equalsIgnoreCase(utilisateurModifie.getEmail())) {
            BusinessException businessException = new BusinessException();
            if (!validerEmail(utilisateurModifie.getEmail(), businessException)) {
                throw businessException;
            }
        }

        existant.setNom(utilisateurModifie.getNom());
        existant.setPrenom(utilisateurModifie.getPrenom());
        existant.setEmail(utilisateurModifie.getEmail());
        existant.setTelephone(utilisateurModifie.getTelephone());
        existant.getAdresse().setRue(utilisateurModifie.getAdresse().getRue());
        existant.getAdresse().setCodePostal(utilisateurModifie.getAdresse().getCodePostal());
        existant.getAdresse().setVille(utilisateurModifie.getAdresse().getVille());

        adresseDAO.update(existant.getAdresse());
        utilisateurDAO.update(existant);
    }
}
