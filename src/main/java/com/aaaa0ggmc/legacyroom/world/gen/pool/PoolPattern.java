package com.aaaa0ggmc.legacyroom.world.gen.pool;

import com.aaaa0ggmc.legacyroom.blocks.BlockDirectionalShaped;
import com.aaaa0ggmc.legacyroom.blocks.BlockPoolLadder;
import com.aaaa0ggmc.legacyroom.blocks.BlockPoolLounger;
import com.aaaa0ggmc.legacyroom.blocks.BlockPoolLounger.LoungerPart;
import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import com.aaaa0ggmc.legacyroom.world.gen.layout.BackroomsNoiseField;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Data-driven 3D Poolrooms architectural pattern loaded from {@code assets/legacyroom/pool_patterns/*.json}.
 * Executes high-level architectural primitives (box, fill, cylinder, dome, vault, arch, stairs, column,
 * line, set) into a cached 3D voxel template, auto-orients wall-hugging waterlogged ladders, and applies
 * randomized internal POI slots & surface block accents per placed instance.
 */
public final class PoolPattern {

    public static final int CELL_W = 16;
    public static final int CELL_H = 10;
    public static final int CELL_D = 16;

    public static final class Connector {
        public final EnumFacing face;
        public final int cellX, cellY, cellZ;
        public final int posX, posY, posZ;
        public final int width, height;
        public final String socket;
        public final String approachMode;
        public final int waterLevel;

        Connector(EnumFacing face, int cellX, int cellY, int cellZ, int posX, int posY, int posZ,
                  int width, int height, String socket, String approachMode, int waterLevel) {
            this.face = face;
            this.cellX = cellX;
            this.cellY = cellY;
            this.cellZ = cellZ;
            this.posX = posX;
            this.posY = posY;
            this.posZ = posZ;
            this.width = width;
            this.height = height;
            this.socket = socket;
            this.approachMode = approachMode;
            this.waterLevel = waterLevel;
        }
    }

    public static final class PoiSlot {
        public final int x, y, z;
        public final double chance;
        public final EnumFacing facing;
        public final List<String> pool;

        PoiSlot(int x, int y, int z, double chance, EnumFacing facing, List<String> pool) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.chance = chance;
            this.facing = facing;
            this.pool = pool;
        }
    }

    public static final class RandomBlockRule {
        public final int x0, y0, z0, x1, y1, z1;
        public final double chance;
        public final String onlyIf;
        public final List<String> choices;

        RandomBlockRule(int x0, int y0, int z0, int x1, int y1, int z1,
                        double chance, String onlyIf, List<String> choices) {
            this.x0 = x0;
            this.y0 = y0;
            this.z0 = z0;
            this.x1 = x1;
            this.y1 = y1;
            this.z1 = z1;
            this.chance = chance;
            this.onlyIf = onlyIf;
            this.choices = choices;
        }
    }

    public final String id;
    public final String category;
    public final int gx, gy, gz;
    public final int sx, sy, sz;
    public final int weight;
    public final int minStory;
    public final int maxStory;
    public final boolean openSky;
    public final List<Connector> connectors;
    public final List<PoiSlot> poiSlots;
    public final List<RandomBlockRule> randomBlocks;

    private final JsonObject rawJson;
    private final Map<String, String> palette;
    private volatile IBlockState[][][] baked;

    private PoolPattern(String id, String category, int gx, int gy, int gz, int weight,
                        int minStory, int maxStory, boolean openSky,
                        Map<String, String> palette, List<Connector> connectors,
                        List<PoiSlot> poiSlots, List<RandomBlockRule> randomBlocks, JsonObject rawJson) {
        this.id = id;
        this.category = category;
        this.gx = gx;
        this.gy = gy;
        this.gz = gz;
        this.sx = gx * CELL_W;
        this.sy = gy * CELL_H;
        this.sz = gz * CELL_D;
        this.weight = Math.max(1, weight);
        this.minStory = minStory;
        this.maxStory = maxStory;
        this.openSky = openSky;
        this.palette = palette;
        this.connectors = connectors;
        this.poiSlots = poiSlots;
        this.randomBlocks = randomBlocks;
        this.rawJson = rawJson;
    }

    public static PoolPattern parse(JsonObject obj) {
        String id = obj.get("id").getAsString();
        String category = obj.get("category").getAsString().toLowerCase(Locale.ROOT);
        JsonArray gu = obj.getAsJsonArray("grid_units");
        int gx = gu.get(0).getAsInt();
        int gy = gu.get(1).getAsInt();
        int gz = gu.get(2).getAsInt();
        int weight = obj.has("weight") ? obj.get("weight").getAsInt() : 10;
        int minStory = obj.has("min_story") ? obj.get("min_story").getAsInt() : 0;
        int maxStory = obj.has("max_story") ? obj.get("max_story").getAsInt() : 5;
        boolean openSky = obj.has("open_sky") && obj.get("open_sky").getAsBoolean();

        Map<String, String> palette = new HashMap<>();
        if (obj.has("palette") && obj.get("palette").isJsonObject()) {
            for (Map.Entry<String, JsonElement> e : obj.getAsJsonObject("palette").entrySet()) {
                palette.put(e.getKey(), e.getValue().getAsString());
            }
        }

        List<Connector> connectors = new ArrayList<>();
        if (obj.has("connectors") && obj.get("connectors").isJsonArray()) {
            for (JsonElement ce : obj.getAsJsonArray("connectors")) {
                JsonObject c = ce.getAsJsonObject();
                EnumFacing face = parseFacing(c.get("face").getAsString(), EnumFacing.NORTH);
                JsonArray cell = c.has("cell") ? c.getAsJsonArray("cell") : null;
                int cx = cell != null ? cell.get(0).getAsInt() : 0;
                int cy = cell != null ? cell.get(1).getAsInt() : 0;
                int cz = cell != null ? cell.get(2).getAsInt() : 0;
                JsonArray pos = c.getAsJsonArray("pos");
                int px = pos.get(0).getAsInt();
                int py = pos.get(1).getAsInt();
                int pz = pos.get(2).getAsInt();
                int width = c.has("width") ? c.get("width").getAsInt() : 6;
                int height = c.has("height") ? c.get("height").getAsInt() : 5;
                String socket = c.has("socket") ? c.get("socket").getAsString() : "ARCH_WATER";
                String mode = "FLUSH_OR_BRIDGE";
                int waterLvl = 1;
                if (c.has("approach") && c.get("approach").isJsonObject()) {
                    JsonObject app = c.getAsJsonObject("approach");
                    if (app.has("mode")) mode = app.get("mode").getAsString();
                    if (app.has("water_level")) waterLvl = app.get("water_level").getAsInt();
                }
                connectors.add(new Connector(face, cx, cy, cz, px, py, pz, width, height, socket, mode, waterLvl));
            }
        }

        List<PoiSlot> pois = new ArrayList<>();
        if (obj.has("poi_slots") && obj.get("poi_slots").isJsonArray()) {
            for (JsonElement pe : obj.getAsJsonArray("poi_slots")) {
                JsonObject p = pe.getAsJsonObject();
                JsonArray pos = p.getAsJsonArray("pos");
                double ch = p.has("chance") ? p.get("chance").getAsDouble() : 0.7;
                EnumFacing f = p.has("facing") ? parseFacing(p.get("facing").getAsString(), EnumFacing.NORTH) : EnumFacing.NORTH;
                List<String> pool = new ArrayList<>();
                for (JsonElement be : p.getAsJsonArray("pool")) {
                    pool.add(be.getAsString());
                }
                pois.add(new PoiSlot(pos.get(0).getAsInt(), pos.get(1).getAsInt(), pos.get(2).getAsInt(), ch, f, pool));
            }
        }

        List<RandomBlockRule> rbs = new ArrayList<>();
        if (obj.has("random_blocks") && obj.get("random_blocks").isJsonArray()) {
            for (JsonElement re : obj.getAsJsonArray("random_blocks")) {
                JsonObject r = re.getAsJsonObject();
                int x0, y0, z0, x1, y1, z1;
                if (r.has("region")) {
                    JsonArray reg = r.getAsJsonArray("region");
                    JsonArray a = reg.get(0).getAsJsonArray();
                    JsonArray b = reg.get(1).getAsJsonArray();
                    x0 = Math.min(a.get(0).getAsInt(), b.get(0).getAsInt());
                    y0 = Math.min(a.get(1).getAsInt(), b.get(1).getAsInt());
                    z0 = Math.min(a.get(2).getAsInt(), b.get(2).getAsInt());
                    x1 = Math.max(a.get(0).getAsInt(), b.get(0).getAsInt());
                    y1 = Math.max(a.get(1).getAsInt(), b.get(1).getAsInt());
                    z1 = Math.max(a.get(2).getAsInt(), b.get(2).getAsInt());
                } else {
                    JsonArray pos = r.getAsJsonArray("pos");
                    x0 = x1 = pos.get(0).getAsInt();
                    y0 = y1 = pos.get(1).getAsInt();
                    z0 = z1 = pos.get(2).getAsInt();
                }
                double ch = r.has("chance") ? r.get("chance").getAsDouble() : 0.1;
                String onlyIf = r.has("only_if") ? r.get("only_if").getAsString() : null;
                List<String> choices = new ArrayList<>();
                for (JsonElement ce : r.getAsJsonArray("choices")) {
                    choices.add(ce.getAsString());
                }
                rbs.add(new RandomBlockRule(x0, y0, z0, x1, y1, z1, ch, onlyIf, choices));
            }
        }

        return new PoolPattern(id, category, gx, gy, gz, weight, minStory, maxStory, openSky,
                palette, connectors, pois, rbs, obj);
    }

    /** Lazy-bakes the 3D voxel array once ModBlocks are registered. Thread-safe. */
    private IBlockState[][][] getBaked() {
        IBlockState[][][] ref = baked;
        if (ref != null) {
            return ref;
        }
        synchronized (this) {
            if (baked != null) {
                return baked;
            }
            IBlockState air = Blocks.AIR.getDefaultState();
            IBlockState[][][] g = new IBlockState[sx][sy][sz];
            for (int x = 0; x < sx; x++) {
                for (int y = 0; y < sy; y++) {
                    for (int z = 0; z < sz; z++) {
                        g[x][y][z] = air;
                    }
                }
            }
            if (rawJson.has("ops") && rawJson.get("ops").isJsonArray()) {
                for (JsonElement oe : rawJson.getAsJsonArray("ops")) {
                    applyOp(g, oe.getAsJsonObject());
                }
            }
            // Post-pass: enforce wall-hugging ladders (strip freestanding midair rungs), solid-backed
            // edge-aligned handrails, and dry-prop floor support universally across every pattern!
            sanitizeAndOrientProps(g);
            baked = g;
            return g;
        }
    }

    private void sanitizeAndOrientProps(IBlockState[][][] g) {
        // WP-4B universal structural safety net. Each pass enforces one TerrainAuditor invariant so
        // that NO floating pillar, water-resting pillar, misplaced lane rope, submerged ladder or
        // dangling glass can ever be stamped, regardless of what the source JSON declared.
        sanitizePoolLadders(g);   // Pass 1: deck-mounted pool ladders (restore submerged water)
        groundPillars(g);         // Pass 2: pillar grounding / hanging-pillar elimination
        sanitizeLaneRopes(g);     // Pass 3: lane rope water-support + auto-orientation
        cleanupDanglingGlass(g);  // Pass 4: iterative dangling-glass removal
        sanitizeFloorProps(g);    // Pass 5: handrail / lounger / dry-prop floor support
    }

    /**
     * Pass 1 — WP-4A deck-mounted ladder contract. Any {@code pool_ladder} sitting in / horizontally
     * adjacent to water breaks shader water, so the whole submerged column is restored to real
     * {@code minecraft:water} and ONE dry deck-mounted ladder is mounted at {@code waterTopY + 1}
     * facing away from a solid opaque curb. Dry wall-hugging shaft ladders are left untouched.
     */
    private void sanitizePoolLadders(IBlockState[][][] g) {
        IBlockState water = Blocks.WATER.getDefaultState();
        IBlockState air = Blocks.AIR.getDefaultState();
        for (int x = 0; x < sx; x++) {
            for (int z = 0; z < sz; z++) {
                int waterTopY = -1;
                boolean hasWetLadder = false;
                for (int y = 0; y < sy; y++) {
                    boolean isLadder = g[x][y][z].getBlock() instanceof BlockPoolLadder;
                    boolean wet = isWater(g, x, y, z)
                            || (isLadder && (isWater(g, x + 1, y, z) || isWater(g, x - 1, y, z)
                                || isWater(g, x, y, z + 1) || isWater(g, x, y, z - 1) || isWater(g, x, y + 1, z)));
                    if (wet) {
                        waterTopY = y;
                        if (isLadder) hasWetLadder = true;
                    }
                }
                if (!hasWetLadder || waterTopY < 0) {
                    continue;
                }
                // Restore every submerged ladder voxel in this water column back to real water.
                for (int y = 0; y <= waterTopY; y++) {
                    if (g[x][y][z].getBlock() instanceof BlockPoolLadder) {
                        g[x][y][z] = water;
                    }
                }
                // Mount ONE dry deck ladder strictly in air directly above the top water cell,
                // facing away from a solid opaque curb wall at waterTopY. If no valid rim exists,
                // leave the restored water alone (never stamp a broken ladder).
                int deckY = waterTopY + 1;
                if (deckY < sy) {
                    Block deckBlk = g[x][deckY][z].getBlock();
                    boolean deckFree = g[x][deckY][z].getMaterial() == Material.AIR || deckBlk instanceof BlockPoolLadder;
                    EnumFacing wallFacing = findWallFacing(g, x, waterTopY, z);
                    if (deckFree && wallFacing != null) {
                        g[x][deckY][z] = BlockPoolLadder.withState(ModBlocks.POOL_LADDER, wallFacing, false);
                    } else if (deckBlk instanceof BlockPoolLadder) {
                        g[x][deckY][z] = air; // no valid curb -> remove the broken ladder
                    }
                }
            }
        }
        // Remaining ladders are DRY: validate deck-mounted ones against their curb, and snap / strip
        // wall-hugging shaft ladders. Never waterlog a dry ladder (that would fake a water voxel).
        for (int x = 0; x < sx; x++) {
            for (int z = 0; z < sz; z++) {
                for (int y = 0; y < sy; y++) {
                    Block blk = g[x][y][z].getBlock();
                    if (!(blk instanceof BlockPoolLadder)) {
                        continue;
                    }
                    if (y > 0 && isWater(g, x, y - 1, z)) {
                        // Dry deck-mounted ladder directly above water: must hug a solid curb at waterTopY.
                        EnumFacing curb = findWallFacing(g, x, y - 1, z);
                        g[x][y][z] = curb != null
                                ? BlockPoolLadder.withState(blk, curb, false) : air;
                        continue;
                    }
                    EnumFacing facing = findWallFacing(g, x, y, z);
                    if (facing == null) {
                        g[x][y][z] = air; // freestanding midair rung -> strip
                    } else {
                        g[x][y][z] = BlockPoolLadder.withState(blk, facing, false);
                    }
                }
            }
        }
    }

    /**
     * Pass 2 — pillar grounding. Any {@code tile_pillar} resting on water is extended straight down
     * through the water to the solid pool floor. Any hanging pillar (air below with a pillar above,
     * or lacking opposing solid arch supports) is either grounded to a nearby floor, converted to a
     * {@code pool_tile_white} beam, or removed so zero {@code hanging_pillar} can be stamped.
     */
    private void groundPillars(IBlockState[][][] g) {
        IBlockState pillar = ModBlocks.TILE_PILLAR.getDefaultState();
        IBlockState white = ModBlocks.POOL_TILE_WHITE.getDefaultState();
        IBlockState air = Blocks.AIR.getDefaultState();
        boolean[][][] headroom = buildHeadroomMask();
        for (int iter = 0; iter < 4; iter++) {
            boolean changed = false;
            for (int x = 0; x < sx; x++) {
                for (int z = 0; z < sz; z++) {
                    for (int y = 0; y < sy; y++) {
                        if (g[x][y][z].getBlock() != ModBlocks.TILE_PILLAR) {
                            continue;
                        }
                        // (a) Pillar resting on water -> run solidly down through water to the floor.
                        if (y > 0 && isWater(g, x, y - 1, z)) {
                            int yy = y - 1;
                            while (yy >= 0 && isWater(g, x, yy, z)) {
                                g[x][yy][z] = pillar;
                                yy--;
                                changed = true;
                            }
                            continue;
                        }
                        // (b) Hanging pillar: air below AND (pillar above OR no opposing arch support).
                        boolean airBelow = y == 0 ? false : g[x][y - 1][z].getMaterial() == Material.AIR;
                        if (!airBelow) {
                            continue;
                        }
                        boolean sameAbove = y + 1 < sy && g[x][y + 1][z].getBlock() == ModBlocks.TILE_PILLAR;
                        boolean archX = isSolid(g, x - 1, y, z) && isSolid(g, x + 1, y, z);
                        boolean archZ = isSolid(g, x, y, z - 1) && isSolid(g, x, y, z + 1);
                        if (!sameAbove && (archX || archZ)) {
                            continue; // legitimately supported arch ring voxel
                        }
                        // Try to ground onto a solid floor within 4 blocks through clear air. Skip
                        // grounding if this pillar itself sits in a doorway / stair headroom zone.
                        int grounded = -1;
                        if (!headroom[x][y][z]) {
                            for (int d = 1; d <= 4 && y - d >= 0; d++) {
                                int yy = y - d;
                                if (isSolid(g, x, yy, z)) {
                                    grounded = yy;
                                    break;
                                }
                                if (g[x][yy][z].getMaterial() != Material.AIR || headroom[x][yy][z]) {
                                    break;
                                }
                            }
                        }
                        if (grounded >= 0) {
                            for (int yy = grounded + 1; yy < y; yy++) {
                                g[x][yy][z] = pillar;
                            }
                            changed = true;
                            continue;
                        }
                        // Otherwise treat as a horizontal beam (convert to white) or a floating stub (remove).
                        boolean beamX = isSolidish(g, x - 1, y, z) && isSolidish(g, x + 1, y, z);
                        boolean beamZ = isSolidish(g, x, y, z - 1) && isSolidish(g, x, y, z + 1);
                        g[x][y][z] = (beamX || beamZ) ? white : air;
                        changed = true;
                    }
                }
            }
            if (!changed) {
                break;
            }
        }
    }

    /**
     * Pass 3 — lane rope sanitization & auto-orientation. Ropes must float over water, never be
     * isolated stubs, and their facing must align with the rope line (EAST for X-runs, NORTH for Z-runs).
     */
    private void sanitizeLaneRopes(IBlockState[][][] g) {
        IBlockState air = Blocks.AIR.getDefaultState();
        // First remove any rope not directly over water.
        for (int x = 0; x < sx; x++) {
            for (int y = 0; y < sy; y++) {
                for (int z = 0; z < sz; z++) {
                    if (g[x][y][z].getBlock() == ModBlocks.POOL_LANE_ROPE
                            && (y == 0 || !isWater(g, x, y - 1, z))) {
                        g[x][y][z] = air;
                    }
                }
            }
        }
        // Then iteratively remove isolated 1-block stubs (cascading tips clean up too).
        for (int iter = 0; iter < 3; iter++) {
            boolean changed = false;
            for (int x = 0; x < sx; x++) {
                for (int y = 0; y < sy; y++) {
                    for (int z = 0; z < sz; z++) {
                        if (g[x][y][z].getBlock() != ModBlocks.POOL_LANE_ROPE) {
                            continue;
                        }
                        boolean nbX = isRope(g, x - 1, y, z) || isRope(g, x + 1, y, z);
                        boolean nbZ = isRope(g, x, y, z - 1) || isRope(g, x, y, z + 1);
                        if (!nbX && !nbZ) {
                            g[x][y][z] = air;
                            changed = true;
                        }
                    }
                }
            }
            if (!changed) {
                break;
            }
        }
        // Finally force facing to align with the rope line.
        for (int x = 0; x < sx; x++) {
            for (int y = 0; y < sy; y++) {
                for (int z = 0; z < sz; z++) {
                    if (g[x][y][z].getBlock() != ModBlocks.POOL_LANE_ROPE) {
                        continue;
                    }
                    boolean nbX = isRope(g, x - 1, y, z) || isRope(g, x + 1, y, z);
                    boolean nbZ = isRope(g, x, y, z - 1) || isRope(g, x, y, z + 1);
                    if (nbX && !nbZ) {
                        g[x][y][z] = BlockDirectionalShaped.withFacing(ModBlocks.POOL_LANE_ROPE, EnumFacing.EAST);
                    } else if (nbZ && !nbX) {
                        g[x][y][z] = BlockDirectionalShaped.withFacing(ModBlocks.POOL_LANE_ROPE, EnumFacing.NORTH);
                    }
                }
            }
        }
    }

    /**
     * Pass 4 — iterative dangling-glass cleanup. Any {@code skylight_glass} over air with &lt;= 1
     * horizontal solid/glass neighbor is a stray shard; remove it over several passes so cascading
     * tips also clean up cleanly.
     */
    private void cleanupDanglingGlass(IBlockState[][][] g) {
        IBlockState air = Blocks.AIR.getDefaultState();
        for (int iter = 0; iter < 3; iter++) {
            boolean changed = false;
            for (int x = 0; x < sx; x++) {
                for (int y = 0; y < sy; y++) {
                    for (int z = 0; z < sz; z++) {
                        if (g[x][y][z].getBlock() != ModBlocks.SKYLIGHT_GLASS) {
                            continue;
                        }
                        if (y == 0 || g[x][y - 1][z].getMaterial() != Material.AIR) {
                            continue;
                        }
                        int nb = 0;
                        if (isGlassSupport(g, x - 1, y, z)) nb++;
                        if (isGlassSupport(g, x + 1, y, z)) nb++;
                        if (isGlassSupport(g, x, y, z - 1)) nb++;
                        if (isGlassSupport(g, x, y, z + 1)) nb++;
                        if (nb <= 1) {
                            g[x][y][z] = air;
                            changed = true;
                        }
                    }
                }
            }
            if (!changed) {
                break;
            }
        }
    }

    /** Pass 5 — solid floor support for handrails & dry props, and edge-aligned handrail orientation. */
    private void sanitizeFloorProps(IBlockState[][][] g) {
        for (int x = 0; x < sx; x++) {
            for (int y = 0; y < sy; y++) {
                for (int z = 0; z < sz; z++) {
                    Block blk = g[x][y][z].getBlock();
                    if (blk == ModBlocks.POOL_HANDRAIL) {
                        if (y == 0 || !isSolid(g, x, y - 1, z)) {
                            g[x][y][z] = Blocks.AIR.getDefaultState();
                            continue;
                        }
                        boolean edgeZ = isDropOrWater(g, x, y - 1, z - 1) || isDropOrWater(g, x, y - 1, z + 1);
                        boolean edgeX = isDropOrWater(g, x - 1, y - 1, z) || isDropOrWater(g, x + 1, y - 1, z);
                        if (edgeZ && !edgeX) {
                            // Pool/drop lies to North or South -> edge runs East-West -> rail bar runs along X (EAST)
                            g[x][y][z] = BlockDirectionalShaped.withFacing(blk, EnumFacing.EAST);
                        } else if (edgeX && !edgeZ) {
                            // Pool/drop lies to West or East -> edge runs North-South -> rail bar runs along Z (NORTH)
                            g[x][y][z] = BlockDirectionalShaped.withFacing(blk, EnumFacing.NORTH);
                        }
                    } else if (blk instanceof BlockPoolLounger) {
                        // Already paired FOOT placed by an earlier HEAD — keep intact!
                        if (g[x][y][z].getValue(BlockPoolLounger.PART) == LoungerPart.FOOT) {
                            continue;
                        }
                        if (y == 0 || !isSolid(g, x, y - 1, z)) {
                            g[x][y][z] = Blocks.AIR.getDefaultState();
                            continue;
                        }
                        // Find a direction where BOTH HEAD and FOOT rest on solid dry floor with zero overhang!
                        EnumFacing pref = g[x][y][z].getValue(BlockPoolLounger.FACING);
                        EnumFacing[] order = {pref, pref.rotateY(), pref.getOpposite(), pref.rotateYCCW()};
                        boolean placedPair = false;
                        for (EnumFacing f : order) {
                            int fx = x + f.getXOffset();
                            int fz = z + f.getZOffset();
                            if (fx >= 0 && fx < sx && fz >= 0 && fz < sz
                                    && isSolid(g, fx, y - 1, fz)
                                    && g[fx][y][fz].getMaterial() == Material.AIR) {
                                g[x][y][z] = BlockPoolLounger.withState(blk, f, LoungerPart.HEAD);
                                g[fx][y][fz] = BlockPoolLounger.withState(blk, f, LoungerPart.FOOT);
                                placedPair = true;
                                break;
                            }
                        }
                        if (!placedPair) {
                            // No 2-block solid support available -> fall back cleanly to 1-block bench (zero floating!)
                            g[x][y][z] = BlockDirectionalShaped.withFacing(ModBlocks.POOL_STEP_BENCH, pref);
                        }
                    } else if (isDryFloorProp(blk)) {
                        if (y == 0 || !isSolid(g, x, y - 1, z)) {
                            g[x][y][z] = Blocks.AIR.getDefaultState();
                        }
                    }
                }
            }
        }
    }

    private boolean isDropOrWater(IBlockState[][][] g, int x, int y, int z) {
        if (x < 0 || x >= sx || y < 0 || y >= sy || z < 0 || z >= sz) return false;
        IBlockState s = g[x][y][z];
        return s.getMaterial() == Material.WATER || s.getMaterial() == Material.AIR;
    }

    private boolean isAirAboveOrSide(IBlockState[][][] g, int x, int y, int z) {
        return isAir(g, x + 1, y, z) || isAir(g, x - 1, y, z)
                || isAir(g, x, y, z + 1) || isAir(g, x, y, z - 1);
    }

    private boolean isAir(IBlockState[][][] g, int x, int y, int z) {
        if (x < 0 || x >= sx || y < 0 || y >= sy || z < 0 || z >= sz) return true;
        return g[x][y][z].getMaterial() == Material.AIR;
    }

    private static boolean isDryFloorProp(Block b) {
        return b == ModBlocks.POOL_LOUNGER || b == ModBlocks.POOL_STEP_BENCH
                || b == ModBlocks.POOL_UMBRELLA || b == ModBlocks.POOL_SHOWER
                || b == ModBlocks.DIVING_BOARD || b == ModBlocks.SUPPLY_CRATE;
    }

    private EnumFacing findWallFacing(IBlockState[][][] g, int x, int y, int z) {
        if (isSolid(g, x, y, z + 1)) return EnumFacing.NORTH;
        if (isSolid(g, x - 1, y, z)) return EnumFacing.EAST;
        if (isSolid(g, x, y, z - 1)) return EnumFacing.SOUTH;
        if (isSolid(g, x + 1, y, z)) return EnumFacing.WEST;
        return null;
    }

    private boolean isAdjacentWater(IBlockState[][][] g, int x, int y, int z) {
        return isWater(g, x + 1, y, z) || isWater(g, x - 1, y, z)
                || isWater(g, x, y, z + 1) || isWater(g, x, y, z - 1)
                || isWater(g, x, y + 1, z);
    }

    private boolean isSolid(IBlockState[][][] g, int x, int y, int z) {
        if (x < 0 || x >= sx || y < 0 || y >= sy || z < 0 || z >= sz) return false;
        IBlockState s = g[x][y][z];
        Material m = s.getMaterial();
        return m.isSolid() && s.isOpaqueCube();
    }

    private boolean isWater(IBlockState[][][] g, int x, int y, int z) {
        if (x < 0 || x >= sx || y < 0 || y >= sy || z < 0 || z >= sz) return false;
        return g[x][y][z].getMaterial() == Material.WATER;
    }

    private boolean isRope(IBlockState[][][] g, int x, int y, int z) {
        if (x < 0 || x >= sx || y < 0 || y >= sy || z < 0 || z >= sz) return false;
        return g[x][y][z].getBlock() == ModBlocks.POOL_LANE_ROPE;
    }

    /** Horizontal glass support: any in-bounds non-air / non-water neighbor (solid OR glass). */
    private boolean isGlassSupport(IBlockState[][][] g, int x, int y, int z) {
        if (x < 0 || x >= sx || y < 0 || y >= sy || z < 0 || z >= sz) return false;
        Material m = g[x][y][z].getMaterial();
        return m != Material.AIR && m != Material.WATER;
    }

    /** Structural beam material: opaque solid cube or glass (used to detect horizontal lintels). */
    private boolean isSolidish(IBlockState[][][] g, int x, int y, int z) {
        if (x < 0 || x >= sx || y < 0 || y >= sy || z < 0 || z >= sz) return false;
        IBlockState s = g[x][y][z];
        return s.getMaterial().isSolid() && (s.isOpaqueCube() || s.getBlock() == ModBlocks.SKYLIGHT_GLASS);
    }

    /**
     * Marks doorway approach corridors (connector clear_depth x 2-block standing height) and stair
     * tread headroom (3 blocks above every tread) so pillar grounding never blocks circulation.
     */
    private boolean[][][] buildHeadroomMask() {
        boolean[][][] mask = new boolean[sx][sy][sz];
        for (Connector c : connectors) {
            if (!c.face.getAxis().isHorizontal()) {
                continue;
            }
            int dx = -c.face.getXOffset();
            int dz = -c.face.getZOffset();
            int half = c.width / 2;
            for (int step = 0; step <= 2; step++) {
                for (int w = -half; w < c.width - half; w++) {
                    int tx = c.posX + dx * step + (dx != 0 ? 0 : w);
                    int tz = c.posZ + dz * step + (dx != 0 ? w : 0);
                    for (int dy = 1; dy <= 2; dy++) {
                        int ty = c.posY + dy;
                        if (tx >= 0 && tx < sx && ty >= 0 && ty < sy && tz >= 0 && tz < sz) {
                            mask[tx][ty][tz] = true;
                        }
                    }
                }
            }
        }
        if (rawJson.has("ops") && rawJson.get("ops").isJsonArray()) {
            for (JsonElement oe : rawJson.getAsJsonArray("ops")) {
                JsonObject op = oe.getAsJsonObject();
                if (!"stairs".equals(op.get("op").getAsString())) {
                    continue;
                }
                JsonArray from = op.getAsJsonArray("from");
                int fx = from.get(0).getAsInt(), fy = from.get(1).getAsInt(), fz = from.get(2).getAsInt();
                EnumFacing dir = parseFacing(op.get("dir").getAsString(), EnumFacing.EAST);
                int steps = op.get("steps").getAsInt();
                int width = op.has("width") ? op.get("width").getAsInt() : 3;
                int dx = dir.getXOffset(), dz = dir.getZOffset();
                int px = dx != 0 ? 0 : 1, pz = dx != 0 ? 1 : 0;
                for (int i = 0; i < steps; i++) {
                    int tx = fx + dx * i, ty = fy + i, tz = fz + dz * i;
                    for (int w = 0; w < width; w++) {
                        int wx = tx + px * w, wz = tz + pz * w;
                        for (int dy = 1; dy <= 3; dy++) {
                            int wy = ty + dy;
                            if (wx >= 0 && wx < sx && wy >= 0 && wy < sy && wz >= 0 && wz < sz) {
                                mask[wx][wy][wz] = true;
                            }
                        }
                    }
                }
            }
        }
        return mask;
    }

    /**
     * Stamps the slice of this pattern intersecting the current 16x16 chunk into {@code primer},
     * then applies deterministic random_blocks and poi_slots for this world instance.
     */
    public void stampIntoChunk(ChunkPrimer primer, int originX, int originY, int originZ,
                               int chunkOffX, int chunkOffZ, long instanceSeed) {
        IBlockState[][][] g = getBaked();
        int px0 = Math.max(0, chunkOffX - originX);
        int px1 = Math.min(sx - 1, chunkOffX + 15 - originX);
        int pz0 = Math.max(0, chunkOffZ - originZ);
        int pz1 = Math.min(sz - 1, chunkOffZ + 15 - originZ);
        if (px0 > px1 || pz0 > pz1) {
            return;
        }

        for (int x = px0; x <= px1; x++) {
            int lx = originX + x - chunkOffX;
            for (int z = pz0; z <= pz1; z++) {
                int lz = originZ + z - chunkOffZ;
                for (int y = 0; y < sy; y++) {
                    int wy = originY + y;
                    if (wy >= 1 && wy <= 254) {
                        primer.setBlockState(lx, wy, lz, g[x][y][z]);
                    }
                }
            }
        }

        // Apply deterministic random_blocks
        for (int ri = 0; ri < randomBlocks.size(); ri++) {
            RandomBlockRule rb = randomBlocks.get(ri);
            if (rb.choices.isEmpty()) continue;
            IBlockState matchState = rb.onlyIf != null ? resolveState(rb.onlyIf, null) : null;
            int rx0 = Math.max(px0, rb.x0);
            int rx1 = Math.min(px1, rb.x1);
            int rz0 = Math.max(pz0, rb.z0);
            int rz1 = Math.min(pz1, rb.z1);
            for (int x = rx0; x <= rx1; x++) {
                int lx = originX + x - chunkOffX;
                for (int z = rz0; z <= rz1; z++) {
                    int lz = originZ + z - chunkOffZ;
                    for (int y = rb.y0; y <= rb.y1; y++) {
                        int wy = originY + y;
                        if (wy < 1 || wy > 254) continue;
                        if (matchState != null && primer.getBlockState(lx, wy, lz).getBlock() != matchState.getBlock()) {
                            continue;
                        }
                        double roll = BackroomsNoiseField.unit3(instanceSeed ^ (ri * 0x517CL), x, y, z);
                        if (roll < rb.chance) {
                            long h = BackroomsNoiseField.hash3(instanceSeed ^ (ri * 0x9E37L), x, y, z);
                            String pick = rb.choices.get((int) Math.floorMod(h, (long) rb.choices.size()));
                            primer.setBlockState(lx, wy, lz, resolveState(pick, null));
                        }
                    }
                }
            }
        }

        // Apply deterministic poi_slots (with anti-floating 2-block support for pool_lounger!)
        for (int pi = 0; pi < poiSlots.size(); pi++) {
            PoiSlot poi = poiSlots.get(pi);
            if (poi.x < px0 || poi.x > px1 || poi.z < pz0 || poi.z > pz1 || poi.pool.isEmpty()) {
                continue;
            }
            int wy = originY + poi.y;
            if (wy < 2 || wy > 254) continue;
            double roll = BackroomsNoiseField.unit3(instanceSeed ^ 0x9010L, poi.x, poi.y, poi.z + pi * 17);
            if (roll < poi.chance) {
                long h = BackroomsNoiseField.hash3(instanceSeed ^ 0x9011L, poi.x, poi.y, poi.z + pi * 31);
                String pick = poi.pool.get((int) Math.floorMod(h, (long) poi.pool.size()));
                int lx = originX + poi.x - chunkOffX;
                int lz = originZ + poi.z - chunkOffZ;
                if (primer.getBlockState(lx, wy, lz).getMaterial() != Material.AIR) {
                    continue; // Don't overwrite an already-placed 2-block lounger foot or prop!
                }
                IBlockState st = resolveState(pick, poi.facing);
                if (st.getBlock() instanceof BlockPoolLounger) {
                    EnumFacing pref = poi.facing != null ? poi.facing : EnumFacing.NORTH;
                    EnumFacing[] order = {pref, pref.rotateY(), pref.getOpposite(), pref.rotateYCCW()};
                    boolean placedLounger = false;
                    if (isPrimerSolid(primer, lx, wy - 1, lz)) {
                        for (EnumFacing f : order) {
                            int flx = lx + f.getXOffset();
                            int flz = lz + f.getZOffset();
                            if (flx >= 0 && flx <= 15 && flz >= 0 && flz <= 15
                                    && isPrimerSolid(primer, flx, wy - 1, flz)
                                    && primer.getBlockState(flx, wy, flz).getMaterial() == Material.AIR) {
                                primer.setBlockState(lx, wy, lz, BlockPoolLounger.withState(st.getBlock(), f, LoungerPart.HEAD));
                                primer.setBlockState(flx, wy, flz, BlockPoolLounger.withState(st.getBlock(), f, LoungerPart.FOOT));
                                placedLounger = true;
                                break;
                            }
                        }
                    }
                    if (!placedLounger && isPrimerSolid(primer, lx, wy - 1, lz)) {
                        // Graceful fallback to another dry prop in the POI pool (or step bench)
                        IBlockState fb = BlockDirectionalShaped.withFacing(ModBlocks.POOL_STEP_BENCH, pref);
                        for (String alt : poi.pool) {
                            IBlockState as = resolveState(alt, pref);
                            if (!(as.getBlock() instanceof BlockPoolLounger)) {
                                fb = as;
                                break;
                            }
                        }
                        primer.setBlockState(lx, wy, lz, fb);
                    }
                } else {
                    if (isDryFloorProp(st.getBlock()) && !isPrimerSolid(primer, lx, wy - 1, lz)) {
                        continue;
                    }
                    primer.setBlockState(lx, wy, lz, st);
                }
            }
        }
    }

    private static boolean isPrimerSolid(ChunkPrimer primer, int lx, int wy, int lz) {
        if (lx < 0 || lx > 15 || lz < 0 || lz > 15 || wy < 0 || wy > 255) return false;
        IBlockState s = primer.getBlockState(lx, wy, lz);
        return s.getMaterial().isSolid() && s.isOpaqueCube();
    }

    // ---------------------------------------------------------------------
    // Op Rasterizer (100% identical semantics to pool_pattern_tool.py)
    // ---------------------------------------------------------------------

    private void applyOp(IBlockState[][][] g, JsonObject op) {
        String kind = op.get("op").getAsString();
        EnumFacing facing = op.has("facing") ? parseFacing(op.get("facing").getAsString(), EnumFacing.NORTH) : EnumFacing.NORTH;

        if ("box".equals(kind) || "fill".equals(kind)) {
            JsonArray a = op.getAsJsonArray("from");
            JsonArray b = op.getAsJsonArray("to");
            int x0 = Math.min(a.get(0).getAsInt(), b.get(0).getAsInt());
            int y0 = Math.min(a.get(1).getAsInt(), b.get(1).getAsInt());
            int z0 = Math.min(a.get(2).getAsInt(), b.get(2).getAsInt());
            int x1 = Math.max(a.get(0).getAsInt(), b.get(0).getAsInt());
            int y1 = Math.max(a.get(1).getAsInt(), b.get(1).getAsInt());
            int z1 = Math.max(a.get(2).getAsInt(), b.get(2).getAsInt());
            IBlockState st = resolveState(op.get("block").getAsString(), facing);
            IBlockState air = Blocks.AIR.getDefaultState();
            boolean hollow = op.has("hollow") && op.get("hollow").getAsBoolean();
            boolean wallsOnly = op.has("walls_only") && op.get("walls_only").getAsBoolean();
            for (int x = x0; x <= x1; x++) {
                for (int y = y0; y <= y1; y++) {
                    for (int z = z0; z <= z1; z++) {
                        if (wallsOnly) {
                            if (x == x0 || x == x1 || z == z0 || z == z1) put(g, x, y, z, st);
                        } else if (hollow) {
                            if (x == x0 || x == x1 || y == y0 || y == y1 || z == z0 || z == z1) {
                                put(g, x, y, z, st);
                            } else {
                                put(g, x, y, z, air);
                            }
                        } else {
                            put(g, x, y, z, st);
                        }
                    }
                }
            }
        } else if ("cylinder".equals(kind)) {
            double cx = op.get("cx").getAsDouble();
            double cz = op.get("cz").getAsDouble();
            double r = op.get("r").getAsDouble();
            int y0 = op.get("y0").getAsInt();
            int y1 = op.get("y1").getAsInt();
            IBlockState st = resolveState(op.get("block").getAsString(), facing);
            boolean hollow = op.has("hollow") && op.get("hollow").getAsBoolean();
            double rIn = Math.max(0.0, r - 1.15);
            int ix0 = Math.max(0, (int) Math.floor(cx - r - 1));
            int ix1 = Math.min(sx - 1, (int) Math.ceil(cx + r + 1));
            int iz0 = Math.max(0, (int) Math.floor(cz - r - 1));
            int iz1 = Math.min(sz - 1, (int) Math.ceil(cz + r + 1));
            for (int x = ix0; x <= ix1; x++) {
                for (int z = iz0; z <= iz1; z++) {
                    double dist = Math.hypot((x + 0.5) - cx, (z + 0.5) - cz);
                    if (dist <= r && (!hollow || dist >= rIn)) {
                        for (int y = y0; y <= y1; y++) put(g, x, y, z, st);
                    }
                }
            }
        } else if ("dome".equals(kind)) {
            double cx = op.get("cx").getAsDouble();
            double cz = op.get("cz").getAsDouble();
            int y0 = op.get("y0").getAsInt();
            double rx = Math.max(1.0, op.get("rx").getAsDouble());
            double ry = Math.max(1.0, op.get("ry").getAsDouble());
            double rz = Math.max(1.0, op.get("rz").getAsDouble());
            IBlockState st = resolveState(op.get("block").getAsString(), facing);
            IBlockState air = Blocks.AIR.getDefaultState();
            boolean shell = !op.has("shell") || op.get("shell").getAsBoolean();
            boolean carve = !op.has("carve_interior") || op.get("carve_interior").getAsBoolean();
            int ix0 = Math.max(0, (int) Math.floor(cx - rx - 1));
            int ix1 = Math.min(sx - 1, (int) Math.ceil(cx + rx + 1));
            int iy0 = Math.max(0, y0);
            int iy1 = Math.min(sy - 1, (int) Math.ceil(y0 + ry));
            int iz0 = Math.max(0, (int) Math.floor(cz - rz - 1));
            int iz1 = Math.min(sz - 1, (int) Math.ceil(cz + rz + 1));
            for (int x = ix0; x <= ix1; x++) {
                for (int y = iy0; y <= iy1; y++) {
                    for (int z = iz0; z <= iz1; z++) {
                        double nx = ((x + 0.5) - cx) / rx;
                        double ny = ((y + 0.5) - y0) / ry;
                        double nz = ((z + 0.5) - cz) / rz;
                        double d2 = nx * nx + ny * ny + nz * nz;
                        if (d2 <= 1.0) {
                            if (!shell || d2 >= 0.68) {
                                put(g, x, y, z, st);
                            } else if (carve) {
                                put(g, x, y, z, air);
                            }
                        }
                    }
                }
            }
        } else if ("vault".equals(kind)) {
            JsonArray a = op.getAsJsonArray("from");
            JsonArray b = op.getAsJsonArray("to");
            int x0 = Math.min(a.get(0).getAsInt(), b.get(0).getAsInt());
            int y0 = Math.min(a.get(1).getAsInt(), b.get(1).getAsInt());
            int z0 = Math.min(a.get(2).getAsInt(), b.get(2).getAsInt());
            int x1 = Math.max(a.get(0).getAsInt(), b.get(0).getAsInt());
            int y1 = Math.max(a.get(1).getAsInt(), b.get(1).getAsInt());
            int z1 = Math.max(a.get(2).getAsInt(), b.get(2).getAsInt());
            String axis = op.has("axis") ? op.get("axis").getAsString().toUpperCase(Locale.ROOT) : "Z";
            IBlockState st = resolveState(op.get("block").getAsString(), facing);
            IBlockState air = Blocks.AIR.getDefaultState();
            boolean carve = !op.has("carve_interior") || op.get("carve_interior").getAsBoolean();
            double ry = Math.max(1.0, (double) (y1 - y0));
            if ("Z".equals(axis)) {
                double c = 0.5 * (x0 + x1 + 1);
                double rh = Math.max(1.0, 0.5 * (x1 - x0 + 1));
                for (int z = z0; z <= z1; z++) {
                    for (int x = x0; x <= x1; x++) {
                        for (int y = y0; y <= y1; y++) {
                            double u = ((x + 0.5) - c) / rh;
                            double v = ((y + 0.5) - y0) / ry;
                            double d2 = u * u + v * v;
                            if (d2 <= 1.0) {
                                if (d2 >= 0.68 || y == y1) put(g, x, y, z, st);
                                else if (carve) put(g, x, y, z, air);
                            }
                        }
                    }
                }
            } else {
                double c = 0.5 * (z0 + z1 + 1);
                double rh = Math.max(1.0, 0.5 * (z1 - z0 + 1));
                for (int x = x0; x <= x1; x++) {
                    for (int z = z0; z <= z1; z++) {
                        for (int y = y0; y <= y1; y++) {
                            double u = ((z + 0.5) - c) / rh;
                            double v = ((y + 0.5) - y0) / ry;
                            double d2 = u * u + v * v;
                            if (d2 <= 1.0) {
                                if (d2 >= 0.68 || y == y1) put(g, x, y, z, st);
                                else if (carve) put(g, x, y, z, air);
                            }
                        }
                    }
                }
            }
        } else if ("arch".equals(kind)) {
            EnumFacing face = parseFacing(op.get("face").getAsString(), EnumFacing.NORTH);
            JsonArray cell = op.has("cell") ? op.getAsJsonArray("cell") : null;
            int cx = cell != null ? cell.get(0).getAsInt() : 0;
            int cy = cell != null ? cell.get(1).getAsInt() : 0;
            int cz = cell != null ? cell.get(2).getAsInt() : 0;
            int y0 = op.has("y0") ? op.get("y0").getAsInt() : (cy * CELL_H + 1);
            int width = op.has("width") ? op.get("width").getAsInt() : 6;
            int height = op.has("height") ? op.get("height").getAsInt() : 5;
            boolean water = !op.has("water") || op.get("water").getAsBoolean();
            int half = width / 2;
            IBlockState white = ModBlocks.POOL_TILE_WHITE.getDefaultState();
            IBlockState wat = Blocks.WATER.getDefaultState();
            IBlockState air = Blocks.AIR.getDefaultState();
            if (face == EnumFacing.NORTH || face == EnumFacing.SOUTH) {
                int z = op.has("wall_pos") ? op.get("wall_pos").getAsInt() : (face == EnumFacing.NORTH ? 0 : sz - 1);
                int mid = op.has("center") ? op.get("center").getAsInt() : (cx * CELL_W + 8);
                int x0 = mid - half;
                int x1 = x0 + width - 1;
                for (int x = x0; x <= x1; x++) {
                    put(g, x, y0 - 1, z, white);
                    boolean edge = (x == x0 || x == x1);
                    put(g, x, y0, z, (edge || !water) ? white : wat);
                    int topH = edge ? height - 1 : height;
                    for (int y = y0 + 1; y <= y0 + topH; y++) put(g, x, y, z, air);
                }
            } else {
                int x = op.has("wall_pos") ? op.get("wall_pos").getAsInt() : (face == EnumFacing.WEST ? 0 : sx - 1);
                int mid = op.has("center") ? op.get("center").getAsInt() : (cz * CELL_D + 8);
                int z0 = mid - half;
                int z1 = z0 + width - 1;
                for (int z = z0; z <= z1; z++) {
                    put(g, x, y0 - 1, z, white);
                    boolean edge = (z == z0 || z == z1);
                    put(g, x, y0, z, (edge || !water) ? white : wat);
                    int topH = edge ? height - 1 : height;
                    for (int y = y0 + 1; y <= y0 + topH; y++) put(g, x, y, z, air);
                }
            }
        } else if ("stairs".equals(kind)) {
            JsonArray from = op.getAsJsonArray("from");
            int fx = from.get(0).getAsInt();
            int fy = from.get(1).getAsInt();
            int fz = from.get(2).getAsInt();
            EnumFacing dir = parseFacing(op.get("dir").getAsString(), EnumFacing.EAST);
            int steps = op.get("steps").getAsInt();
            int width = op.has("width") ? op.get("width").getAsInt() : 3;
            IBlockState st = resolveState(op.get("block").getAsString(), facing);
            IBlockState air = Blocks.AIR.getDefaultState();
            int clearH = op.has("clear_h") ? op.get("clear_h").getAsInt() : 5;
            boolean solidUnder = !op.has("solid_under") || op.get("solid_under").getAsBoolean();
            int dx = dir.getXOffset();
            int dz = dir.getZOffset();
            int px = dx != 0 ? 0 : 1;
            int pz = dx != 0 ? 1 : 0;
            for (int i = 0; i < steps; i++) {
                int tx = fx + dx * i;
                int ty = fy + i;
                int tz = fz + dz * i;
                for (int w = 0; w < width; w++) {
                    int wx = tx + px * w;
                    int wz = tz + pz * w;
                    if (solidUnder) {
                        for (int yy = fy; yy <= ty; yy++) put(g, wx, yy, wz, st);
                    } else {
                        put(g, wx, ty, wz, st);
                    }
                    for (int yy = ty + 1; yy <= ty + clearH; yy++) put(g, wx, yy, wz, air);
                }
            }
        } else if ("column".equals(kind)) {
            int x = op.get("x").getAsInt();
            int z = op.get("z").getAsInt();
            int y0 = op.get("y0").getAsInt();
            int y1 = op.get("y1").getAsInt();
            IBlockState st = resolveState(op.get("block").getAsString(), facing);
            for (int y = y0; y <= y1; y++) put(g, x, y, z, st);
        } else if ("line".equals(kind)) {
            JsonArray a = op.getAsJsonArray("from");
            JsonArray b = op.getAsJsonArray("to");
            int x0 = a.get(0).getAsInt(), y0 = a.get(1).getAsInt(), z0 = a.get(2).getAsInt();
            int x1 = b.get(0).getAsInt(), y1 = b.get(1).getAsInt(), z1 = b.get(2).getAsInt();
            IBlockState st = resolveState(op.get("block").getAsString(), facing);
            int n = Math.max(1, Math.max(Math.abs(x1 - x0), Math.max(Math.abs(y1 - y0), Math.abs(z1 - z0))));
            for (int i = 0; i <= n; i++) {
                int x = (int) Math.round(x0 + (x1 - x0) * (double) i / n);
                int y = (int) Math.round(y0 + (y1 - y0) * (double) i / n);
                int z = (int) Math.round(z0 + (z1 - z0) * (double) i / n);
                put(g, x, y, z, st);
            }
        } else if ("set".equals(kind)) {
            JsonArray pos = op.getAsJsonArray("pos");
            put(g, pos.get(0).getAsInt(), pos.get(1).getAsInt(), pos.get(2).getAsInt(),
                    resolveState(op.get("block").getAsString(), facing));
        }
    }

    private void put(IBlockState[][][] g, int x, int y, int z, IBlockState state) {
        if (x >= 0 && x < sx && y >= 0 && y < sy && z >= 0 && z < sz) {
            g[x][y][z] = state;
        }
    }

    private IBlockState resolveState(String token, EnumFacing facing) {
        String name = palette.containsKey(token) ? palette.get(token) : token;
        if ("air".equals(name)) return Blocks.AIR.getDefaultState();
        if ("water".equals(name)) return Blocks.WATER.getDefaultState();
        Block b = resolveBlockByName(name);
        if (b == null) return Blocks.AIR.getDefaultState();
        if (facing != null && b instanceof BlockDirectionalShaped) {
            return BlockDirectionalShaped.withFacing(b, facing);
        }
        if (facing != null && b instanceof BlockPoolLounger) {
            return BlockPoolLounger.withState(b, facing, LoungerPart.HEAD);
        }
        if (facing != null && b instanceof BlockPoolLadder) {
            return BlockPoolLadder.withState(b, facing, false);
        }
        return b.getDefaultState();
    }

    private static Block resolveBlockByName(String name) {
        switch (name) {
            case "pool_tile_white":  return ModBlocks.POOL_TILE_WHITE;
            case "pool_tile_cyan":   return ModBlocks.POOL_TILE_CYAN;
            case "pool_tile_mosaic": return ModBlocks.POOL_TILE_MOSAIC;
            case "pool_tile_deep":   return ModBlocks.POOL_TILE_DEEP;
            case "dark_pool_tile":   return ModBlocks.DARK_POOL_TILE;
            case "tile_pillar":      return ModBlocks.TILE_PILLAR;
            case "skylight_glass":   return ModBlocks.SKYLIGHT_GLASS;
            case "pool_drain":       return ModBlocks.POOL_DRAIN;
            case "pool_ladder":      return ModBlocks.POOL_LADDER;
            case "pool_lounger":     return ModBlocks.POOL_LOUNGER;
            case "diving_board":     return ModBlocks.DIVING_BOARD;
            case "pool_buoy_ring":   return ModBlocks.POOL_BUOY_RING;
            case "pool_lane_rope":   return ModBlocks.POOL_LANE_ROPE;
            case "pool_shower":      return ModBlocks.POOL_SHOWER;
            case "pool_handrail":    return ModBlocks.POOL_HANDRAIL;
            case "pool_step_bench":  return ModBlocks.POOL_STEP_BENCH;
            case "pool_umbrella":    return ModBlocks.POOL_UMBRELLA;
            case "supply_crate":     return ModBlocks.SUPPLY_CRATE;
            case "threshold_door":   return ModBlocks.THRESHOLD_DOOR;
            default:                 return ModBlocks.POOL_TILE_WHITE;
        }
    }

    private static EnumFacing parseFacing(String s, EnumFacing fallback) {
        if (s == null) return fallback;
        switch (s.toUpperCase(Locale.ROOT)) {
            case "NORTH": return EnumFacing.NORTH;
            case "SOUTH": return EnumFacing.SOUTH;
            case "WEST":  return EnumFacing.WEST;
            case "EAST":  return EnumFacing.EAST;
            case "UP":    return EnumFacing.UP;
            case "DOWN":  return EnumFacing.DOWN;
            default:      return fallback;
        }
    }
}
