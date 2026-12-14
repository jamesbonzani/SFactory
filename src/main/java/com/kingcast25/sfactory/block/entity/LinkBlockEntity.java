package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.world.Links;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

/** What a Belt Link and a Pipe Link share: power, and the other end. Both ends have to be loaded and powered, otherwise everything waits. */
public abstract class LinkBlockEntity<T extends LinkBlockEntity<T>> extends BlockEntity implements LinkEnd {

    private static final int POWER = 500;

    public final BurstPower energyCap = new BurstPower(POWER, this::setChanged);

    protected LinkBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state); }

    @SuppressWarnings("unchecked")
    private @Nullable T partner() { return Links.partner((ServerLevel) level, worldPosition, (Class<T>) getClass()); }

    @Override
    public void tick() {
        energyCap.tick(level, worldPosition);
        give();
        if (!hasSome() || !energyCap.ready()) return;
        T other = partner();
        if (other == null || !((LinkBlockEntity<?>) other).energyCap.ready() || !send(other)) return;
        energyCap.work();
        ((LinkBlockEntity<?>) other).energyCap.work();
        setChanged();
        other.setChanged();
    }

    /** Whether something came in at the back that is for the other end. */
    protected abstract boolean hasSome();

    /** Moves what came in here to the other end. Returns whether anything fitted. */
    protected abstract boolean send(T other);

    /** Lets out at the front what came from the other end. */
    protected void give() {}

    @Override
    public @Nullable String problem() {
        if (!energyCap.ready()) return "needs power";
        T other = partner();
        return other == null ? "the other end is not loaded" : ((LinkBlockEntity<?>) other).energyCap.ready() ? null : "the other end needs power";
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level instanceof ServerLevel server) Links.remove(server, pos);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        energyCap.serialize(output);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        energyCap.deserialize(input);
    }
}
