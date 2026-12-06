package com.aaaa0ggmc.legacyroom.core;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/**
 * Optional zero-hard-dependency bridge to aaaa0ggmc_modpack_profiler's ProfilerAPI (/bench).
 * Uses bound MethodHandles so hot paths have near-zero overhead when benchmarking is idle.
 */
public final class ProfilerBridge {

    private static final MethodHandle BEGIN_HANDLE;
    private static final MethodHandle END_HANDLE;

    static {
        MethodHandle begin = null;
        MethodHandle end = null;
        try {
            Class<?> api = Class.forName("aaaa0ggmc.profiler.api.ProfilerAPI");
            MethodHandles.Lookup lookup = MethodHandles.publicLookup();
            begin = lookup.findStatic(api, "begin", MethodType.methodType(long.class));
            end = lookup.findStatic(api, "end", MethodType.methodType(void.class, String.class, long.class));
        } catch (Throwable ignored) {
            begin = null;
            end = null;
        }
        BEGIN_HANDLE = begin;
        END_HANDLE = end;
    }

    private ProfilerBridge() {
    }

    public static long begin() {
        if (BEGIN_HANDLE == null) {
            return 0L;
        }
        try {
            return (long) BEGIN_HANDLE.invokeExact();
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    public static void end(String section, long startNano) {
        if (startNano <= 0L || END_HANDLE == null) {
            return;
        }
        try {
            END_HANDLE.invokeExact(section, startNano);
        } catch (Throwable ignored) {
        }
    }
}
