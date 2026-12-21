package fr.eni.projet.trocencherenew.bll;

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
    //Encoder pour le MDP
    private final PasswordEncoder encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();

    public UtilisateurServiceImpl(UtilisateurDAO utilisateurDAO, AdresseDAO adresseDAO){
        this.utilisateurDAO = utilisateurDAO;
        this.adresseDAO = adresseDAO;
    }

    @Override
    //gestion de transaction
    @Transactional
    public void inscrire(Utilisateur utilisateur) {
        //Validation de l'utilisateur avant la sauvegarde
        BusinessException businessException = new BusinessException();
        boolean isValid = true;
        isValid &= validerUtilisateur(utilisateur, businessException);
        if (!isValid) {
            throw businessException;
        }

        isValid &= validerPseudo(utilisateur.getPseudo(), businessException);
        isValid &= validerEmail(utilisateur.getEmail(), businessException);

        if(isValid) {
            utilisateur.setCredit(CREDIT_INITIAL);
            utilisateur.setAdmin(false);
            utilisateur.setMotDePasse(encoder.encode(utilisateur.getMotDePasse()));
            adresseDAO.create(utilisateur.getAdresse());
            utilisateurDAO.create(utilisateur);
        } else {
            throw businessException;
        }

    }

    private boolean validerUtilisateur(Utilisateur u, BusinessException businessException) {
        if (u == null) {
            businessException.add(BusinessCode.VALIDATION_UTILISATEUR_NULL);
            return false;
        }
        return true;
    }

    private boolean validerPseudo(String pseudo, BusinessException businessException){
        if (utilisateurDAO.pseudoExiste(pseudo)) {
            businessException.add(BusinessCode.VALIDATION_PSEUDO_EXISTANT);
            return false;
        }
        return true;
    }

    private boolean validerEmail(String email, BusinessException businessException){
        if (utilisateurDAO.emailExiste(email)) {
            businessException.add(BusinessCode.VALIDATION_EMAIL_EXISTANT);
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
