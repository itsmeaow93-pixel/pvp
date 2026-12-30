package pvp;

/** جای هر بخش HUD. */
public class Hud {
    public static final String[] NAMES = {"Info", "Armor", "Keys", "Coords", "Target"};
    private static final int[][] SIZE = {{110, 33}, {20, 72}, {60, 58}, {130, 10}, {120, 30}};

    public static int w(int i) { return SIZE[i][0]; }
    public static int h(int i) { return SIZE[i][1]; }

    public static int x(int i, int screenW) {
        double fx = Config.pos[i][0];
        int def = switch (i) { case 2 -> screenW - 65; case 4 -> screenW / 2 + 20; default -> 5; };
        return fx < 0 ? def : (int) (fx * screenW);
    }

    public static int y(int i, int screenH) {
        double fy = Config.pos[i][1];
        int def = switch (i) { case 1 -> 42; case 3 -> screenH - 14; case 4 -> screenH / 2 + 20; default -> 5; };
        return fy < 0 ? def : (int) (fy * screenH);
    }
}
