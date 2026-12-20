package dev.nxy.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.List;

public class ModeSetting extends Setting<String> {
    public final List<String> modes;
    /** Dropdown in der GUI geoeffnet? */
    public boolean open;

    public ModeSetting(String name, String def, String... modes) {
        super(name, def);
        this.modes = List.of(modes);
    }

    public boolean is(String m) { return value.equals(m); }
    @Override public JsonElement save() { return new JsonPrimitive(value); }
    @Override public void load(JsonElement e) { String s = e.getAsString(); if (modes.contains(s)) value = s; }
}
