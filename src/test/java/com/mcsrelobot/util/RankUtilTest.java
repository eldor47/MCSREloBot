package com.mcsrelobot.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RankUtilTest {

    @Test
    void unrankedWhenEloNull() {
        assertEquals("Unranked", RankUtil.formatRank(null));
    }

    @Test
    void coalDivisions() {
        assertEquals("Coal III", RankUtil.formatRank(0));
        assertEquals("Coal III", RankUtil.formatRank(199));
        assertEquals("Coal II", RankUtil.formatRank(200));
        assertEquals("Coal I", RankUtil.formatRank(400));
        assertEquals("Coal I", RankUtil.formatRank(599));
    }

    @Test
    void ironGoldEmeraldDivisions() {
        assertEquals("Iron III", RankUtil.formatRank(600));
        assertEquals("Iron II", RankUtil.formatRank(700));
        assertEquals("Iron I", RankUtil.formatRank(899));
        assertEquals("Gold III", RankUtil.formatRank(900));
        assertEquals("Gold I", RankUtil.formatRank(1150));
        assertEquals("Emerald III", RankUtil.formatRank(1200));
        assertEquals("Emerald II", RankUtil.formatRank(1366));
        assertEquals("Emerald I", RankUtil.formatRank(1499));
    }

    @Test
    void diamondDivisions() {
        assertEquals("Diamond III", RankUtil.formatRank(1500));
        assertEquals("Diamond III", RankUtil.formatRank(1666));
        assertEquals("Diamond II", RankUtil.formatRank(1667));
        assertEquals("Diamond I", RankUtil.formatRank(1834));
        assertEquals("Diamond I", RankUtil.formatRank(1999));
    }

    @Test
    void netheriteHasNoDivision() {
        assertEquals("Netherite", RankUtil.formatRank(2000));
        assertEquals("Netherite", RankUtil.formatRank(2450));
    }
}
