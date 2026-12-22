package fr.eni.projet.trocencherenew.dal;

import fr.eni.projet.trocencherenew.bo.ArticleAVendre;
import fr.eni.projet.trocencherenew.bo.Categorie;

import java.util.List;

public interface CategorieDAO {

    List<Categorie> findAll();

    Categorie findById(long id);

}
