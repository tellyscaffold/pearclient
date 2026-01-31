package me.isacoff.pearclient.manager;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import me.isacoff.pearclient.event.impl.Render2DEvent;
import me.isacoff.pearclient.event.impl.Render3DEvent;
import me.isacoff.pearclient.features.Feature;
import me.isacoff.pearclient.features.modules.Module;
import me.isacoff.pearclient.features.modules.combat.*;
import me.isacoff.pearclient.features.modules.hud.*;
import me.isacoff.pearclient.features.modules.misc.*;
import me.isacoff.pearclient.features.modules.other.Interface;
import me.isacoff.pearclient.features.modules.other.HudEditor;
import me.isacoff.pearclient.features.modules.movement.FastFall;
import me.isacoff.pearclient.features.modules.movement.NoSlow;
import me.isacoff.pearclient.features.modules.movement.Speed;
import me.isacoff.pearclient.features.modules.movement.Sprint;
import me.isacoff.pearclient.features.modules.movement.Step;
import me.isacoff.pearclient.features.modules.other.RPC;
import me.isacoff.pearclient.features.modules.player.FastPlace;
import me.isacoff.pearclient.features.modules.player.NoFall;
import me.isacoff.pearclient.features.modules.player.Velocity;
import me.isacoff.pearclient.features.modules.render.*;
import me.isacoff.pearclient.util.traits.Jsonable;
import me.isacoff.pearclient.util.traits.Util;

import java.util.*;
import java.util.stream.Stream;

public class ModuleManager implements Jsonable, Util {
    private final Map<Class<? extends Module>, Module> fastRegistry = new HashMap<>();
    private final List<Module> modules = new ArrayList<>();

    public void init() {
        register(new Watermark());
        register(new Condition());
        register(new ModuleList());
        register(new Fullbright());
        register(new Coordinates());
        register(new HudEditor());
        register(new Interface());
        register(new Criticals());
        register(new MiddleClickFriend());
        register(new PredictEnemies());
        register(new JumpCircle());
        register(new CrystalCircles());
        register(new Respawn());
        register(new Step());
        register(new ESP());
        register(new RPC());
        register(new BetterChat());
        register(new NameTags());
        register(new Hit());
        register(new Aura());
        register(new FastFall());
        register(new FastPlace());
        register(new Velocity());
        register(new BlockHighlight());
        register(new NoFall());
        register(new HoleESP());
        register(new NoRender());
        register(new Surround());
        register(new AutoXP());
        register(new Offhand());
        register(new Sprint());
        register(new Speed());
        register(new NoSlow());
        register(new AutoCrystal());
        register(new FakePlayer());
        register(new Watermark2());
        register(new XCarry());
    }

    public void register(Module module) {
        getModules().add(module);
        fastRegistry.put(module.getClass(), module);
    }

    public List<Module> getModules() {
        return modules;
    }

    public Stream<Module> stream() {
        return getModules().stream();
    }

    public <T extends Module> T getModuleByClass(Class<T> clazz) {
        return (T) fastRegistry.get(clazz);
    }

    public Module getModuleByName(String name) {
        return stream().filter(m -> m.getName().equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    public Module getModuleByDisplayName(String display) {
        return stream().filter(m -> m.getDisplayName().equalsIgnoreCase(display)).findFirst().orElse(null);
    }

    public List<Module> getModulesByCategory(Module.Category category) {
        return stream().filter(m -> m.getCategory() == category).toList();
    }

    public List<Module.Category> getCategories() {
        return Arrays.asList(Module.Category.values());
    }

    public void onLoad() {
        getModules().forEach(Module::onLoad);
    }

    public void onUpdate() {
        stream().filter(Feature::isEnabled).forEach(Module::onUpdate);
    }

    public void onTick() {
        stream().filter(Feature::isEnabled).forEach(Module::onTick);
    }

    public void onRender2D(Render2DEvent event) {
        stream().filter(Feature::isEnabled).forEach(module -> module.onRender2D(event));
    }

    public void onRender3D(Render3DEvent event) {
        stream().filter(Feature::isEnabled).forEach(module -> module.onRender3D(event));
    }

    public void onUnload() {
        getModules().forEach(EVENT_BUS::unregister);
        getModules().forEach(Module::onUnload);
    }

    public void onKeyPressed(int key) {
        if (key <= 0 || mc.currentScreen != null)
            return;
        stream().filter(module -> module.getBind().getKey() == key).forEach(Module::toggle);
    }

    @Override
    public JsonElement toJson() {
        JsonObject object = new JsonObject();
        for (Module module : getModules()) {
            object.add(module.getName(), module.toJson());
        }
        return object;
    }

    @Override
    public void fromJson(JsonElement element) {
        for (Module module : getModules()) {
            module.fromJson(element.getAsJsonObject().get(module.getName()));
        }
    }

    @Override
    public String getFileName() {
        return "modules.json";
    }
}
