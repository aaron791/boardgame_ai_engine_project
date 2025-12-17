package com.boardgame;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class GameStateGeneratorTest {
    
    private void assertInvalidFen(String fen) {
        assertThrows(IllegalArgumentException.class, () -> GameStateGenerator.fromFen(fen, 0));
    }

    @Test void testFromFen_missingBothGuards() { 
        assertInvalidFen("7/7/7/7/7/7/7 b"); 
    }

    @Test void testFromFen_RedGuardMissing() { 
        assertInvalidFen("7/7/7/7/7/7/BG6 b"); 
    }

    @Test void testFromFen_BlueGuardMissing() { 
        assertInvalidFen("7/7/7/7/7/7/RG6 b"); 
    }

    @Test
    void testFromFen_TooManyBlueGuards() {
        assertInvalidFen("RG6/7/7/7/7/7/BGBG5 b");
    }
    
    @Test
    void testFromFen_TooManyRedGuards() {
        assertInvalidFen("RGRG5/7/7/7/7/7/BG6 b");
    }

    @Test
    void testFromFen_TooManyBlueTowers() {
        assertInvalidFen("RG6/7/7/b86/7/7/BG6 b");
    }

    @Test
    void testFromFen_TooManyRedTowers() {
        assertInvalidFen("RG6/7/7/r2r2r2r2r2r2r2/7/7/BG6 b");
    }

    @Test
    void testFromFen_TooManyTowersBoth() {
        assertInvalidFen("RG6/7/7/b2b2b2b2b2b2b2/6b9/7/BG6 b");
    }

    @Test
    void testFromFen_TooManyCellsInRow() {
        assertInvalidFen("RG6/7/7/8/7/7/BG6 b");
    }

    @Test
    void testFromFen_TooFewCellsInRow() {
        assertInvalidFen("RG6/7/7/6/7/7/BG6 b");
    }

    @Test
    void testFromFen_TooManyRows() {
        assertInvalidFen("RG6/7/7/7/7/7/7/BG6 b");
    }
    
    @Test
    void testFromFen_TooFewRows() {
        assertInvalidFen("RG6/7/7/7/7/BG6 b");
    }

    @Test
    void testFromFen_InvalidTurnDescription_MultipleDigits() {
        assertInvalidFen("RG6/7/7/7/7/7/BG6 12");
    }

    @Test
    void testFromFen_InvalidTurnDescription_InvalidCharacter() {
        assertInvalidFen("RG6/7/7/7/7/7/BG6 c");
    }

    @Test
    void testFromFen_InvalidBoard_InvalidCharacter() {
        assertInvalidFen("RG6/7/7/7a/7/7/BG6 b");
    }

    @Test
    void testFromFen_NoBoardProvided() {
        assertInvalidFen(" b");
    }

    @Test
    void testFromFen_NoTurnProvided() {
        assertInvalidFen("RG6/7/7/7/7/7/BG6");
    }

    @Test
    void testFromFen_BoardIsAWord() {
        assertInvalidFen("invalidboard b");
    }

    @Test
    void testFromFen_DuplicateRedTowers() {
        assertInvalidFen("rr66/7/7/7/7/7/BG6 b");
    }

    @Test
    void testFromFen_InvalidCombination_rBrbG() {
        assertInvalidFen("rBrbG6/7/7/7/7/7/BG6 b");
    }

    @Test
    void testFromFen_DuplicateBlueTowers() {
        assertInvalidFen("bb6/7/7/7/7/7/BG6 b");
    }

    @Test
    void testFromFen_InvalidNumber_34() {
        assertInvalidFen("34/7/7/7/7/7/BG6 b");
    }
}