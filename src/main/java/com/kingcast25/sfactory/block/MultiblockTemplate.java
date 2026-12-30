package com.kingcast25.sfactory.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Describes the block layout of a multiblock machine relative to its controller.
 *
 * String-layer format:
 *   layers[y] = rows for that Y level (y=0 is bottom).
 *   rows[z]   = string of X characters (z=0 is the front face of the machine).
 *   'C' = controller block, 'F' = frame block, ' ' = skip (air).
 *
 * All offsets in entries are stored relative to the controller position.
 */
public record MultiblockTemplate(String name, List<Entry> entries) {

    public BlockPos.MutableBlockPos getBounds() {
        return null;
    }

    public enum BlockRole { CONTROLLER, FRAME, INPUT, INPUT2, OUTPUT, POWER_IN, FLUID_IN, FLUID_OUT }

    public record Entry(BlockPos offset, BlockRole role) {}

    public record WorldEntry(BlockPos pos, BlockRole role) {}

    /**
     * Build a template from string layers.
     * Scans for the single 'C' character to determine the controller origin,
     * then records all non-space positions as offsets relative to it.
     */
    public static MultiblockTemplate fromLayers(String name, String[]... layers) {
        // First pass: find controller position in template space
        int cx = 0, cy = 0, cz = 0;
        outer:
        for (int y = 0; y < layers.length; y++) {
            for (int z = 0; z < layers[y].length; z++) {
                String row = layers[y][z];
                for (int x = 0; x < row.length(); x++) {
                    if (row.charAt(x) == 'C') { cx = x; cy = y; cz = z; break outer; }
                }
            }
        }

        // Second pass: build entry list with offsets relative to controller
        List<Entry> entries = new ArrayList<>();
        for (int y = 0; y < layers.length; y++) {
            for (int z = 0; z < layers[y].length; z++) {
                String row = layers[y][z];
                for (int x = 0; x < row.length(); x++) {
                    char c = row.charAt(x);
                    BlockRole role = switch (c) {
                        case 'C' -> BlockRole.CONTROLLER;
                        case 'F' -> BlockRole.FRAME;
                        case 'I' -> BlockRole.INPUT;
                        case 'J' -> BlockRole.INPUT2;
                        case 'O' -> BlockRole.OUTPUT;
                        case 'P' -> BlockRole.POWER_IN;
                        case 'U' -> BlockRole.FLUID_IN;
                        case 'V' -> BlockRole.FLUID_OUT;
                        default  -> null;
                    };
                    if (role != null) {
                        BlockPos offset = new BlockPos(x - cx, y - cy, z - cz);
                        entries.add(new Entry(offset, role));
                    }
                }
            }
        }
        return new MultiblockTemplate(name, Collections.unmodifiableList(entries));
    }

    /** The same machine with left and right swapped. */
    public MultiblockTemplate mirrored() {
        return new MultiblockTemplate(name, entries.stream()
                .map(e -> new Entry(new BlockPos(-e.offset().getX(), e.offset().getY(), e.offset().getZ()), e.role())).toList());
    }

    /**
     * Rotate a template-local offset to a world-space offset for the given facing direction.
     *
     * Convention: facing = direction the front face of the machine points.
     * dz=0 is the front row, dz>0 is further behind the machine.
     *
     * NORTH: (dx, dy, dz) → ( dx, dy,  dz)
     * SOUTH: (dx, dy, dz) → (-dx, dy, -dz)
     * EAST:  (dx, dy, dz) → (-dz, dy,  dx)
     * WEST:  (dx, dy, dz) → ( dz, dy, -dx)
     */
    public static BlockPos rotateOffset(BlockPos offset, Direction facing) {
        int dx = offset.getX(), dy = offset.getY(), dz = offset.getZ();
        return switch (facing) {
            case NORTH -> new BlockPos( dx, dy,  dz);
            case SOUTH -> new BlockPos(-dx, dy, -dz);
            case EAST  -> new BlockPos(-dz, dy,  dx);
            case WEST  -> new BlockPos( dz, dy, -dx);
            default    -> new BlockPos( dx, dy,  dz);
        };
    }

    /** Where the controller goes so that the middle of the machine's bottom front row lands on {@code target}. */
    public BlockPos controllerPosFor(BlockPos target, Direction facing) {
        int minY = entries.stream().mapToInt(e -> e.offset().getY()).min().orElse(0);
        int minZ = entries.stream().mapToInt(e -> e.offset().getZ()).min().orElse(0);
        return target.offset(rotateOffset(new BlockPos(0, -minY, -minZ), facing));
    }

    /**
     * Returns all entries mapped to world positions, given the controller's world position
     * and the machine's facing direction.
     */
    public List<WorldEntry> getWorldEntries(BlockPos controllerWorldPos, Direction facing) {
        List<WorldEntry> result = new ArrayList<>(entries.size());
        for (Entry e : entries) {
            BlockPos worldPos = controllerWorldPos.offset(rotateOffset(e.offset(), facing));
            result.add(new WorldEntry(worldPos, e.role()));
        }
        return result;
    }
}
