package fr.eni.projet.trocencherenew.dal;

import fr.eni.projet.trocencherenew.bo.Adresse;

public interface AdresseDAO {

    void create(Adresse adresse);

    void update (Adresse adresse);

    Adresse findById(long id);
}
