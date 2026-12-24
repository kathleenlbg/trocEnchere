package fr.eni.projet.trocencherenew.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

import javax.sql.DataSource;

@Configuration
public class SecurityConfig {

    @Bean
    /**
     * Récupération des utilisateurs de l'application via la base de données
     */
     UserDetailsManager userDetailsManager(DataSource datasource) {
        JdbcUserDetailsManager jdbcUserDetailsManager = new JdbcUserDetailsManager(datasource);

        jdbcUserDetailsManager.setUsersByUsernameQuery("SELECT pseudo, mot_de_passe, 1 FROM UTILISATEURS WHERE pseudo = ?");

        jdbcUserDetailsManager.setAuthoritiesByUsernameQuery(
                        "SELECT UTILISATEURS.pseudo, ROLES.ROLE FROM UTILISATEURS " +
                        "INNER JOIN ROLES ON UTILISATEURS.administrateur = ROLES.IS_ADMIN " +
                        "WHERE UTILISATEURS.pseudo = ?");

        return jdbcUserDetailsManager;

    }

    /**
     * Restriction des URLs selon la connexion utilisateur
     * l'accès à l'ensemble des pages excepté "/index", "/connexion", "/inscription" nécessitent une connexion
     */
    @Bean
    SecurityFilterChain filterChain (HttpSecurity http) throws Exception{
        http.authorizeHttpRequests(auth -> {
            //url des pages accessibles à tous sans connexion nécessaire
            auth.requestMatchers("/index", "/connexion", "/inscription", "/error", "/").permitAll();
            //images et style css accessible à tous
            auth.requestMatchers("/css/*").permitAll();
            auth.requestMatchers("/images/*").permitAll();
            auth.requestMatchers("/js/*").permitAll();
            //les autres url nécessitent une connexion obligatoire
            auth.anyRequest().authenticated();

        });

        //formulaire par défaut fourni pas Spring
        //http.formLogin(form-> form.defaultSuccessUrl("/index", true));
        /**
         * Connexion au site
         */
        http.formLogin(form-> form
                .loginPage("/connexion")
                .defaultSuccessUrl("/index", true));

        /**
         * Déconnexion du site et suppression des cookies
         */
        http.logout(logout -> logout
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID")
                .logoutRequestMatcher(PathPatternRequestMatcher.withDefaults().matcher("/logout"))
                .logoutSuccessUrl("/")
                .permitAll());
        return http.build();
    }
}

