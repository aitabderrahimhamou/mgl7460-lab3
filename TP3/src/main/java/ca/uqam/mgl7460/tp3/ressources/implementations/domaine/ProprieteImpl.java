package ca.uqam.mgl7460.tp3.ressources.implementations.domaine;

import java.util.UUID;

import ca.uqam.mgl7460.tp3.ressources.types.domaine.Adresse;
import ca.uqam.mgl7460.tp3.ressources.types.domaine.Propriete;

public class ProprieteImpl implements Propriete {

    private String id;
    private Adresse adresse;
    private float valeurDeMarche;

    public ProprieteImpl(Adresse adresse) {
        this.id = "PROP-" + UUID.randomUUID().toString();
        this.adresse = adresse;
    }

    public ProprieteImpl(Adresse adresse, float valeurDeMarche) {
        this(adresse);
        this.valeurDeMarche = valeurDeMarche;
    }

    @Override
    public String getID() {
        return id;
    }

    @Override
    public Adresse getAdresse() {
        return adresse;
    }

    @Override
    public float getValeurDeMarche() {
        return valeurDeMarche;
    }

    @Override
    public void setValeurDeMarche(float valeur) {
        this.valeurDeMarche = valeur;
    }
}
