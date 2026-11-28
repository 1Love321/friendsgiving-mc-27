package com.cybersicilian.exile_commons.compat;

import java.util.Map;
import java.util.UUID;

/**
 * Commons' view of Exile Core's stockpiles and storehouses (Core owns them; this reads them as a town's stock).
 * Core will implement {@code com.cybersicilian.exile_core.api.StockpileAccess}; a compat class adapts it.
 */
public interface StockpileAccess {
    /** Commodity counts held in the stockpiles and storehouses inside a settlement's bounds. */
    Map<String, Double> stock(UUID settlement);

    /** Takes or puts physical blocks to match a change the economy made; returns what actually moved. */
    double move(UUID settlement, String commodity, double delta);

    /** Without Core: the ledger's own counts stand alone. */
    StockpileAccess NONE = new StockpileAccess() {
        public Map<String, Double> stock(UUID settlement) {
            return Map.of();
        }

        public double move(UUID settlement, String commodity, double delta) {
            return delta;
        }
    };
}
