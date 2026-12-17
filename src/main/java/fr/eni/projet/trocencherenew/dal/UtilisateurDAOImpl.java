package fr.eni.projet.trocencherenew.dal;

import fr.eni.projet.trocencherenew.bo.Utilisateur;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class UtilisateurDAOImpl implements UtilisateurDAO {

    private final String INSERT ="INSERT INTO UTILISATEURS(PSEUDO, NOM, PRENOM, EMAIL, TELEPHONE, MOT_DE_PASSE, CREDIT, ADMINISTRATEUR, NO_ADRESSE) "
            + " VALUES (:pseudo, :nom, :prenom, :email, :telephone, :motDePasse, :credit, :administrateur, :noAdresse)";

    private final String CHECK_PSEUDO = "SELECT count(pseudo) FROM UTILISATEURS WHERE pseudo = :pseudo";

    private final String CHECK_EMAIL ="SELECT count(email) FROM UTILISATEURS WHERE email = :email";

    @Autowired
    private NamedParameterJdbcTemplate jdbcTemplate;

    @Override
    public void create(Utilisateur utilisateur) {

        MapSqlParameterSource namedParameters = new MapSqlParameterSource();
        namedParameters.addValue("pseudo", utilisateur.getPseudo());
        namedParameters.addValue("nom", utilisateur.getNom());
        namedParameters.addValue("prenom", utilisateur.getPrenom());
        namedParameters.addValue("email", utilisateur.getEmail());
        namedParameters.addValue("telephone", utilisateur.getTelephone());
        namedParameters.addValue("motDePasse", utilisateur.getMotDePasse());
        namedParameters.addValue("credit", utilisateur.getCredit());
        namedParameters.addValue("administrateur", utilisateur.isAdmin());
        namedParameters.addValue("noAdresse", utilisateur.getAdresse().getId());

        jdbcTemplate.update(INSERT, namedParameters);

    }

    @Override
    public boolean pseudoExiste(String pseudo) {
        MapSqlParameterSource namedParameters = new MapSqlParameterSource();
        namedParameters.addValue("pseudo", pseudo);

        int val = jdbcTemplate.queryForObject(CHECK_PSEUDO, namedParameters, Integer.class);
        return val >= 1;
    }

    @Override
    public boolean emailExiste(String email) {
        MapSqlParameterSource namedParameters = new MapSqlParameterSource();
        namedParameters.addValue("email", email);

        int val = jdbcTemplate.queryForObject(CHECK_EMAIL, namedParameters, Integer.class);
        return val >= 1;
    }

}
