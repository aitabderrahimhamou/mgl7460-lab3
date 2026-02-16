package ca.uqam.mgl7460.tp3.ressources.implementations.processus.instances;

import java.time.Instant;
import java.util.Iterator;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import org.kie.api.runtime.KieSession;

import ca.uqam.mgl7460.tp3.ressources.drools.UtilitaireRegles;
import ca.uqam.mgl7460.tp3.ressources.types.domaine.DemandePret;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionProcessus;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionTransition;
import ca.uqam.mgl7460.tp3.ressources.types.processus.instances.EtatProcessus;
import ca.uqam.mgl7460.tp3.ressources.types.processus.instances.EtatTraitement;
import ca.uqam.mgl7460.tp3.ressources.types.processus.instances.ExceptionDefinitionProcessus;
import ca.uqam.mgl7460.tp3.ressources.types.processus.instances.InstanceProcessus;
import ca.uqam.mgl7460.tp3.ressources.types.processus.instances.InstanceTache;
import ca.uqam.mgl7460.tp3.ressources.types.processus.instances.ModeExecution;
import ca.uqam.mgl7460.tp3.ressources.types.utils.Fabrique;

public class InstanceProcessusImpl implements InstanceProcessus {

    private String id;
    private DefinitionProcessus definitionProcessus;
    private DemandePret demandePret;
    private Instant dateDebut;
    private Instant dateFin;
    private EtatTraitement etat;
    private InstanceTache tacheCourante;
    private ModeExecution modeExecution;
    private Fabrique fabrique = Fabrique.getSingletonFabrique();

    public InstanceProcessusImpl(DefinitionProcessus definitionProcessus, DemandePret demandePret) {
        this.id = UUID.randomUUID().toString();
        this.definitionProcessus = definitionProcessus;
        this.demandePret = demandePret;
        this.etat = EtatTraitement.PRET;
        this.modeExecution = ModeExecution.REGLES_DROOLS; // Default for TP3
    }

    @Override
    public String getID() {
        return id;
    }

    @Override
    public DefinitionProcessus getDefinitionProcessus() {
        return definitionProcessus;
    }

    @Override
    public DemandePret getDemandePret() {
        return demandePret;
    }

    public Instant getDateDebut() {
        return dateDebut;
    }

    public Instant getDateFin() {
        return dateFin;
    }

    @Override
    public EtatProcessus getEtatProcessus() {
        return new EtatProcessus(tacheCourante, etat);
    }

    @Override
    public void setEtatProcessus(EtatProcessus etatProcessus) {
        this.tacheCourante = etatProcessus.tacheCourante();
        this.etat = etatProcessus.etatTraitement();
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
    public ModeExecution getModeExecution() {
        return modeExecution;
    }

    @Override
    public void setModeExecution(ModeExecution mode) {
        this.modeExecution = mode;
    }

    @Override
    public Instant getTempsDemarrage() {
        return dateDebut;
    }

    @Override
    public void setTempsDemarrage(Instant temps) {
        this.dateDebut = temps;
    }

    @Override
    public Instant getTempsArret() {
        return dateFin;
    }

    @Override
    public void setTempsArret(Instant temps) {
        this.dateFin = temps;
    }

    @Override
    public java.util.logging.Logger getLogger() {
        return null;
    }

    @Override
    public void setLogger(java.util.logging.Logger logger) {
    }

    @Override
    public void demarrer() throws ExceptionDefinitionProcessus {
        this.dateDebut = Instant.now();
        this.etat = EtatTraitement.ENCOURS;
        if (definitionProcessus.getPremiereTache() != null) {
            tacheCourante = fabrique.creerInstanceTache(this, definitionProcessus.getPremiereTache());
            tacheCourante.executer();
        } else {
            this.etat = EtatTraitement.TERMINE;
            this.dateFin = Instant.now();
            if (demandePret.getResultatTraitement()
                    .getResultat() == ca.uqam.mgl7460.tp3.ressources.types.domaine.Resultat.NONDETERMINE) {
                demandePret.getResultatTraitement()
                        .setResultat(ca.uqam.mgl7460.tp3.ressources.types.domaine.Resultat.ACCEPTEE);
            }
        }
    }

    @Override
    public void signalerFinTache(InstanceTache instanceTache) throws ExceptionDefinitionProcessus {
        Iterator<DefinitionTransition> transitions = definitionProcessus
                .getTransitionsSortantesDe(instanceTache.getDefinitionTache());
        DefinitionTransition transitionChoisie = null;
        java.util.List<ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionTache> candidates = new java.util.ArrayList<>();
        int count = 0;

        while (transitions.hasNext()) {
            DefinitionTransition transition = transitions.next();
            // Logic to check transition validity
            boolean passe = false;
            String regles = transition.getNomFichierRegles();
            if (regles != null && !regles.isEmpty()) {
                KieSession kSession = UtilitaireRegles.getKieSessionPourFichier(regles);
                if (kSession != null) {
                    AtomicBoolean result = new AtomicBoolean(false);
                    kSession.insert(demandePret);
                    kSession.insert(result);
                    kSession.fireAllRules();
                    kSession.dispose();
                    passe = result.get();
                }
            } else {
                passe = transition.caPasse(this);
            }

            if (passe) {
                transitionChoisie = transition;
                candidates.add(transition.getTacheDestination());
                count++;
            }
        }

        if (count > 1) {
            throw new ExceptionDefinitionProcessus(this, candidates, "Plusieurs transitions possibles");
        }

        if (transitionChoisie != null) {
            tacheCourante = fabrique.creerInstanceTache(this, transitionChoisie.getTacheDestination());
            tacheCourante.executer();
        } else {
            this.etat = EtatTraitement.TERMINE;
            this.dateFin = Instant.now();
            if (demandePret.getResultatTraitement()
                    .getResultat() == ca.uqam.mgl7460.tp3.ressources.types.domaine.Resultat.NONDETERMINE) {
                demandePret.getResultatTraitement()
                        .setResultat(ca.uqam.mgl7460.tp3.ressources.types.domaine.Resultat.ACCEPTEE);
            }
        }
    }
}
