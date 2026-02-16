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
 * Implémentation concrète de l'interface InstanceTache.
 * 
 * Cette classe représente l'exécution d'une tâche particulière dans le cadre
 * d'une instance de processus. Elle est responsable de:
 * - exécuter le traitement associé à la définition de tâche
 * - mettre à jour l'état de la demande de prêt
 * - signaler la fin de l'exécution au processus englobant
 * 
 * L'exécution peut se faire soit via des expressions lambda (TP2),
 * soit via des règles Drools (TP3), selon le mode d'exécution du processus.
 */
public class InstanceTacheImpl implements InstanceTache {

    private final String id;

    private final DefinitionTache definitionTache;
    private final InstanceProcessus processusEnglobant;
    private DemandePret demandePret;

    private EtatTraitement etatTraitementInstanceTache;

    // Constructeur utilisé par la Fabrique (avec ID)
    public InstanceTacheImpl(String id, DefinitionTache definitionTache, InstanceProcessus processusEnglobant) {
        this.id = id;
        this.definitionTache = definitionTache;
        this.processusEnglobant = processusEnglobant;
        this.demandePret = processusEnglobant.getDemandePret();
        this.etatTraitementInstanceTache = EtatTraitement.PRET;
    }

    // (Optionnel) Ancien constructeur TP2 — tu peux le garder temporairement si du code l’appelle encore
    public InstanceTacheImpl(DefinitionTache definitionTache, InstanceProcessus processusEnglobant) {
        this("INSTTAC0", definitionTache, processusEnglobant);
    }


    @Override
    public DefinitionTache getDefinitionTache() {
        return definitionTache;
    }

    @Override
    public EtatTraitement getEtatInstanceTache() {
        return etatTraitementInstanceTache;
    }

    @Override
    public void setEtatInstanceTache(EtatTraitement etat) {
        this.etatTraitementInstanceTache = etat;
    }

    @Override
    public InstanceProcessus getProcessusEnglobant() {
        return processusEnglobant;
    }

    @Override
    public DemandePret getDemandePret() {
        return demandePret;
    }

    @Override
    public void setDemandePret(DemandePret demande) {
        this.demandePret = demande;
    }

    @Override
    public void executer() throws ExceptionDefinitionProcessus {
        ModeExecution mode = this.processusEnglobant.getModeExecution();

        if (mode == ModeExecution.EXPRESSIONS_LAMBDA) {
            this.executerExpressionsLambda();
        } else if (mode == ModeExecution.REGLES_DROOLS) {
            this.executerRegles();
        }

        this.processusEnglobant.signalerFinTache(this);
    }

    private void executerExpressionsLambda() {

        TraitementTache traitementTache = definitionTache.getTraitementTache();

        boolean succes = traitementTache.traiteDemandePret(demandePret, processusEnglobant.getLogger());
        this.setEtatInstanceTache(EtatTraitement.TERMINE);

        Resultat ancienResultat = demandePret.getResultatTraitement().getResultat();

        if (succes) {
            if ((ancienResultat == Resultat.ACCEPTEE) || (ancienResultat == Resultat.NONDETERMINE))
                demandePret.getResultatTraitement().setResultat(Resultat.ACCEPTEE);
        } else {
            demandePret.getResultatTraitement().setResultat(Resultat.REFUSEE);
            demandePret.getResultatTraitement().ajouteMessage("Échec de la tâche: " + this.definitionTache.getNom());
        }
    }

    private void executerRegles() {


        // 1. nom du fichier des regles
        String nomFichierRegles = definitionTache.getNomFichierRegles();

        // 2. Executer les regles
        KieSession kieSession = UtilitaireRegles.getKieSessionPourFichier(nomFichierRegles);
        kieSession.insert(this.getDemandePret());

        try {
            kieSession.fireAllRules();
        } finally {
            kieSession.dispose();
        }

        this.setEtatInstanceTache(EtatTraitement.TERMINE);
    }
}
