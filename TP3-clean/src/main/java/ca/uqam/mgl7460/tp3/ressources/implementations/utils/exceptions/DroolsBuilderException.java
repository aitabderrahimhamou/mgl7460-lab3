package ca.uqam.mgl7460.tp3.ressources.implementations.utils.exceptions;

/**
 * Exception lancée lorsqu'une erreur survient lors de la construction
 * ou de la compilation des règles Drools.
 * 
 * Cette exception est de type RuntimeException car les erreurs de compilation
 * Drools sont généralement des erreurs de programmation plutôt que des
 * erreurs récupérables.
 */
public class DroolsBuilderException extends RuntimeException {

    /**
     * Constructeur de l'exception avec un message descriptif
     * @param message le message décrivant l'erreur de construction Drools
     */
    public DroolsBuilderException(String message) {
        super(message);
    }
}
