package fr.eni.projet.trocencherenew.dal;

import fr.eni.projet.trocencherenew.bo.Adresse;
import fr.eni.projet.trocencherenew.bo.Utilisateur;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;

@Repository
public class UtilisateurDAOImpl implements UtilisateurDAO {

    private final String INSERT ="INSERT INTO UTILISATEURS(PSEUDO, NOM, PRENOM, EMAIL, TELEPHONE, MOT_DE_PASSE, CREDIT, ADMINISTRATEUR, NO_ADRESSE) "
            + " VALUES (:pseudo, :nom, :prenom, :email, :telephone, :motDePasse, :credit, :administrateur, :noAdresse)";

    private final String CHECK_PSEUDO = "SELECT count(pseudo) FROM UTILISATEURS WHERE pseudo = :pseudo";

    private final String CHECK_EMAIL ="SELECT count(email) FROM UTILISATEURS WHERE email = :email";

    //méthode pour récupérer un utilisateur avec son adresse via son pseudo ((jointure entre table utilisateurs et adresses)
    private final String FIND_BY_PSEUDO="SELECT u.pseudo, u.nom, u.prenom, u.email, u.telephone, u.credit, u.administrateur, " +
            "a.no_adresse, a.rue, a.code_postal, a.ville " +
            "FROM UTILISATEURS u inner join ADRESSES a ON u.no_adresse = a.no_adresse " +
            "WHERE u.pseudo= :pseudo";

    private final String UPDATE = "UPDATE UTILISATEURS SET NOM = :nom, PRENOM = :prenom, EMAIL = :email, TELEPHONE = :telephone "
            + "WHERE PSEUDO = :pseudo";

    private final String UPDATE_CREDIT = "UPDATE UTILISATEURS SET CREDIT = CREDIT + :points WHERE PSEUDO = :pseudo";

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
    //méthode qui permet de renvoyer la fiche de l'utilisateur à partir de son pseudo
    public Utilisateur readByPseudo(String pseudo){
        MapSqlParameterSource namedParameters = new MapSqlParameterSource();
        namedParameters.addValue("pseudo", pseudo);
        return jdbcTemplate.queryForObject(FIND_BY_PSEUDO, namedParameters, new UtilisateurRowMapper());
    }

    //rowmapper pour lier les tables utilisateurs et adresse, ce qui permettra d'afficher l'adresse quand on recherche un utilisateur
    private static class UtilisateurRowMapper implements RowMapper<Utilisateur> {
        @Override
        public Utilisateur mapRow(ResultSet rs, int rowNum) throws SQLException {
            Adresse adresse = new Adresse();
            adresse.setId(rs.getLong("NO_ADRESSE"));
            adresse.setRue(rs.getString("RUE"));
            adresse.setCodePostal(rs.getString("CODE_POSTAL"));
            adresse.setVille(rs.getString("VILLE"));

            Utilisateur utilisateur = new Utilisateur();
            utilisateur.setPseudo(rs.getString("PSEUDO"));
            utilisateur.setNom(rs.getString("NOM"));
            utilisateur.setPrenom(rs.getString("PRENOM"));
            utilisateur.setEmail(rs.getString("EMAIL"));
            utilisateur.setTelephone(rs.getString("TELEPHONE"));
            utilisateur.setCredit(rs.getInt("CREDIT"));
            utilisateur.setAdmin(rs.getBoolean("ADMINISTRATEUR"));
            utilisateur.setAdresse(adresse);

            return utilisateur;
        }
    }

    @Override
    public void update(Utilisateur utilisateur) {
        MapSqlParameterSource namedParameters = new MapSqlParameterSource();
        namedParameters.addValue("nom", utilisateur.getNom());
        namedParameters.addValue("prenom", utilisateur.getPrenom());
        namedParameters.addValue("email", utilisateur.getEmail());
        namedParameters.addValue("telephone", utilisateur.getTelephone());
        namedParameters.addValue("pseudo", utilisateur.getPseudo());

        jdbcTemplate.update(UPDATE, namedParameters);
    }

    @Override
    public void updateCredit(String pseudo, int points) {
        MapSqlParameterSource namedParameters = new MapSqlParameterSource();
        namedParameters.addValue("pseudo", pseudo);
        namedParameters.addValue("points", points);

        jdbcTemplate.update(UPDATE_CREDIT, namedParameters);
    }
}
