package fr.eni.projet.trocencherenew.dal;

import fr.eni.projet.trocencherenew.bo.ArticleAVendre;
import fr.eni.projet.trocencherenew.bo.Categorie;
import fr.eni.projet.trocencherenew.bo.Utilisateur;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class ArticleAVendreDAOImpl implements ArticleAVendreDAO {

    private final String FIND_EN_COURS = "SELECT NO_ARTICLE, NOM_ARTICLE, DATE_FIN_ENCHERES, PRIX_INITIAL, PRIX_VENTE, ID_UTILISATEUR, NO_CATEGORIE "
            + " FROM ARTICLES_A_VENDRE "
            + " WHERE STATUT_ENCHERE = 1 "
            + " AND (:idCategorie = 0 OR NO_CATEGORIE = :idCategorie) "
            + " AND NOM_ARTICLE LIKE :nom";

    @Autowired
    private NamedParameterJdbcTemplate jdbcTemplate;

    @Override
    public List<ArticleAVendre> findEnCours(String nom, long idCategorie) {
        // Si aucun nom n'est saisi, on cherche "rien" => tous les articles
        if (nom == null) {
            nom = "";
        }

        MapSqlParameterSource namedParameters = new MapSqlParameterSource();
        namedParameters.addValue("idCategorie", idCategorie);
        namedParameters.addValue("nom", "%" + nom + "%");

        return jdbcTemplate.query(FIND_EN_COURS, namedParameters, new ArticleRowMapper());
    }

    /**
     * Transforme une ligne de résultat SQL en objet ArticleAVendre
     */
    static class ArticleRowMapper implements RowMapper<ArticleAVendre> {
        @Override
        public ArticleAVendre mapRow(ResultSet rs, int rowNum) throws SQLException {
            ArticleAVendre article = new ArticleAVendre();
            article.setId(rs.getLong("NO_ARTICLE"));
            article.setNom(rs.getString("NOM_ARTICLE"));
            article.setDateFinEncheres(rs.getDate("DATE_FIN_ENCHERES").toLocalDate());
            article.setPrixInitial(rs.getInt("PRIX_INITIAL"));
            article.setPrixVente(rs.getInt("PRIX_VENTE")); // NULL en base => 0

            // Le vendeur : on ne connaît que son pseudo
            Utilisateur vendeur = new Utilisateur();
            vendeur.setPseudo(rs.getString("ID_UTILISATEUR"));
            article.setVendeur(vendeur);

            // La catégorie : on ne connaît que son numéro
            Categorie categorie = new Categorie();
            categorie.setId(rs.getLong("NO_CATEGORIE"));
            article.setCategorie(categorie);

            return article;
        }
    }
}
