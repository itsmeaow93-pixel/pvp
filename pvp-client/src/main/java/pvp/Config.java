package pvp;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public class Config {
    public static boolean autoTotem = false, hud = true, noHurtCam = false;
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("pvpclient.properties");

    public static void load() {
        if (!Files.exists(FILE)) return;
        try (Reader r = Files.newBufferedReader(FILE)) {
            Properties p = new Properties();
            p.load(r);
            autoTotem = Boolean.parseBoolean(p.getProperty("autoTotem", "false"));
            hud = Boolean.parseBoolean(p.getProperty("hud", "true"));
            noHurtCam = Boolean.parseBoolean(p.getProperty("noHurtCam", "false"));
        } catch (IOException e) { e.printStackTrace(); }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("autoTotem", "" + autoTotem);
        p.setProperty("hud", "" + hud);
        p.setProperty("noHurtCam", "" + noHurtCam);
        try (Writer w = Files.newBufferedWriter(FILE)) { p.store(w, null); }
        catch (IOException e) { e.printStackTrace(); }
    }
}
