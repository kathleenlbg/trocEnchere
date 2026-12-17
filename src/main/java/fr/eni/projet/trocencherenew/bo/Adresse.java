package fr.eni.projet.trocencherenew.bo;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

public class Adresse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    private long id;
    private String rue;
    private String codePostal;
    private String ville;
    private boolean adresseEni;

    public Adresse() {
    }

    public Adresse(String rue, String codePostal, String ville, boolean adresseEni) {
        this.rue = rue;
        this.codePostal = codePostal;
        this.ville = ville;
        this.adresseEni = adresseEni;
    }

    public Adresse(long id, String rue, String codePostal, String ville, boolean adresseEni) {
        this.id = id;
        this.rue = rue;
        this.codePostal = codePostal;
        this.ville = ville;
        this.adresseEni = adresseEni;
    }



    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getRue() {
        return rue;
    }

    public void setRue(String rue) {
        this.rue = rue;
    }

    public String getCodePostal() {
        return codePostal;
    }

    public void setCodePostal(String codePostal) {
        this.codePostal = codePostal;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public boolean isAdresseEni() {
        return adresseEni;
    }

    public void setAdresseEni(boolean adresseEni) {
        this.adresseEni = adresseEni;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Adresse adresse = (Adresse) o;
        return id == adresse.id;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Adresse{" +
                "id=" + id +
                ", rue='" + rue + '\'' +
                ", codePostal='" + codePostal + '\'' +
                ", ville='" + ville + '\'' +
                '}';
    }
}
