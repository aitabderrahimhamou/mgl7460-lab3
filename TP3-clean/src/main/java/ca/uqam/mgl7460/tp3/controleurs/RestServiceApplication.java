package ca.uqam.mgl7460.tp3.controleurs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Classe principale de l'application Spring Boot.
 * 
 * Cette classe est le point d'entrée de l'application REST qui expose
 * les services de traitement de demandes de prêt hypothécaire.
 * Elle démarre le conteneur Spring et configure automatiquement
 * les composants de l'application.
 */
@SpringBootApplication
public class RestServiceApplication {

	/**
	 * Point d'entrée de l'application Spring Boot.
	 * Cette méthode démarre le serveur web embarqué et
	 * initialise le contexte Spring.
	 * @param args les arguments de ligne de commande
	 */
	public static void main(String[] args) {
		System.out.println("Startimg SPRING application ");
		SpringApplication.run(RestServiceApplication.class, args);
	}

}
