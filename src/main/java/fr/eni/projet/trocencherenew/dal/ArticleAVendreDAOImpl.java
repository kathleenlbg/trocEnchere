package fr.eni.projet.trocencherenew.dal;

import fr.eni.projet.trocencherenew.bo.Adresse;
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

    //requête SQL qui permet de lister tous les articles à vendre dont le statut est "en cours"
    private final String FIND_EN_COURS = "SELECT NO_ARTICLE, NOM_ARTICLE, DESCRIPTION, STATUT_ENCHERE, DATE_DEBUT_ENCHERES, DATE_FIN_ENCHERES, PRIX_INITIAL, PRIX_VENTE, ID_UTILISATEUR, NO_CATEGORIE, NO_ADRESSE_RETRAIT "
            + " FROM ARTICLES_A_VENDRE "
            + " WHERE STATUT_ENCHERE IN (0,1) "
            + " AND (:idCategorie = 0 OR NO_CATEGORIE = :idCategorie) "
            + " AND NOM_ARTICLE LIKE :nom";

    //requête SQL pour liste les articles à vendre par vendeur.
    private final String FIND_BY_VENDEUR = "SELECT NO_ARTICLE, NOM_ARTICLE, DESCRIPTION, STATUT_ENCHERE, DATE_DEBUT_ENCHERES, DATE_FIN_ENCHERES, PRIX_INITIAL, PRIX_VENTE, ID_UTILISATEUR, NO_CATEGORIE, NO_ADRESSE_RETRAIT "
            + " FROM ARTICLES_A_VENDRE "
            + " WHERE STATUT_ENCHERE = :status "
            + " AND ID_UTILISATEUR = :vendeur";

    //requête SQL pour lister les articles à vendre par acheteur.
    private final String FIND_BY_ACHETEUR = "SELECT DISTINCT a.NO_ARTICLE, a.NOM_ARTICLE, a.DESCRIPTION, a.STATUT_ENCHERE, a.DATE_DEBUT_ENCHERES, a.DATE_FIN_ENCHERES, a.PRIX_INITIAL, a.PRIX_VENTE, a.ID_UTILISATEUR, a.NO_CATEGORIE, a.NO_ADRESSE_RETRAIT"
        + " FROM ARTICLES_A_VENDRE a INNER JOIN  ENCHERES b on a.no_article = b.no_article"
        + " WHERE a.STATUT_ENCHERE = :status"
        + " AND b.ID_UTILISATEUR = :acheteur";


    //requête SQL qui permet de consulter la vente en renseignant uniquement l'ID (pas d efiltre, la vente est visible même s'il n'y a aucune enchère)
    private static final String FIND_BY_ID = "SELECT NO_ARTICLE, NOM_ARTICLE, DESCRIPTION, STATUT_ENCHERE, DATE_DEBUT_ENCHERES, DATE_FIN_ENCHERES, PRIX_INITIAL, PRIX_VENTE, ID_UTILISATEUR, " +
            "NO_CATEGORIE, NO_ADRESSE_RETRAIT "
            + "FROM ARTICLES_A_VENDRE "
            + "WHERE NO_ARTICLE= :id" ;

    //requete qui permet de lister la création des nouveaux articles
    private static final String INSERT ="INSERT INTO ARTICLES_A_VENDRE " +
            "(NOM_ARTICLE, DESCRIPTION, DATE_DEBUT_ENCHERES, DATE_FIN_ENCHERES, STATUT_ENCHERE, " +
            "PRIX_INITIAL, ID_UTILISATEUR, NO_CATEGORIE, NO_ADRESSE_RETRAIT) " +
            "VALUES (:nom, :description, :dateDebutEncheres, :dateFinEncheres, :statut, " +
            ":prixInitial, :vendeur, :categorie, :retrait )";

    //requête qui permet de lister les articles modifiés
    private final String UPDATE = "UPDATE ARTICLES_A_VENDRE SET NOM_ARTICLE = :nom, DESCRIPTION = :description, " +
            "DATE_DEBUT_ENCHERES =:dateDebutEncheres, DATE_FIN_ENCHERES =:dateFinEncheres, PRIX_INITIAL =:prixInitial, " +
            "NO_CATEGORIE = :idCategorie, NO_ADRESSE_RETRAIT = :idRetrait " +
            "WHERE NO_ARTICLE = :id";

    //requête pour modifier le prix de vente de l'article
    private final String UPDATE_PRIX ="UPDATE ARTICLES_A_VENDRE SET PRIX_VENTE = :montant WHERE NO_ARTICLE = :idArticle";
  
    //requête qui d'annuler une vente et changer son statut
    private final String DELETE = "UPDATE ARTICLES_A_VENDRE SET STATUT_ENCHERE = 100 WHERE NO_ARTICLE = :id";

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

    @Override
    public List<ArticleAVendre> findByVendeur(String vendeur, int status) {

        MapSqlParameterSource namedParameters = new MapSqlParameterSource();
        namedParameters.addValue("vendeur", vendeur);
        namedParameters.addValue("status", status);

        return jdbcTemplate.query(FIND_BY_VENDEUR, namedParameters, new ArticleRowMapper());
    }

    @Override
    public List<ArticleAVendre> findByAcheteur(String acheteur, int status) {
        MapSqlParameterSource namedParameters = new MapSqlParameterSource();
        namedParameters.addValue("acheteur", acheteur);
        namedParameters.addValue("status", status);

        return jdbcTemplate.query(FIND_BY_ACHETEUR, namedParameters, new ArticleRowMapper());
    }

    // pemret l'exécution de la requete SQL en renseignant l'id de l'article
    @Override
    public ArticleAVendre findById(long id) {
        MapSqlParameterSource namedParameters = new MapSqlParameterSource();
        namedParameters.addValue("id", id);
        //retour d'un seul article et non d'une liste
        return jdbcTemplate.queryForObject(FIND_BY_ID, namedParameters, new ArticleRowMapper());
    }

    @Override
    public void create (ArticleAVendre articleAVendre) {
        MapSqlParameterSource namedParameters = new MapSqlParameterSource();
        namedParameters.addValue("nom", articleAVendre.getNom());
        namedParameters.addValue("description", articleAVendre.getDescription());
        namedParameters.addValue("dateDebutEncheres", articleAVendre.getDateDebutEncheres());
        namedParameters.addValue("dateFinEncheres", articleAVendre.getDateFinEncheres());
        namedParameters.addValue("statut", articleAVendre.getStatut());
        namedParameters.addValue("prixInitial", articleAVendre.getPrixInitial());
        namedParameters.addValue("vendeur", articleAVendre.getVendeur().getPseudo());
        namedParameters.addValue("categorie", articleAVendre.getCategorie().getId());
        namedParameters.addValue("retrait", articleAVendre.getRetrait().getId());

        jdbcTemplate.update(INSERT, namedParameters);
    }

    //enregistre les modifications d'un article
    @Override
    public void update(ArticleAVendre articleAVendre) {
        MapSqlParameterSource namedParameters = new MapSqlParameterSource();
        namedParameters.addValue("id", articleAVendre.getId());
        namedParameters.addValue("nom", articleAVendre.getNom());
        namedParameters.addValue("description", articleAVendre.getDescription());
        namedParameters.addValue("dateDebutEncheres", articleAVendre.getDateDebutEncheres());
        namedParameters.addValue("dateFinEncheres", articleAVendre.getDateFinEncheres());
        namedParameters.addValue("prixInitial", articleAVendre.getPrixInitial());
        namedParameters.addValue("idCategorie", articleAVendre.getCategorie().getId());
        namedParameters.addValue("idRetrait", articleAVendre.getRetrait().getId());

        jdbcTemplate.update(UPDATE, namedParameters);
    }

    @Override
    public void updatePrix(long idArticle, int montant) {
        MapSqlParameterSource namedParameters = new MapSqlParameterSource();
        namedParameters.addValue("idArticle", idArticle);
        namedParameters.addValue("montant", montant);

        jdbcTemplate.update(UPDATE_PRIX, namedParameters);
    }
    
    @Override
    public void delete (long id) {
        MapSqlParameterSource namedParameters = new MapSqlParameterSource();
        namedParameters.addValue("id", id);
      
        jdbcTemplate.update(DELETE, namedParameters);
    }
    
     //Transforme une ligne de résultat SQL en objet ArticleAVendre
    static class ArticleRowMapper implements RowMapper<ArticleAVendre> {
        @Override
        public ArticleAVendre mapRow(ResultSet rs, int rowNum) throws SQLException {
            ArticleAVendre article = new ArticleAVendre();
            article.setId(rs.getLong("NO_ARTICLE"));
            article.setNom(rs.getString("NOM_ARTICLE"));
            article.setDateFinEncheres(rs.getDate("DATE_FIN_ENCHERES").toLocalDate());
            article.setDateDebutEncheres(rs.getDate("DATE_DEBUT_ENCHERES").toLocalDate());
            article.setPrixInitial(rs.getInt("PRIX_INITIAL"));
            article.setPrixVente(rs.getInt("PRIX_VENTE")); // NULL en base => 0
            article.setDescription(rs.getString("DESCRIPTION"));
            article.setStatut(rs.getInt("STATUT_ENCHERE"));

            // Le vendeur : on ne connaît que son pseudo
            Utilisateur vendeur = new Utilisateur();
            vendeur.setPseudo(rs.getString("ID_UTILISATEUR"));
            article.setVendeur(vendeur);

            // La catégorie : on ne connaît que son numéro
            Categorie categorie = new Categorie();
            categorie.setId(rs.getLong("NO_CATEGORIE"));
            article.setCategorie(categorie);

            // L'adresse de retrait : on ne connaît que son numéro
            Adresse retrait = new Adresse();
            retrait.setId(rs.getLong("NO_ADRESSE_RETRAIT"));
            article.setRetrait(retrait);

            return article;
        }
    }
}
