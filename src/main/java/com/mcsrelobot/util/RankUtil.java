package com.mcsrelobot.util;

/** Maps an MCSR Ranked elo rating to a rank name like "Emerald II". */
public final class RankUtil {

    private static final String[] DIVISIONS = {"III", "II", "I"};

    private record Tier(String name, int min, int max) {
    }

    private static final Tier[] TIERS = {
            new Tier("Coal", 0, 599),
            new Tier("Iron", 600, 899),
            new Tier("Gold", 900, 1199),
            new Tier("Emerald", 1200, 1499),
            new Tier("Diamond", 1500, 1999),
    };

    private RankUtil() {
    }

    /**
     * @return e.g. "Emerald II", "Netherite", or "Unranked" for null elo.
     *         Each tier below Netherite is split into three equal divisions
     *         (III lowest, I highest); Netherite has no divisions.
     */
    public static String formatRank(Integer elo) {
        if (elo == null) {
            return "Unranked";
        }
        if (elo >= 2000) {
            return "Netherite";
        }
        int clamped = Math.max(0, elo);
        for (Tier tier : TIERS) {
            if (clamped >= tier.min() && clamped <= tier.max()) {
                int span = tier.max() - tier.min() + 1;
                int division = (clamped - tier.min()) * 3 / span;
                return tier.name() + " " + DIVISIONS[division];
            }
        }
        return "Unranked";
    }
}
