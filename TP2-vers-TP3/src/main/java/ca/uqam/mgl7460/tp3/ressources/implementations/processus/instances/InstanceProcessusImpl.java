package ca.uqam.mgl7460.tp3.ressources.implementations.processus.instances;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.logging.Logger;

import ca.uqam.mgl7460.tp3.ressources.types.domaine.DemandePret;
import ca.uqam.mgl7460.tp3.ressources.types.domaine.Resultat;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionProcessus;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionTache;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionTransition;
import ca.uqam.mgl7460.tp3.ressources.types.processus.instances.EtatProcessus;
import ca.uqam.mgl7460.tp3.ressources.types.processus.instances.EtatTraitement;
import ca.uqam.mgl7460.tp3.ressources.types.processus.instances.ExceptionDefinitionProcessus;
import ca.uqam.mgl7460.tp3.ressources.types.processus.instances.InstanceProcessus;
import ca.uqam.mgl7460.tp3.ressources.types.processus.instances.InstanceTache;
import ca.uqam.mgl7460.tp3.ressources.types.processus.instances.ModeExecution;
import ca.uqam.mgl7460.tp3.ressources.types.utils.Fabrique;

/**
 * Implémentation d'une instance de processus.
 *
 * Rôle :
 * - exécuter concrètement un processus défini par DefinitionProcessus,
 * - orchestrer l'enchaînement des tâches,
 * - gérer l'état du processus et la navigation entre les transitions.
 *
 * TP3 :
 * - support de deux modes d'exécution :
 *   - EXPRESSIONS_LAMBDA (TP2),
 *   - REGLES_DROOLS (TP3).
 */
public class InstanceProcessusImpl implements InstanceProcessus {

    /** Horodatage du démarrage du processus */
    private Instant tempsDemarrage;

    /** Horodatage de la fin du processus */
    private Instant tempsArret;

    /** Identifiant unique de l'instance de processus */
    private final String id;

    /** Demande de prêt traitée par ce processus */
    private final DemandePret demandePret;

    /** Définition statique du processus */
    private final DefinitionProcessus definitionProcessus;

    /** État courant du processus */
    private EtatProcessus etatProcessus;

    /** Tâche actuellement active */
    private InstanceTache tacheCourante;

    /** Logger utilisé pendant l'exécution */
    private Logger logger;

    /**
     * Ensemble des tâches instanciées,
     * indexées par leur définition.
     */
    private final HashMap<DefinitionTache, InstanceTache> taches;

    /**
     * Mode d'exécution du processus.
     * Par défaut : EXPRESSIONS_LAMBDA (compatibilité TP2).
     */
    private ModeExecution modeExecution = ModeExecution.EXPRESSIONS_LAMBDA;

    /**
     * Constructeur simplifié.
     */
    public InstanceProcessusImpl(DefinitionProcessus definitionProcessus,
                                 DemandePret demandePret,
                                 String id) {
        this(id, definitionProcessus, demandePret,
                Logger.getLogger(definitionProcessus.getNom()));
    }

    /** @return identifiant unique de l'instance */
    @Override
    public String getID() {
        return id;
    }

    /**
     * Constructeur principal.
     */
    public InstanceProcessusImpl(String id,
                                 DefinitionProcessus definitionProcessus,
                                 DemandePret demandePret,
                                 Logger logger) {
        this.id = id;
        this.definitionProcessus = definitionProcessus;
        this.demandePret = demandePret;
        this.logger = logger;
        this.taches = new HashMap<>();

        // État initial : prêt à être exécuté
        this.etatProcessus = new EtatProcessus(null, EtatTraitement.PRET);
    }

    /**
     * Constructeur avec choix explicite du mode d'exécution.
     */
    public InstanceProcessusImpl(DefinitionProcessus definitionProcessus,
                                 DemandePret demandePret,
                                 Logger logger,
                                 String id,
                                 ModeExecution mode) {
        this(id, definitionProcessus, demandePret, logger);
        this.modeExecution = mode;
    }

    /** @return demande de prêt associée */
    @Override
    public DemandePret getDemandePret() {
        return demandePret;
    }

    /** @return définition du processus */
    @Override
    public DefinitionProcessus getDefinitionProcessus() {
        return definitionProcessus;
    }

    /** @return état courant du processus */
    @Override
    public EtatProcessus getEtatProcessus() {
        return etatProcessus;
    }

    /** Met à jour l'état du processus */
    @Override
    public void setEtatProcessus(EtatProcessus etatProcessus) {
        this.etatProcessus = etatProcessus;
    }

    /** @return tâche actuellement exécutée */
    @Override
    public InstanceTache getTacheCourante() {
        return tacheCourante;
    }

    /** Définit la tâche courante */
    @Override
    public void setTacheCourante(InstanceTache tacheCourante) {
        this.tacheCourante = tacheCourante;
    }

    /**
     * Démarre l'exécution du processus.
     * Active la première tâche définie.
     */
    @Override
    public void demarrer() throws ExceptionDefinitionProcessus {
        this.setTempsDemarrage(Instant.now());
        this.activerTache(definitionProcessus.getPremiereTache());
    }

    /**
     * Instancie et active une tâche.
     */
    private void activerTache(DefinitionTache definitionTache)
            throws ExceptionDefinitionProcessus {

        InstanceTache instanceTache =
                Fabrique.getSingletonFabrique()
                        .creerInstanceTache(this, definitionTache);

        taches.put(definitionTache, instanceTache);
        setTacheCourante(instanceTache);

        // Passage à l'état ENCOURS
        this.etatProcessus =
                new EtatProcessus(tacheCourante, EtatTraitement.ENCOURS);

        // Exécution de la tâche
        tacheCourante.executer();
    }

    /** @return temps de démarrage */
    @Override
    public Instant getTempsDemarrage() {
        return tempsDemarrage;
    }

    /** Définit le temps de démarrage */
    @Override
    public void setTempsDemarrage(Instant temps) {
        this.tempsDemarrage = temps;
    }

    /** @return temps d'arrêt */
    @Override
    public Instant getTempsArret() {
        return tempsArret;
    }

    /** Définit le temps d'arrêt */
    @Override
    public void setTempsArret(Instant temps) {
        this.tempsArret = temps;
    }

    /**
     * Méthode appelée lorsqu'une tâche se termine.
     * Elle détermine la suite du processus.
     */
    @Override
    public void signalerFinTache(InstanceTache instanceTache)
            throws ExceptionDefinitionProcessus {

        EtatTraitement etatInstance =
                instanceTache.getEtatInstanceTache();

        // ===== CAS 1 : tâche terminée correctement
        if (etatInstance == EtatTraitement.TERMINE) {

            Collection<DefinitionTache> definitionTachesCandidates =
                    new ArrayList<>();

            // Récupérer les transitions sortantes
            Iterator<DefinitionTransition> transitionsSortantes =
                    definitionProcessus.getTransitionsSortantesDe(
                            instanceTache.getDefinitionTache()
                    );

            // Évaluer chaque transition
            while (transitionsSortantes.hasNext()) {
                DefinitionTransition prochaineTransition =
                        transitionsSortantes.next();

                // TP3 : évaluation via Drools ou lambda
                boolean satisfaite =
                        prochaineTransition.caPasse(this);

                if (satisfaite) {
                    definitionTachesCandidates.add(
                            prochaineTransition.getTacheDestination()
                    );
                }
            }

            // Analyse des transitions valides
            switch (definitionTachesCandidates.size()) {

                case 0: // Aucune transition : fin normale
                    this.setEtatProcessus(
                            new EtatProcessus(
                                    instanceTache,
                                    EtatTraitement.TERMINE
                            )
                    );
                    break;

                case 1: // Une seule transition valide
                    DefinitionTache prochaineTache =
                            definitionTachesCandidates.iterator().next();
                    this.activerTache(prochaineTache);
                    break;

                default: // Plusieurs transitions valides → non déterminisme
                    throw new ExceptionDefinitionProcessus(
                            this,
                            definitionTachesCandidates,
                            "Processus non déterministe"
                    );
            }

        } else {
            // ===== CAS 2 : tâche échouée
            this.setEtatProcessus(
                    new EtatProcessus(
                            tacheCourante,
                            EtatTraitement.TERMINE
                    )
            );
            this.demandePret.getResultatTraitement()
                    .setResultat(Resultat.REFUSEE);
        }
    }

    /** @return logger associé */
    @Override
    public Logger getLogger() {
        return logger;
    }

    /** Définit le logger */
    @Override
    public void setLogger(Logger logger) {
        this.logger = logger;
    }

    /** @return mode d'exécution */
    @Override
    public ModeExecution getModeExecution() {
        return modeExecution;
    }

    /** Définit le mode d'exécution */
    @Override
    public void setModeExecution(ModeExecution mode) {
        this.modeExecution = mode;
    }
}
