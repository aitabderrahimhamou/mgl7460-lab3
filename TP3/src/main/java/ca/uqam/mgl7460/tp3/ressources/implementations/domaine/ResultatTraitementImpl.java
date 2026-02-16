package ca.uqam.mgl7460.tp3.ressources.implementations.domaine;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import ca.uqam.mgl7460.tp3.ressources.types.domaine.Resultat;
import ca.uqam.mgl7460.tp3.ressources.types.domaine.ResultatTraitement;

public class ResultatTraitementImpl implements ResultatTraitement {

    private Resultat resultat;
    private List<String> messages;

    public ResultatTraitementImpl(Resultat resultat) {
        this.resultat = resultat;
        this.messages = new ArrayList<>();
    }

    @Override
    public Resultat getResultat() {
        return resultat;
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
