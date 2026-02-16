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
 * Implémentation concrète de l'interface InstanceProcessus.
 * 
 * Cette classe représente une exécution particulière d'un modèle de processus
 * (DefinitionProcessus) sur une demande de prêt spécifique.
 * 
 * L'instance de processus gère:
 * - le parcours du graphe de tâches
 * - l'instanciation et l'exécution des tâches
 * - l'évaluation des transitions pour déterminer la tâche suivante
 * - le mode d'exécution (EXPRESSIONS_LAMBDA ou REGLES_DROOLS)
 */
public class InstanceProcessusImpl implements InstanceProcessus {

    private Instant tempsDemarrage;
    private Instant tempsArret;
    private final String id;
    private final DemandePret demandePret;
    private final DefinitionProcessus definitionProcessus;

    private EtatProcessus etatProcessus;
    private InstanceTache tacheCourante;

    private Logger logger;

    private final HashMap<DefinitionTache, InstanceTache> taches;

    /**
     * mode d'exécution du processus. Par défaut, c'est EXPRESSIONS_LAMBDA
     */
    private ModeExecution modeExecution = ModeExecution.EXPRESSIONS_LAMBDA;

    public InstanceProcessusImpl(DefinitionProcessus definitionProcessus, DemandePret demandePret, String id) {
        this(id, definitionProcessus, demandePret, Logger.getLogger(definitionProcessus.getNom()));
    }

    @Override
    public String getID() {
        return id;
    }

    public InstanceProcessusImpl(String id, DefinitionProcessus definitionProcessus, DemandePret demandePret, Logger logger) {
        this.id = id;
        this.definitionProcessus = definitionProcessus;
        this.demandePret = demandePret;
        this.logger = logger;
        this.taches = new HashMap<>();
        this.etatProcessus = new EtatProcessus(null, EtatTraitement.PRET);
    }

    public InstanceProcessusImpl(DefinitionProcessus definitionProcessus, DemandePret demandePret, Logger logger, String id, ModeExecution mode) {
        this(id, definitionProcessus, demandePret, logger);
        this.modeExecution = mode;
    }

    @Override
    public DemandePret getDemandePret() {
        return demandePret;
    }


    @Override
    public DefinitionProcessus getDefinitionProcessus() {
        return definitionProcessus;
    }

    @Override
    public EtatProcessus getEtatProcessus() {
        return etatProcessus;
    }

    @Override
    public void setEtatProcessus(EtatProcessus etatProcessus) {
        this.etatProcessus = etatProcessus;
    }

    @Override
    public InstanceTache getTacheCourante() {
        return tacheCourante;
    }

    @Override
    public void setTacheCourante(InstanceTache tacheCourante) {
        this.tacheCourante = tacheCourante;
    }

    @Override
    public void demarrer() throws ExceptionDefinitionProcessus {
        this.setTempsDemarrage(Instant.now());
        this.activerTache(definitionProcessus.getPremiereTache());
    }

    private void activerTache(DefinitionTache definitionTache) throws ExceptionDefinitionProcessus {
        InstanceTache instanceTache = Fabrique.getSingletonFabrique().creerInstanceTache(this, definitionTache);
        taches.put(definitionTache, instanceTache);
        setTacheCourante(instanceTache);
        this.etatProcessus = new EtatProcessus(tacheCourante, EtatTraitement.ENCOURS);
        tacheCourante.executer();
    }

    @Override
    public Instant getTempsDemarrage() {
        return tempsDemarrage;
    }

    @Override
    public void setTempsDemarrage(Instant temps) {
        this.tempsDemarrage = temps;
    }

    @Override
    public Instant getTempsArret() {
        return tempsArret;
    }

    @Override
    public void setTempsArret(Instant temps) {
        this.tempsArret = temps;
    }

    @Override
    public void signalerFinTache(InstanceTache instanceTache) throws ExceptionDefinitionProcessus {

        EtatTraitement etatInstance = instanceTache.getEtatInstanceTache();

        if (etatInstance == EtatTraitement.TERMINE) {
            Collection<DefinitionTache> definitionTachesCandidates = new ArrayList<>();

            Iterator<DefinitionTransition> transitionsSortantes =
                    definitionProcessus.getTransitionsSortantesDe(instanceTache.getDefinitionTache());

            while (transitionsSortantes.hasNext()) {
                DefinitionTransition prochaineTransition = transitionsSortantes.next();

                // TP3 : l'évaluation des transitions ne se fait plus via lambdas,
                // mais via DefinitionTransition.caPasse(...) (Drools)
                boolean satisfaite = prochaineTransition.caPasse(this);

                if (satisfaite) {
                    definitionTachesCandidates.add(prochaineTransition.getTacheDestination());
                }
            }

            switch (definitionTachesCandidates.size()) {
                case 0: {
                    this.setEtatProcessus(new EtatProcessus(instanceTache, EtatTraitement.TERMINE));
                    break;
                }
                case 1: {
                    DefinitionTache prochaineTache = definitionTachesCandidates.iterator().next();
                    this.activerTache(prochaineTache);
                    break;
                }
                default: {
                    throw new ExceptionDefinitionProcessus(this, definitionTachesCandidates, "Processus non déterministe");
                }
            }

        } else {
            this.setEtatProcessus(new EtatProcessus(tacheCourante, EtatTraitement.TERMINE));
            this.demandePret.getResultatTraitement().setResultat(Resultat.REFUSEE);
        }
    }

    @Override
    public Logger getLogger() {
        return logger;
    }

    @Override
    public void setLogger(Logger logger) {
        this.logger = logger;
    }

    @Override
    public ModeExecution getModeExecution() {
        return modeExecution;
    }

    @Override
    public void setModeExecution(ModeExecution mode) {
        this.modeExecution = mode;
    }
}
