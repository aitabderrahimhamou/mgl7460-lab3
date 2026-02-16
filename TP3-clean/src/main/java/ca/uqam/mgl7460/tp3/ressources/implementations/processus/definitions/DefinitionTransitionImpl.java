package ca.uqam.mgl7460.tp3.ressources.implementations.processus.definitions;

import ca.uqam.mgl7460.tp3.ressources.drools.UtilitaireRegles;
import ca.uqam.mgl7460.tp3.ressources.implementations.utils.exceptions.TransitionEvaluationException;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.ConditionTransition;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionTache;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionTransition;
import ca.uqam.mgl7460.tp3.ressources.types.processus.instances.InstanceProcessus;
import org.kie.api.runtime.KieSession;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Logger;

/**
 * Implémentation concrète de l'interface DefinitionTransition.
 * 
 * Cette classe représente une transition entre deux tâches dans un processus.
 * Une transition est caractérisée par:
 * - une tâche source
 * - une tâche destination
 * - une condition de franchissement (lambda ou règles Drools)
 * 
 * @TP3: En TP3, l'évaluation des transitions se fait via des règles Drools.
 * L'ancien mécanisme lambda est conservé pour compatibilité (fallback).
 */
public class DefinitionTransitionImpl implements DefinitionTransition {

    private final DefinitionTache tacheSource;
    private final DefinitionTache tacheDestination;

    // TP2 : ancien mécanisme (lambda). On le garde pour compatibilité,
    // mais en TP3 il ne doit plus servir à décider des transitions.
    private final ConditionTransition conditionTransition;

    private final String id;
    private String nomFichierRegles;

    public DefinitionTransitionImpl(DefinitionTache source,
                                    DefinitionTache destination,
                                    ConditionTransition conditionTransition,
                                    String id) {
        this.tacheSource = source;
        this.tacheDestination = destination;
        this.conditionTransition = conditionTransition;
        this.id = id;
    }


    @Override
    public String getID() {
        return id;
    }

    @Override
    public DefinitionTache getTachesource() {
        return tacheSource;
    }

    @Override
    public DefinitionTache getTacheDestination() {
        return tacheDestination;
    }

    @Override
    public ConditionTransition getConditionTransition() {
        return conditionTransition;
    }

    @Override
    public String getNomFichierRegles() {
        return nomFichierRegles;
    }

    @Override
    public void setNomFichierRegles(String nomFichierRegles) {
        this.nomFichierRegles = nomFichierRegles;
    }


    @Override
    public boolean caPasse(InstanceProcessus instanceProcessus) {
        // Sécurité
        if (instanceProcessus == null) return false;

        // Si un fichier de règles Drools est défini, l'utiliser
        if (nomFichierRegles != null && !nomFichierRegles.trim().isEmpty()) {
            KieSession kieSession = null;
            try {
                kieSession = UtilitaireRegles.getKieSessionPourFichier(nomFichierRegles);

                // Utiliser AtomicBoolean comme indicateur de résultat (comme dans les règles DRL)
                AtomicBoolean resultat = new AtomicBoolean(false);

                kieSession.insert(instanceProcessus.getDemandePret());
                kieSession.insert(resultat);
                kieSession.fireAllRules();

                return resultat.get();

            } catch (Exception e) {
                throw new TransitionEvaluationException(
                        "Erreur lors de l'évaluation Drools de la transition (fichier: " + nomFichierRegles + ")",
                        e
                );
            } finally {
                if (kieSession != null) {
                    try { kieSession.dispose(); } catch (Exception ignored) {}
                }
            }
        }

        // Fallback sur l'ancien mécanisme lambda si pas de fichier de règles
        if (conditionTransition != null) {
            return conditionTransition.isTransitionOK(instanceProcessus.getTacheCourante(),
                    instanceProcessus.getDemandePret());
        }
        return true;
    }
}
