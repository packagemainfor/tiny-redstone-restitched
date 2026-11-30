package com.dannyandson.tinyredstone;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

public class Config {
    public static final String CATEGORY_FEATURE = "feature";
    public static final String CATEGORY_PERFORMANCE = "performance";

    private static final Gson GSON = new Gson();
    private static final List<String> DEFAULT_WIRES = Arrays.asList(
            "redstonepen:track", "cb_multipart:multipart", "cyclic:clock", "tinyredstone:redstone_panel");
    private static final Data VALUES = load();

    public static final Supplier<Boolean> JSON_BLUEPRINT = () -> VALUES.json_blueprint;
    public static final Supplier<Integer> DISPLAY_MODE = () -> VALUES.display_mode;
    public static final Supplier<Boolean> CREATIVE_PANEL_DROPS = () -> VALUES.creative_panel_drops;
    public static final Supplier<Boolean> TORCH_LIGHT = () -> VALUES.torch_light;
    public static final Supplier<Integer> SUPER_REPEATER_MAX = () -> VALUES.super_repeater_max;
    public static final Supplier<Integer> CIRCUIT_MAX_ITERATION = () -> VALUES.max_zero_tick_run;
    public static final Supplier<Boolean> ALLOW_WORLD_PLACEMENT = () -> VALUES.allow_world_placement;
    public static final Supplier<Integer> LIGHT_UPDATE_DELAY = () -> VALUES.light_update_delay;
    public static final Supplier<List<String>> REDSTONE_WIRE_LIST = () -> VALUES.redstone_wires;

    private static Data load() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve("tinyredstone.json");
        Data data;
        try {
            data = Files.exists(path) ? GSON.fromJson(Files.readString(path, StandardCharsets.UTF_8), Data.class) : null;
            if (data == null) {
                data = new Data();
                Files.writeString(path, GSON.toJson(data), StandardCharsets.UTF_8);
            }
        } catch (IOException | RuntimeException e) {
            TinyRedstone.LOGGER.error("Failed to load tinyredstone config, using defaults", e);
            data = new Data();
        }
        data.display_mode = clamp(data.display_mode, 0, 4);
        data.super_repeater_max = clamp(data.super_repeater_max, 4, Integer.MAX_VALUE);
        data.max_zero_tick_run = clamp(data.max_zero_tick_run, 4, 1024);
        data.light_update_delay = clamp(data.light_update_delay, 0, 100);
        if (data.redstone_wires == null) data.redstone_wires = new ArrayList<>(DEFAULT_WIRES);
        return data;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(value, max));
    }

    private static class Data {
        boolean json_blueprint = true;
        int display_mode = 1;
        boolean creative_panel_drops = true;
        boolean torch_light = false;
        int super_repeater_max = 1000;
        int max_zero_tick_run = 32;
        boolean allow_world_placement = true;
        int light_update_delay = 4;
        List<String> redstone_wires = new ArrayList<>(DEFAULT_WIRES);
    }
}
