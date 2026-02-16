package ca.uqam.mgl7460.tp3.ressources.implementations.processus.definitions;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;

import ca.uqam.mgl7460.tp3.ressources.types.domaine.DemandePret;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.ConditionTransition;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionProcessus;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionTache;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionTransition;
import ca.uqam.mgl7460.tp3.ressources.types.processus.instances.InstanceTache;
import ca.uqam.mgl7460.tp3.ressources.types.utils.Fabrique;

/**
 * Implémentation d'une définition de processus (workflow).
 *
 * Rôle métier :
 * - définir l’enchaînement des tâches à exécuter,
 * - gérer les transitions conditionnelles entre les tâches,
 * - identifier la tâche initiale et les tâches finales.
 *
 * TP3 :
 * - ressource "REST-ready" (ID String obligatoire),
 * - manipulée via le DefinitionProcessusBuilder,
 * - utilisée pour instancier et exécuter des processus.
 */
public class DefinitionProcessusImpl implements DefinitionProcessus {

    /** Ensemble des tâches appartenant au processus */
    private Collection<DefinitionTache> taches;

    /** Identifiant unique du processus */
    private final String id;

    /** Tâche initiale du processus */
    private DefinitionTache premiereTache;

    /**
     * Transitions sortantes indexées par tâche source.
     * Clé   : tâche source
     * Valeur: collection de transitions sortantes
     */
    private HashMap<DefinitionTache, Collection<DefinitionTransition>> transitions;

    /** Nom lisible du processus */
    private String nom;

    /** Description fonctionnelle du processus */
    private String description;

    /**
     * Constructeur principal.
     * Initialise les collections internes.
     */
    public DefinitionProcessusImpl(String id, String nom, String description) {
        this.id = id;
        this.nom = nom;
        this.description = description;
        this.taches = new ArrayList<>();
        this.transitions = new HashMap<>();
    }

    /** @return identifiant unique du processus */
    @Override
    public String getID() {
        return id;
    }

    /** @return itérateur sur les tâches du processus */
    @Override
    public Iterator<DefinitionTache> getTaches() {
        return taches.iterator();
    }

    /**
     * Ajoute une tâche à la définition du processus.
     * Ne définit pas automatiquement la tâche initiale.
     */
    @Override
    public void ajouteTache(DefinitionTache definitionTache) {
        taches.add(definitionTache);
    }

    /**
     * Ajoute une transition existante au processus.
     * La transition est indexée par sa tâche source.
     */
    @Override
    public void ajouteTransition(DefinitionTransition definitionTransition) {

        // 1) Récupérer les transitions sortantes de la tâche source
        Collection<DefinitionTransition> transitionsPourSource =
                transitions.get(definitionTransition.getTachesource());

        // 2) Si aucune transition n'existe encore pour cette source, créer la collection
        if (transitionsPourSource == null) {
            transitionsPourSource = new ArrayList<>();
            transitions.put(definitionTransition.getTachesource(), transitionsPourSource);
        }

        // 3) Ajouter la transition à la liste des transitions sortantes
        transitionsPourSource.add(definitionTransition);
    }

    /**
     * Crée et ajoute une transition entre deux tâches.
     * Si aucune condition n'est fournie, la transition est inconditionnelle.
     */
    @Override
    public DefinitionTransition ajouteTransition(DefinitionTache tacheSource,
                                                 DefinitionTache tacheDestination,
                                                 ConditionTransition... conditions) {

        // 1) Déterminer la condition de transition
        ConditionTransition conditionTransition;
        if (conditions != null) {
            conditionTransition = conditions[0];
        } else {
            // Condition par défaut : toujours vraie
            conditionTransition =
                    (InstanceTache source, DemandePret demande) -> true;
        }

        // 2) Créer la transition via la Fabrique
        DefinitionTransition transition =
                Fabrique.getSingletonFabrique()
                        .creerDefinitionTransition(
                                tacheSource,
                                tacheDestination,
                                conditionTransition
                        );

        // 3) Ajouter la transition au processus
        this.ajouteTransition(transition);

        // 4) Retourner la transition créée
        return transition;
    }

    /**
     * @return les transitions sortantes d'une tâche donnée.
     * Si aucune transition n'existe, retourne un itérateur vide.
     */
    @Override
    public Iterator<DefinitionTransition> getTransitionsSortantesDe(DefinitionTache tache) {
        Collection<DefinitionTransition> transitionsSortantes = transitions.get(tache);
        if (transitionsSortantes != null) return transitionsSortantes.iterator();
        return new ArrayList<DefinitionTransition>().iterator();
    }

    /** @return tâche initiale du processus */
    @Override
    public DefinitionTache getPremiereTache() {
        return premiereTache;
    }

    /**
     * Définit la tâche initiale.
     * Si la tâche n'est pas encore présente dans le processus,
     * elle est ajoutée automatiquement.
     */
    @Override
    public void setPremiereTache(DefinitionTache tache) {
        if (!taches.contains(tache)) ajoutePremiereTache(tache);
        else this.premiereTache = tache;
    }

    /** @return nom du processus */
    @Override
    public String getNom() {
        return nom;
    }

    /** @return description du processus */
    @Override
    public String getDescription() {
        return description;
    }

    /** Met à jour la description du processus */
    @Override
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Indique si une tâche est finale.
     * Une tâche est finale si aucune transition ne sort d'elle.
     */
    @Override
    public boolean isTacheFinale(DefinitionTache tache) {
        return ((transitions.get(tache) == null)
                || (transitions.get(tache).isEmpty()));
    }

    /**
     * Ajoute une tâche et la définit comme première tâche.
     */
    @Override
    public void ajoutePremiereTache(DefinitionTache tache) {
        if (!taches.contains(tache)) taches.add(tache);
        setPremiereTache(tache);
    }
}
