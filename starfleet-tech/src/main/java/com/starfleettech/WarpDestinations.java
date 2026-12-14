package com.starfleettech;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

import java.util.List;

public final class WarpDestinations {
    public record Destination(String name, ResourceLocation dimension) {}

    // Dimension ids read from the Ad Astra 1.15.21 jar.
    public static final List<Destination> LIST = List.of(
            new Destination("Ocean World", new ResourceLocation("minecraft", "overworld")),
            new Destination("Moon", new ResourceLocation("ad_astra", "moon")),
            new Destination("Mars", new ResourceLocation("ad_astra", "mars")),
            new Destination("Venus", new ResourceLocation("ad_astra", "venus")),
            new Destination("Mercury", new ResourceLocation("ad_astra", "mercury")),
            new Destination("Glacio", new ResourceLocation("ad_astra", "glacio")),
            new Destination("Vulcan", new ResourceLocation("starfleet_tech", "vulcan")),
            new Destination("Risa", new ResourceLocation("starfleet_tech", "risa")),
            new Destination("Bajor", new ResourceLocation("starfleet_tech", "bajor")),
            new Destination("Andoria", new ResourceLocation("starfleet_tech", "andoria")),
            new Destination("Cardassia", new ResourceLocation("starfleet_tech", "cardassia")),
            new Destination("Betazed", new ResourceLocation("starfleet_tech", "betazed")),
            new Destination("Ferenginar", new ResourceLocation("starfleet_tech", "ferenginar")),
            new Destination("Qo'noS", new ResourceLocation("starfleet_tech", "qonos"))
    );

    private static final String KEY = "starfleet_tech_warp_destination";

    private WarpDestinations() {}

    public static int indexOf(String dimension) {
        for (int i = 0; i < LIST.size(); i++) {
            if (LIST.get(i).dimension().toString().equals(dimension)) {
                return i;
            }
        }
        return 0;
    }

    public static int getSelected(Player player) {
        return Math.floorMod(player.getPersistentData().getInt(KEY), LIST.size());
    }

    public static void setSelected(Player player, int index) {
        player.getPersistentData().putInt(KEY, index);
    }
}
