package com.kuronami.compasstomapxaeros.event;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Forge 1.20.1 セルの Structure Compass 判定・DedupeKeys・fallbackY 回帰テスト。
 */
class PlayerStateTest {

    @Test
    @DisplayName("DedupeKeys.structureCompass は次元・ID・座標を区別する")
    void structureCompassKeyDistinguishesDimAndCoords() {
        String ow = DedupeKeys.structureCompass("minecraft:overworld", "minecraft:village_plains", 100, -200);
        String nether = DedupeKeys.structureCompass("minecraft:the_nether", "minecraft:village_plains", 100, -200);
        String moved = DedupeKeys.structureCompass("minecraft:overworld", "minecraft:village_plains", 120, -200);
        assertEquals("sc|minecraft:overworld|minecraft:village_plains|100|-200", ow);
        assertNotEquals(ow, nether);
        assertNotEquals(ow, moved);
    }

    @Test
    @DisplayName("Structure Compass: クールダウン必須・未検証sentinel（2本目共有CD対策）・ログ間引き・次元ガード非汚染・クールダウン中target変更拒否")
    void structureCompassGuardsCooldownDimensionAndTargetSwitch() {
        PlayerState s = new PlayerState();
        assertFalse(s.shouldRegisterStructureCompass(
                "minecraft:overworld", "minecraft:stronghold", 100, -200, true, false, false));
        assertFalse(s.shouldRegisterStructureCompass(
                "minecraft:overworld", "minecraft:stronghold", 100, -200, false, false, true));
        assertFalse(s.shouldRegisterStructureCompass(
                "minecraft:overworld", "minecraft:stronghold", 100, -200, false, true, true));
        assertTrue(s.shouldLogNoCooldown("minecraft:overworld", 100, -200));
        assertFalse(s.shouldLogNoCooldown("minecraft:overworld", 100, -200));

        assertFalse(s.shouldRegisterStructureCompass(
                "minecraft:overworld", "minecraft:village_plains", 200, -300, false, true, false));
        assertTrue(s.shouldRegisterStructureCompass(
                "minecraft:overworld", "minecraft:village_plains", 200, -300, false, true, true));
        assertFalse(s.shouldRegisterStructureCompass(
                "minecraft:overworld", "minecraft:village_plains", 200, -300, false, true, true));
        assertFalse(s.shouldRegisterStructureCompass(
                "minecraft:overworld", "minecraft:fortress", 200, -300, false, true, true));
        assertTrue(s.shouldRegisterStructureCompass(
                "minecraft:overworld", "minecraft:fortress", 300, -400, false, true, true));
    }

    @Test
    @DisplayName("fallbackY はどの次元・構造物でも Y=0 を返さない")
    void fallbackYNeverReturnsZero() {
        assertTrue(PlayerState.fallbackY("minecraft:overworld", "minecraft:village_plains", false) > 0);
        assertTrue(PlayerState.fallbackY("minecraft:overworld", "minecraft:stronghold", false) > 0);
        assertTrue(PlayerState.fallbackY("minecraft:the_nether", "minecraft:fortress", false) > 0);
        assertTrue(PlayerState.fallbackY("minecraft:the_end", "minecraft:end_city", false) > 0);
    }
}
