package ca.uqam.mgl7460.tp3.ressources.implementations.utils.exceptions;

/**
 * Exception lancée lorsqu'une erreur survient lors de l'évaluation
 * d'une condition de transition entre tâches dans un processus.
 * 
 * Cette exception est typiquement lancée quand l'exécution des règles
 * Drools pour déterminer si une transition est franchissable échoue.
 */
public class TransitionEvaluationException extends RuntimeException {

    /**
     * Constructeur de l'exception avec un message descriptif et la cause originale
     * @param message le message décrivant l'erreur d'évaluation de transition
     * @param cause l'exception originale qui a causé cette erreur
     */
    public TransitionEvaluationException(String message, Throwable cause) {
        super(message, cause);
    }
}


