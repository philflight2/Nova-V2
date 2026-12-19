package dev.nova.setting;

import com.google.gson.*;
import java.util.List;

public class ModeSetting extends Setting<String> {
    public final List<String> modes;
    public ModeSetting(String n, String d, String... modes) { super(n, d); this.modes = List.of(modes); }
    public void next() { value = modes.get((modes.indexOf(value) + 1) % modes.size()); }
    public boolean is(String m) { return value.equals(m); }
    public JsonElement save() { return new JsonPrimitive(value); }
    public void load(JsonElement e) { if (modes.contains(e.getAsString())) value = e.getAsString(); }
}
