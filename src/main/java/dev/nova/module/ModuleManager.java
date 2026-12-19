package dev.nova.module;

import java.util.*;

public class ModuleManager {
    public static final List<Module> MODULES = new ArrayList<>();
    static {
        MODULES.add(new StorageESP());
        MODULES.add(new SpawnerFinder());
        MODULES.add(new RespawnAnchorESP());
        MODULES.add(new Freecam());
        MODULES.add(new AutoRTP());
    }
    @SuppressWarnings("unchecked")
    public static <T extends Module> T get(Class<T> c) { for (Module m : MODULES) if (c.isInstance(m)) return (T) m; return null; }
    public static List<Module> in(Module.Category c) { return MODULES.stream().filter(m -> m.category == c).toList(); }
}
