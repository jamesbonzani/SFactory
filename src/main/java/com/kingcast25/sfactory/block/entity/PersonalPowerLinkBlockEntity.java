package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.init.ModBlockEntities;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

/** Takes power from the pole it is wired to and charges what its owner carries, wherever they are, while its chunk is loaded. */
public class PersonalPowerLinkBlockEntity extends BlockEntity {

    /** FE a tick it passes on, as much as a Mk.2 pole charges with. */
    public static final int RATE = 500;

    /** Those that are loaded now, by owner. */
    private static final Map<UUID, Set<PersonalPowerLinkBlockEntity>> LOADED = new ConcurrentHashMap<>();

    public final PowerBuffer energyCap = new PowerBuffer(this::setChanged);
    private @Nullable UUID owner;

    public PersonalPowerLinkBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PERSONAL_POWER_LINK.get(), pos, state);
        energyCap.fit(RATE);
    }

    public @Nullable UUID owner() { return owner; }

    public void setOwner(UUID owner) {
        forget();
        this.owner = owner;
        remember();
        setChanged();
    }

    /** One of the owner's loaded links that has power, or null. */
    public static @Nullable PersonalPowerLinkBlockEntity of(UUID owner) {
        for (PersonalPowerLinkBlockEntity link : LOADED.getOrDefault(owner, Set.of())) if (link.energyCap.getAmountAsInt() > 0) return link;
        return null;
    }

    private void remember() {
        if (owner != null && level != null && !level.isClientSide()) LOADED.computeIfAbsent(owner, id -> ConcurrentHashMap.newKeySet()).add(this);
    }

    private void forget() {
        if (owner != null) LOADED.getOrDefault(owner, new HashSet<>()).remove(this);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        remember();
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        forget();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        energyCap.serialize(output);
        output.storeNullable("owner", UUIDUtil.CODEC, owner);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        energyCap.deserialize(input);
        owner = input.read("owner", UUIDUtil.CODEC).orElse(null);
    }
}
