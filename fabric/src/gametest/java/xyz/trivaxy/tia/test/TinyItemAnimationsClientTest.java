package xyz.trivaxy.tia.test;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.inventory.Slot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import xyz.trivaxy.tia.Animated;
import xyz.trivaxy.tia.ModConfigs;

/**
 * Picks up and places a stack with real mouse clicks in the survival inventory and checks the slot animations.
 */
public class TinyItemAnimationsClientTest implements FabricClientGameTest {
    private static final Logger LOGGER = LoggerFactory.getLogger("tia-gametest");
    private static final int HOTBAR_0 = 36;
    private static final int HOTBAR_1 = 37;

    @Override
    public void runTest(ClientGameTestContext context) {
        float defaultSpeed = context.computeOnClient(client -> ModConfigs.animationSpeed);
        float defaultScale = context.computeOnClient(client -> ModConfigs.pickupScale);
        check(defaultSpeed == ModConfigs.getDefaultAnimationSpeed() && defaultScale == ModConfigs.getDefaultPickupScale(),
                "the config loaded the default speed and scale (" + defaultSpeed + ", " + defaultScale + ")");

        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getConnection().waitForChunksRender();
            world.getServer().runCommand("gamemode survival @a");
            world.getServer().runCommand("give @a minecraft:diamond 8");
            context.waitFor(client -> !client.player.inventoryMenu.getSlot(HOTBAR_0).getItem().isEmpty());

            // Slow the animation down and make it larger so the screenshots catch it.
            context.runOnClient(client -> {
                ModConfigs.animationSpeed = 0.01f;
                ModConfigs.pickupScale = 2f;
            });
            context.setScreen(() -> new InventoryScreen(Minecraft.getInstance().player));
            context.waitForScreen(InventoryScreen.class);

            clickSlot(context, HOTBAR_0);
            check(context.computeOnClient(client -> !client.player.inventoryMenu.getCarried().isEmpty()), "a left click picks up the diamonds");
            float pickedUp = progress(context, HOTBAR_0);
            check(pickedUp > 0.9f, "picking up starts the animation on the slot (" + pickedUp + ")");
            context.takeScreenshot("tia-pickup");

            clickSlot(context, HOTBAR_1);
            check(context.computeOnClient(client -> client.player.inventoryMenu.getCarried().isEmpty()
                    && client.player.inventoryMenu.getSlot(HOTBAR_1).getItem().getCount() == 8), "a second click places the diamonds in the next slot");
            float placed = progress(context, HOTBAR_1);
            check(placed > 0.9f, "placing starts the animation on the target slot (" + placed + ")");
            context.takeScreenshot("tia-place");

            context.waitTicks(10);
            float later = progress(context, HOTBAR_1);
            check(later < placed && later > 0f, "the animation runs down while the slot is drawn (" + placed + " -> " + later + ")");

            // At the default speed the animation finishes within a second.
            context.runOnClient(client -> {
                ModConfigs.animationSpeed = defaultSpeed;
                ModConfigs.pickupScale = defaultScale;
            });
            context.waitTicks(20);
            float done = progress(context, HOTBAR_1);
            check(done == 0f, "at the default speed the animation has finished (" + done + ")");
            context.takeScreenshot("tia-settled");
            context.setScreen(() -> null);
        }
    }

    private static void clickSlot(ClientGameTestContext context, int index) {
        double[] pos = context.computeOnClient(client -> {
            InventoryScreen screen = (InventoryScreen) client.gui.screen();
            Slot slot = client.player.inventoryMenu.getSlot(index);
            // The survival inventory is 176x166 and centered while the recipe book is closed.
            int leftPos = (screen.width - 176) / 2;
            int topPos = (screen.height - 166) / 2;
            double scale = client.getWindow().getGuiScale();
            return new double[]{(leftPos + slot.x + 8) * scale, (topPos + slot.y + 8) * scale};
        });
        context.getInput().setCursorPos(pos[0], pos[1]);
        context.waitTick();
        context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
        context.waitTicks(2);
    }

    private static float progress(ClientGameTestContext context, int index) {
        return context.computeOnClient(client -> ((Animated) client.player.inventoryMenu.getSlot(index)).getAnimationProgress());
    }

    private static void check(boolean condition, String what) {
        if (!condition) {
            throw new AssertionError("Check failed: " + what);
        }
        LOGGER.info("ok: {}", what);
    }
}
