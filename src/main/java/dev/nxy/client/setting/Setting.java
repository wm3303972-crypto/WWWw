package dev.nxy.client.setting;

import com.google.gson.JsonElement;
import dev.nxy.client.manager.ConfigManager;

public abstract class Setting<T> {
    public final String name;
    protected T value;
    public final T def;
    public boolean hidden;
    /** Layout-Cache fuer Slider-Dragging in der GUI. */
    public int rx, rw;

    protected Setting(String name, T def) {
        this.name = name;
        this.def = def;
        this.value = def;
    }

    public T get() { return value; }

    public void set(T v) {
        this.value = v;
        ConfigManager.dirty();
    }

    public void reset() { set(def); }

    public Setting<T> hide() { hidden = true; return this; }

    public abstract JsonElement save();

    public abstract void load(JsonElement e);
}
