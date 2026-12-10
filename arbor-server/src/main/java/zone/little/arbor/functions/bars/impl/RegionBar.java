package zone.little.arbor.functions.bars.impl;

import ca.spottedleaf.moonrise.common.time.TickData;
import io.papermc.paper.threadedregions.ThreadedRegionizer;
import io.papermc.paper.threadedregions.TickRegionScheduler;
import io.papermc.paper.threadedregions.TickRegions;
import zone.little.arbor.config.modules.function.RegionBarConfig;
import zone.little.arbor.enums.EnumStatusBarDisplay;
import zone.little.arbor.functions.bars.TickableStatusBar;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.minecraft.world.entity.player.Player;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.UnmodifiableView;
import org.jspecify.annotations.NonNull;

import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class RegionBar extends TickableStatusBar {
    public RegionBar(Player player) {
        super(player);
    }

    public static @NonNull @UnmodifiableView Map<String, Object> buildSettings() {
        final HashMap<String, Object> ret = new HashMap<>();

        ret.put(TickableStatusBar.SETTING_KEY_ENABLED, RegionBarConfig.regionbarEnabled);
        ret.put(TickableStatusBar.SETTING_DISPLAY, RegionBarConfig.display);
        ret.put(TickableStatusBar.SETTING_KEY_UPDATE_INTERVALS, RegionBarConfig.updateInterval);

        return Collections.unmodifiableMap(ret);
    }

    @Override
    public void updateDisplay(@Nullable BossBar bar, @NonNull Player owner) {
        final EnumStatusBarDisplay display = this.getDisplay();
        final CraftPlayer apiOwner = (CraftPlayer) owner.getBukkitEntity();

        final ThreadedRegionizer.ThreadedRegion<TickRegions.TickRegionData, TickRegions.TickRegionSectionData> region = TickRegionScheduler.getCurrentRegion();
        final TickData.TickReportData reportData = region.getData().getRegionSchedulingHandle().getTickReport5s(System.nanoTime());
        final TickRegions.RegionStats regionStats = region.getData().getRegionStats();

        final double utilisation = reportData.utilisation();
        final int chunkCount = regionStats.getChunkCount();
        final int playerCount = regionStats.getPlayerCount();
        final int entityCount = regionStats.getEntityCount();

        final double utilisationPercent = utilisation * 100.0;
        // Arbor start - always format with Locale.ROOT so the decimal separator is '.' no matter
        // which locale the server runs under (the old default-locale DecimalFormat could emit
        // ',' and the value was parsed back with Double.parseDouble, which only accepts '.')
        final String formattedUtil = String.format(Locale.ROOT, "%.1f", utilisationPercent);
        // Arbor end
        final Component message = MiniMessage.miniMessage().deserialize(
                RegionBarConfig.regionBarFormat,
                Placeholder.component("util", getUtilComponent(utilisationPercent, formattedUtil)),
                Placeholder.component("chunks", getChunksComponent(chunkCount)),
                Placeholder.component("players", getPlayersComponent(playerCount)),
                Placeholder.component("entities", getEntitiesComponent(entityCount))
        );

        switch (display) {
            case ACTION_BAR -> apiOwner.sendActionBar(message);

            case BOSS_BAR ->
                    bar.name(message).color(barColorForUtil(utilisationPercent)).progress((float) Math.clamp(utilisation, 0, 1.0));

            case TAB_LIST -> apiOwner.sendPlayerListFooter(message);

            default -> throw new IllegalStateException();
        }
    }

    // the "<text>" templates are plain text placeholders; building the component directly avoids
    // a MiniMessage parse per placeholder and per refresh
    private static @NotNull Component getEntitiesComponent(int entities) {
        return Component.text(entities);
    }

    private static @NotNull Component getPlayersComponent(int players) {
        return Component.text(players);
    }

    private static @NotNull Component getChunksComponent(int chunks) {
        return Component.text(chunks);
    }

    private static @NotNull Component getUtilComponent(double utilisationPercent, String formattedUtil) {
        return cachedText(textPlaceholderForUtil(utilisationPercent), formattedUtil + "%");
    }

    private static BossBar.Color barColorForUtil(double util) {
        if (util > 100) {
            return RegionBarConfig.barColors.get(3);
        }

        if (util >= 70) {
            return RegionBarConfig.barColors.get(2);
        }

        if (util >= 50) {
            return RegionBarConfig.barColors.get(1);
        }

        return RegionBarConfig.barColors.get(0);
    }

    private static String textPlaceholderForUtil(double util) {
        if (util > 100) {
            return RegionBarConfig.utilColors.get(3);
        }

        if (util >= 70) {
            return RegionBarConfig.utilColors.get(2);
        }

        if (util >= 50) {
            return RegionBarConfig.utilColors.get(1);
        }

        return RegionBarConfig.utilColors.get(0);
    }
}
