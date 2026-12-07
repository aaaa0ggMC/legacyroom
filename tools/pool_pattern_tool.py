#!/usr/bin/env python3
"""
LegacyRoom Level 37 Poolrooms Pattern Validator, Visual Preview Renderer & 3D World Simulator.
Zero external dependencies (uses only Python stdlib: json, math, struct, zlib).

Usage:
  python3 pool_pattern_tool.py validate <file_or_dir>
  python3 pool_pattern_tool.py render <pattern.json> --out <preview.png>
  python3 pool_pattern_tool.py simulate <patterns_dir> --out <world.png>
"""
import argparse
import glob
import json
import math
import os
import struct
import sys
import zlib

CELL_W = 16
CELL_H = 10
CELL_D = 16

VALID_BLOCKS = {
    "air", "water",
    "pool_tile_white", "pool_tile_cyan", "pool_tile_mosaic", "pool_tile_deep",
    "dark_pool_tile", "tile_pillar", "skylight_glass", "pool_drain", "pool_ladder",
    "pool_lounger", "diving_board", "pool_buoy_ring", "pool_lane_rope",
    "pool_shower", "pool_handrail", "pool_step_bench", "pool_umbrella",
    "supply_crate", "threshold_door",
}

WATER_PASSABLE_PROPS = {"pool_lane_rope", "pool_buoy_ring", "pool_ladder"}
SOLID_IGNORE = {"air", "water"} | WATER_PASSABLE_PROPS
# Opaque full-cube structural blocks (Material.isSolid() && isOpaqueCube() in-game).
# Used for pillar grounding / arch support checks — glass & shaped props do NOT count as walls.
SOLID_OPAQUE_BLOCKS = {
    "pool_tile_white", "pool_tile_cyan", "pool_tile_mosaic", "pool_tile_deep",
    "dark_pool_tile", "tile_pillar", "pool_drain",
}
# pool_lane_rope base NORTH model spans the full Z axis -> NORTH/SOUTH ropes run along Z,
# EAST/WEST (y=90/270) ropes run along X.
ROPE_X_FACINGS = {"EAST", "WEST"}
ROPE_Z_FACINGS = {"NORTH", "SOUTH"}
VALID_FACES = {"NORTH", "SOUTH", "WEST", "EAST", "UP", "DOWN"}
VALID_HORIZ = {"NORTH", "SOUTH", "WEST", "EAST"}
VALID_SOCKETS = {"ARCH_WATER", "ARCH_DRY", "OPEN_DECK", "STAIR_SHAFT"}
VALID_APPROACH = {"FLUSH_ONLY", "BRIDGE_ONLY", "FLUSH_OR_BRIDGE"}
VALID_CATEGORIES = {"indoor", "rooftop", "stair", "courtyard"}

BLOCK_RGB = {
    "air":              (18, 26, 34),
    "water":            (46, 154, 214),
    "pool_tile_white":  (232, 238, 240),
    "pool_tile_cyan":   (112, 206, 216),
    "pool_tile_mosaic": (92, 184, 204),
    "pool_tile_deep":   (34, 88, 126),
    "dark_pool_tile":   (32, 46, 58),
    "tile_pillar":      (206, 214, 218),
    "skylight_glass":   (186, 242, 255),
    "pool_drain":       (78, 86, 94),
    "pool_ladder":      (220, 224, 232),
    "pool_lounger":     (76, 222, 198),
    "diving_board":     (255, 224, 96),
    "pool_buoy_ring":   (236, 72, 62),
    "pool_lane_rope":   (248, 248, 252),
    "pool_shower":      (162, 192, 224),
    "pool_handrail":    (194, 204, 216),
    "pool_step_bench":  (214, 222, 228),
    "pool_umbrella":    (64, 212, 232),
    "supply_crate":     (176, 134, 84),
    "threshold_door":   (255, 196, 48),
}


def write_png(path, width, height, rgb_bytes):
    def chunk(ctype, data):
        c = ctype + data
        return struct.pack(">I", len(data)) + c + struct.pack(">I", zlib.crc32(c) & 0xFFFFFFFF)
    raw = bytearray()
    stride = width * 3
    for y in range(height):
        raw.append(0)
        raw.extend(rgb_bytes[y * stride:(y + 1) * stride])
    ihdr = struct.pack(">IIBBBBB", width, height, 8, 2, 0, 0, 0)
    png = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", ihdr) + chunk(b"IDAT", zlib.compress(bytes(raw), 6)) + chunk(b"IEND", b"")
    os.makedirs(os.path.dirname(os.path.abspath(path)), exist_ok=True)
    with open(path, "wb") as f:
        f.write(png)


def resolve_block(token, palette):
    if token in palette:
        return palette[token]
    return token


def rasterize_pattern(pat, facing_grid=None):
    """Rasterize ops into a [x][y][z] block-name grid.

    If ``facing_grid`` (same shape, pre-filled with None) is supplied, every write also
    records the op's effective horizontal facing so orientation checks (pool_lane_rope)
    can validate the FINAL state of each voxel, exactly like the Java rasterizer.
    """
    sx, sy, sz = pat["size"]
    palette = pat.get("palette", {})
    grid = [[["air" for _ in range(sz)] for _ in range(sy)] for _ in range(sx)]
    cur_facing = ["NORTH"]

    def put(x, y, z, blk):
        if 0 <= x < sx and 0 <= y < sy and 0 <= z < sz:
            grid[x][y][z] = blk
            if facing_grid is not None:
                facing_grid[x][y][z] = cur_facing[0]

    for op in pat.get("ops", []):
        kind = op.get("op")
        cur_facing[0] = op.get("facing", "NORTH").upper()
        if kind in ("box", "fill"):
            x0, y0, z0 = op["from"]
            x1, y1, z1 = op["to"]
            x0, x1 = min(x0, x1), max(x0, x1)
            y0, y1 = min(y0, y1), max(y0, y1)
            z0, z1 = min(z0, z1), max(z0, z1)
            blk = resolve_block(op["block"], palette)
            hollow = bool(op.get("hollow", False))
            walls_only = bool(op.get("walls_only", False))
            for x in range(x0, x1 + 1):
                for y in range(y0, y1 + 1):
                    for z in range(z0, z1 + 1):
                        if walls_only:
                            if x in (x0, x1) or z in (z0, z1):
                                put(x, y, z, blk)
                        elif hollow:
                            if x in (x0, x1) or y in (y0, y1) or z in (z0, z1):
                                put(x, y, z, blk)
                            else:
                                put(x, y, z, "air")
                        else:
                            put(x, y, z, blk)
        elif kind == "cylinder":
            cx, cz, r = float(op["cx"]), float(op["cz"]), float(op["r"])
            y0, y1 = int(op["y0"]), int(op["y1"])
            blk = resolve_block(op["block"], palette)
            hollow = bool(op.get("hollow", False))
            r_in = max(0.0, r - 1.15)
            for x in range(max(0, int(math.floor(cx - r - 1))), min(sx, int(math.ceil(cx + r + 2)))):
                for z in range(max(0, int(math.floor(cz - r - 1))), min(sz, int(math.ceil(cz + r + 2)))):
                    dist = math.hypot((x + 0.5) - cx, (z + 0.5) - cz)
                    if dist <= r:
                        if not hollow or dist >= r_in:
                            for y in range(y0, y1 + 1):
                                put(x, y, z, blk)
        elif kind == "dome":
            cx, cz = float(op["cx"]), float(op["cz"])
            y0 = int(op["y0"])
            rx, ry, rz = max(1.0, float(op["rx"])), max(1.0, float(op["ry"])), max(1.0, float(op["rz"]))
            blk = resolve_block(op["block"], palette)
            shell = bool(op.get("shell", True))
            carve = bool(op.get("carve_interior", True))
            for x in range(max(0, int(math.floor(cx - rx - 1))), min(sx, int(math.ceil(cx + rx + 2)))):
                for y in range(max(0, y0), min(sy, int(math.ceil(y0 + ry + 1)))):
                    for z in range(max(0, int(math.floor(cz - rz - 1))), min(sz, int(math.ceil(cz + rz + 2)))):
                        nx = ((x + 0.5) - cx) / rx
                        ny = ((y + 0.5) - y0) / ry
                        nz = ((z + 0.5) - cz) / rz
                        d2 = nx * nx + ny * ny + nz * nz
                        if d2 <= 1.0:
                            if not shell or d2 >= 0.68:
                                put(x, y, z, blk)
                            elif carve:
                                put(x, y, z, "air")
        elif kind == "vault":
            x0, y0, z0 = op["from"]
            x1, y1, z1 = op["to"]
            x0, x1 = min(x0, x1), max(x0, x1)
            y0, y1 = min(y0, y1), max(y0, y1)
            z0, z1 = min(z0, z1), max(z0, z1)
            axis = op.get("axis", "Z").upper()
            blk = resolve_block(op["block"], palette)
            carve = bool(op.get("carve_interior", True))
            ry = max(1.0, float(y1 - y0))
            if axis == "Z":
                c = 0.5 * (x0 + x1 + 1)
                rh = max(1.0, 0.5 * (x1 - x0 + 1))
                for z in range(z0, z1 + 1):
                    for x in range(x0, x1 + 1):
                        for y in range(y0, y1 + 1):
                            u = ((x + 0.5) - c) / rh
                            v = ((y + 0.5) - y0) / ry
                            d2 = u * u + v * v
                            if d2 <= 1.0:
                                if d2 >= 0.68 or y == y1:
                                    put(x, y, z, blk)
                                elif carve:
                                    put(x, y, z, "air")
            else:
                c = 0.5 * (z0 + z1 + 1)
                rh = max(1.0, 0.5 * (z1 - z0 + 1))
                for x in range(x0, x1 + 1):
                    for z in range(z0, z1 + 1):
                        for y in range(y0, y1 + 1):
                            u = ((z + 0.5) - c) / rh
                            v = ((y + 0.5) - y0) / ry
                            d2 = u * u + v * v
                            if d2 <= 1.0:
                                if d2 >= 0.68 or y == y1:
                                    put(x, y, z, blk)
                                elif carve:
                                    put(x, y, z, "air")
        elif kind == "arch":
            face = op["face"].upper()
            cell = op.get("cell", [0, 0, 0])
            cx_c, cy_c, cz_c = int(cell[0]), int(cell[1]), int(cell[2])
            y0 = int(op.get("y0", cy_c * CELL_H + 1))
            width = int(op.get("width", 6))
            height = int(op.get("height", 5))
            water = bool(op.get("water", True))
            half = width // 2
            if face in ("NORTH", "SOUTH"):
                z = op.get("wall_pos", 0 if face == "NORTH" else sz - 1)
                mid = op.get("center", cx_c * CELL_W + 8)
                x0, x1 = mid - half, mid - half + width - 1
                for x in range(x0, x1 + 1):
                    put(x, y0 - 1, z, "pool_tile_white")
                    edge = (x == x0 or x == x1)
                    put(x, y0, z, "pool_tile_white" if (edge or not water) else "water")
                    top_h = height - 1 if edge else height
                    for y in range(y0 + 1, y0 + 1 + top_h):
                        put(x, y, z, "air")
            else:
                x = op.get("wall_pos", 0 if face == "WEST" else sx - 1)
                mid = op.get("center", cz_c * CELL_D + 8)
                z0, z1 = mid - half, mid - half + width - 1
                for z in range(z0, z1 + 1):
                    put(x, y0 - 1, z, "pool_tile_white")
                    edge = (z == z0 or z == z1)
                    put(x, y0, z, "pool_tile_white" if (edge or not water) else "water")
                    top_h = height - 1 if edge else height
                    for y in range(y0 + 1, y0 + 1 + top_h):
                        put(x, y, z, "air")
        elif kind == "stairs":
            fx, fy, fz = [int(v) for v in op["from"]]
            dname = op["dir"].upper()
            steps = int(op["steps"])
            width = int(op.get("width", 3))
            blk = resolve_block(op["block"], palette)
            clear_h = int(op.get("clear_h", 5))
            solid_under = bool(op.get("solid_under", True))
            dx, dz = {"EAST": (1, 0), "WEST": (-1, 0), "SOUTH": (0, 1), "NORTH": (0, -1)}[dname]
            px, pz = (0, 1) if dx != 0 else (1, 0)
            for i in range(steps):
                tx = fx + dx * i
                ty = fy + i
                tz = fz + dz * i
                for w in range(width):
                    wx, wz = tx + px * w, tz + pz * w
                    if solid_under:
                        for yy in range(fy, ty + 1):
                            put(wx, yy, wz, blk)
                    else:
                        put(wx, ty, wz, blk)
                    for yy in range(ty + 1, ty + 1 + clear_h):
                        put(wx, yy, wz, "air")
        elif kind == "column":
            x, z = int(op["x"]), int(op["z"])
            y0, y1 = int(op["y0"]), int(op["y1"])
            blk = resolve_block(op["block"], palette)
            for y in range(y0, y1 + 1):
                put(x, y, z, blk)
        elif kind == "line":
            x0, y0, z0 = [int(v) for v in op["from"]]
            x1, y1, z1 = [int(v) for v in op["to"]]
            blk = resolve_block(op["block"], palette)
            n = max(abs(x1 - x0), abs(y1 - y0), abs(z1 - z0), 1)
            for i in range(n + 1):
                x = int(round(x0 + (x1 - x0) * i / n))
                y = int(round(y0 + (y1 - y0) * i / n))
                z = int(round(z0 + (z1 - z0) * i / n))
                put(x, y, z, blk)
        elif kind == "set":
            x, y, z = [int(v) for v in op["pos"]]
            blk = resolve_block(op["block"], palette)
            put(x, y, z, blk)
    return grid


def validate_pattern(path):
    errors = []
    warnings = []
    try:
        with open(path, "r", encoding="utf-8") as f:
            pat = json.load(f)
    except Exception as e:
        return [f"JSON parse error: {e}"], [], None

    for req in ("id", "category", "grid_units", "size", "connectors", "ops", "poi_slots", "random_blocks"):
        if req not in pat:
            errors.append(f"Missing required field '{req}'")
    if errors:
        return errors, warnings, None

    cat = pat["category"]
    if cat not in VALID_CATEGORIES:
        errors.append(f"Invalid category '{cat}', expected one of {sorted(VALID_CATEGORIES)}")

    gu = pat["grid_units"]
    sz = pat["size"]
    if not (isinstance(gu, list) and len(gu) == 3 and all(isinstance(v, int) and 1 <= v <= 2 for v in gu)):
        errors.append(f"grid_units must be [gx,gy,gz] with values in 1..2, got {gu}")
    expected_sz = [gu[0] * CELL_W, gu[1] * CELL_H, gu[2] * CELL_D]
    if sz != expected_sz:
        errors.append(f"size {sz} does not match grid_units {gu} (expected {expected_sz})")

    palette = pat.get("palette", {})
    for k, v in palette.items():
        if v not in VALID_BLOCKS:
            errors.append(f"Palette key '{k}' maps to unknown block '{v}'")

    ops = pat.get("ops", [])
    if len(ops) < 4:
        errors.append(f"Too few ops ({len(ops)} < 4); pattern must have genuine architectural detail")

    for idx, op in enumerate(ops):
        kind = op.get("op")
        if kind not in ("box", "fill", "cylinder", "dome", "vault", "arch", "stairs", "column", "line", "set"):
            errors.append(f"op[{idx}] unknown op '{kind}'")
        if "block" in op:
            blk = resolve_block(op["block"], palette)
            if blk not in VALID_BLOCKS:
                errors.append(f"op[{idx}] unknown block '{op['block']}' -> '{blk}'")
        if "facing" in op and op["facing"].upper() not in VALID_HORIZ:
            errors.append(f"op[{idx}] invalid facing '{op['facing']}'")

    if errors:
        return errors, warnings, None

    facing_grid = [[[None for _ in range(sz[2])] for _ in range(sz[1])] for _ in range(sz[0])]
    grid = rasterize_pattern(pat, facing_grid)
    sx, sy, sz_d = sz

    # 1. Check connectors exist, lie on boundary, and open into clear walkable air inside
    conns = pat["connectors"]
    if len(conns) < 1:
        errors.append("Pattern must declare at least 1 connector")
    for ci, c in enumerate(conns):
        face = c.get("face", "").upper()
        if face not in VALID_FACES:
            errors.append(f"connector[{ci}] invalid face '{face}'")
            continue
        if c.get("socket") not in VALID_SOCKETS:
            errors.append(f"connector[{ci}] invalid socket '{c.get('socket')}'")
        app = c.get("approach", {})
        if app.get("mode") not in VALID_APPROACH:
            errors.append(f"connector[{ci}] invalid approach.mode '{app.get('mode')}'")
        px, py, pz = [int(v) for v in c.get("pos", [-1, -1, -1])]
        if not (0 <= px < sx and 0 <= py < sy and 0 <= pz < sz_d):
            errors.append(f"connector[{ci}] pos {[px, py, pz]} out of bounds {sz}")
            continue
        # Verify face boundary coordinate
        if face == "NORTH" and pz != 0:
            errors.append(f"connector[{ci}] NORTH must have z=0, got z={pz}")
        elif face == "SOUTH" and pz != sz_d - 1:
            errors.append(f"connector[{ci}] SOUTH must have z={sz_d-1}, got z={pz}")
        elif face == "WEST" and px != 0:
            errors.append(f"connector[{ci}] WEST must have x=0, got x={px}")
        elif face == "EAST" and px != sx - 1:
            errors.append(f"connector[{ci}] EAST must have x={sx-1}, got x={px}")
        # Verify clear air at opening (y+1, y+2) and clear_depth=2 inward for horizontal portals
        if face in VALID_HORIZ:
            dx, dz = {"NORTH": (0, 1), "SOUTH": (0, -1), "WEST": (1, 0), "EAST": (-1, 0)}[face]
            for step in range(0, min(3, int(app.get("clear_depth", 2)) + 1)):
                tx, tz = px + dx * step, pz + dz * step
                if 0 <= tx < sx and 0 <= tz < sz_d:
                    for dy in (1, 2):
                        if py + dy < sy:
                            b = grid[tx][py + dy][tz]
                            if b not in SOLID_IGNORE:
                                errors.append(f"connector[{ci}] blocked at ({tx},{py+dy},{tz}) by '{b}'")
                                break

    def cell(x, y, z):
        if 0 <= x < sx and 0 <= y < sy and 0 <= z < sz_d:
            return grid[x][y][z]
        return None  # outside pattern bounds

    # 2. Strict containment & structural sanity checks:
    #    - no water hanging over air OR leaking horizontally into interior air (no stepped waterfalls!)
    #    - no freestanding ladders without an adjacent solid wall
    #    - no submerged ladders breaking shader water (deck-mounted contract instead)
    #    - no handrails or dry floor props floating over air or water
    hanging_water = 0
    open_side_water = 0
    freestanding_ladders = 0
    floating_props = 0
    water_count = 0
    solid_count = 0
    submerged_ladders = []
    bad_deck_ladders = []
    non_wall = {
        "air", "water", "pool_ladder", "pool_handrail", "pool_lounger", "diving_board",
        "pool_buoy_ring", "pool_lane_rope", "pool_shower", "pool_step_bench", "pool_umbrella", "skylight_glass"
    }
    dry_props = {
        "pool_handrail", "pool_lounger", "diving_board", "pool_shower", "pool_step_bench", "pool_umbrella", "supply_crate"
    }
    for x in range(sx):
        for y in range(sy):
            for z in range(sz_d):
                b = grid[x][y][z]
                if b == "water":
                    water_count += 1
                    if y == 0 or grid[x][y - 1][z] == "air":
                        hanging_water += 1
                    for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                        nx, nz = x + dx, z + dz
                        if 0 <= nx < sx and 0 <= nz < sz_d and grid[nx][y][nz] == "air":
                            open_side_water += 1
                            break
                elif b != "air":
                    solid_count += 1
                    if b == "pool_ladder":
                        below_l = grid[x][y - 1][z] if y > 0 else "KEEL"
                        wet_adj = any(
                            0 <= x + dx < sx and 0 <= z + dz < sz_d and grid[x + dx][y][z + dz] == "water"
                            for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1))
                        )
                        if wet_adj:
                            # Submerged/waterline ladder: breaks shader water. Must be restored to
                            # WATER with ONE dry deck-mounted ladder at waterTopY+1 instead.
                            submerged_ladders.append((x, y, z))
                        elif below_l == "water":
                            # WP-4B deck-mounted contract: dry ladder in AIR directly above the top
                            # water cell, facing AWAY from a solid opaque curb wall at waterTopY.
                            face = facing_grid[x][y][z] or "NORTH"
                            wdx, wdz = {"NORTH": (0, 1), "SOUTH": (0, -1),
                                        "WEST": (1, 0), "EAST": (-1, 0)}.get(face, (0, 1))
                            curb = cell(x + wdx, y - 1, z + wdz)
                            if curb not in SOLID_OPAQUE_BLOCKS:
                                bad_deck_ladders.append(
                                    f"({x},{y},{z}) deck ladder facing '{face}' has no solid curb "
                                    f"behind it at waterTopY (found '{curb}')")
                        else:
                            has_w = any(
                                0 <= x + dx < sx and 0 <= z + dz < sz_d and grid[x + dx][y][z + dz] not in non_wall
                                for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1))
                            )
                            if not has_w:
                                freestanding_ladders += 1
                    elif b in dry_props:
                        if y == 0 or grid[x][y - 1][z] in ("air", "water"):
                            floating_props += 1
    if hanging_water > 0:
        errors.append(f"Water leaks/hangs over air at {hanging_water} voxels (must have tile/water underneath!)")
    if open_side_water > 0:
        errors.append(f"Water touches interior air horizontally at {open_side_water} voxels (uncurbed pool or stepped waterfall!)")
    if freestanding_ladders > 0:
        errors.append(f"Freestanding ladders without adjacent solid wall at {freestanding_ladders} voxels")
    if submerged_ladders:
        errors.append(f"submerged_pool_ladder: {len(submerged_ladders)} pool_ladder voxels in/adjacent to water "
                      f"(must restore WATER and mount ONE dry deck ladder at waterTopY+1): {submerged_ladders[:8]}")
    if floating_props > 0:
        errors.append(f"Handrails/dry props floating over air or water at {floating_props} voxels")
    if solid_count == 0:
        errors.append("Pattern has 0 solid blocks")

    if bad_deck_ladders:
        errors.append(f"misplaced_deck_ladder: {len(bad_deck_ladders)} deck ladders without solid curb: "
                      f"{bad_deck_ladders[:8]}")

    # 2b. WP-4B structural defect classes (must match TerrainAuditor rules exactly):
    #     - pillar_over_water: tile_pillar directly on water (must run down to solid pool floor)
    #     - hanging_pillar:    tile_pillar over air with a pillar above OR without opposing
    #                          solid supports on BOTH sides of at least one axis (W+E or N+S)
    #     - misplaced_lane_rope: rope not over water, isolated stub, or facing perpendicular to line
    #     - dangling_glass:    skylight_glass over air with <= 1 horizontal solid/glass neighbor
    def solid_support(x, y, z):
        if y < 0:
            return True  # below the pattern floor rests on the island's solid masonry keel
        b = cell(x, y, z)
        return b in SOLID_OPAQUE_BLOCKS

    hanging_pillars = []
    pillars_over_water = []
    bad_ropes = []
    dangling_glass = []
    for x in range(sx):
        for y in range(sy):
            for z in range(sz_d):
                b = grid[x][y][z]
                below = grid[x][y - 1][z] if y > 0 else "KEEL"
                if b == "tile_pillar":
                    if below == "water":
                        pillars_over_water.append((x, y, z))
                    elif below == "air":
                        same_above = y + 1 < sy and grid[x][y + 1][z] == "tile_pillar"
                        arch_x = solid_support(x - 1, y, z) and solid_support(x + 1, y, z)
                        arch_z = solid_support(x, y, z - 1) and solid_support(x, y, z + 1)
                        if same_above or not (arch_x or arch_z):
                            hanging_pillars.append((x, y, z))
                elif b == "pool_lane_rope":
                    nb_x = cell(x - 1, y, z) == "pool_lane_rope" or cell(x + 1, y, z) == "pool_lane_rope"
                    nb_z = cell(x, y, z - 1) == "pool_lane_rope" or cell(x, y, z + 1) == "pool_lane_rope"
                    if below != "water":
                        bad_ropes.append(f"({x},{y},{z}) over '{below}' instead of water")
                    elif not nb_x and not nb_z:
                        bad_ropes.append(f"({x},{y},{z}) isolated 1-block stub")
                    else:
                        face = facing_grid[x][y][z] or "NORTH"
                        if nb_x and not nb_z and face not in ROPE_X_FACINGS:
                            bad_ropes.append(f"({x},{y},{z}) X-run rope facing '{face}' (needs east/west)")
                        elif nb_z and not nb_x and face not in ROPE_Z_FACINGS:
                            bad_ropes.append(f"({x},{y},{z}) Z-run rope facing '{face}' (needs north/south)")
                elif b == "skylight_glass":
                    if below == "air":
                        nb = sum(1 for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1))
                                 if cell(x + dx, y, z + dz) not in (None, "air", "water"))
                        if nb <= 1:
                            dangling_glass.append((x, y, z))
    if pillars_over_water:
        errors.append(f"pillar_over_water: {len(pillars_over_water)} tile_pillar voxels resting on water "
                      f"(must extend down to solid pool floor): {pillars_over_water[:8]}")
    if hanging_pillars:
        errors.append(f"hanging_pillar: {len(hanging_pillars)} tile_pillar voxels hanging over air "
                      f"(need floor below or opposing solid arch supports): {hanging_pillars[:8]}")
    if bad_ropes:
        errors.append(f"misplaced_lane_rope: {len(bad_ropes)} pool_lane_rope defects: {bad_ropes[:8]}")
    if dangling_glass:
        errors.append(f"dangling_glass: {len(dangling_glass)} skylight_glass voxels over air with <=1 "
                      f"horizontal solid/glass neighbor: {dangling_glass[:8]}")

    # 3. Validate POI slots (must be in bounds, inside air/water-passable, with valid support below)
    for pi, poi in enumerate(pat.get("poi_slots", [])):
        px, py, pz = [int(v) for v in poi.get("pos", [-1, -1, -1])]
        if not (0 <= px < sx and 1 <= py < sy and 0 <= pz < sz_d):
            errors.append(f"poi_slots[{pi}] pos {[px, py, pz]} out of bounds")
            continue
        pool = poi.get("pool", [])
        if not pool:
            errors.append(f"poi_slots[{pi}] has empty pool")
        for pb in pool:
            rb = resolve_block(pb, palette)
            if rb not in VALID_BLOCKS:
                errors.append(f"poi_slots[{pi}] unknown block '{pb}'")
        if "facing" in poi and poi["facing"].upper() not in VALID_HORIZ:
            errors.append(f"poi_slots[{pi}] invalid facing '{poi['facing']}'")
        cur = grid[px][py][pz]
        below = grid[px][py - 1][pz]
        if cur != "air":
            errors.append(f"poi_slots[{pi}] at ({px},{py},{pz}) is occupied by '{cur}' instead of air")
        all_float = all(resolve_block(pb, palette) in WATER_PASSABLE_PROPS for pb in pool)
        if below == "air" or (below == "water" and not all_float):
            errors.append(f"poi_slots[{pi}] at ({px},{py},{pz}) has invalid support '{below}' underneath")

    # 4. Validate random_blocks
    for ri, rb in enumerate(pat.get("random_blocks", [])):
        for ch in rb.get("choices", []):
            if resolve_block(ch, palette) not in VALID_BLOCKS:
                errors.append(f"random_blocks[{ri}] unknown choice '{ch}'")

    # 5. Stair headroom check
    for idx, op in enumerate(ops):
        if op.get("op") == "stairs":
            fx, fy, fz = [int(v) for v in op["from"]]
            dname = op["dir"].upper()
            steps = int(op["steps"])
            width = int(op.get("width", 3))
            dx, dz = {"EAST": (1, 0), "WEST": (-1, 0), "SOUTH": (0, 1), "NORTH": (0, -1)}[dname]
            px_s, pz_s = (0, 1) if dx != 0 else (1, 0)
            for i in range(steps):
                tx, ty, tz = fx + dx * i, fy + i, fz + dz * i
                for w in range(width):
                    wx, wz = tx + px_s * w, tz + pz_s * w
                    if 0 <= wx < sx and 0 <= wz < sz_d:
                        for dy in (1, 2, 3):
                            if ty + dy < sy and grid[wx][ty + dy][wz] not in SOLID_IGNORE:
                                errors.append(f"stairs op[{idx}] step {i} blocked at ({wx},{ty+dy},{wz}) by '{grid[wx][ty+dy][wz]}'")
                                break

    return errors, warnings, grid


def render_pattern_png(pat, grid, out_path):
    """Render a 3-panel visual inspection PNG: (1) Top-down walkable map, (2) Mid-Z cross-section, (3) Mid-X cross-section."""
    sx, sy, sz = pat["size"]
    scale = 6
    pad = 8
    w1, h1 = sx * scale, sz * scale
    w2, h2 = sx * scale, sy * scale
    w3, h3 = sz * scale, sy * scale
    W = pad + w1 + pad + w2 + pad + w3 + pad
    H = pad + max(h1, h2, h3) + pad
    buf = bytearray([24, 32, 42] * (W * H))

    def put_rect(px0, py0, pw, ph, rgb):
        r, g, b = rgb
        for yy in range(max(0, py0), min(H, py0 + ph)):
            base = yy * W * 3
            for xx in range(max(0, px0), min(W, px0 + pw)):
                buf[base + xx * 3] = r
                buf[base + xx * 3 + 1] = g
                buf[base + xx * 3 + 2] = b

    # Panel 1: Top-down (highest non-air block below ceiling for indoor, or highest non-air for rooftop)
    max_scan_y = sy - 1 if pat.get("open_sky", False) else max(1, sy - 2)
    for x in range(sx):
        for z in range(sz):
            top_b = "air"
            top_y = 0
            for y in range(max_scan_y, -1, -1):
                b = grid[x][y][z]
                if b != "air":
                    top_b = b
                    top_y = y
                    break
            r, g, b_c = BLOCK_RGB.get(top_b, (255, 0, 255))
            shade = 0.72 + 0.28 * (top_y / max(1, sy - 1))
            put_rect(pad + x * scale, pad + z * scale, scale - 1, scale - 1,
                     (int(r * shade), int(g * shade), int(b_c * shade)))

    # Mark POI slots (bright green dots) and Connectors (orange dots) on Panel 1
    for poi in pat.get("poi_slots", []):
        px, py, pz = poi["pos"]
        put_rect(pad + px * scale + 1, pad + pz * scale + 1, scale - 2, scale - 2, (80, 240, 110))
    for c in pat.get("connectors", []):
        px, py, pz = c["pos"]
        put_rect(pad + px * scale + 1, pad + pz * scale + 1, scale - 2, scale - 2, (255, 140, 30))

    # Panel 2: Cross-section at z = sz // 2 (X vs Y)
    ox2 = pad + w1 + pad
    mz = sz // 2
    for x in range(sx):
        for y in range(sy):
            b = grid[x][y][mz]
            rgb = BLOCK_RGB.get(b, (255, 0, 255))
            put_rect(ox2 + x * scale, pad + (sy - 1 - y) * scale, scale - 1, scale - 1, rgb)

    # Panel 3: Cross-section at x = sx // 2 (Z vs Y)
    ox3 = ox2 + w2 + pad
    mx = sx // 2
    for z in range(sz):
        for y in range(sy):
            b = grid[mx][y][z]
            rgb = BLOCK_RGB.get(b, (255, 0, 255))
            put_rect(ox3 + z * scale, pad + (sy - 1 - y) * scale, scale - 1, scale - 1, rgb)

    write_png(out_path, W, H, buf)


def main():
    ap = argparse.ArgumentParser()
    sub = ap.add_subparsers(dest="cmd", required=True)
    p_val = sub.add_parser("validate")
    p_val.add_argument("target")
    p_ren = sub.add_parser("render")
    p_ren.add_argument("target")
    p_ren.add_argument("--out", required=True)
    args = ap.parse_args()

    if args.cmd == "validate":
        files = sorted(glob.glob(os.path.join(args.target, "*.json"))) if os.path.isdir(args.target) else [args.target]
        if not files:
            print("NO_PATTERN_FILES_FOUND")
            sys.exit(1)
        total_err = 0
        for fp in files:
            errs, warns, _ = validate_pattern(fp)
            name = os.path.basename(fp)
            if errs:
                total_err += len(errs)
                print(f"FAIL {name}: {len(errs)} errors")
                for e in errs[:12]:
                    print(f"  - {e}")
            else:
                print(f"PASS {name}")
        print(f"VALIDATE_SUMMARY: files={len(files)}, total_errors={total_err}")
        sys.exit(1 if total_err else 0)

    elif args.cmd == "render":
        errs, _, grid = validate_pattern(args.target)
        if errs:
            print("Cannot render invalid pattern:", errs[:5])
            sys.exit(1)
        with open(args.target, "r", encoding="utf-8") as f:
            pat = json.load(f)
        render_pattern_png(pat, grid, args.out)
        print(f"RENDERED {args.out}")


if __name__ == "__main__":
    main()
