package pvp;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.particle.ParticlesMode;

public class FpsBoost {
    public static void toggle(MinecraftClient mc) {
        GameOptions o = mc.options;
        if (!Config.boost) {
            Config.backup = o.getParticles().getValue().name() + "," + o.getCloudRenderMode().getValue().name() + ","
                + o.getEntityShadows().getValue() + "," + o.getBiomeBlendRadius().getValue() + ","
                + o.getViewDistance().getValue() + "," + o.getEntityDistanceScaling().getValue() + ","
                + o.getEnableVsync().getValue() + "," + o.getMaxFps().getValue();
            o.getParticles().setValue(ParticlesMode.MINIMAL);
            o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
            o.getEntityShadows().setValue(false);
            o.getBiomeBlendRadius().setValue(0);
            o.getViewDistance().setValue(Math.min(8, o.getViewDistance().getValue()));
            o.getEntityDistanceScaling().setValue(0.75);
            o.getEnableVsync().setValue(false);
            o.getMaxFps().setValue(260);
            Config.boost = true;
        } else {
            try {
                String[] b = Config.backup.split(",");
                o.getParticles().setValue(ParticlesMode.valueOf(b[0]));
                o.getCloudRenderMode().setValue(CloudRenderMode.valueOf(b[1]));
                o.getEntityShadows().setValue(Boolean.parseBoolean(b[2]));
                o.getBiomeBlendRadius().setValue(Integer.parseInt(b[3]));
                o.getViewDistance().setValue(Integer.parseInt(b[4]));
                o.getEntityDistanceScaling().setValue(Double.parseDouble(b[5]));
                o.getEnableVsync().setValue(Boolean.parseBoolean(b[6]));
                o.getMaxFps().setValue(Integer.parseInt(b[7]));
            } catch (RuntimeException e) {
                e.printStackTrace();
            }
            Config.boost = false;
        }
        o.write();
        Config.save();
    }
}
