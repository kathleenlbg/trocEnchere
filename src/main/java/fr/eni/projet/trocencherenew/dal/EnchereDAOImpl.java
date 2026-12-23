package fr.eni.projet.trocencherenew.dal;

import fr.eni.projet.trocencherenew.bo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@Repository
public class EnchereDAOImpl implements EnchereDAO{

    private final String INSERT ="INSERT INTO ENCHERES(ID_UTILISATEUR, NO_ARTICLE, MONTANT_ENCHERE, DATE_ENCHERE) "
            + " VALUES (:idUtilisateur, :idArticle, :montantEnchere, :dateEnchere)";

    private final String FIND_BEST ="SELECT TOP 1 ID_UTILISATEUR, NO_ARTICLE, MONTANT_ENCHERE, DATE_ENCHERE FROM ENCHERES "
            + "WHERE NO_ARTICLE = :idArticle "
            + "ORDER BY MONTANT_ENCHERE DESC";

    @Autowired
    private NamedParameterJdbcTemplate jdbcTemplate;


    @Override
    public void create(Enchere enchere) {

        MapSqlParameterSource namedParameters = new MapSqlParameterSource();
        namedParameters.addValue("idUtilisateur", enchere.getEncherisseur().getPseudo());
        namedParameters.addValue("idArticle", enchere.getArticle().getId());
        namedParameters.addValue("montantEnchere", enchere.getMontant());
        namedParameters.addValue("dateEnchere", enchere.getDate());

        jdbcTemplate.update(INSERT, namedParameters);

    }

    @Override
    public Enchere findMeilleure(long idArticle) {

        MapSqlParameterSource namedParameters = new MapSqlParameterSource();
        namedParameters.addValue("idArticle", idArticle);
        List<Enchere> encheres = jdbcTemplate.query(FIND_BEST, namedParameters, new EnchereRowMapper());
        //vérifie le contenu de la liste qui est d'une ligne ou vide, renvoi donc une seule valeur ou null
        return encheres.isEmpty() ? null : encheres.getFirst();
    }

    static class EnchereRowMapper implements RowMapper<Enchere> {
        @Override
        public Enchere mapRow(ResultSet rs, int rowNum) throws SQLException {

            Enchere enchere = new Enchere();
            enchere.setMontant(rs.getInt("MONTANT_ENCHERE"));
            enchere.setDate(rs.getTimestamp("DATE_ENCHERE").toLocalDateTime());

            Utilisateur encherisseur = new Utilisateur();
            encherisseur.setPseudo(rs.getString("ID_UTILISATEUR"));
            enchere.setEncherisseur(encherisseur);

            ArticleAVendre article = new ArticleAVendre();
            article.setId(rs.getLong("NO_ARTICLE"));
            enchere.setArticle(article);

            return enchere;
        }
    }
}
