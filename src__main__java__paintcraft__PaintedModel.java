package paintcraft;

import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.BlockRenderView;

import java.util.function.Supplier;

/** Обёртка над любой моделью: красит каждую грань в цвет из PaintData. */
public class PaintedModel extends ForwardingBakedModel {
    private final String key;

    public PaintedModel(BakedModel model, String key) {
        this.wrapped = model;
        this.key = key;
    }

    @Override
    public boolean isVanillaAdapter() { return false; }

    @Override
    public void emitBlockQuads(BlockRenderView view, BlockState state, BlockPos pos, Supplier<Random> rnd, RenderContext ctx) {
        int[] c = PaintData.get(key);
        if (c == null) { super.emitBlockQuads(view, state, pos, rnd, ctx); return; }
        ctx.pushTransform(q -> { int col = c[q.lightFace().getId()]; q.color(col, col, col, col); return true; });
        super.emitBlockQuads(view, state, pos, rnd, ctx);
        ctx.popTransform();
    }

    @Override
    public void emitItemQuads(ItemStack stack, Supplier<Random> rnd, RenderContext ctx) {
        int[] c = PaintData.get(key);
        if (c == null) { super.emitItemQuads(stack, rnd, ctx); return; }
        ctx.pushTransform(q -> { int col = c[q.lightFace().getId()]; q.color(col, col, col, col); return true; });
        super.emitItemQuads(stack, rnd, ctx);
        ctx.popTransform();
    }
}
