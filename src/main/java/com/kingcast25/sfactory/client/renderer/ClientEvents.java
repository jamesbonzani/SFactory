package com.kingcast25.sfactory.client.renderer;

import com.kingcast25.sfactory.block.entity.multiblock.MultiblockBE;
import com.kingcast25.sfactory.item.PowerDrillItem;
import com.kingcast25.sfactory.SFactoryClient;
import com.kingcast25.sfactory.block.BeltJunctionBlock;
import com.kingcast25.sfactory.block.ConveyorBlock;
import com.kingcast25.sfactory.block.LiftBlock;
import com.kingcast25.sfactory.block.MultiblockTemplate;
import com.kingcast25.sfactory.block.MultiblockTemplates;
import com.kingcast25.sfactory.block.PowerPoleBlock;
import com.kingcast25.sfactory.block.multiblock.AbstractMultiblockControllerBlock;
import com.kingcast25.sfactory.item.BlueprintItem;
import com.kingcast25.sfactory.block.entity.LauncherBlockEntity;
import com.kingcast25.sfactory.entity.LaunchRide;
import com.kingcast25.sfactory.init.ModBlocks;
import com.kingcast25.sfactory.item.BuildGunItem;
import com.kingcast25.sfactory.screen.LauncherScreen;
import com.kingcast25.sfactory.item.ConstructionToolItem;
import com.kingcast25.sfactory.item.ConveyorPlannerItem;
import com.kingcast25.sfactory.item.PipePlannerItem;
import com.kingcast25.sfactory.item.PlacementRotation;
import com.kingcast25.sfactory.routing.ConveyorRoute;
import com.kingcast25.sfactory.routing.ConveyorRouter;
import com.kingcast25.sfactory.routing.ConveyorStops;
import com.kingcast25.sfactory.routing.PipeRouter;
import com.kingcast25.sfactory.screen.Theme;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;

/** World-space outlines for the Build Gun, Splitter, Merger and Conveyor Planner. */
public class ClientEvents {

    /** The last one a player looked at. */
    private static @Nullable LauncherBlockEntity lastLauncher;

    private static final VoxelShape PORT_BOX = Shapes.box(0.04, 0.04, 0.04, 0.96, 0.96, 0.96);
    private static final VoxelShape PIPE_BOX = Shapes.box(0.25, 0.25, 0.25, 0.75, 0.75, 0.75);
    private static final VoxelShape BELT_SPACE = Shapes.box(0.04, 0.01, 0.04, 0.96, 0.3, 0.96);
    private static final VoxelShape BELT_X = Shapes.box(0.04, 0.01, 0.25, 0.96, 0.3, 0.75);
    private static final VoxelShape BELT_Z = Shapes.box(0.25, 0.01, 0.04, 0.75, 0.3, 0.96);

    public static void onSubmitGeometry(SubmitCustomGeometryEvent event) {
        Player player = Minecraft.getInstance().player;
        if (player == null) return;

        PoseStack pose = event.getPoseStack();
        SubmitNodeCollector collector = event.getSubmitNodeCollector();
        Vec3 camPos = event.getLevelRenderState().cameraRenderState.pos;
        ItemStack held = player.getMainHandItem();

        Minecraft mc = Minecraft.getInstance();
        LauncherBlockEntity launcher = mc.gui.screen() instanceof LauncherScreen screen ? screen.launcher
                : mc.hitResult instanceof BlockHitResult at && player.level().getBlockEntity(at.getBlockPos()) instanceof LauncherBlockEntity looked ? looked : null;
        if (launcher != null) lastLauncher = launcher;
        // with a Catcher in hand the last one stays, also from far away, so that you can walk to where it has to be
        else if (held.is(ModBlocks.CATCHER.get().asItem()) && lastLauncher != null && lastLauncher.getLevel() == player.level()
                && (!player.level().isLoaded(lastLauncher.getBlockPos()) || !lastLauncher.isRemoved())) launcher = lastLauncher;
        if (launcher != null) submitFlight(pose, collector, launcher, camPos, held.is(ModBlocks.CATCHER.get().asItem()));

        if (SFactoryClient.DISMANTLE_KEY.isDown() && !BuildGunItem.heldBy(player).isEmpty()) {
            submitDismantling(pose, collector, player.level(), camPos);
            return;
        }

        if (held.getItem() instanceof BlueprintItem) {
            BlueprintPreview.submit(pose, collector, player, held, camPos);
            return;
        }

        // Power Drill: what else goes with the block under the cross-hair
        if (held.getItem() instanceof PowerDrillItem && Minecraft.getInstance().hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
            for (BlockPos pos : PowerDrillItem.around(player, hit.getBlockPos())) {
                submitOutline(pose, collector, pos, player.level().getBlockState(pos).getShape(player.level(), pos), camPos, 0x66000000, 2.0f);
            }
            return;
        }

        // Build Gun on a machine it can upgrade: green box around that
        if (!player.isShiftKeyDown() && Minecraft.getInstance().hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK
                && BuildGunItem.upgradeTarget(player.level(), hit.getBlockPos(), held) instanceof MultiblockBE building) {
            AABB bounds = new AABB(building.getBlockPos());
            Direction facing = building.getBlockState().getValue(AbstractMultiblockControllerBlock.FACING);
            for (MultiblockTemplate.Entry entry : ((AbstractMultiblockControllerBlock) building.getBlockState().getBlock()).getTemplate(building.getBlockState()).entries()) {
                bounds = bounds.minmax(new AABB(building.getBlockPos().offset(MultiblockTemplate.rotateOffset(entry.offset(), facing))));
            }
            submitOutline(pose, collector, BlockPos.containing(bounds.getMinPosition()),
                    Shapes.box(0, 0, 0, bounds.getXsize(), bounds.getYsize(), bounds.getZsize()), camPos, Theme.GOOD, 3.0f);
            return;
        }

        // Build Gun: white box around the machine (red if it doesn't fit), ports and their belts in colour
        if (held.getItem() instanceof BuildGunItem
                && player.pick(20.0, 0.0f, false) instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK) {
            MultiblockTemplate template = MultiblockTemplates.ALL.get(BuildGunItem.getTemplateIndex(held));
            Direction facing = PlacementRotation.facing(player);
            BlockPos controllerPos = template.controllerPosFor(hit.getBlockPos().relative(hit.getDirection()), facing);

            boolean fits = true;
            AABB bounds = new AABB(controllerPos);
            for (MultiblockTemplate.Entry entry : template.entries()) {
                BlockPos pos = controllerPos.offset(MultiblockTemplate.rotateOffset(entry.offset(), facing));
                fits &= player.level().getBlockState(pos).canBeReplaced();
                bounds = bounds.minmax(new AABB(pos));
                switch (entry.role()) {
                    case POWER_IN -> submitOutline(pose, collector, pos, PORT_BOX, camPos, Theme.POWER, 3.0f);
                    case FLUID_IN, FLUID_OUT -> {
                        int color = entry.role() == MultiblockTemplate.BlockRole.FLUID_IN ? Theme.INPUT : Theme.OUTPUT;
                        submitOutline(pose, collector, pos, PORT_BOX, camPos, color, 3.0f);
                        submitOutline(pose, collector, pos.offset(MultiblockTemplate.rotateOffset(
                                new BlockPos(Integer.signum(entry.offset().getX()), 0, 0), facing)), PIPE_BOX, camPos, color, 2.0f);
                    }
                    case INPUT, INPUT2, OUTPUT -> {
                        boolean in = entry.role() != MultiblockTemplate.BlockRole.OUTPUT;
                        int color = in ? Theme.INPUT : Theme.OUTPUT;
                        // item ports are on the machine's left and right sides; belts connect straight out
                        BlockPos out = MultiblockTemplate.rotateOffset(
                                new BlockPos(Integer.signum(entry.offset().getX()), 0, 0), facing);
                        submitOutline(pose, collector, pos, PORT_BOX, camPos, color, 3.0f);
                        submitBeltHint(pose, collector, pos, out, !in, camPos);
                    }
                    default -> { }
                }
            }
            submitOutline(pose, collector, BlockPos.containing(bounds.getMinPosition()),
                    Shapes.box(0, 0, 0, bounds.getXsize(), bounds.getYsize(), bounds.getZsize()),
                    camPos, fits ? 0xFFFFFFFF : 0xFFFF0000, 2.0f);
        }

        // Splitter, Merger, Miner and single belts: where they would go, and which way their belts would run
        if (held.getItem() instanceof BlockItem item && PlacementRotation.applies(held)
                && Minecraft.getInstance().hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
            BlockPlaceContext aimed = new BlockPlaceContext(player, InteractionHand.MAIN_HAND, held, hit), moved = item.updatePlacementContext(aimed);
            BlockPlaceContext ctx = moved != null ? moved : aimed;
            BlockPos pos = ctx.getClickedPos();
            boolean belt = item.getBlock() instanceof ConveyorBlock;
            if (!belt || !ctx.canPlace()) submitOutline(pose, collector, pos, Shapes.block(), camPos, ctx.canPlace() ? 0xFFFFFFFF : 0xFFFF0000, 2.0f);
            if (ctx.canPlace()) {
                BlockState state = item.getBlock().getStateForPlacement(ctx);
                Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
                boolean lift = state.getBlock() instanceof LiftBlock;
                if (lift && LiftBlock.isEntry(state)) submitBeltHint(pose, collector, pos, BlockPos.ZERO.relative(state.getValue(LiftBlock.IN)), false, camPos);
                if (belt) submitBelt(pose, collector, pos, facing, camPos, 0xFFFFFFFF);
                for (Direction side : Direction.Plane.HORIZONTAL) {
                    if (item.getBlock() instanceof BeltJunctionBlock junction) {
                        submitBeltHint(pose, collector, pos, BlockPos.ZERO.relative(side), junction.isOutput(facing, side), camPos);
                    } else if (!belt && side == facing && (!lift || LiftBlock.isExit(state))) {
                        submitBeltHint(pose, collector, pos, BlockPos.ZERO.relative(side), true, camPos);
                    }
                }
            }
        }

        // Construction Tool: where its blocks would go, green if there are enough of them
        if (held.getItem() instanceof ConstructionToolItem) {
            List<BlockPos> targets = ConstructionToolItem.targets(player, held, Minecraft.getInstance().hitResult);
            BlockItem block = ConstructionToolItem.block(player);
            int color = block != null && ConstructionToolItem.available(player, block) >= targets.size() ? Theme.GOOD : Theme.BAD;
            for (BlockPos pos : targets) submitOutline(pose, collector, pos, Shapes.block(), camPos, color, 2.0f);
            BlockPos start = ConstructionToolItem.start(held);
            if (start != null) submitOutline(pose, collector, start, Shapes.block(), camPos, Theme.TEXT, 3.0f);
        }

        // Conveyor Planner: the route it would build, or before the first click where a belt would start
        if (held.getItem() instanceof ConveyorPlannerItem && Minecraft.getInstance().hitResult instanceof BlockHitResult hit
                && (hit.getType() == HitResult.Type.BLOCK || ConveyorPlannerItem.hasStart(held) && ConveyorPlannerItem.getMode(held).isLine())) {
            if (ConveyorPlannerItem.hasStart(held)) {
                updatePlan(player, held, hit);
                if (plannedRoute == null) {
                    if (hit.getType() == HitResult.Type.BLOCK) submitOutline(pose, collector, hit.getBlockPos(), Shapes.block(), camPos, Theme.BAD, 3.0f);
                } else {
                    int color = ConveyorPlannerItem.canAfford(player, held, plannedRoute) ? Theme.GOOD : Theme.BAD;
                    for (int i = 0; i < plannedRoute.length(); i++) {
                        if (plannedRoute.lifts().get(i) != 0) {
                            submitOutline(pose, collector, plannedRoute.positions().get(i), PORT_BOX, camPos, color, 3.0f);
                            continue;
                        }
                        if (held.getItem() instanceof PipePlannerItem) submitOutline(pose, collector, plannedRoute.positions().get(i), PIPE_BOX, camPos, color, 3.0f);
                        else submitBelt(pose, collector, plannedRoute.positions().get(i), plannedRoute.facings().get(i), camPos, color);
                    }
                }
            } else if (held.getItem() instanceof PipePlannerItem) {
                for (BlockPos stop : PipeRouter.stops(player.level(), hit.getBlockPos(), hit.getDirection(), true)) {
                    submitOutline(pose, collector, stop, PIPE_BOX, camPos, Theme.GOOD, 3.0f);
                }
            } else {
                boolean out = !ConveyorStops.of(player.level(), hit.getBlockPos(), hit.getDirection(), true).isEmpty()
                        && (ConveyorStops.besidePort(player.level(), hit.getBlockPos(), hit.getDirection(), false).isEmpty()
                        || !ConveyorStops.besidePort(player.level(), hit.getBlockPos(), hit.getDirection(), true).isEmpty());
                List<ConveyorRouter.Stop> stops = ConveyorStops.of(player.level(), hit.getBlockPos(), hit.getDirection(), out);
                boolean anyDirection = stops.size() > 1 && stops.getFirst().pos().equals(stops.getLast().pos());
                for (ConveyorRouter.Stop stop : anyDirection ? stops.subList(0, 1) : stops) {
                    if (anyDirection) submitOutline(pose, collector, stop.pos(), BELT_SPACE, camPos, Theme.GOOD, 3.0f);
                    else submitBelt(pose, collector, stop.pos(), stop.facing(), camPos, out ? Theme.OUTPUT : Theme.INPUT);
                }
            }
        }
    }

    /** Red box around everything that will come down. A building fills up as the key is held, a line lights up belt by belt. */
    private static void submitDismantling(PoseStack pose, SubmitNodeCollector collector, Level level, Vec3 camera) {
        List<BlockPos> targets = SFactoryClient.dismantling;
        if (targets.isEmpty()) return;
        double done = Math.min(1.0, SFactoryClient.dismantleTicks / (double) SFactoryClient.dismantleTime(level, targets));
        if (targets.size() > 1) {
            for (int i = 0; i < targets.size(); i++) {
                VoxelShape belt = level.getBlockState(targets.get(i)).getShape(level, targets.get(i));
                if (!belt.isEmpty()) submitOutline(pose, collector, targets.get(i), belt, camera, Theme.BAD, i < targets.size() * done ? 6.0f : 2.0f);
            }
            return;
        }
        BlockPos pos = targets.getFirst();
        BlockState state = level.getBlockState(pos);
        if (state.isAir()) return;
        AABB box = bounds(level, pos, state).inflate(0.01);
        submitOutline(pose, collector, pos, Shapes.create(box), camera, Theme.BAD, 3.0f);
        submitOutline(pose, collector, pos, Shapes.create(box.setMaxY(box.minY + Math.max(0.01, box.getYsize() * done))), camera, Theme.BAD, 5.0f);
    }

    /** Of a whole building, seen from {@code pos}. */
    public static AABB bounds(Level level, BlockPos pos, BlockState state) {
        AABB box = state.getShape(level, pos).bounds();
        if (state.getBlock() instanceof PowerPoleBlock) box = box.setMaxY(3);
        if (state.getBlock() instanceof AbstractMultiblockControllerBlock machine && state.getValue(AbstractMultiblockControllerBlock.FORMED)) {
            for (MultiblockTemplate.WorldEntry entry : machine.getTemplate(state).getWorldEntries(BlockPos.ZERO, state.getValue(AbstractMultiblockControllerBlock.FACING))) {
                box = box.minmax(new AABB(entry.pos()));
            }
        }
        return box;
    }

    private static @Nullable ConveyorRoute plannedRoute;
    private static List<Object> plannedFor = List.of();

    private static List<Object> aimedFor = List.of();
    private static long aimedAt;

    /**
     * Looks for a route once the aim has rested for 3 ticks, and only once for each aim: a search that finds nothing
     * (or has to climb hills) takes up to a tenth of a second, which every block swept over would cost.
     */
    private static void updatePlan(Player player, ItemStack held, BlockHitResult hit) {
        // a line follows the look, not the block it hits
        List<Object> request = ConveyorPlannerItem.getMode(held).isLine() ? List.of(held.getComponents(), player.getEyePosition(), player.getLookAngle())
                : List.of(held.getComponents(), hit.getBlockPos(), hit.getDirection());
        long now = player.level().getGameTime();
        if (!request.equals(aimedFor)) {
            aimedFor = request;
            aimedAt = now;
        }
        boolean sameStart = !plannedFor.isEmpty() && plannedFor.getFirst().equals(request.getFirst()); // a new start is shown at once
        boolean line = ConveyorPlannerItem.getMode(held).isLine(); // cheap, so it always fits the blocks around it
        if (!line && (request.equals(plannedFor) || sameStart && now - aimedAt < 3)) return;
        ConveyorRoute before = plannedRoute;
        plannedRoute = ConveyorPlannerItem.plan(player, held, hit.getBlockPos(), hit.getDirection());
        boolean same = request.equals(plannedFor) && Objects.equals(before, plannedRoute);
        plannedFor = request;
        if (same) return;
        player.sendOverlayMessage(Component.literal(plannedRoute == null ? ConveyorPlannerItem.noRoute(held)
                : ConveyorPlannerItem.describe(player, held, plannedRoute)));
    }

    /** Outline and arrow of a belt next to {@code pos}, on the side {@code out} points to. */
    private static void submitBeltHint(PoseStack pose, SubmitNodeCollector collector, BlockPos pos, BlockPos out,
                                       boolean output, Vec3 camera) {
        int color = output ? Theme.OUTPUT : Theme.INPUT;
        BlockPos flow = output ? out : out.multiply(-1);
        submitBelt(pose, collector, pos.offset(out), Direction.getApproximateNearest(flow.getX(), 0, flow.getZ()), camera, color);
    }

    private static void submitBelt(PoseStack pose, SubmitNodeCollector collector, BlockPos pos, Direction facing,
                                   Vec3 camera, int color) {
        submitOutline(pose, collector, pos, facing.getAxis() == Direction.Axis.X ? BELT_X : BELT_Z, camera, color, 3.0f);
        submitArrow(pose, collector, pos, BlockPos.ZERO.relative(facing), camera, color);
    }

    /** The arc a Launcher throws along, and a frame where it ends (a {@code column} if a Catcher can go there at any height): green at a Catcher, yellow on open ground, red if it needs one. */
    private static void submitFlight(PoseStack pose, SubmitNodeCollector collector, LauncherBlockEntity launcher, Vec3 camera, boolean column) {
        int color = launcher.caught() ? Theme.GOOD : launcher.needsCatcher() ? Theme.BAD : Theme.POWER, steps = 64;
        Vec3 from = launcher.from(), to = launcher.target();
        collector.submitCustomGeometry(pose, RenderTypes.lines(), (last, vc) -> {
            for (int i = 0; i < steps; i++) {
                Vec3 a = LaunchRide.point(from, to, (double) i / steps).subtract(camera), b = LaunchRide.point(from, to, (i + 1.0) / steps).subtract(camera), way = b.subtract(a).normalize();
                for (Vec3 at : new Vec3[]{a, b}) vc.addVertex(last, (float) at.x, (float) at.y, (float) at.z).setColor(color)
                        .setNormal(last, (float) way.x, (float) way.y, (float) way.z).setLineWidth(3);
            }
        });
        submitOutline(pose, collector, BlockPos.containing(to), column ? Shapes.box(0, -512, 0, 1, 512, 1) : Shapes.block(), camera, color, 3.0f);
    }

    static void submitOutline(PoseStack pose, SubmitNodeCollector collector, BlockPos pos,
                                      VoxelShape shape, Vec3 camera, int color, float lineWidth) {
        pose.pushPose();
        pose.translate(pos.getX() - camera.x, pos.getY() - camera.y, pos.getZ() - camera.z);
        collector.submitShapeOutline(pose, shape, RenderTypes.lines(), color, lineWidth, true);
        pose.popPose();
    }

    /** Arrow lying on top of the belt box, pointing along {@code dir}. */
    private static void submitArrow(PoseStack pose, SubmitNodeCollector collector, BlockPos pos, BlockPos dir,
                                    Vec3 camera, int color) {
        Vec3 d = Vec3.atLowerCornerOf(dir).scale(0.3), side = new Vec3(-d.z, 0, d.x).scale(0.65);
        Vec3 centre = Vec3.atLowerCornerWithOffset(pos, 0.5, 0.31, 0.5).subtract(camera);
        Vec3 tip = centre.add(d);
        Vec3[] lines = {centre.subtract(d), tip, centre.add(side), tip, centre.subtract(side), tip};
        collector.submitCustomGeometry(pose, RenderTypes.lines(), (entry, vc) -> {
            for (int i = 0; i < lines.length; i++) {
                Vec3 n = lines[i | 1].subtract(lines[i & ~1]).normalize();
                vc.addVertex(entry, (float) lines[i].x, (float) lines[i].y, (float) lines[i].z)
                        .setColor(color)
                        .setNormal(entry, (float) n.x, (float) n.y, (float) n.z)
                        .setLineWidth(4.0f);
            }
        });
    }
}
