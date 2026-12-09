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
public class HowlMediator {
    public static final int RECENT_HOWLS_LIMIT = 20;

    private final Set<Lycanthrope> lycanthropes = new LinkedHashSet<>();
    private final Deque<Howl> recentHowls = new ArrayDeque<>();
    private final SimulationEventBus eventBus;

    public HowlMediator(SimulationEventBus eventBus) {
        this.eventBus = eventBus;
    }

    public void register(Lycanthrope lycan) {
        if (lycan != null) {
            lycanthropes.add(lycan);
        }
    }

    public void unregister(Lycanthrope lycan) {
        lycanthropes.remove(lycan);
    }

    public Set<Lycanthrope> getLycanthropes() {
        return Collections.unmodifiableSet(lycanthropes);
    }

    // renvoie le hurlement et toutes les reponses, en un seul parcours des lycanthropes (O(N))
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

    public List<Howl> getRecentHowls() {
        return List.copyOf(recentHowls);
    }
}
