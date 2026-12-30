package com.vidatranquila.arsminuta.maquette;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/**
 * Exact 3D Amanatides & Woo sub-voxel DDA raycaster across the 16x16x16 micro-grid
 * sitting atop a MaquettePlinthBlock (X: [0,1], Y: [0.125, 1.125], Z: [0,1]).
 */
public final class MaquetteRaycaster {

    public static final int GRID = 16;
    public static final double BASE_Y = 0.125D; // 2/16 plinth thickness
    public static final double VOXEL = 1.0D / 16.0D;

    @FunctionalInterface
    public interface VoxelPredicate {
        boolean isFilled(int mx, int my, int mz);
    }

    public record SubVoxelHit(
            int hitX, int hitY, int hitZ,
            int placeX, int placeY, int placeZ,
            Direction face,
            boolean hitExistingVoxel
    ) {
    }

    @Nullable
    public static SubVoxelHit raycast(Player player, BlockPos plinthPos, VoxelPredicate predicate) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        double reach = player.blockInteractionRange() + 1.0D;
        Vec3 end = eye.add(look.scale(reach));
        return raycastSegment(eye, end, plinthPos, predicate);
    }

    @Nullable
    public static SubVoxelHit raycastSegment(Vec3 worldStart, Vec3 worldEnd, BlockPos plinthPos, VoxelPredicate predicate) {
        // Transform into micro-grid coordinates [0..16] x [0..16] x [0..16]
        double sx = (worldStart.x - plinthPos.getX()) * GRID;
        double sy = (worldStart.y - (plinthPos.getY() + BASE_Y)) * GRID;
        double sz = (worldStart.z - plinthPos.getZ()) * GRID;

        double ex = (worldEnd.x - plinthPos.getX()) * GRID;
        double ey = (worldEnd.y - (plinthPos.getY() + BASE_Y)) * GRID;
        double ez = (worldEnd.z - plinthPos.getZ()) * GRID;

        double dx = ex - sx;
        double dy = ey - sy;
        double dz = ez - sz;

        // Ray-AABB intersection with [0, 16] x [-0.01, 16] x [0, 16]
        double[] tMinMax = intersectBox(sx, sy, sz, dx, dy, dz, 0.0D, -0.05D, 0.0D, GRID, GRID, GRID);
        if (tMinMax == null) {
            return null;
        }

        double tEntry = Math.max(0.0D, tMinMax[0]) + 1.0E-5D;
        double tExit = Math.min(1.0D, tMinMax[1]);
        if (tEntry > tExit) {
            return null;
        }

        double px = sx + dx * tEntry;
        double py = sy + dy * tEntry;
        double pz = sz + dz * tEntry;

        int vx = clampGrid((int) Math.floor(px));
        int vy = (int) Math.floor(py);
        int vz = clampGrid((int) Math.floor(pz));

        int stepX = dx > 0 ? 1 : (dx < 0 ? -1 : 0);
        int stepY = dy > 0 ? 1 : (dy < 0 ? -1 : 0);
        int stepZ = dz > 0 ? 1 : (dz < 0 ? -1 : 0);

        double tDeltaX = stepX == 0 ? Double.POSITIVE_INFINITY : Math.abs(1.0D / dx);
        double tDeltaY = stepY == 0 ? Double.POSITIVE_INFINITY : Math.abs(1.0D / dy);
        double tDeltaZ = stepZ == 0 ? Double.POSITIVE_INFINITY : Math.abs(1.0D / dz);

        double nextBoundaryX = stepX > 0 ? (Math.floor(px) + 1.0D) : Math.floor(px);
        double nextBoundaryY = stepY > 0 ? (Math.floor(py) + 1.0D) : Math.floor(py);
        double nextBoundaryZ = stepZ > 0 ? (Math.floor(pz) + 1.0D) : Math.floor(pz);

        double tMaxX = stepX == 0 ? Double.POSITIVE_INFINITY : tEntry + (nextBoundaryX - px) / dx;
        double tMaxY = stepY == 0 ? Double.POSITIVE_INFINITY : tEntry + (nextBoundaryY - py) / dy;
        double tMaxZ = stepZ == 0 ? Double.POSITIVE_INFINITY : tEntry + (nextBoundaryZ - pz) / dz;

        Direction enterFace = computeEntryFace(px, py, pz, dx, dy, dz);
        double tCurrent = tEntry;

        for (int iter = 0; iter < 96 && tCurrent <= tExit + 1.0E-5D; iter++) {
            if (vx >= 0 && vx < GRID && vy >= 0 && vy < GRID && vz >= 0 && vz < GRID) {
                if (predicate.isFilled(vx, vy, vz)) {
                    int placeX = vx + enterFace.getStepX();
                    int placeY = vy + enterFace.getStepY();
                    int placeZ = vz + enterFace.getStepZ();
                    return new SubVoxelHit(vx, vy, vz, placeX, placeY, placeZ, enterFace, true);
                }
            } else if (vy < 0 && dy < 0 && vx >= 0 && vx < GRID && vz >= 0 && vz < GRID) {
                // Hit the top velvet board of the plinth
                return new SubVoxelHit(vx, 0, vz, vx, 0, vz, Direction.UP, false);
            }

            if (tMaxX < tMaxY) {
                if (tMaxX < tMaxZ) {
                    vx += stepX;
                    tCurrent = tMaxX;
                    tMaxX += tDeltaX;
                    enterFace = stepX > 0 ? Direction.WEST : Direction.EAST;
                } else {
                    vz += stepZ;
                    tCurrent = tMaxZ;
                    tMaxZ += tDeltaZ;
                    enterFace = stepZ > 0 ? Direction.NORTH : Direction.SOUTH;
                }
            } else {
                if (tMaxY < tMaxZ) {
                    int prevY = vy;
                    vy += stepY;
                    tCurrent = tMaxY;
                    tMaxY += tDeltaY;
                    enterFace = stepY > 0 ? Direction.DOWN : Direction.UP;
                    if (prevY >= 0 && vy < 0 && vx >= 0 && vx < GRID && vz >= 0 && vz < GRID) {
                        return new SubVoxelHit(vx, 0, vz, vx, 0, vz, Direction.UP, false);
                    }
                } else {
                    vz += stepZ;
                    tCurrent = tMaxZ;
                    tMaxZ += tDeltaZ;
                    enterFace = stepZ > 0 ? Direction.NORTH : Direction.SOUTH;
                }
            }

            if (vx < -1 || vx > GRID || vy < -1 || vy > GRID || vz < -1 || vz > GRID) {
                break;
            }
        }

        // Fallback: intersect directly with the y = 0 velvet plane
        if (Math.abs(dy) > 1.0E-6D) {
            double tBoard = (0.0D - sy) / dy;
            if (tBoard >= 0.0D && tBoard <= 1.0D) {
                int bx = (int) Math.floor(sx + dx * tBoard);
                int bz = (int) Math.floor(sz + dz * tBoard);
                if (bx >= 0 && bx < GRID && bz >= 0 && bz < GRID) {
                    return new SubVoxelHit(bx, 0, bz, bx, 0, bz, Direction.UP, false);
                }
            }
        }
        return null;
    }

    private static Direction computeEntryFace(double px, double py, double pz, double dx, double dy, double dz) {
        double dWest = Math.abs(px - 0.0D);
        double dEast = Math.abs(px - GRID);
        double dDown = Math.abs(py - 0.0D);
        double dUp = Math.abs(py - GRID);
        double dNorth = Math.abs(pz - 0.0D);
        double dSouth = Math.abs(pz - GRID);

        double min = Double.POSITIVE_INFINITY;
        Direction best = Direction.UP;
        if (dx > 0 && dWest < min) { min = dWest; best = Direction.WEST; }
        if (dx < 0 && dEast < min) { min = dEast; best = Direction.EAST; }
        if (dy > 0 && dDown < min) { min = dDown; best = Direction.DOWN; }
        if (dy < 0 && dUp < min) { min = dUp; best = Direction.UP; }
        if (dz > 0 && dNorth < min) { min = dNorth; best = Direction.NORTH; }
        if (dz < 0 && dSouth < min) { best = Direction.SOUTH; }
        return best;
    }

    @Nullable
    private static double[] intersectBox(double sx, double sy, double sz,
                                         double dx, double dy, double dz,
                                         double minX, double minY, double minZ,
                                         double maxX, double maxY, double maxZ) {
        double tMin = 0.0D;
        double tMax = 1.0D;

        double[] xPair = slab(sx, dx, minX, maxX);
        if (xPair == null) return null;
        tMin = Math.max(tMin, xPair[0]);
        tMax = Math.min(tMax, xPair[1]);

        double[] yPair = slab(sy, dy, minY, maxY);
        if (yPair == null) return null;
        tMin = Math.max(tMin, yPair[0]);
        tMax = Math.min(tMax, yPair[1]);

        double[] zPair = slab(sz, dz, minZ, maxZ);
        if (zPair == null) return null;
        tMin = Math.max(tMin, zPair[0]);
        tMax = Math.min(tMax, zPair[1]);

        return tMin <= tMax ? new double[]{tMin, tMax} : null;
    }

    @Nullable
    private static double[] slab(double s, double d, double min, double max) {
        if (Math.abs(d) < 1.0E-8D) {
            return (s >= min && s <= max) ? new double[]{Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY} : null;
        }
        double t1 = (min - s) / d;
        double t2 = (max - s) / d;
        return t1 < t2 ? new double[]{t1, t2} : new double[]{t2, t1};
    }

    private static int clampGrid(int v) {
        return Math.max(0, Math.min(GRID - 1, v));
    }

    private MaquetteRaycaster() {
    }
}
