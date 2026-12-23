package fr.eni.projet.trocencherenew.bo;

import java.io.Serial;
import java.time.LocalDateTime;
import java.util.Objects;

public class Enchere {

    @Serial
    private static final long serialVersionUID = 1L;

    private Utilisateur encherisseur;
    private ArticleAVendre article;
    private int montant;
    private LocalDateTime date;

    public Enchere() {
    }

    public Enchere(Utilisateur encherisseur, ArticleAVendre article, int montant, LocalDateTime date) {
        this.encherisseur = encherisseur;
        this.article = article;
        this.montant = montant;
        this.date = date;
    }

    public Utilisateur getEncherisseur() {
        return encherisseur;
    }

    public void setEncherisseur(Utilisateur encherisseur) {
        this.encherisseur = encherisseur;
    }

    public ArticleAVendre getArticle() {
        return article;
    }

    public void setArticle(ArticleAVendre article) {
        this.article = article;
    }

    public int getMontant() {
        return montant;
    }

    public void setMontant(int montant) {
        this.montant = montant;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Enchere enchere = (Enchere) o;
        return montant == enchere.montant && Objects.equals(encherisseur, enchere.encherisseur) && Objects.equals(article, enchere.article);
    }

    @Override
    public int hashCode() {
        return Objects.hash(encherisseur, article, montant);
    }

    @Override
    public String toString() {
        return "Enchère{" +
                "encherisseur=" + encherisseur +
                ", article=" + article +
                ", montant=" + montant +
                ", date=" + date +
                '}';
    }
}
