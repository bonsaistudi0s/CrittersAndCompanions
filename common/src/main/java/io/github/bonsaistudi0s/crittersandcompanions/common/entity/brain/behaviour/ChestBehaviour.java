package io.github.bonsaistudi0s.crittersandcompanions.common.entity.brain.behaviour;

import io.github.bonsaistudi0s.crittersandcompanions.common.registry.CACTags;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.*;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

public class ChestBehaviour implements Behaviour {

    @FunctionalInterface
    public interface MenuFactory {
        AbstractContainerMenu create(int containerId, Inventory playerInventory, SimpleContainer container);
    }

    private final TamableAnimal owner;
    private final EntityDataAccessor<Boolean> dataAccessor;
    private final int slots;
    private final MenuFactory menuFactory;
    private SimpleContainer inventory;
    private @Nullable Player viewer = null;

    public ChestBehaviour(TamableAnimal owner, EntityDataAccessor<Boolean> dataAccessor, int slots, MenuFactory menuFactory) {
        this.owner = owner;
        this.dataAccessor = dataAccessor;
        this.slots = slots;
        this.menuFactory = menuFactory;
        this.inventory = new SimpleContainer(slots);
    }

    public boolean hasChest() {
        return owner.getEntityData().get(dataAccessor);
    }

    public void setHasChest(boolean value) {
        owner.getEntityData().set(dataAccessor, value);
        owner.refreshDimensions();
    }

    public boolean isBeingAccessed() {
        return viewer != null;
    }

    @Override
    public void defineSyncedData(SynchedEntityData.Builder builder) {
        builder.define(dataAccessor, false);
    }

    @Override
    public void serverTick() {
        if (viewer != null && viewer.containerMenu == viewer.inventoryMenu) {
            viewer = null;
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!owner.isTame() || !owner.isOwnedBy(player)) {
            return InteractionResult.PASS;
        }

        if (player.isSecondaryUseActive()) {
            if (hasChest()) {
                if (!owner.level().isClientSide()) {
                    viewer = player;
                    var title = owner.getDisplayName();
                    var inv = inventory;
                    player.openMenu(new SimpleMenuProvider(
                            (id, playerInv, p) -> menuFactory.create(id, playerInv, inv),
                            title
                    ));
                }
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        }

        var stack = player.getItemInHand(hand);
        if (!hasChest() && stack.is(CACTags.WOODEN_CHESTS) && !owner.isBaby()) {
            if (!owner.level().isClientSide()) {
                setHasChest(true);
                owner.playSound(
                        SoundEvents.DONKEY_CHEST,
                        1.0F,
                        (owner.getRandom().nextFloat() - owner.getRandom().nextFloat()) * 0.2F + 1.0F
                );
                stack.consume(1, player);
            }
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }

    @Override
    public void save(ValueOutput output) {
        output.putBoolean("HasChest", hasChest());
        if (hasChest()) {
            var typedOutputList = output.list("ChestItems", ItemStackWithSlot.CODEC);

            for (var i = 0; i < this.inventory.getContainerSize(); i++) {
                var itemStack = this.inventory.getItem(i);
                if (!itemStack.isEmpty()) {
                    typedOutputList.add(new ItemStackWithSlot(i, itemStack));
                }
            }
        }
    }

    @Override
    public void read(ValueInput input) {
        setHasChest(input.getBooleanOr("HasChest", false));
        inventory = new SimpleContainer(slots);
        if (hasChest()) {
            for (var itemStackWithSlot : input.listOrEmpty("ChestItems", ItemStackWithSlot.CODEC)) {
                if (itemStackWithSlot.isValidInContainer(this.inventory.getContainerSize())) {
                    this.inventory.setItem(itemStackWithSlot.slot(), itemStackWithSlot.stack());
                }
            }
        }
    }

    @Override
    public void dropEquipment(ServerLevel level) {
        if (hasChest()) {
            owner.spawnAtLocation(level, Items.CHEST);
            for (var i = 0; i < inventory.getContainerSize(); i++) {
                var stack = inventory.getItem(i);
                if (!stack.isEmpty()) {
                    owner.spawnAtLocation(level, stack);
                }
            }
            setHasChest(false);
            inventory = new SimpleContainer(slots);
            viewer = null;
        }
    }
}
