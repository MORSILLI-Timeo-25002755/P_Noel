package fr.timeoms.characters.creatures;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import fr.timeoms.buildings.ClockTower;
import fr.timeoms.characters.Gender;
import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEvent;
import fr.timeoms.events.SimulationEventBus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class HowlMediatorTest {
    private SimulationEventBus bus;
    private List<SimulationEvent> events;
    private HowlMediator mediator;
    private Pack north;
    private Pack south;
    private Lycanthrope fenrir;
    private Lycanthrope luna;
    private Lycanthrope akela;
    private Lycanthrope loki;
    private Lycanthrope selene;
    private Lycanthrope loner;

    private Lycanthrope lycan(String name, Gender gender, int strength) {
        Lycanthrope lycan = new Lycanthrope(name, gender, 30, Lycanthrope.DEFAULT_INITIAL_MAGIC,
                strength, 1.0, null, bus);
        mediator.register(lycan);
        return lycan;
    }

    @BeforeEach
    void setUp() {
        ClockTower.resetInstance();
        bus = new SimulationEventBus();
        events = new ArrayList<>();
        bus.subscribe(events::add);
        mediator = new HowlMediator(bus);
        fenrir = lycan("Fenrir", Gender.MALE, 80);
        luna = lycan("Luna", Gender.FEMALE, 70);
        akela = lycan("Akela", Gender.MALE, 60);
        loki = lycan("Loki", Gender.MALE, 60);
        selene = lycan("Selene", Gender.FEMALE, 50);
        loner = lycan("Vagabond", Gender.MALE, 40);
        north = new Pack("Meute du nord", null);
        north.createHierarchy(List.of(fenrir, luna, akela));
        south = new Pack("Meute du sud", null);
        south.createHierarchy(List.of(loki, selene));
    }

    @Test
    void packAffiliationGetsAnswersFromThePackAndOneVoicePerOtherPack() {
        List<Howl> howls = mediator.broadcast(new Howl(fenrir, HowlType.PACK_AFFILIATION));

        // fenrir, puis luna et akela, puis une seule voix de la meute du sud ; le solitaire se tait
        assertEquals(4, howls.size());
        assertSame(fenrir, howls.get(0).sender());
        assertFalse(howls.get(0).response());
        for (Howl answer : howls.subList(1, howls.size())) {
            assertTrue(answer.response());
            assertSame(fenrir, answer.target());
            assertFalse(answer.sender() == loner);
        }
        assertEquals(1, howls.stream().filter(h -> h.sender().getPack() == south).count());
        assertEquals(4, events.stream().filter(e -> e.type() == EventType.HOWL).count());
    }

    @Test
    void responsesNeverTriggerOtherResponses() {
        List<Howl> howls = mediator.broadcast(new Howl(luna, HowlType.PACK_AFFILIATION, fenrir, true));
        assertEquals(1, howls.size());

        assertEquals(1, mediator.broadcast(new Howl(akela, HowlType.DOMINATION, fenrir, false)).size());
    }

    @Test
    void sleepingLycanthropesDoNotAnswerAndSenderBecomesNoisy() {
        luna.rest();
        akela.rest();
        loki.rest();
        selene.rest();

        List<Howl> howls = mediator.broadcast(new Howl(fenrir, HowlType.PACK_AFFILIATION));

        assertEquals(1, howls.size());
        assertTrue(fenrir.isNoisy());
    }

    @Test
    void soloAffiliationAndDeadSendersAreIgnored() {
        assertTrue(mediator.broadcast(new Howl(loner, HowlType.PACK_AFFILIATION)).isEmpty());
        akela.setAlive(false);
        assertTrue(mediator.broadcast(new Howl(akela, HowlType.AGGRESSION)).isEmpty());
    }

    @Test
    void dominationHowlsGoThroughTheMediatorAndAreKeptForTheView() {
        Lycanthrope challenger = lycan("Baloo", Gender.MALE, 81);
        north.addLycanthrope(challenger, DominationRank.GAMMA);
        DominationResolver resolver = new DominationResolver(mediator);

        resolver.attemptDomination(challenger, fenrir);

        List<Howl> recent = mediator.getRecentHowls();
        assertSame(HowlType.AGGRESSION, recent.get(0).type());
        assertSame(HowlType.DOMINATION, recent.get(1).type());
        assertTrue(recent.get(1).describe().contains("Baloo"));
    }
}
