package fr.eni.projet.trocencherenew.dal;

import fr.eni.projet.trocencherenew.bo.Categorie;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class CategorieDAOImpl implements CategorieDAO{
    private final String FIND_ALL = "SELECT NO_CATEGORIE AS ID, LIBELLE FROM CATEGORIES ORDER BY LIBELLE";
    private final String FIND_BY_ID = "SELECT NO_CATEGORIE AS ID, LIBELLE FROM CATEGORIES WHERE NO_CATEGORIE =:id";

    @Autowired
    private NamedParameterJdbcTemplate jdbcTemplate;

    @Override
    public List<Categorie> findAll() {
        return jdbcTemplate.query(FIND_ALL, new BeanPropertyRowMapper<>(Categorie.class));
    }

    // Recherche une catégorie à partir de son id
    @Override
    public Categorie findById(long id) {
        MapSqlParameterSource namedParameters = new MapSqlParameterSource();
        namedParameters.addValue("id", id);
        return jdbcTemplate.queryForObject(FIND_BY_ID, namedParameters, new BeanPropertyRowMapper<>(Categorie.class));
    }
}
