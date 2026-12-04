package paintcraft.mixin;

import net.minecraft.client.color.world.BiomeColors;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockRenderView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import paintcraft.PaintData;

@Mixin(BiomeColors.class)
public class BiomeColorsMixin {
    @Inject(method = "getWaterColor", at = @At("HEAD"), cancellable = true)
    private static void paintcraft$water(BlockRenderView world, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        int[] c = PaintData.get("fluid:minecraft:water");
        if (c != null) cir.setReturnValue(c[0] & 0xFFFFFF);
    }
}
