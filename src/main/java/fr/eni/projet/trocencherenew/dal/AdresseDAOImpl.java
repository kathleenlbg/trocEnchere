package fr.eni.projet.trocencherenew.dal;

import fr.eni.projet.trocencherenew.bo.Adresse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class AdresseDAOImpl implements AdresseDAO {

    private final String INSERT ="INSERT INTO ADRESSES(RUE, CODE_POSTAL, VILLE, ADRESSE_ENI) "
                                + " VALUES (:rue, :codePostal, :ville, :adresseEni)";
    private  final String UPDATE ="UPDATE ADRESSES SET RUE = :rue, CODE_POSTAL =:codePostal, VILLE =:ville" +
            " WHERE NO_ADRESSE =:noAdresse";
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
}
