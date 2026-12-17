package fr.eni.projet.trocencherenew.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import javax.sql.DataSource;

@Configuration
public class SecurityConfig {

    /*@Bean
    /**
     * Récupération des utilisateurs de l'application via la base de données
     */
    /*UserDetailsManager userDetailsManager (DataSource datsource){
        JdbcUserDetailsManager jdbcUserDetailsManager = new JdbcUserDetailsManager(datsource);
        jdbcUserDetailsManager.setUsersByUsernameQuery("SELECT pseudo, mot_de_passse, 1 from UTILISATEURS WHERE pseudo = ? ");
        jdbcUserDetailsManager.setAuthoritiesByUsernameQuery("SELECT UTILISATEURS.pseudo, ROLES.role, FROM UTILSATEURS " +
                                                            "+ INNER JOIN ROLES roles ON UTILISATEUR=ROLES.IS_ADMIN +" +
                                                            " WHERE UTILISATEURS.pseudo = ?");

        return jdbcUserDetailsManager;

    }*/

    /**
     * Restriction des URLs selon la connexion utilisateur
     * l'accès à l'ensemble des pages excepté "/index", "/connexion", "/inscription" nécessitent une connexion
     */
    @Bean
    SecurityFilterChain filterChain (HttpSecurity http) throws Exception{
        http.authorizeHttpRequests(auth -> {
            //url des pages accessibles à tous sans connexion nécessaire
            auth.requestMatchers("/index", "/connexion", "/inscription").permitAll();
            //images et style css accessible à tous
            auth.requestMatchers("/css/*").permitAll();
            auth.requestMatchers("/images/*").permitAll();
            //les autres url nécessitent une connexion obligatoire
            auth.anyRequest().authenticated();

        });

        //formulaire par défaut fourni pas Spring
        http.formLogin(form-> form.defaultSuccessUrl("/index_logged", true));

        return http.build();
    }
}

