package fr.timeoms.characters.creatures;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEventBus;

// mediateur : les lycanthropes ne se connaissent pas entre eux, ils passent tous par lui pour hurler
/**
 * Médiateur des hurlements : les lycanthropes hurlent par lui, il les note dans le journal et fait répondre les autres.
 */
public class HowlMediator {
    /** Nombre de hurlements récents gardés en mémoire. */
    public static final int RECENT_HOWLS_LIMIT = 20;

    private final Set<Lycanthrope> lycanthropes = new LinkedHashSet<>();
    private final Deque<Howl> recentHowls = new ArrayDeque<>();
    private final SimulationEventBus eventBus;

    /** @param eventBus journal où écrire les hurlements, ou {@code null} */
    public HowlMediator(SimulationEventBus eventBus) {
        this.eventBus = eventBus;
    }

    /**
     * Ajoute un lycanthrope à ceux qui entendent les hurlements ({@code null} est ignoré).
     *
     * @param lycan le lycanthrope à enregistrer
     */
    public void register(Lycanthrope lycan) {
        if (lycan != null) {
            lycanthropes.add(lycan);
        }
    }

    /**
     * Retire un lycanthrope de ceux qui entendent les hurlements.
     *
     * @param lycan le lycanthrope à retirer
     */
    public void unregister(Lycanthrope lycan) {
        lycanthropes.remove(lycan);
    }

    /** @return les lycanthropes enregistrés, en lecture seule */
    public Set<Lycanthrope> getLycanthropes() {
        return Collections.unmodifiableSet(lycanthropes);
    }

    // renvoie le hurlement et toutes les reponses, en un seul parcours des lycanthropes (O(N))
    /**
     * Diffuse un hurlement. Un hurlement d'appartenance fait répondre toute la meute de l'émetteur et une seule voix par meute étrangère.
     *
     * @param howl le hurlement à émettre
     * @return le hurlement suivi de ses réponses, liste vide s'il n'a pas pu être émis (nul, émetteur mort ou solitaire pour un hurlement d'appartenance)
     */
    public List<Howl> broadcast(Howl howl) {
        List<Howl> emitted = new ArrayList<>();
        if (howl == null || (howl.type() == HowlType.PACK_AFFILIATION && howl.sender().isSolitary())) {
            return emitted;
        }
        if (!emit(howl, emitted) || howl.type() != HowlType.PACK_AFFILIATION || howl.response()) {
            return emitted;
        }

        Pack senderPack = howl.sender().getPack();
        Set<Pack> otherPacks = new HashSet<>();
        for (Lycanthrope lycan : List.copyOf(lycanthropes)) {
            if (lycan == howl.sender() || lycan.isSolitary() || !lycan.canHearHowl()) {
                continue;
            }
            // toute la meute repond, mais une seule voix par meute etrangere
            if (lycan.getPack() == senderPack || otherPacks.add(lycan.getPack())) {
                emit(new Howl(lycan, HowlType.PACK_AFFILIATION, howl.sender(), true), emitted);
            }
        }
        return emitted;
    }

    // une reponse ne repasse jamais par broadcast, donc aucune boucle possible
    private boolean emit(Howl howl, List<Howl> emitted) {
        if (!howl.sender().startHowling()) {
            return false;
        }
        emitted.add(howl);
        recentHowls.addFirst(howl);
        if (recentHowls.size() > RECENT_HOWLS_LIMIT) {
            recentHowls.removeLast();
        }
        if (eventBus != null) {
            eventBus.log(EventType.HOWL, howl.describe());
        }
        return true;
    }

    /** @return les derniers hurlements, le plus récent en premier */
    public List<Howl> getRecentHowls() {
        return List.copyOf(recentHowls);
    }
}
