package dev.nova.setting;

import com.google.gson.*;

public class TextSetting extends Setting<String> {
    public final int maxLen;
    public TextSetting(String n, String d, int maxLen) { super(n, d); this.maxLen = maxLen; }
    public JsonElement save() { return new JsonPrimitive(value); }
    public void load(JsonElement e) { value = e.getAsString(); }
}
