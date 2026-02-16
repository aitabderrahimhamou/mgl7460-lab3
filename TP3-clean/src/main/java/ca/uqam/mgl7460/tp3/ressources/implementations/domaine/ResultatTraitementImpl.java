package ca.uqam.mgl7460.tp3.ressources.implementations.domaine;

import ca.uqam.mgl7460.tp3.ressources.types.domaine.Resultat;
import ca.uqam.mgl7460.tp3.ressources.types.domaine.ResultatTraitement;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;

/**
 * Implémentation concrète de l'interface ResultatTraitement.
 * 
 * Cette classe contient le résultat du traitement d'une demande de prêt
 * (ACCEPTEE, REFUSEE ou NONDETERMINE) ainsi qu'une collection de messages
 * explicatifs (par exemple, les raisons d'un refus).
 */
public class ResultatTraitementImpl implements ResultatTraitement {

    private final String id;                 //  ID obligatoire
    private Resultat resultat;
    private final Collection<String> messages;

    // Nouveau constructeur (utilisé par la Fabrique)
    public ResultatTraitementImpl(String id, Resultat resultat) {
        this.id = id;
        this.resultat = resultat;
        this.messages = new ArrayList<>();
    }


    public ResultatTraitementImpl(Resultat resultat) {
        this("RESTRT0", resultat); // ou throw new UnsupportedOperationException(...)
    }

    @Override
    public Resultat getResultat() {
        return this.resultat;
    }

    @Override
    public void setResultat(Resultat resultat) {
        this.resultat = resultat;
    }

    @Override
    public Iterator<String> getMessages() {
        return messages.iterator();
    }

    @Override
    public void ajouteMessage(String message) {
        messages.add(message);
    }
}
