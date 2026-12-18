package fr.eni.projet.trocencherenew.bo;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

public class Categorie implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private long id;
    private String libelle;

    public Categorie() {
    }

    public Categorie(long id, String libelle) {
        this.id = id;
        this.libelle = libelle;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Categorie categorie = (Categorie) o;
        return id == categorie.id;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Catégorie{" +
                "id=" + id +
                ", libelle='" + libelle + '\'' +
                '}';
    }
}
