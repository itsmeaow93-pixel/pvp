package pvp;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public class Config {
    public static boolean autoTotem = false, hud = true, noHurtCam = false, coords = true, boost = false, freeLook = true, target = true;
    public static final double[][] pos = {{-1, -1}, {-1, -1}, {-1, -1}, {-1, -1}, {-1, -1}};
    public static String backup = "";
    public static int cape = 1, cross = 1, crossColor = 0;
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("pvpclient.properties");

    public static void load() {
        if (!Files.exists(FILE)) return;
        try (Reader r = Files.newBufferedReader(FILE)) {
            Properties p = new Properties();
            p.load(r);
            autoTotem = Boolean.parseBoolean(p.getProperty("autoTotem", "false"));
            hud = Boolean.parseBoolean(p.getProperty("hud", "true"));
            noHurtCam = Boolean.parseBoolean(p.getProperty("noHurtCam", "false"));
            coords = Boolean.parseBoolean(p.getProperty("coords", "true"));
            try { cape = Math.floorMod(Integer.parseInt(p.getProperty("cape", "1")), 8); }
            catch (NumberFormatException e) { cape = 1; }
            freeLook = Boolean.parseBoolean(p.getProperty("freeLook", "true"));
            target = Boolean.parseBoolean(p.getProperty("target", "true"));
            for (int i = 0; i < pos.length; i++)
                for (int j = 0; j < 2; j++)
                    try { pos[i][j] = Double.parseDouble(p.getProperty("pos." + i + "." + j, "-1")); }
                    catch (NumberFormatException e) { pos[i][j] = -1; }
            try {
                cross = Math.floorMod(Integer.parseInt(p.getProperty("cross", "1")), 5);
                crossColor = Math.floorMod(Integer.parseInt(p.getProperty("crossColor", "0")), 5);
            } catch (NumberFormatException e) { cross = 1; crossColor = 0; }
            boost = Boolean.parseBoolean(p.getProperty("boost", "false"));
            backup = p.getProperty("backup", "");
        } catch (IOException e) { e.printStackTrace(); }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("autoTotem", "" + autoTotem);
        p.setProperty("hud", "" + hud);
        p.setProperty("noHurtCam", "" + noHurtCam);
        p.setProperty("coords", "" + coords);
        p.setProperty("cape", "" + cape);
        p.setProperty("freeLook", "" + freeLook);
        p.setProperty("target", "" + target);
        for (int i = 0; i < pos.length; i++)
            for (int j = 0; j < 2; j++) p.setProperty("pos." + i + "." + j, "" + pos[i][j]);
        p.setProperty("cross", "" + cross);
        p.setProperty("crossColor", "" + crossColor);
        p.setProperty("boost", "" + boost);
        p.setProperty("backup", backup);
        try (Writer w = Files.newBufferedWriter(FILE)) { p.store(w, null); }
        catch (IOException e) { e.printStackTrace(); }
    }
}
