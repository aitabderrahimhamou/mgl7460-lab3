package ca.uqam.mgl7460.tp3.ressources.implementations.processus.instances;

import org.kie.api.runtime.KieSession;

import ca.uqam.mgl7460.tp3.ressources.drools.UtilitaireRegles;
import ca.uqam.mgl7460.tp3.ressources.types.domaine.DemandePret;
import ca.uqam.mgl7460.tp3.ressources.types.domaine.Resultat;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionTache;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.TraitementTache;
import ca.uqam.mgl7460.tp3.ressources.types.processus.instances.EtatTraitement;
import ca.uqam.mgl7460.tp3.ressources.types.processus.instances.ExceptionDefinitionProcessus;
import ca.uqam.mgl7460.tp3.ressources.types.processus.instances.InstanceProcessus;
import ca.uqam.mgl7460.tp3.ressources.types.processus.instances.InstanceTache;
import ca.uqam.mgl7460.tp3.ressources.types.processus.instances.ModeExecution;

/**
 * Implémentation d'une instance de tâche (exécution concrète d'une DefinitionTache).
 *
 * Rôle :
 * - représenter une tâche "en cours d'exécution" dans une instance de processus,
 * - exécuter la logique associée à la tâche selon le mode choisi :
 *   - EXPRESSIONS_LAMBDA (TP2) : TraitementTache en Java,
 *   - REGLES_DROOLS (TP3) : exécution d’un fichier .drl via Drools.
 *
 * Remarque :
 * - L'instance de tâche n'enchaîne pas elle-même la suite du workflow :
 *   elle signale sa fin au processus englobant qui choisit la transition suivante.
 */
public class InstanceTacheImpl implements InstanceTache {

    /** Identifiant unique de l'instance de tâche (obligatoire TP3 / REST) */
    private final String id;

    /** Définition statique (le "modèle") de la tâche */
    private final DefinitionTache definitionTache;

    /** Processus auquel cette tâche appartient */
    private final InstanceProcessus processusEnglobant;

    /** Demande de prêt manipulée par la tâche */
    private DemandePret demandePret;

    /** État de traitement de la tâche (PRET, ENCOURS, TERMINE, etc.) */
    private EtatTraitement etatTraitementInstanceTache;

    /**
     * Constructeur utilisé par la Fabrique (avec ID).
     * Initialise l'état à PRET et récupère la demande de prêt du processus.
     */
    public InstanceTacheImpl(String id,
                             DefinitionTache definitionTache,
                             InstanceProcessus processusEnglobant) {
        this.id = id;
        this.definitionTache = definitionTache;
        this.processusEnglobant = processusEnglobant;

        // La tâche travaille sur la demande de prêt associée au processus
        this.demandePret = processusEnglobant.getDemandePret();

        // État initial : prêt à exécuter
        this.etatTraitementInstanceTache = EtatTraitement.PRET;
    }

    /**
     * (Optionnel) Ancien constructeur TP2.
     * Peut être conservé temporairement si du code plus ancien l'appelle encore.
     */
    public InstanceTacheImpl(DefinitionTache definitionTache,
                             InstanceProcessus processusEnglobant) {
        this("INSTTAC0", definitionTache, processusEnglobant);
    }

    /** @return identifiant unique de l'instance */
    @Override
    public String getID() {
        return id;
    }

    /** @return définition associée à l'instance */
    @Override
    public DefinitionTache getDefinitionTache() {
        return definitionTache;
    }

    /** @return état courant de la tâche */
    @Override
    public EtatTraitement getEtatInstanceTache() {
        return etatTraitementInstanceTache;
    }

    /** Met à jour l'état de la tâche */
    @Override
    public void setEtatInstanceTache(EtatTraitement etat) {
        this.etatTraitementInstanceTache = etat;
    }

    /** @return processus parent */
    @Override
    public InstanceProcessus getProcessusEnglobant() {
        return processusEnglobant;
    }

    /** @return demande de prêt associée */
    @Override
    public DemandePret getDemandePret() {
        return demandePret;
    }

    /** Permet de remplacer la demande traitée (si nécessaire) */
    @Override
    public void setDemandePret(DemandePret demande) {
        this.demandePret = demande;
    }

    /**
     * Exécute la tâche selon le mode du processus.
     * Après exécution, notifie le processus que la tâche est terminée.
     */
    @Override
    public void executer() throws ExceptionDefinitionProcessus {
        ModeExecution mode = this.processusEnglobant.getModeExecution();

        // Choix du moteur d'exécution (TP2 vs TP3)
        if (mode == ModeExecution.EXPRESSIONS_LAMBDA) {
            this.executerExpressionsLambda();
        } else if (mode == ModeExecution.REGLES_DROOLS) {
            this.executerRegles();
        }

        // Le processus prend ensuite la décision sur la transition suivante
        this.processusEnglobant.signalerFinTache(this);
    }

    /**
     * Exécution en mode TP2 : logique codée en Java via TraitementTache.
     *
     * - traiteDemandePret(...) renvoie true/false (succès/échec)
     * - met à jour ResultatTraitement (ACCEPTEE/REFUSEE) selon le résultat
     */
    private void executerExpressionsLambda() {

        TraitementTache traitementTache = definitionTache.getTraitementTache();

        // Exécuter la logique métier Java
        boolean succes = traitementTache.traiteDemandePret(
                demandePret,
                processusEnglobant.getLogger()
        );

        // La tâche est considérée terminée (même en cas d'échec)
        this.setEtatInstanceTache(EtatTraitement.TERMINE);

        // Évaluer l'état existant (ne pas écraser une décision déjà REFUSEE, etc.)
        Resultat ancienResultat = demandePret.getResultatTraitement().getResultat();

        if (succes) {
            // Si rien n'était refusé, on accepte
            if ((ancienResultat == Resultat.ACCEPTEE) || (ancienResultat == Resultat.NONDETERMINE)) {
                demandePret.getResultatTraitement().setResultat(Resultat.ACCEPTEE);
            }
        } else {
            // En cas d’échec : refuser + ajouter un message explicatif
            demandePret.getResultatTraitement().setResultat(Resultat.REFUSEE);
            demandePret.getResultatTraitement().ajouteMessage(
                    "Échec de la tâche: " + this.definitionTache.getNom()
            );
        }
    }

    /**
     * Exécution en mode TP3 : logique codée en règles Drools.
     *
     * Principe :
     * - on récupère le nom du fichier .drl depuis la définition de la tâche,
     * - on charge une KieSession via UtilitaireRegles,
     * - on insère les faits nécessaires (ici la DemandePret),
     * - on exécute fireAllRules(),
     * - les règles modifient directement l'objet DemandePret / ResultatTraitement.
     */
    private void executerRegles() {

        // 1) Nom du fichier de règles Drools associé à la tâche
        String nomFichierRegles = definitionTache.getNomFichierRegles();

        // 2) Charger et exécuter les règles
        KieSession kieSession = UtilitaireRegles.getKieSessionPourFichier(nomFichierRegles);

        // Insérer les faits consommés par les règles
        kieSession.insert(this.getDemandePret());

        try {
            // Exécution des règles
            kieSession.fireAllRules();
        } finally {
            // Toujours libérer la session
            kieSession.dispose();
        }

        // La tâche est terminée après l’exécution des règles
        this.setEtatInstanceTache(EtatTraitement.TERMINE);
    }
}
