package dev.aurelium.slate.util;

import dev.aurelium.slate.text.TextFormatter;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.TooltipDisplay;
import io.papermc.paper.datacomponent.item.TooltipDisplay.Builder;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.bungeecord.BungeeComponentSerializer;
import net.md_5.bungee.api.chat.BaseComponent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class PaperUtil {

    public static final boolean IS_PAPER = init();
    public static final boolean IS_RELOCATED = isAdventureRelocated();

    private static boolean init() {
        return hasClass("com.destroystokyo.paper.PaperConfig") || hasClass("io.papermc.paper.configuration.Configuration");
    }

    private static boolean isAdventureRelocated() {
        Class<Component> clazz = Component.class;
        String packageName = clazz.getPackage() != null ? clazz.getPackage().getName() : "";
        return !packageName.startsWith("net.kyori.adventure.text");
    }

    private static boolean hasClass(String className) {
        try {
            Class.forName(className);
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    @SuppressWarnings("deprecation")
    public static void setDisplayName(ItemMeta meta, Component component) {
        if (IS_PAPER) {
            if (IS_RELOCATED) {
                meta.setDisplayNameComponent(BungeeComponentSerializer.get().serialize(component));
            } else {
                meta.displayName(component);
            }
        } else {
            meta.setDisplayName(new TextFormatter().toString(component));
        }
    }

    @SuppressWarnings("deprecation")
    public static void setLore(ItemMeta meta, List<Component> components) {
        if (IS_PAPER) {
            if (IS_RELOCATED) {
                List<BaseComponent[]> bungee = new ArrayList<>();
                BungeeComponentSerializer serializer = BungeeComponentSerializer.get();
                for (Component component : components) {
                    bungee.add(serializer.serialize(component));
                }
                meta.setLoreComponents(bungee);
            } else {
                meta.lore(components);
            }
        } else {
            List<String> text = new ArrayList<>();
            TextFormatter tf = new TextFormatter();
            for (Component component : components) {
                text.add(tf.toString(component));
            }
            meta.setLore(text);
        }
    }

    public static void disableSplitLinesTooltip(ItemStack item) {
        if (IS_PAPER && VersionUtil.isAtLeastVersion(26, 4)) {
            TooltipDisplay existing = item.getData(DataComponentTypes.TOOLTIP_DISPLAY);
            Builder builder = TooltipDisplay.tooltipDisplay();
            if (existing != null) {
                builder.hiddenComponents(existing.hiddenComponents());
                builder.hideTooltip(existing.hideTooltip());
            }
            builder.splitLines(false);
            item.setData(DataComponentTypes.TOOLTIP_DISPLAY, builder.build());
        }
    }
}