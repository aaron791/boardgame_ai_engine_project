package com.boardgame;

import com.boardgame.ai.MiniMaxAI;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
public class MiniMaxAITest {

    @Test
    public void C1() {
        stateCountTest("r1r11RG1r1r1/2r11r12/3r13/3b13/7/2b11b12/b1b11BG1b1b1 r", new int[] {25, 621, 14718, 349044, 8045122});
    }

    @Test
    public void C2() {
        stateCountTest("RG2b22r1/2r11r12/3r33/7/b22b13/2b11b12/3BG3 r", new int[] {22, 568, 12235, 302642, 6437776});
    }

    @Test
    public void M1() {
        stateCountTest("4BG2/2RG2r11/5b11/7/7/7/7 b", new int[] {7, 44, 285, 1753, 10543});
    }

    @Test
    public void M2() {
        stateCountTest("4b1r11/7/3RG3/3BG3/7/7/7 b", new int[] {7, 39, 249, 1536, 10112});
    }

    @Test
    public void L1() {
        stateCountTest("4r11BG/4r12/4b11RG/7/7/7/7 r", new int[] {10, 55});
    }

    @Test
    public void F1() {
        stateCountTest("7/r16/1BG1r31b21/7/3b13/3b23/RG6 r", new int[] {13, 234, 3404, 62880, 947818});
    }

    @Test
    public void U1() {
        stateCountTest("1r21RG3/7/3r11r21/7/1b23b31/7/3BG3 b", new int[] {18, 306, 5682, 97633, 1845139});
    }

    @Test
    public void U2() {
        stateCountTest("7/7/4b22/7/2RGr1r12/4BG2/7 b", new int[] {12, 111, 1146, 11712, 121953});
    }

    @Test
    public void AA1() {
        stateCountTest("7/r21r24/1BG5/4b22/3b13/3b23/RG6 r", new int[] {14, 308, 4319, 91698, 1296074});
    }

    @Test
    public void AA2() {
        stateCountTest("3RG1r21/4r32/7/r22b13/7/3b23/1b21BGb12 b", new int[] {17, 373, 6688, 146900, 2731248});
    }

    @Test
    public void N1() {
        stateCountTest("3RG1r11/3r33/r36/7/b32b33/7/3BG2b1 b", new int[] {21, 413, 8368, 167691, 3487564});
    }

    @Test
    public void N2() {
        stateCountTest("6r1/3BG3/1r15/5RG1/1b25/7/7 b", new int[] {11, 96, 1069, 9621, 105388});
    }

    @Test
    public void P1() {
        stateCountTest("3RG3/7/7/7/4b11b1/4r4r11/3BG1b11 b", new int[] {12, 168, 1921, 29130, 325974});
    }

    @Test
    public void P2() {
        stateCountTest("3RG3/1b32r22/7/1r24r1/7/2b14/4b2BG1 b", new int[] {17, 313, 5745, 103950, 2004987});
    }

    @Test
    public void T1() {
        stateCountTest("BGRG5/1b3r34/2b1r1r12/7/7/7/7 r", new int[] {16, 144, 1984, 20894, 317201});
    }

    @Test
    public void T2() {
        stateCountTest("7/5r11/2BGRG1b11/5r11/1b1b2r33/7/7 b", new int[] {16, 267, 4120, 72722, 1149970});
    }

    @Test
    public void O1() {
        stateCountTest("r12RG3/7/6b1/7/2r1b13/7/3BG3 r", new int[] {9, 86, 784, 7338, 67405});
    }

    @Test
    public void O2() {
        stateCountTest("3RG3/2b11b12/7/7/7/5b11/4BG2 r", new int[] {3, 45, 136, 1768, 5994});

    }

    @Test
    public void E2() {
        stateCountTest("5BG1/7/7/7/7/7/2RG4 b", new int[] {3, 9, 18, 56, 189});
    }

    @Test
    public void AF1() {
        stateCountTest("3RG3/7/6r2/7/7/5BG1/4r12 r", new int[] {12, 48, 579, 1956, 23357});
    }

    @Test
    public void AF2() {
        stateCountTest("7/7/7/BG6/3b33/3RG3/7 r", new int[] {4, 31, 124, 1465, 5278});
    }

    @Test
    public void AJ1() {
        stateCountTest("7/6r3/1RG5/3b43/1r25/7/2BG3r1 r", new int[] {19, 278, 5405, 84079, 1660481});
    }

    @Test
    public void AJ2() {
        stateCountTest("7/7/7/7/7/b32RG3/2BG3b1 r", new int[] {4, 35, 132, 1551, 5879});
    }

    @Test
    public void R1() {
        stateCountTest("3RG3/3r33/3b33/7/7/7/3BG3 r", new int[] {8, 102, 1018, 12660, 136732});
    }

    @Test
    public void R2() {
        stateCountTest("1RG1r23/7/7/7/4b42/7/5BG1 b", new int[] {15, 118, 1815, 15395, 242472});
    }

    @Test
    public void AL1() {
        stateCountTest("7/7/4RGBG1/7/7/7/7 r", new int[] {4, 12, 48, 160, 625});
    }

    @Test
    public void AL2() {
        stateCountTest("2RG4/5r11/1b15/b16/7/7/3BG3 r", new int[] {7, 70, 480, 4836, 32716});
    }

    @Test
    public void AC1() {
        stateCountTest("7/r14b21/1r12BG2/1r12b21b2/r31r12b11/RG6/7 b", new int[] {25, 548, 13570, 299982, 7407857});
    }

    @Test
    public void AC2() {
        stateCountTest("b23r22/7/7/2RG1BG1r1/7/1b11r13/5r2b1 r", new int[] {22, 289, 6378, 85792, 1879963});
    }

    @Test
    public void Z1() {
        stateCountTest("3RG3/7/7/7/7/3b53/3BG3 b", new int[] {13, 36, 544, 1780, 29059});
    }

    @Test
    public void Z2() {
        stateCountTest("3RG3/7/7/1b11b21r11/7/3BG3/7 b", new int[] {15, 101, 1489, 9895, 144195});
    }

    @Test
    public void W1() {
        stateCountTest("7/2r11RG2/7/r11BG4/4r12/7/2r24 r", new int[] {21, 84, 1732, 6708, 134595});
    }

    @Test
    public void W2() {
        stateCountTest("7/3b23/r15r3/3BG3/3RG3/1b25/7 b", new int[] {16, 225, 3521, 50896, 819600});
    }

    @Test
    public void AM1() {
        stateCountTest("1BG3b1r1/7/2r23b2/b16/6r1/RG2r13/7 b", new int[] {15, 293, 4324, 81116, 1192193});
    }

    @Test
    public void AM2() {
        stateCountTest("7/4r12/r44BG1/6r1/7/b16/RG1b24 r", new int[] {18, 226, 3628, 44285, 770812});
    }

    @Test
    public void J1() {
        stateCountTest("3RG3/1b13b11/7/3r13/2r11r12/1r11r13/3BG3 r", new int[] {23, 242, 5479, 56886, 1258695});
    }

    @Test
    public void J2() {
        stateCountTest("1RG5/7/7/7/r1r25/7/BG1r14 r", new int[] {16, 32, 499, 1386, 20570});
    }

    @Test
    public void X1() {
        stateCountTest("4r1b11/7/7/3BG3/3RG3/7/7 r", new int[] {7, 39, 249, 1508, 10067});
    }

    @Test
    public void X2() {
        stateCountTest("7/7/BGRG5/1b2r24/2b1r13/7/7 b", new int[] {10, 107, 1097, 12902, 140109});
    }

    @Test
    public void B61() {
        stateCountTest("RG6/7/7/7/7/7/BGr15 r", new int[] {5, 8, 40, 111, 575});
    }

    @Test
    public void B62() {
        stateCountTest("7/7/RG2b33/7/7/7/BG6 b", new int[] {13, 36, 453, 1480, 18933});
    }

    @Test
    public void K1() {
        stateCountTest("4RG2/3b11r11/5b2BG/7/7/7/7 b", new int[] {11, 67, 820, 4094, 49101});
    }

    @Test
    public void K2() {
        stateCountTest("4BG2/r36/7/6b1/7/3RGb12/3b13 r", new int[] {11, 126, 1220, 14496, 155533});
    }

    @Test
    public void V1() {
        stateCountTest("7/3RG3/2r1r13/7/3BG3/7/4b12 r", new int[] {10, 70, 737, 5151, 54747});
    }

    @Test
    public void V2() {
        stateCountTest("7/2r1RG3/2r1r13/7/b12BG2b1/1b12b12/4b12 b", new int[] {21, 252, 5163, 67388, 1344848});
    }

    @Test
    public void Q1() {
        stateCountTest("3RG3/2r11r12/1r21r11r21/7/3b33/2b11b12/1b21BG3 b", new int[] {24, 692, 16260, 445030, 10369581});
    }

    @Test
    public void Q2() {
        stateCountTest("3RG3/4r12/3r43/7/3b33/3b23/3BG3 r", new int[] {15, 229, 3789, 62836, 1102243});
    }

    @Test
    public void AD2() {
        stateCountTest("7/r16/1RG1r23/1r1r11r22/7/b1b21b33/BG3b12 b", new int[] {21, 573, 11681, 306605, 6305917});
    }

    @Test
    public void H1() {
        stateCountTest("r1r11RG1r1r1/3r23/7/3r1b22/7/2b14/b1b11BG2b1 r", new int[] {21, 443, 9384, 193538, 4139602});
    }

    @Test
    public void H2() {
        stateCountTest("r22RG1r1r1/7/2r1r1r12/7/3b1b12/7/b2b11BG1b1b1 r", new int[] {24, 528, 12461, 270500, 6331224});
    }

    @Test
    public void G1() {
        stateCountTest("4RG2/4r12/1b21b23/2r22r21/5b21/3BGb12/7 b", new int[] {26, 469, 11939, 217613, 5501128});
    }

    @Test
    public void G2() {
        stateCountTest("1b22RG2/7/3b2BG2/2r12b11/2r14/7/7 r", new int[] {11, 196, 2092, 37842, 394031});
    }

    @Test
    public void B11() {
        stateCountTest("3RG1r1r1/2r11r12/7/7/3r23/2b21b12/b11BG2b1b1 b", new int[] {19, 452, 8617, 194017, 3697476});
    }

    @Test
    public void B12() {
        stateCountTest("3RG1r21/2b21r12/3r13/7/7/4b12/b12BG1b1b1 r", new int[] {15, 311, 4425, 89400, 1276054});
    }

    @Test
    public void S1() {
        stateCountTest("5RG1/2b24/4b22/7/4BG2/7/3r23 r", new int[] {9, 162, 1445, 25431, 231393});
    }

    @Test
    public void S2() {
        stateCountTest("7/2r11b12/4b12/3RG3/1r2b14/3r13/2BG1r12 b", new int[] {14, 297, 4052, 82926, 1108915});
    }

    @Test
    public void AI1() {
        stateCountTest("2RG2b41/7/7/3r41r3b3/7/7/3BG3 b", new int[] {16, 311, 5007, 102734, 1755563});
    }

    @Test
    public void AI2() {
        stateCountTest("3RG3/7/7/7/3r23/7/1r21BG1r21 r", new int[] {21, 54, 1109, 3536, 71240});
    }

    @Test
    public void D1() {
        stateCountTest("1r12RG1r2/2r12b41/7/7/7/5r31/b1b1BG3b1 b", new int[] {17, 339, 6140, 122598, 2322457});
    }

    @Test
    public void D2() {
        stateCountTest("r12RG3/1r12b2r4r1/3BG3/7/7/2b14/b1b13b1b1 r", new int[] {18, 415, 7891, 180922, 3581521});
    }

    private void stateCountTest(String fen, int[] expectedStates) {
        GameState gameState = GameStateGenerator.fromFen(fen, 0);
        MiniMaxAI MiniMaxAI = new MiniMaxAI();

        int sum = 0;

        for (int depth = 1; depth <= expectedStates.length; depth++) {
            MiniMaxAI.findBestMoveFixedDepth(gameState, depth);
            int statesThisDepth = MiniMaxAI.getStateCount() - sum;
            Assertions.assertEquals(expectedStates[depth - 1], statesThisDepth);
            sum += statesThisDepth;
        }
    }
}
