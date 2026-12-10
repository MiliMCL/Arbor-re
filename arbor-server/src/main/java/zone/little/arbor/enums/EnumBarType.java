package zone.little.arbor.enums;

import com.mojang.datafixers.util.Pair;
import zone.little.arbor.functions.bars.TickableStatusBar;
import zone.little.arbor.functions.bars.impl.Membar;
import zone.little.arbor.functions.bars.impl.RegionBar;
import zone.little.arbor.functions.bars.impl.TpsBar;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import java.lang.reflect.Constructor;
import java.util.Map;
import java.util.function.Supplier;

public enum EnumBarType {
    TPS(
            TpsBar.class,
            "tps",
            "function.tpsbar.enabled",
            TpsBar::buildSettings
    ),
    MEMORY(
            Membar.class,
            "memory",
            "membar",
            "function.membar.enabled",
            Membar::buildSettings
    ),
    REGION(
            RegionBar.class,
            "region",
            "function.regionbar.enabled",
            RegionBar::buildSettings
    );

    private final Class<? extends TickableStatusBar> clazz;
    private final String name;
    private final String commandName;
    private final String configPath;
    private final String configOrigin;
    private final Supplier<Map<String, Object>> settingsProvider;

    EnumBarType(Class<? extends TickableStatusBar> clazz, String name, String configPath, Supplier<Map<String, Object>> settingsProvider) {
        this(clazz, name, name + "bar", configPath, settingsProvider);
    }

    EnumBarType(Class<? extends TickableStatusBar> clazz, String name, String commandName, String configPath, Supplier<Map<String, Object>> settingsProvider) {
        this(clazz, name, commandName, new Pair<>("arbor", configPath), settingsProvider);
    }

    EnumBarType(Class<? extends TickableStatusBar> clazz, String name, String commandName, @NonNull Pair<String, String> configPath, Supplier<Map<String, Object>> settingsProvider) {
        this.clazz = clazz;
        this.name = name;
        this.commandName = commandName;
        this.configPath = configPath.getSecond();
        this.configOrigin = configPath.getFirst();
        this.settingsProvider = settingsProvider;
    }

    // Arbor start - cache the reflective constructor per bar class; newBar() runs on every
    // player join and every status-bar reload, and getConstructor() repeats the lookup plus
    // access checks each time
    private static final ClassValue<Constructor<? extends TickableStatusBar>> BAR_CONSTRUCTOR = new ClassValue<>() {
        @Override
        protected Constructor<? extends TickableStatusBar> computeValue(Class<?> type) {
            try {
                return type.asSubclass(TickableStatusBar.class).getConstructor(Player.class);
            } catch (NoSuchMethodException e) {
                throw new IllegalStateException("Status bar " + type.getName() + " has no (Player) constructor", e);
            }
        }
    };
    // Arbor end

    @NotNull
    public TickableStatusBar newBar(Player player) {
        try {
            return BAR_CONSTRUCTOR.get(this.clazz).newInstance(player);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public Map<String, Object> getSettings() {
        return this.settingsProvider.get();
    }

    public String getCommandName() {
        return this.commandName;
    }

    public String getName() {
        return this.name;
    }

    public String getConfigOrigin() {
        return this.configOrigin;
    }

    public String getConfigPath() {
        return this.configPath;
    }
}
