package com.cybersicilian.exile.rules;

/**
 * One row of the furniture value table (design bible: Cosmetics and furniture). {@code category} drives
 * diminishing returns, {@code roomHint} feeds room-type judging (villages thread), {@code act} its tier.
 */
public record FurnitureSpec(String id, String category, double value, String roomHint, int act) {}
