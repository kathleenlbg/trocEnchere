package fr.eni.projet.trocencherenew.bll;

import fr.eni.projet.trocencherenew.bo.ArticleAVendre;
import fr.eni.projet.trocencherenew.bo.Enchere;
import fr.eni.projet.trocencherenew.bo.Utilisateur;
import fr.eni.projet.trocencherenew.dal.ArticleAVendreDAO;
import fr.eni.projet.trocencherenew.dal.EnchereDAO;
import fr.eni.projet.trocencherenew.dal.UtilisateurDAO;
import fr.eni.projet.trocencherenew.exceptions.BusinessCode;
import fr.eni.projet.trocencherenew.exceptions.BusinessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class EnchereServiceImpl implements EnchereService {
    //Statut d'un article dont la vente est en cours
    private static final int STATUT_EN_COURS = 1;

    //Injection des Repository
    private final EnchereDAO enchereDAO;
    private final UtilisateurDAO utilisateurDAO;
    private final ArticleAVendreDAO articleAVendreDAO;

    public EnchereServiceImpl(EnchereDAO enchereDAO, UtilisateurDAO utilisateurDAO, ArticleAVendreDAO articleAVendreDAO) {
        this.enchereDAO = enchereDAO;
        this.utilisateurDAO = utilisateurDAO;
        this.articleAVendreDAO = articleAVendreDAO;
    }

    @Override
    //Si une exception est lancée, toutes les modifications en base sont annulées
    @Transactional
    public void encherir(String pseudo, long idArticle, int montant) {
        BusinessException businessException = new BusinessException();

        //1. Vérifications sur l'article
        ArticleAVendre article = chercherArticle(idArticle, businessException);
        boolean isValid = true;
        isValid &= validerStatut(article, businessException);
        isValid &= validerEncherisseur(article, pseudo, businessException);
        isValid &= validerMontant(article, montant, businessException);
        if (!isValid) {
            throw businessException;
        }

        //2. On rend ses points au meilleur enchérisseur précédent, s'il existe
        Enchere meilleure = enchereDAO.findMeilleure(idArticle);
        if (meilleure != null) {
            utilisateurDAO.updateCredit(meilleure.getEncherisseur().getPseudo(), meilleure.getMontant());
        }

        //3. On lit l'enchérisseur après le recrédit : il surenchérit peut-être sur lui-même
        Utilisateur encherisseur = utilisateurDAO.readByPseudo(pseudo);
        if (!validerCredit(encherisseur, montant, businessException)) {
            throw businessException;
        }

        //4. On débite l'enchérisseur, on enregistre l'enchère et on met à jour le prix
        utilisateurDAO.updateCredit(encherisseur.getPseudo(), -montant);
        enchereDAO.create(new Enchere(encherisseur, article, montant, LocalDateTime.now()));
        articleAVendreDAO.updatePrix(idArticle, montant);
    }

    @Override
    public Enchere consulterMeilleureEnchere(long idArticle) {
        //Renvoie null s'il n'y a encore aucune enchère sur l'article
        return enchereDAO.findMeilleure(idArticle);
    }

    private ArticleAVendre chercherArticle(long idArticle, BusinessException businessException) {
        try {
            return articleAVendreDAO.findById(idArticle);
        } catch (EmptyResultDataAccessException e) {
            businessException.add(BusinessCode.VALIDATION_ARTICLE_INCONNU);
            throw businessException;
        }
    }

    private boolean validerStatut(ArticleAVendre article, BusinessException businessException) {
        if (article.getStatut() != STATUT_EN_COURS) {
            businessException.add(BusinessCode.VALIDATION_ENCHERE_STATUT);
            return false;
        }
        return true;
    }

    private boolean validerEncherisseur(ArticleAVendre article, String pseudo, BusinessException businessException) {
        //La base ne distingue pas majuscules et minuscules dans les pseudos
        if (article.getVendeur().getPseudo().equalsIgnoreCase(pseudo)) {
            businessException.add(BusinessCode.VALIDATION_ENCHERE_VENDEUR);
            return false;
        }
        return true;
    }

    private boolean validerMontant(ArticleAVendre article, int montant, BusinessException businessException) {
        //Sans enchère, prixVente vaut 0 : le prix actuel est alors le prix initial
        int prixActuel = article.getPrixVente() > 0 ? article.getPrixVente() : article.getPrixInitial();
        if (montant <= prixActuel) {
            businessException.add(BusinessCode.VALIDATION_ENCHERE_MONTANT);
            return false;
        }
        return true;
    }

    private boolean validerCredit(Utilisateur encherisseur, int montant, BusinessException businessException) {
        if (encherisseur.getCredit() < montant) {
            businessException.add(BusinessCode.VALIDATION_ENCHERE_CREDIT);
            return false;
        }
        return true;
    }
}
