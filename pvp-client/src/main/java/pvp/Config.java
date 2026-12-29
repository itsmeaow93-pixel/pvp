package pvp;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public class Config {
    public static boolean autoTotem = false, hud = true, noHurtCam = false, coords = true;
    public static int cape = 1;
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
            try { cape = Math.floorMod(Integer.parseInt(p.getProperty("cape", "1")), 6); }
            catch (NumberFormatException e) { cape = 1; }
        } catch (IOException e) { e.printStackTrace(); }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("autoTotem", "" + autoTotem);
        p.setProperty("hud", "" + hud);
        p.setProperty("noHurtCam", "" + noHurtCam);
        p.setProperty("coords", "" + coords);
        p.setProperty("cape", "" + cape);
        try (Writer w = Files.newBufferedWriter(FILE)) { p.store(w, null); }
        catch (IOException e) { e.printStackTrace(); }
    }
}
