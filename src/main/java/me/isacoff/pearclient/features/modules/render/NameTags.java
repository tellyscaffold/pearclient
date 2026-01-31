package me.isacoff.pearclient.features.modules.render;

import com.google.common.eventbus.Subscribe;
import me.isacoff.pearclient.event.impl.Render3DEvent;
import me.isacoff.pearclient.features.modules.Module;
import me.isacoff.pearclient.util.render.RenderUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public class NameTags extends Module {

    private final MinecraftClient mc = MinecraftClient.getInstance();

    public NameTags() {
        super("NameTags", "Renders player name and health", Category.RENDER);
    }

    @Subscribe
    public void onRender3D(Render3DEvent event) {
        if (mc.world == null || mc.player == null) return;

        Camera camera = mc.gameRenderer.getCamera();
        MatrixStack matrices = event.getMatrix();
        float tickDelta = event.getDelta();

        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player == mc.player || !player.isAlive()) continue;

            String name = player.getName().getString();
            float health = player.getHealth() + player.getAbsorptionAmount();
            int healthInt = (int) Math.ceil(health);

            Formatting color;
            if (health > 18) color = Formatting.GREEN;
            else if (health > 16) color = Formatting.DARK_GREEN;
            else if (health > 12) color = Formatting.YELLOW;
            else if (health > 8) color = Formatting.GOLD;
            else if (health > 4) color = Formatting.RED;
            else color = Formatting.DARK_RED;

            String text = name + " " + healthInt;
            Text textComponent = Text.literal(text).formatted(color);

            Vec3d interpPos = new Vec3d(
                    player.lastX + (player.getX() - player.lastX) * tickDelta,
                    player.lastY + (player.getY() - player.lastY) * tickDelta,
                    player.lastZ + (player.getZ() - player.lastZ) * tickDelta
            );

            Vec3d camPos = camera.getPos();
            double x = interpPos.x - camPos.x;
            double y = interpPos.y - camPos.y + player.getHeight() + (player.isSneaking() ? 0.4 : 0.43);
            double z = interpPos.z - camPos.z;

            matrices.push();
            matrices.translate(x, y, z);
            matrices.multiply(camera.getRotation());
            matrices.scale(-0.025f, -0.025f, 1.0f);

            TextRenderer tr = mc.textRenderer;
            int width = tr.getWidth(textComponent);
            float bgX1 = -width / 2f - 1;
            float bgY1 = -1;
            float bgX2 = width / 2f + 1;
            float bgY2 = tr.fontHeight + 1;

            RenderUtil.rectFilled(matrices, bgX1, bgY1, bgX2, bgY2, 0x55000000);

            Matrix4f positionMatrix = matrices.peek().getPositionMatrix();
            VertexConsumerProvider.Immediate vcp = mc.getBufferBuilders().getEntityVertexConsumers();

            float textX = -width / 2f;
            int textColor = 0xFFFFFF;

            tr.draw(textComponent, textX + 1, 1, 0x000000, true, positionMatrix, vcp, TextRenderer.TextLayerType.NORMAL, 0, 0xF000F0);

            tr.draw(textComponent, textX, 0, textColor, true, positionMatrix, vcp, TextRenderer.TextLayerType.NORMAL, 0, 0xF000F0);

            vcp.draw();
            matrices.pop();
        }
    }
}