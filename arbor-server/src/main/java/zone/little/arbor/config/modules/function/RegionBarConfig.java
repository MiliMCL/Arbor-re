package zone.little.arbor.config.modules.function;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.mojang.logging.LogUtils;
import zone.little.arbor.config.IConfigModule;
import zone.little.arbor.config.flags.ConfigClassInfo;
import zone.little.arbor.config.flags.ConfigInfo;
import zone.little.arbor.config.flags.DoNotLoad;
import zone.little.arbor.enums.EnumBarType;
import zone.little.arbor.enums.EnumConfigCategory;
import zone.little.arbor.enums.EnumStatusBarDisplay;
import zone.little.arbor.functions.bars.TickableStatusBarList;
import net.kyori.adventure.bossbar.BossBar;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@ConfigClassInfo(category = EnumConfigCategory.FUNCTION, name = "regionbar")
public class RegionBarConfig implements IConfigModule {
    private static final Logger LOGGER = LogUtils.getLogger();

    private static final int MIN_COLOR_LIST_SIZE = 4;

    private static final List<BossBar.Color> DEFAULT_BAR_COLORS = List.of(BossBar.Color.GREEN, BossBar.Color.YELLOW, BossBar.Color.RED, BossBar.Color.PURPLE);
    private static final List<String> DEFAULT_UTIL_COLORS = List.of("<gradient:#55ff55:#00aa00><text></gradient>", "<gradient:#ffff55:#ffaa00><text></gradient>", "<gradient:#ff5555:#aa0000><text></gradient>", "<gradient:#55ff55:#00aa00><text></gradient>");

    @ConfigInfo(name = "enabled")
    public static boolean regionbarEnabled = false;
    @ConfigInfo(name = "format")
    public static String regionBarFormat = "<gray>Util<yellow>:</yellow> <util> Chunks<yellow>:</yellow> <green><chunks></green> Players<yellow>:</yellow> <green><players></green> Entities<yellow>:</yellow> <green><entities></green>";
    @ConfigInfo(name = "bar_color_list")
    public static List<BossBar.Color> barColors = new ArrayList<>(DEFAULT_BAR_COLORS);
    @ConfigInfo(name = "util_color_list")
    public static List<String> utilColors = new ArrayList<>(DEFAULT_UTIL_COLORS);
    @ConfigInfo(name = "update_interval_ticks")
    public static int updateInterval = 15;
    @ConfigInfo(name = "display", comments = "可用的显示方式：BOSS_BAR, ACTION_BAR, TAB_LIST")
    public static EnumStatusBarDisplay display = EnumStatusBarDisplay.BOSS_BAR;

    @DoNotLoad
    private static boolean inited = false;

    @Override
    public void onLoaded(CommentedFileConfig configInstance, @Nullable Set<Exception> e) {
        validateLists();

        TickableStatusBarList.raiseGlobalReload(EnumBarType.REGION);

        if (!inited) { // command has moved to CommandRegister
            inited = true;
        }
    }

    /**
     * The status bar indexes these lists by fixed positions, so a shorter list would otherwise
     * throw {@link IndexOutOfBoundsException} on every refresh.
     */
    private static void validateLists() {
        RegionBarConfig.barColors = withMinimumSize(RegionBarConfig.barColors, MIN_COLOR_LIST_SIZE, DEFAULT_BAR_COLORS, "bar_color_list");
        RegionBarConfig.utilColors = withMinimumSize(RegionBarConfig.utilColors, MIN_COLOR_LIST_SIZE, DEFAULT_UTIL_COLORS, "util_color_list");
    }

    private static <T> List<T> withMinimumSize(final List<T> values, final int minimumSize, final List<T> defaults, final String key) {
        if (values != null && values.size() >= minimumSize) {
            return values;
        }

        LOGGER.warn("Config entry {} must contain at least {} entries but got {}; falling back to the default list.",
                key, minimumSize, values == null ? "null" : values.size());
        return new ArrayList<>(defaults);
    }

    @Override
    public void onUnloaded(CommentedFileConfig configInstance) {
        Bukkit.getCommandMap().getKnownCommands().remove("arbor:regionbar");
    }
}