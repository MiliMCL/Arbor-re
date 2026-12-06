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

@ConfigClassInfo(category = EnumConfigCategory.FUNCTION, name = "tpsbar")
public class TpsBarConfig implements IConfigModule {
    private static final Logger LOGGER = LogUtils.getLogger();

    private static final int MIN_COLOR_LIST_SIZE = 4;
    private static final int MAX_VALUE_PRECISION = 20;

    private static final List<BossBar.Color> DEFAULT_BAR_COLORS = List.of(BossBar.Color.GREEN, BossBar.Color.YELLOW, BossBar.Color.RED, BossBar.Color.PURPLE);
    private static final List<String> DEFAULT_TPS_COLORS = List.of("<gradient:#55ff55:#00aa00><text></gradient>", "<gradient:#ffff55:#ffaa00><text></gradient>", "<gradient:#ff5555:#aa0000><text></gradient>", "<gradient:#55ff55:#00aa00><text></gradient>");
    private static final List<String> DEFAULT_PING_COLORS = DEFAULT_TPS_COLORS;
    private static final List<String> DEFAULT_CHUNKHOT_COLORS = DEFAULT_TPS_COLORS;

    @ConfigInfo(name = "enabled")
    public static boolean tpsbarEnabled = false;
    @ConfigInfo(name = "format")
    public static String tpsBarFormat = "<gray>TPS<yellow>:</yellow> <tps> MSPT<yellow>:</yellow> <mspt> Ping<yellow>:</yellow> <ping>ms ChunkHot<yellow>:</yellow> <chunkhot>";
    @ConfigInfo(name = "bar_color_list")
    public static List<BossBar.Color> barColors = new ArrayList<>(DEFAULT_BAR_COLORS);
    @ConfigInfo(name = "tps_color_list")
    public static List<String> tpsColors = new ArrayList<>(DEFAULT_TPS_COLORS);
    @ConfigInfo(name = "ping_color_list")
    public static List<String> pingColors = new ArrayList<>(DEFAULT_PING_COLORS);
    @ConfigInfo(name = "chunkhot_color_list")
    public static List<String> chunkHotColors = new ArrayList<>(DEFAULT_CHUNKHOT_COLORS);
    @ConfigInfo(name = "update_interval_ticks")
    public static int updateInterval = 15;
    @ConfigInfo(name = "precision_of_tps_value", comments = "示例（若 tps 为 20.00000000）（值 -> 结果）：2 -> 20.00, 1 -> 20.0")
    public static int precisionOfTPS = 2;
    @ConfigInfo(name = "precision_of_mspt_value", comments = "示例（若 mspt 为 20.00000000）（值 -> 结果）：2 -> 20.00, 1 -> 20.0")
    public static int precisionOfMSPT = 2;
    @ConfigInfo(name = "display", comments = "可用的显示方式：BOSS_BAR, ACTION_BAR, TAB_LIST")
    public static EnumStatusBarDisplay display = EnumStatusBarDisplay.BOSS_BAR;

    @DoNotLoad
    private static boolean inited = false;

    @Override
    public void onLoaded(CommentedFileConfig configInstance, @Nullable Set<Exception> e) {
        validateLists();

        TickableStatusBarList.raiseGlobalReload(EnumBarType.TPS);

        if (!inited) { // command has moved to CommandRegister
            inited = true;
        }
    }

    /**
     * Guards the colour lists and the precision fields against broken user configuration:
     * the status bars index these lists by fixed positions, so a shorter list would otherwise
     * throw {@link IndexOutOfBoundsException} on every refresh.
     */
    private static void validateLists() {
        TpsBarConfig.barColors = withMinimumSize(TpsBarConfig.barColors, MIN_COLOR_LIST_SIZE, DEFAULT_BAR_COLORS, "bar_color_list");
        TpsBarConfig.tpsColors = withMinimumSize(TpsBarConfig.tpsColors, MIN_COLOR_LIST_SIZE, DEFAULT_TPS_COLORS, "tps_color_list");
        TpsBarConfig.pingColors = withMinimumSize(TpsBarConfig.pingColors, MIN_COLOR_LIST_SIZE, DEFAULT_PING_COLORS, "ping_color_list");
        TpsBarConfig.chunkHotColors = withMinimumSize(TpsBarConfig.chunkHotColors, MIN_COLOR_LIST_SIZE, DEFAULT_CHUNKHOT_COLORS, "chunkhot_color_list");

        TpsBarConfig.precisionOfTPS = Math.clamp(TpsBarConfig.precisionOfTPS, 0, MAX_VALUE_PRECISION);
        TpsBarConfig.precisionOfMSPT = Math.clamp(TpsBarConfig.precisionOfMSPT, 0, MAX_VALUE_PRECISION);
    }

    private static <T> List<T> withMinimumSize(final List<T> values, final int minimumSize, final List<T> defaults, final String key) {
        if (values != null && values.size() >= minimumSize) {
            return values;
        }

        LOGGER.warn("Config entry {} must contain at least {} entries but got {}; falling back to the default list.",
                key, minimumSize, values == null ? "null" : values.size());
        // always hand back a mutable copy so later writes cannot hit List.of(...) immutability
        return new ArrayList<>(defaults);
    }

    @Override
    public void onUnloaded(CommentedFileConfig configInstance) {
        Bukkit.getCommandMap().getKnownCommands().remove("arbor:tpsbar");
    }
}