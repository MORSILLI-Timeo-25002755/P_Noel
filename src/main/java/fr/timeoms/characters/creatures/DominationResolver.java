package fr.timeoms.characters.creatures;

import fr.timeoms.characters.Gender;
import fr.timeoms.events.EventType;

/** Arbitre les tentatives de domination entre deux lycanthropes d'une même meute. */
public class DominationResolver {
    private final HowlMediator howlMediator;

    /** @param howlMediator médiateur par lequel passent les hurlements des combattants, ou {@code null} */
    public DominationResolver(HowlMediator howlMediator) {
        this.howlMediator = howlMediator;
    }

    /** Crée un arbitre sans médiateur : les lycanthropes hurlent alors directement. */
    public DominationResolver() {
        this(null);
    }

    // toutes les conditions sont des comparaisons directes, donc O(1)
    /**
     * Dit si l'agresseur a le droit de défier la cible : même meute, cible différente de la femelle α, mâle α défiable seulement par un mâle adulte, et force perçue (impétuosité comprise) au moins égale à celle de la cible.
     *
     * @param aggressor le lycanthrope qui attaque
     * @param target le lycanthrope visé
     * @return {@code true} si la tentative est permise
     */
    public boolean canAttemptDomination(Lycanthrope aggressor, Lycanthrope target) {
        if (aggressor == null || target == null || aggressor == target) {
            return false;
        }
        if (aggressor.isSolitary() || aggressor.getPack() != target.getPack()) {
            return false;
        }
        Pack pack = aggressor.getPack();
        if (target == pack.getAlphaFemale()) {
            return false;
        }
        if (target == pack.getAlphaMale() && (aggressor.getGender() != Gender.MALE || !aggressor.isAdult())) {
            return false;
        }
        // il faut se croire au moins aussi fort que sa cible, l'impetuosite peut fausser le jugement
        return aggressor.getStrength() * aggressor.getImpetuosityFactor() >= target.getStrength();
    }

    /**
     * Fait s'affronter deux lycanthropes. L'agresseur gagne s'il a un meilleur niveau ou si la cible est ω ; il prend alors le rang de la cible si cela le fait monter. Sinon il est repoussé.
     *
     * @param aggressor le lycanthrope qui attaque
     * @param target le lycanthrope visé
     * @return {@link DominationOutcome#NOT_ALLOWED} si la tentative est interdite, sinon {@code SUCCESS} ou {@code FAILURE}
     */
    public DominationOutcome attemptDomination(Lycanthrope aggressor, Lycanthrope target) {
        if (!canAttemptDomination(aggressor, target)) {
            return DominationOutcome.NOT_ALLOWED;
        }
        Pack pack = aggressor.getPack();
        boolean targetWasAlphaMale = target == pack.getAlphaMale();
        howl(aggressor, HowlType.DOMINATION, target);

        if (aggressor.getLevel() > target.getLevel() || target.getRank() == DominationRank.OMEGA) {
            aggressor.increaseDominationFactor();
            target.decreaseDominationFactor();
            howl(target, HowlType.SUBMISSION, aggressor);
            // on n'echange que si ca fait monter le vainqueur : un beta qui domine un omega reste beta
            if (target.getRank().dominates(aggressor.getRank())) {
                DominationRank aggressorRank = aggressor.getRank();
                aggressor.setRank(target.getRank());
                target.setRank(aggressorRank);
            }
            if (targetWasAlphaMale) {
                pack.constituteAlphaCouple(aggressor);
            }
            log(aggressor, aggressor.getName() + " domine " + target.getName() + " et devient " + aggressor.getRank() + ".");
            return DominationOutcome.SUCCESS;
        }

        howl(target, HowlType.AGGRESSION, aggressor);
        aggressor.decreaseDominationFactor();
        if (targetWasAlphaMale) {
            aggressor.setDispersalCandidate(true);
        }
        log(aggressor, target.getName() + " repousse " + aggressor.getName() + ".");
        return DominationOutcome.FAILURE;
    }

    // sans mediateur (tests unitaires) on garde le simple hurlement du lycanthrope
    private void howl(Lycanthrope sender, HowlType type, Lycanthrope target) {
        if (howlMediator != null) {
            howlMediator.broadcast(new Howl(sender, type, target, false));
        } else {
            sender.howl(type.getSound());
        }
    }

    private void log(Lycanthrope source, String message) {
        if (source.getSimulationEventBus() != null) {
            source.getSimulationEventBus().log(EventType.INFO, message);
        }
    }
}
