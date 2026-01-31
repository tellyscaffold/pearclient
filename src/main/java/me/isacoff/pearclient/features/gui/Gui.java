package me.isacoff.pearclient.features.gui;

import me.isacoff.pearclient.Pear;
import me.isacoff.pearclient.features.Feature;
import me.isacoff.pearclient.features.gui.items.Item;
import me.isacoff.pearclient.features.gui.items.buttons.ModuleButton;
import me.isacoff.pearclient.features.modules.Module;
import me.isacoff.pearclient.features.modules.other.Interface;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;

import static me.isacoff.pearclient.util.traits.Util.mc;

public class Gui extends Screen {

    private static Gui INSTANCE;
    private static Color colorClipboard = null;

    static {
        INSTANCE = new Gui();
    }

    private final ArrayList<Component> components = new ArrayList<>();

    public Gui() {
        super(Text.literal("Gaysense"));
        setInstance();
        load();
    }

    public static Gui getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new Gui();
        }
        return INSTANCE;
    }

    public static Gui getClickGui() {
        return Gui.getInstance();
    }

    private void setInstance() {
        INSTANCE = this;
    }

    private void load() {
        int x = -84;
        for (Module.Category category : Pear.moduleManager.getCategories()) {
            if (category == Module.Category.HUD) continue;

            Component panel = new Component(category.getName(), x += 122, 4, true);

            Pear.moduleManager.stream()
                    .filter(m -> m.getCategory() == category && !m.hidden)
                    .map(ModuleButton::new)
                    .forEach(panel::addButton);

            this.components.add(panel);
        }

        this.components.forEach(c -> c.getItems().sort(Comparator.comparing(Feature::getName)));
    }


    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        Item.context = context;

        Color c = Interface.getInstance().bgColor.getValue();
        context.fill(0, 0, context.getScaledWindowWidth(), context.getScaledWindowHeight(), c.getRGB());

        this.components.forEach(component -> component.drawScreen(context, mouseX, mouseY, delta));

        Module hovered = getHoveredModule(mouseX, mouseY);
        if (hovered != null) {
            drawDescription(context, hovered, mouseX, mouseY);
        }
    }


    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        this.components.forEach(component -> component.mouseClicked((int) click.x(), (int) click.y(), click.button()));
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseReleased(Click click) {
        this.components.forEach(component -> component.mouseReleased((int) click.x(), (int) click.y(), click.button()));
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (verticalAmount < 0) {
            this.components.forEach(component -> component.setY(component.getY() - 10));
        } else if (verticalAmount > 0) {
            this.components.forEach(component -> component.setY(component.getY() + 10));
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int key = input.getKeycode();
        int move = 10;

        if (key == GLFW.GLFW_KEY_UP) {
            components.forEach(c -> c.setY(c.getY() - move));
            return true;
        }
        if (key == GLFW.GLFW_KEY_DOWN) {
            components.forEach(c -> c.setY(c.getY() + move));
            return true;
        }
        if (key == GLFW.GLFW_KEY_LEFT) {
            components.forEach(c -> c.setX(c.getX() - move));
            return true;
        }
        if (key == GLFW.GLFW_KEY_RIGHT) {
            components.forEach(c -> c.setX(c.getX() + move));
            return true;
        }

        this.components.forEach(component -> component.onKeyPressed(key));
        return super.keyPressed(input);
    }

    @Override
    public boolean charTyped(CharInput input) {
        this.components.forEach(component -> component.onKeyTyped(input.asString(), input.modifiers()));
        return super.charTyped(input);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
    }

    private Module getHoveredModule(int mouseX, int mouseY) {
        for (Component component : components) {
            for (Item item : component.getItems()) {
                if (item instanceof ModuleButton button) {
                    if (button.isHovering(mouseX, mouseY)) {
                        return button.getModule();
                    }
                }
            }
        }
        return null;
    }

    private void drawDescription(DrawContext context, Module module, int mouseX, int mouseY) {
        String desc = module.getDescription();
        if (desc == null || desc.isEmpty()) return;
        Color uiColor = me.isacoff.pearclient.features.modules.other.Interface
                .getInstance().color.getValue();
        int argb = (uiColor.getAlpha() << 24)
                | (uiColor.getRed() << 16)
                | (uiColor.getGreen() << 8)
                | uiColor.getBlue();
        int width = mc.textRenderer.getWidth(desc) + 6;
        int height = 12;
        int x = mouseX + 10;int y = mouseY + 10;
        context.fill(x, y, x + width, y + height, 0xAA000000);context.fill(x - 1, y - 1, x + width + 1, y, argb);context.fill(x - 1, y + height, x + width + 1, y + height + 1, argb);context.fill(x - 1, y, x, y + height, argb);context.fill(x + width, y, x + width + 1, y + height, argb);
        context.drawText(
                mc.textRenderer, desc, x + 3, y + 2, argb, true
        );
    }




    public final ArrayList<Component> getComponents() {
        return this.components;
    }

    public int getTextOffset() {
        return -6;
    }

    public static Color getColorClipboard() {
        return colorClipboard;
    }

    public static void setColorClipboard(Color color) {
        colorClipboard = color;
    }
}
