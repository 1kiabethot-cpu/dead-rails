package ua.deadrails;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;

/** Малює потяг зі зменшених блоків; захід (-X) це перед. */
public class TrainRenderer<T extends Entity> extends EntityRenderer<T, EntityRenderState> {
    private final BlockRenderManager blocks;
    private final boolean locomotive;

    public TrainRenderer(EntityRendererFactory.Context context, boolean locomotive) {
        super(context);
        this.blocks = context.getBlockRenderManager();
        this.locomotive = locomotive;
    }

    @Override public EntityRenderState createRenderState() { return new EntityRenderState(); }

    @Override
    public void render(EntityRenderState state, MatrixStack m, VertexConsumerProvider v, int light) {
        box(m, v, light, Blocks.IRON_BLOCK.getDefaultState(), -1.5f, 0.4f, -0.8f, 3f, 0.3f, 1.6f);
        for (float x : new float[] {-1.2f, 0.5f}) {
            box(m, v, light, Blocks.BLACK_CONCRETE.getDefaultState(), x, 0f, -0.9f, 0.7f, 0.6f, 1.8f);
        }
        if (locomotive) {
            box(m, v, light, Blocks.BLAST_FURNACE.getDefaultState(), -1.4f, 0.7f, -0.5f, 1.8f, 1f, 1f);
            box(m, v, light, Blocks.POLISHED_BLACKSTONE.getDefaultState(), -1.1f, 1.7f, -0.2f, 0.4f, 0.8f, 0.4f);
            box(m, v, light, Blocks.DARK_OAK_PLANKS.getDefaultState(), 0.4f, 0.7f, -0.8f, 1.1f, 0.5f, 1.6f);
        } else {
            box(m, v, light, Blocks.SPRUCE_PLANKS.getDefaultState(), -1.4f, 0.7f, -0.7f, 2.8f, 1.1f, 1.4f);
        }
        super.render(state, m, v, light);
    }

    private void box(MatrixStack m, VertexConsumerProvider v, int light, BlockState block,
                     float x, float y, float z, float sx, float sy, float sz) {
        m.push();
        m.translate(x, y, z);
        m.scale(sx, sy, sz);
        blocks.renderBlockAsEntity(block, m, v, light, OverlayTexture.DEFAULT_UV);
        m.pop();
    }
}
