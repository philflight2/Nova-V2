package dev.nova.setting;

import com.google.gson.JsonElement;

public abstract class Setting<T> {
    public final String name;
    public T value;
    protected Setting(String name, T def) { this.name = name; this.value = def; }
    public abstract JsonElement save();
    public abstract void load(JsonElement e);
}
