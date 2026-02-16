package ca.uqam.mgl7460.tp3.ressources.implementations.processus.definitions;

import ca.uqam.mgl7460.tp3.ressources.drools.UtilitaireRegles;
import ca.uqam.mgl7460.tp3.ressources.implementations.utils.exceptions.TransitionEvaluationException;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.ConditionTransition;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionTache;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionTransition;
import ca.uqam.mgl7460.tp3.ressources.types.processus.instances.InstanceProcessus;
import ca.uqam.mgl7460.tp3.ressources.types.processus.instances.ResultatTransition;
import org.kie.api.runtime.KieSession;

import java.util.logging.Logger;

/**
 * Implémentation d'une transition entre deux tâches d'un processus.
 *
 * Rôle :
 * - relier une tâche source à une tâche destination,
 * - déterminer si la transition est franchissable ou non,
 *   selon une condition (lambda TP2) ou un fichier de règles Drools (TP3).
 *
 * TP3 :
 * - la logique de décision est externalisée dans Drools,
 * - la transition évalue son passage via la méthode caPasse(...).
 */
public class DefinitionTransitionImpl implements DefinitionTransition {

    /** Tâche source de la transition */
    private final DefinitionTache tacheSource;

    /** Tâche destination de la transition */
    private final DefinitionTache tacheDestination;

    /**
     * Condition lambda héritée du TP2.
     * Conservée pour compatibilité, mais non prioritaire en TP3.
     */
    private final ConditionTransition conditionTransition;

    /** Identifiant unique de la transition */
    private final String id;

    /**
     * Nom du fichier de règles Drools associé à la transition.
     * S'il est présent, l'évaluation se fait via Drools.
     */
    private String nomFichierRegles;

    /**
     * Constructeur principal.
     */
    public DefinitionTransitionImpl(DefinitionTache source,
                                    DefinitionTache destination,
                                    ConditionTransition conditionTransition,
                                    String id) {
        this.tacheSource = source;
        this.tacheDestination = destination;
        this.conditionTransition = conditionTransition;
        this.id = id;
    }

    /** @return identifiant unique de la transition */
    @Override
    public String getID() {
        return id;
    }

    /** @return tâche source de la transition */
    @Override
    public DefinitionTache getTachesource() {
        return tacheSource;
    }

    /** @return tâche destination de la transition */
    @Override
    public DefinitionTache getTacheDestination() {
        return tacheDestination;
    }

    /** @return condition lambda associée (TP2) */
    @Override
    public ConditionTransition getConditionTransition() {
        return conditionTransition;
    }

    /** @return nom du fichier de règles Drools */
    @Override
    public String getNomFichierRegles() {
        return nomFichierRegles;
    }

    /** Associe un fichier de règles Drools à la transition */
    @Override
    public void setNomFichierRegles(String nomFichierRegles) {
        this.nomFichierRegles = nomFichierRegles;
    }

    /**
     * Évalue si la transition peut être franchie pour une instance de processus.
     *
     * @param instanceProcessus instance en cours d'exécution
     * @return true si la transition est satisfaite
     */
    @Override
    public boolean caPasse(InstanceProcessus instanceProcessus) {

        // Sécurité : aucune transition possible sans instance valide
        if (instanceProcessus == null) return false;

        // ===== CAS 1 : aucun fichier de règles => fallback TP2 (lambda)
        if (nomFichierRegles == null || nomFichierRegles.trim().isEmpty()) {

            if (conditionTransition == null) return false;

            return conditionTransition.isTransitionOK(
                    instanceProcessus.getTacheCourante(),
                    instanceProcessus.getDemandePret()
            );
        }

        // ===== CAS 2 : fichier de règles Drools (TP3)
        KieSession kieSession = null;
        try {
            // Charger la session Drools correspondant au fichier
            kieSession = UtilitaireRegles.getKieSessionPourFichier(nomFichierRegles);

            // Objet résultat utilisé par les règles
            ResultatTransition resultat = new ResultatTransition();

            // Initialiser le résultat à false par défaut
            initialiserResultat(resultat);

            // Injecter les faits dans le moteur de règles
            kieSession.insert(instanceProcessus);
            kieSession.insert(resultat);

            // Exécuter les règles
            kieSession.fireAllRules();

            // Le verdict final est stocké dans ResultatTransition
            return resultat.isOk();

        } catch (Exception e) {
            // Encapsulation propre des erreurs Drools
            throw new TransitionEvaluationException(
                    "Erreur lors de l'évaluation Drools de la transition (fichier: "
                            + nomFichierRegles + ")",
                    e
            );
        } finally {
            // Libération systématique de la session Drools
            if (kieSession != null) {
                try { kieSession.dispose(); } catch (Exception ignored) {}
            }
        }
    }

    /**
     * Initialise l'objet ResultatTransition.
     * Par défaut, une transition est considérée comme non valide.
     */
    private void initialiserResultat(ResultatTransition resultat) {
        try {
            resultat.getClass()
                    .getMethod("setOk", boolean.class)
                    .invoke(resultat, false);
        } catch (Exception e) {
            Logger.getLogger(DefinitionTransition.class.getName())
                    .severe(e.getMessage());
        }
    }
}
