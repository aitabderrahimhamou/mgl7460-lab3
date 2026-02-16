package ca.uqam.mgl7460.tp3.ressources.implementations.domaine;

import java.util.UUID;

import ca.uqam.mgl7460.tp3.ressources.types.domaine.DemandeurPret;

public class DemandeurPretImpl implements DemandeurPret {

    private String id;
    private String nom;
    private String prenom;
    private String nas;
    private float revenuAnnuel;
    private float obligationsAnnuelles;
    private int coteCredit;

    public DemandeurPretImpl(String prenom, String nom, String nas) {
        this.id = "DEM-" + UUID.randomUUID().toString();
        this.prenom = prenom;
        this.nom = nom;
        this.nas = nas;
    }

    public DemandeurPretImpl(String prenom, String nom, String nas, float revenuAnnuel, float obligationsAnnuelles,
            int coteCredit) {
        this(prenom, nom, nas);
        this.revenuAnnuel = revenuAnnuel;
        this.obligationsAnnuelles = obligationsAnnuelles;
        this.coteCredit = coteCredit;
    }

    @Override
    public String getID() {
        return id;
    }

    @Override
    public String getNom() {
        return nom;
    }

    @Override
    public String getPrenom() {
        return prenom;
    }

    @Override
    public String getNas() {
        return nas;
    }

    @Override
    public float getRevenuAnnuel() {
        return revenuAnnuel;
    }

    @Override
    public void setRevenuAnnuel(float revenu) {
        this.revenuAnnuel = revenu;
    }

    @Override
    public float getObligationsAnnuelles() {
        return obligationsAnnuelles;
    }

    @Override
    public void setObligationsAnnuelles(float obligations) {
        this.obligationsAnnuelles = obligations;
    }

    @Override
    public int getScoreCredit() {
        return coteCredit;
    }

    @Override
    public void setScoreCredit(int score) {
        this.coteCredit = score;
    }

    @Override
    public float getTauxEndettement() {
        if (revenuAnnuel == 0)
            return 0;
        return obligationsAnnuelles / revenuAnnuel;
    }
}
