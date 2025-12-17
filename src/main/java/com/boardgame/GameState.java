package com.boardgame;

import com.boardgame.TranspositionTable;

public class GameState {
    private long redGuard;
    private long [] redTowers;
    private long blueGuard;
    private long[] blueTowers;
    private Player currentPlayer;
    private int moveCount;

    private long zobristKey;

    ///////////////////////////////////////////////////////////////////
    /////////////////////////// APPLY MOVE ////////////////////////////
    ///////////////////////////////////////////////////////////////////

    public void applyMove(Move move) {
        // zobristKey aktualisieren
        this.zobristKey = TranspositionTable.updateKey(this.zobristKey, move, this);

        int from = move.getFromSquare();
        int to = move.getToSquare();
        int height = move.getMovedHeight();
        int pieceType = move.getPieceType();
        MoveType moveType = move.getMoveType();
        
        this.moveCount++;

        int endNumber = 0;
        
        boolean isGuard = (pieceType == 0);

        if (this.currentPlayer == Player.RED) {
            switch (moveType) {
                case NORMAL -> {
                    if (isGuard) {

                        this.redGuard = BitboardUtils.clearBit(this.redGuard, from);
                        this.redGuard = BitboardUtils.setBit(this.redGuard, to);
                        
                    // if not guard
                    } else {
                        
                        // clear old position
                        this.redTowers[pieceType - 1] = BitboardUtils.clearBit(this.redTowers[pieceType - 1], from);

                        // set new position if only part of the tower is moved
                        if (pieceType != height) {
                            this.redTowers[pieceType - height - 1] = BitboardUtils.setBit(this.redTowers[pieceType - height - 1], from);   
                        }

                        // set new position
                        this.redTowers[height - 1] = BitboardUtils.setBit(this.redTowers[height - 1], to);
                    }
                    
                }

                case STACK -> {

                    endNumber = findBitboard(to);
                    
                    // clear old position
                    this.redTowers[pieceType - 1] = BitboardUtils.clearBit(this.redTowers[pieceType - 1], from);

                    // set old position if only part of the tower is moved
                    if (pieceType != height) {
                        this.redTowers[pieceType - height - 1] = BitboardUtils.setBit(this.redTowers[pieceType - height - 1], from);
                    }

                    // clear new position
                    this.redTowers[endNumber - 1] = BitboardUtils.clearBit(this.redTowers[endNumber - 1], to);

                    // set new position (stacked tower)
                    this.redTowers[endNumber + height - 1] = BitboardUtils.setBit(this.redTowers[endNumber + height - 1], to);
                    
                }
                case CAPTURE -> {
                    if (isGuard) {

                        endNumber = findBitboard(to);

                        // clear old position
                        this.redGuard = BitboardUtils.clearBit(this.redGuard, from);
                        // set new position
                        this.redGuard = BitboardUtils.setBit(this.redGuard, to);

                        // Guard beats Guard
                        if (endNumber == 0) {
                            this.blueGuard = BitboardUtils.clearBit(this.blueGuard, to);
                        // Guard beats tower
                        } else {
                            this.blueTowers[endNumber - 1] = BitboardUtils.clearBit(this.blueTowers[endNumber - 1], to);
                        }
                        
                    } else {

                        endNumber = findBitboard(to);

                        // clear old position
                        this.redTowers[pieceType - 1] = BitboardUtils.clearBit(this.redTowers[pieceType - 1], from);

                        // set old position if only part of the tower is moved
                        if (pieceType != height) {
                            this.redTowers[pieceType - height - 1] = BitboardUtils.setBit(this.redTowers[pieceType - height - 1], from);
                        }

                        // set new position
                        this.redTowers[height - 1] = BitboardUtils.setBit(this.redTowers[height - 1], to);

                        // Tower captures Guard
                        if (endNumber == 0) {
                            this.blueGuard = BitboardUtils.clearBit(this.blueGuard, to);

                        // Tower captures Tower
                        } else {
                            this.blueTowers[endNumber - 1] = BitboardUtils.clearBit(this.blueTowers[endNumber - 1], to);
                        }
                    }
                }
                default -> {
                    System.out.println("This should not be reachable");
                }
            }
        }

        if(this.currentPlayer == Player.BLUE) {
            switch (moveType) {
                case NORMAL -> {
                    if (isGuard) {
                        this.blueGuard = BitboardUtils.clearBit(this.blueGuard, from);
                        this.blueGuard = BitboardUtils.setBit(this.blueGuard, to);
                        
                    // if not guard
                    } else {
                        
                        // clear old position
                        this.blueTowers[pieceType - 1] = BitboardUtils.clearBit(this.blueTowers[pieceType - 1], from);

                        // set new position if only part of the tower is moved
                        if (pieceType != height) {
                            this.blueTowers[pieceType - height - 1] = BitboardUtils.setBit(this.blueTowers[pieceType - height - 1], from);   
                        }

                        // set new position
                        this.blueTowers[height - 1] = BitboardUtils.setBit(this.blueTowers[height - 1], to);
                    }
                    
                }

                case STACK -> {

                    endNumber = findBitboard(to);
                    
                    // clear old position
                    this.blueTowers[pieceType - 1] = BitboardUtils.clearBit(this.blueTowers[pieceType - 1], from);

                    // set old position if only part of the tower is moved
                    if (pieceType != height) {
                        this.blueTowers[pieceType - height - 1] = BitboardUtils.setBit(this.blueTowers[pieceType - height - 1], from);
                    }

                    // clear new position
                    this.blueTowers[endNumber - 1] = BitboardUtils.clearBit(this.blueTowers[endNumber - 1], to);

                    // set new position (stacked tower)
                    this.blueTowers[endNumber + height - 1] = BitboardUtils.setBit(this.blueTowers[endNumber + height - 1], to);
                    
                }
                case CAPTURE -> {
                    if (isGuard) {

                        endNumber = findBitboard(to);

                        // clear old position
                        this.blueGuard = BitboardUtils.clearBit(this.blueGuard, from);
                        // set new position
                        this.blueGuard = BitboardUtils.setBit(this.blueGuard, to);

                        // Guard beats Guard
                        if (endNumber == 0) {
                            this.redGuard = BitboardUtils.clearBit(this.redGuard, to);
                        // Guard beats tower
                        } else {
                            this.redTowers[endNumber - 1] = BitboardUtils.clearBit(this.redTowers[endNumber - 1], to);
                        }
                        
                    } else {

                        endNumber = findBitboard(to);

                        // clear old position
                        this.blueTowers[pieceType - 1] = BitboardUtils.clearBit(this.blueTowers[pieceType - 1], from);

                        // set old position if only part of the tower is moved
                        if (pieceType != height) {
                            this.blueTowers[pieceType - height - 1] = BitboardUtils.setBit(this.blueTowers[pieceType - height - 1], from);
                        }

                        // set new position
                        this.blueTowers[height - 1] = BitboardUtils.setBit(this.blueTowers[height - 1], to);

                        // Tower captures Guard
                        if (endNumber == 0) {
                            this.redGuard = BitboardUtils.clearBit(this.redGuard, to);

                        // Tower captures Tower
                        } else {
                            this.redTowers[endNumber - 1] = BitboardUtils.clearBit(this.redTowers[endNumber - 1], to);
                        }
                    }
                }
                default -> {
                    System.out.println("This should not be reachable");
                }
            }
        }

        this.switchPlayer();
    }

    public int findBitboard(int square) {

        if (BitboardUtils.isBitSet(this.getRedGuard(), square)) {
            return 0;
        }
        if (BitboardUtils.isBitSet(this.getBlueGuard(), square)) {
            return 0;
        }

        for (int i = 0; i < this.getRedTowers().length; i++) {
            if (BitboardUtils.isBitSet(this.getRedTowers()[i], square)) {
                return i + 1;
            }
        }

        for (int i = 0; i < this.getBlueTowers().length; i++) {
            if (BitboardUtils.isBitSet(this.getBlueTowers()[i], square)) {
                return i + 1;
            }
        }

        System.out.println("No figure found at square " + square);
        return -1;

    }

    ///////////////////////////////////////////////////////////////////
    /////////////////////////// GAME OVER /////////////////////////////
    ///////////////////////////////////////////////////////////////////

    public boolean isGameOver() {
        return redGuard == 0L || blueGuard == 0L ||
               BitboardUtils.isBitSet(redGuard, 3) || // Rot erreicht Blauss Guard Feld
               BitboardUtils.isBitSet(blueGuard, 45);   // Blau erreicht Rots Guard Feld
    }
    
    public Player getWinner() {
        if (!isGameOver()) return null;
    
        if (BitboardUtils.isBitSet(redGuard, 3)) return Player.RED;
        if (BitboardUtils.isBitSet(blueGuard, 45)) return Player.BLUE;
    
        if (redGuard == 0L) return Player.BLUE;
        if (blueGuard == 0L) return Player.RED;
    
        return null;
    }
    
    ///////////////////////////////////////////////////////////////////
    /////////////////////// Getters and Setters ///////////////////////
    ///////////////////////////////////////////////////////////////////

    public int getMoveCount() {
        return this.moveCount;
    }

    public void setMoveCount(int moveCount) {
        this.moveCount = moveCount;
    }

    public long getRedGuard() {
        return this.redGuard;
    }

    public void setRedGuard(long redGuard) {
        this.redGuard = redGuard;
    }

    public long getBlueGuard() {
        return this.blueGuard;
    }

    public void setBlueGuard(long blueGuard) {
        this.blueGuard = blueGuard;
    }

    public long[] getRedTowers() {
        return redTowers;
    }

    public void setRedTowers(long[] redTowers) {
        if (redTowers.length != 7) {
            throw new IllegalArgumentException("Das Array für die roten Türme muss genau 7 Elemente haben.");
        }
        this.redTowers = redTowers;
    }

    public long[] getBlueTowers() {
        return this.blueTowers;
    }

    public void setBlueTowers(long[] blueTowers) {
        if (blueTowers.length != 7) {
            throw new IllegalArgumentException("Das Array für die blauen Türme muss genau 7 Elemente haben.");
        }
        this.blueTowers = blueTowers;
    }

    public Player getCurrentPlayer() {
        return this.currentPlayer;
    }

    public void setCurrentPlayer(Player currentPlayer) {
        this.currentPlayer = currentPlayer;
    }

    public void switchPlayer() {
        this.currentPlayer = (this.currentPlayer == Player.BLUE) ? Player.RED : Player.BLUE;
    }

    public long getZobristKey() {
        return this.zobristKey;
    }

    public void setZobristKey(long zobristKey) {
        this.zobristKey = zobristKey;
    }

    ///////////////////////////////////////////////////////////////////
    ///////////////////////////// Enum ////////////////////////////////
    ///////////////////////////////////////////////////////////////////
    
    public enum Player {
        BLUE, 
        RED   
    }
}
