package cookie;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;

public class CookieHats extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    public static int hat;
    public static boolean cookie, shades;
    public static final String[] HATS = {"None", "Samurai", "Chef", "Crown", "Giant Cookie", "Choc Beanie", "Milk Glass", "Cookie Halo"};

    public CookieHats(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) { super(context); }

    @Override
    public void render(MatrixStack m, OrderedRenderCommandQueue queue, int light, PlayerEntityRenderState state, float a, float b) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!mc.isInSingleplayer() || mc.player == null || state.id != mc.player.getId() || state.invisible) return;
        m.push();
        getContextModel().head.applyTransform(m);
        // x, y, z, width, height, depth (up is negative y, your face is negative z)
        if (hat == 1) {
            box(m, queue, light, Blocks.RED_CONCRETE, -.31f, -.66f, -.31f, .62f, .18f, .62f);
            box(m, queue, light, Blocks.BLACK_CONCRETE, -.42f, -.50f, -.42f, .84f, .05f, .84f);
            box(m, queue, light, Blocks.GOLD_BLOCK, -.24f, -.90f, -.34f, .07f, .30f, .04f);
            box(m, queue, light, Blocks.GOLD_BLOCK, .17f, -.90f, -.34f, .07f, .30f, .04f);
        } else if (hat == 2) {
            box(m, queue, light, Blocks.WHITE_WOOL, -.27f, -.62f, -.27f, .54f, .12f, .54f);
            box(m, queue, light, Blocks.WHITE_WOOL, -.33f, -.92f, -.33f, .66f, .30f, .66f);
        } else if (hat == 3) {
            box(m, queue, light, Blocks.GOLD_BLOCK, -.27f, -.60f, -.27f, .54f, .10f, .54f);
            for (float x : new float[]{-.27f, -.05f, .17f})
                box(m, queue, light, Blocks.GOLD_BLOCK, x, -.74f, -.27f, .10f, .14f, .06f);
        }
        if (hat == 4) {
            box(m, queue, light, Blocks.STRIPPED_OAK_WOOD, -.42f, -.64f, -.42f, .84f, .14f, .84f);
            for (float[] p : new float[][]{{-.30f, -.25f}, {.10f, -.30f}, {.18f, .12f}, {-.22f, .18f}, {-.04f, -.04f}})
                box(m, queue, light, Blocks.BROWN_CONCRETE, p[0], -.67f, p[1], .12f, .04f, .12f);
        } else if (hat == 5) {
            box(m, queue, light, Blocks.BROWN_WOOL, -.30f, -.66f, -.30f, .60f, .20f, .60f);
            box(m, queue, light, Blocks.STRIPPED_OAK_WOOD, -.11f, -.82f, -.11f, .22f, .18f, .22f);
        } else if (hat == 6) {
            box(m, queue, light, Blocks.WHITE_CONCRETE, -.16f, -.90f, -.16f, .32f, .40f, .32f);
            box(m, queue, light, Blocks.RED_CONCRETE, .02f, -1.10f, -.02f, .05f, .22f, .05f);
        } else if (hat == 7) {
            for (int i = 0; i < 8; i++) {
                double angle = i * Math.PI / 4;
                box(m, queue, light, Blocks.STRIPPED_OAK_WOOD, (float) Math.cos(angle) * .30f - .07f, -.82f,
                        (float) Math.sin(angle) * .30f - .07f, .14f, .06f, .14f);
            }
        }
        if (cookie) {
            box(m, queue, light, Blocks.STRIPPED_OAK_WOOD, -.10f, -.14f, -.31f, .20f, .16f, .05f);
            box(m, queue, light, Blocks.BROWN_CONCRETE, -.06f, -.11f, -.32f, .04f, .04f, .01f);
            box(m, queue, light, Blocks.BROWN_CONCRETE, .03f, -.05f, -.32f, .04f, .04f, .01f);
        }
        if (shades) {
            box(m, queue, light, Blocks.BLACK_CONCRETE, -.22f, -.29f, -.29f, .18f, .10f, .03f);
            box(m, queue, light, Blocks.BLACK_CONCRETE, .04f, -.29f, -.29f, .18f, .10f, .03f);
            box(m, queue, light, Blocks.BLACK_CONCRETE, -.04f, -.28f, -.29f, .08f, .03f, .03f);
        }
        m.pop();
    }

    private static void box(MatrixStack m, OrderedRenderCommandQueue queue, int light, Block block,
                            float x, float y, float z, float w, float h, float d) {
        m.push();
        m.translate(x, y, z);
        m.scale(w, h, d);
        queue.submitBlock(m, block.getDefaultState(), light, OverlayTexture.DEFAULT_UV, 0);
        m.pop();
    }
}
