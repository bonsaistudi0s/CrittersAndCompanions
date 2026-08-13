package io.github.bonsaistudi0s.crittersandcompanions.common.item;

import io.github.bonsaistudi0s.crittersandcompanions.common.config.CACCommonConfig;
import io.github.bonsaistudi0s.crittersandcompanions.common.platform.PlatformHooks;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jspecify.annotations.NonNull;

import java.util.Comparator;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;

public class PearlNecklaceItem extends Item {

    private static Stream<ItemStack> getEquipment(Player player) {
        return Stream.of(
                player.getInventory().getNonEquipmentItems().stream(),
                PlatformHooks.getAdditionalEquipment(player)
        ).flatMap(Function.identity());
    }

    public static Optional<PearlNecklaceItem> getWearing(Entity entity) {
        if (!(entity instanceof Player player)) return Optional.empty();
        return getEquipment(player)
                .map(ItemStack::getItem)
                .filter(it -> it instanceof PearlNecklaceItem)
                .map(it -> (PearlNecklaceItem) it)
                .max(Comparator.comparing(PearlNecklaceItem::getLevel));
    }

    private final int level;

    public PearlNecklaceItem(Properties properties, int necklaceLevel) {
        super(properties);
        this.level = necklaceLevel;
    }

    private String percentage(int level, double base) {
        return String.format("%.0f", level * 100 * base);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(@NonNull ItemStack stack, Item.@NonNull TooltipContext context, @NonNull TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder, @NonNull TooltipFlag flag) {
        tooltipAdder.accept(Component.translatable("pearl_necklace.level", this.level).withStyle(ChatFormatting.DARK_GRAY));
        tooltipAdder.accept(Component.empty());

        tooltipAdder.accept(Component.translatable("pearl_necklace.swim_speed", percentage(level, CACCommonConfig.HANDLER.instance().necklace.swimSpeed)).withStyle(ChatFormatting.GRAY));
        tooltipAdder.accept(Component.translatable("pearl_necklace.drowned_range", percentage(level, CACCommonConfig.HANDLER.instance().necklace.drownedRangeDebuff)).withStyle(ChatFormatting.GRAY));
        if (level > 1) {
            tooltipAdder.accept(Component.translatable("pearl_necklace.guardian_range", percentage(level, CACCommonConfig.HANDLER.instance().necklace.guardianRangeDebuff)).withStyle(ChatFormatting.GRAY));
        }
    }

    public int getLevel() {
        return this.level;
    }
}
