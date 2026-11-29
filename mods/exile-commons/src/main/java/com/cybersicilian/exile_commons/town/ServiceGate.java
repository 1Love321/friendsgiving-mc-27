package com.cybersicilian.exile_commons.town;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Conditions a townsperson checks before serving a player. The first unmet one is the refusal the trade
 * screen shows ("waiting for: ...").
 */
public final class ServiceGate {
    /** What the gate can see about the player and the town. */
    public interface Context {
        int relationship();

        boolean objectiveDone(String ledgerObjective);

        /** Days of this commodity the town holds at current use. */
        double daysOfStock(String commodity);
    }

    public sealed interface Condition permits MinRelationship, LedgerObjective, TownStock {
        boolean met(Context ctx);

        /** Translation key suffix for the refusal line. */
        String reasonKey();

        String detail();
    }

    public record MinRelationship(Relationship.Level level) implements Condition {
        public boolean met(Context ctx) {
            return ctx.relationship() >= level.from;
        }

        public String reasonKey() {
            return "relationship";
        }

        public String detail() {
            return level.name().toLowerCase();
        }
    }

    public record LedgerObjective(String objective) implements Condition {
        public boolean met(Context ctx) {
            return ctx.objectiveDone(objective);
        }

        public String reasonKey() {
            return "objective";
        }

        public String detail() {
            return objective;
        }
    }

    public record TownStock(String commodity, double minDays) implements Condition {
        public boolean met(Context ctx) {
            return ctx.daysOfStock(commodity) >= minDays;
        }

        public String reasonKey() {
            return "town_need";
        }

        public String detail() {
            return commodity + ":" + minDays;
        }
    }

    /** Anyone below wary is refused, whatever else the gate says. */
    public static final Condition NOT_HOSTILE = new MinRelationship(Relationship.Level.WARY);

    private ServiceGate() {
    }

    public static Optional<Condition> firstUnmet(List<Condition> conditions, Context ctx) {
        if (!NOT_HOSTILE.met(ctx)) {
            return Optional.of(NOT_HOSTILE);
        }
        Predicate<Condition> unmet = c -> !c.met(ctx);
        return conditions.stream().filter(unmet).findFirst();
    }
}
