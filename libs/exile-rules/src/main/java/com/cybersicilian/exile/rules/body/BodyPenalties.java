package com.cybersicilian.exile.rules.body;

import java.util.Set;

/**
 * What a hurt body costs (Design tab: The body, the parts table; Sickness). Multipliers are 1 when whole and fall
 * in proportion to injury, down to (1 - the part's max penalty) at zero health.
 * <ul>
 *   <li>Head: blurred vision, slower map and bestiary study.</li>
 *   <li>Torso: less stamina, slower natural healing; fatal at zero.</li>
 *   <li>Arms: weaker swings, slower mining and crafting; a broken arm drops the off-hand.</li>
 *   <li>Legs: slower movement, no parkour moves; a broken leg can't sprint.</li>
 * </ul>
 * Sicknesses multiply on top.
 */
public record BodyPenalties(
        double visionBlur,
        double studySpeed,
        double stamina,
        double healing,
        double swing,
        double work,
        double moveSpeed,
        boolean parkour,
        boolean sprint,
        boolean dropOffhand,
        boolean nausea,
        boolean dead) {

    public static final BodyPenalties NONE =
            new BodyPenalties(0, 1, 1, 1, 1, 1, 1, true, true, false, false, false);

    public static BodyPenalties of(BodyHealth body, Set<Sickness> sick, BodyConfig cfg) {
        double head = body.injury(BodyPart.HEAD);
        double torso = body.injury(BodyPart.TORSO);
        double arms = (body.injury(BodyPart.LEFT_ARM) + body.injury(BodyPart.RIGHT_ARM)) / 2;
        double worstLeg = Math.max(body.injury(BodyPart.LEFT_LEG), body.injury(BodyPart.RIGHT_LEG));
        double legs = (body.injury(BodyPart.LEFT_LEG) + body.injury(BodyPart.RIGHT_LEG)) / 2;

        double stamina = 1 - cfg.torsoStaminaMax() * torso;
        double healing = 1 - cfg.torsoHealingMax() * torso;
        double speed = 1 - cfg.legSpeedMax() * legs;
        boolean nausea = false;
        for (Sickness s : sick) {
            if (s.slowsHealing) healing *= cfg.sickHealingFactor();
            if (s.drainsStamina) stamina *= cfg.sickStaminaFactor();
            if (s.slows) speed *= cfg.sickSpeedFactor();
            nausea |= s.nausea;
        }
        boolean legBroken = body.broken(BodyPart.LEFT_LEG) || body.broken(BodyPart.RIGHT_LEG);
        boolean armBroken = body.broken(BodyPart.LEFT_ARM) || body.broken(BodyPart.RIGHT_ARM);
        return new BodyPenalties(
                cfg.headBlurMax() * head,
                1 - cfg.headStudyMax() * head,
                stamina,
                healing,
                1 - cfg.armSwingMax() * arms,
                1 - cfg.armWorkMax() * arms,
                speed,
                worstLeg < cfg.parkourInjuryLimit(),
                !legBroken,
                armBroken,
                nausea,
                body.dead());
    }
}
