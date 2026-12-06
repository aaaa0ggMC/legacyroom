package com.aaaa0ggmc.legacyroom.world.gen.pool;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

/**
 * Dynamic classpath/JAR loader for all {@code assets/legacyroom/pool_patterns/*.json} files.
 * Zero hardcoded pattern whitelist — dropping any validated JSON into {@code pool_patterns/}
 * makes it live in Level 37 automatically on both Forge (Java 8) and Cleanroom (Java 25).
 */
public final class PoolPatternRegistry {

    private static final String PREFIX = "assets/legacyroom/pool_patterns/";

    private static volatile boolean loaded = false;
    private static final List<PoolPattern> ALL = new ArrayList<>();
    private static final List<PoolPattern> INDOOR = new ArrayList<>();
    private static final List<PoolPattern> STAIR = new ArrayList<>();
    private static final List<PoolPattern> ROOFTOP = new ArrayList<>();
    private static final List<PoolPattern> COURTYARD = new ArrayList<>();

    private PoolPatternRegistry() {
    }

    public static void ensureLoaded() {
        if (loaded) {
            return;
        }
        synchronized (PoolPatternRegistry.class) {
            if (loaded) {
                return;
            }
            ALL.clear();
            INDOOR.clear();
            STAIR.clear();
            ROOFTOP.clear();
            COURTYARD.clear();

            try {
                ClassLoader cl = PoolPatternRegistry.class.getClassLoader();
                List<String> resourceNames = discoverPatternResources(cl);
                Collections.sort(resourceNames);
                JsonParser parser = new JsonParser();
                for (String res : resourceNames) {
                    try (InputStream in = cl.getResourceAsStream(res)) {
                        if (in == null) continue;
                        JsonObject obj = parser.parse(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
                        PoolPattern pat = PoolPattern.parse(obj);
                        ALL.add(pat);
                        if ("rooftop".equals(pat.category)) {
                            ROOFTOP.add(pat);
                        } else if ("stair".equals(pat.category)) {
                            STAIR.add(pat);
                        } else if ("courtyard".equals(pat.category)) {
                            COURTYARD.add(pat);
                        } else {
                            INDOOR.add(pat);
                        }
                    } catch (Exception ex) {
                        LegacyRoomMod.LOGGER.error("Failed to parse Poolrooms pattern {}: {}", res, ex.getMessage());
                    }
                }
            } catch (Exception ex) {
                LegacyRoomMod.LOGGER.error("Failed to discover Poolrooms patterns: {}", ex.getMessage());
            }

            // Sort larger multi-cell patterns first for deterministic greedy packing
            Comparator<PoolPattern> byId = Comparator.comparing(p -> p.id);
            ALL.sort(byId);
            INDOOR.sort(byId);
            STAIR.sort(byId);
            ROOFTOP.sort(byId);
            COURTYARD.sort(byId);

            LegacyRoomMod.LOGGER.info("LegacyRoom loaded {} Poolrooms patterns (indoor={}, stair={}, rooftop={}, courtyard={})",
                    ALL.size(), INDOOR.size(), STAIR.size(), ROOFTOP.size(), COURTYARD.size());
            loaded = true;
        }
    }

    private static List<String> discoverPatternResources(ClassLoader cl) throws Exception {
        List<String> found = new ArrayList<>();
        // 1. Try directory / jar URLs for PREFIX
        Enumeration<URL> urls = cl.getResources(PREFIX);
        while (urls.hasMoreElements()) {
            URL url = urls.nextElement();
            String protocol = url.getProtocol();
            if ("file".equals(protocol)) {
                File dir = new File(url.toURI());
                File[] files = dir.listFiles((d, n) -> n.endsWith(".json"));
                if (files != null) {
                    for (File f : files) {
                        String path = PREFIX + f.getName();
                        if (!found.contains(path)) found.add(path);
                    }
                }
            } else if ("jar".equals(protocol)) {
                scanJarUrl(url, found);
            }
        }
        // 2. Fallback: directly scan the JAR containing PoolPatternRegistry (handles Cleanroom/LaunchClassLoader)
        if (found.isEmpty()) {
            URL codeUrl = PoolPatternRegistry.class.getProtectionDomain().getCodeSource().getLocation();
            if (codeUrl != null) {
                String s = codeUrl.toString();
                if (s.startsWith("jar:")) {
                    scanJarUrl(codeUrl, found);
                } else {
                    File loc = new File(codeUrl.toURI());
                    if (loc.isFile() && loc.getName().endsWith(".jar")) {
                        scanJarFile(loc, found);
                    } else if (loc.isDirectory()) {
                        File dir = new File(loc, PREFIX);
                        File[] files = dir.listFiles((d, n) -> n.endsWith(".json"));
                        if (files != null) {
                            for (File f : files) {
                                String path = PREFIX + f.getName();
                                if (!found.contains(path)) found.add(path);
                            }
                        }
                    }
                }
            }
        }
        return found;
    }

    private static void scanJarUrl(URL url, List<String> found) throws Exception {
        String spec = url.getPath();
        int bang = spec.indexOf('!');
        String jarPath = bang >= 0 ? spec.substring(0, bang) : spec;
        if (jarPath.startsWith("file:")) {
            scanJarFile(new File(new URI(jarPath)), found);
        } else {
            scanJarFile(new File(jarPath), found);
        }
    }

    private static void scanJarFile(File file, List<String> found) throws Exception {
        try (JarFile jf = new JarFile(file)) {
            Enumeration<JarEntry> en = jf.entries();
            while (en.hasMoreElements()) {
                JarEntry e = en.nextElement();
                String name = e.getName();
                if (!e.isDirectory() && name.startsWith(PREFIX) && name.endsWith(".json")) {
                    if (!found.contains(name)) found.add(name);
                }
            }
        }
    }

    public static List<PoolPattern> getIndoor() {
        ensureLoaded();
        return INDOOR;
    }

    public static List<PoolPattern> getStairs() {
        ensureLoaded();
        return STAIR;
    }

    public static List<PoolPattern> getRooftops() {
        ensureLoaded();
        return ROOFTOP;
    }

    public static List<PoolPattern> getCourtyards() {
        ensureLoaded();
        return COURTYARD;
    }

    public static int getTotalCount() {
        ensureLoaded();
        return ALL.size();
    }
}
