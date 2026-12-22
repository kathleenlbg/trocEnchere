package fr.eni.projet.trocencherenew.dal;

import fr.eni.projet.trocencherenew.bo.Adresse;
import fr.eni.projet.trocencherenew.bo.Categorie;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class AdresseDAOImpl implements AdresseDAO {

    private final String INSERT ="INSERT INTO ADRESSES(RUE, CODE_POSTAL, VILLE, ADRESSE_ENI) "
                                + " VALUES (:rue, :codePostal, :ville, :adresseEni)";

    private  final String UPDATE ="UPDATE ADRESSES SET RUE = :rue, CODE_POSTAL =:codePostal, VILLE =:ville" +
            " WHERE NO_ADRESSE =:noAdresse";

    private final String FIND_BY_ID = "SELECT NO_ADRESSE AS ID, RUE, CODE_POSTAL, VILLE, ADRESSE_ENI FROM ADRESSES " +
            "WHERE NO_ADRESSE = :id";

    private final String FIND_ADRESSE_ENI = "SELECT NO_ADRESSE AS ID, RUE, CODE_POSTAL, VILLE, ADRESSE_ENI FROM ADRESSES " +
            "WHERE ADRESSE_ENI=1";

    @Autowired
    private NamedParameterJdbcTemplate jdbcTemplate;

    @Override
    public void create(Adresse adresse) {
        KeyHolder keyHolder = new GeneratedKeyHolder();

        MapSqlParameterSource namedParameters = new MapSqlParameterSource();
        namedParameters.addValue("rue", adresse.getRue());
        namedParameters.addValue("codePostal", adresse.getCodePostal());
        namedParameters.addValue("ville", adresse.getVille());
        namedParameters.addValue("adresseEni", adresse.isAdresseEni());

        jdbcTemplate.update(INSERT, namedParameters, keyHolder);

        if (keyHolder != null && keyHolder.getKey() != null) {
            //mise à jour de l'identifiant de l'adresse auto généré par la base
            adresse.setId(keyHolder.getKey().longValue());
        }
    }

    @Override
    public void update(Adresse adresse) {
        MapSqlParameterSource namedParameters = new MapSqlParameterSource();
        namedParameters.addValue("rue", adresse.getRue());
        namedParameters.addValue("codePostal", adresse.getCodePostal());
        namedParameters.addValue("ville", adresse.getVille());
        namedParameters.addValue("noAdresse", adresse.getId());

        jdbcTemplate.update(UPDATE, namedParameters);
    }
    //permet de rechercher une adresse par son numéro
    @Override
    public Adresse findById(long id) {
        MapSqlParameterSource namedParameters = new MapSqlParameterSource();
        namedParameters.addValue("id", id);
        // queryForObject : on attend qu'une seule adresse
        return jdbcTemplate.queryForObject(FIND_BY_ID, namedParameters, new BeanPropertyRowMapper<>(Adresse.class));
    }

    @Override
    public List<Adresse> findAdressesENI(){
        return jdbcTemplate.query(FIND_ADRESSE_ENI, new BeanPropertyRowMapper<>(Adresse.class));
    }
}
