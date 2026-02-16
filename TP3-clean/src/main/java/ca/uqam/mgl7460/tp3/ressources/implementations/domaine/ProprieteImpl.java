package ca.uqam.mgl7460.tp3.ressources.implementations.domaine;

import ca.uqam.mgl7460.tp3.ressources.types.domaine.Adresse;
import ca.uqam.mgl7460.tp3.ressources.types.domaine.Propriete;

/**
 * Implémentation concrète de l'interface Propriete.
 * 
 * Cette classe représente une propriété immobilière mise en garantie
 * dans le cadre d'une demande de prêt hypothécaire. Elle contient
 * l'adresse de la propriété et sa valeur de marché.
 */
public class ProprieteImpl implements Propriete {

    private final String id;
    private final Adresse adresse;
    private float valeurDeMarche;

    public ProprieteImpl(String id, Adresse adresse) {
        this.id = id;
        this.adresse = adresse;
    }

    public ProprieteImpl(String id, Adresse adresse, float valeur) {
        this(id, adresse);
        this.valeurDeMarche = valeur;
    }
    @Override
    public void setValeurDeMarche(float valeurDeMarche) {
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
}
