package paintcraft.mixin;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.registry.Registries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import paintcraft.PaintData;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @Unique private LivingEntity paintcraft$current;

    @Inject(method = "render(Lnet/minecraft/entity/LivingEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At("HEAD"))
    private void paintcraft$capture(LivingEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider p, int light, CallbackInfo ci) {
        paintcraft$current = e;
    }

    @ModifyArgs(method = "render(Lnet/minecraft/entity/LivingEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/render/entity/model/EntityModel;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;IIFFFF)V"))
    private void paintcraft$tint(Args args) {
        if (paintcraft$current == null || !PaintData.hasMobs()) return;
        int[] c = PaintData.get("mob:" + Registries.ENTITY_TYPE.getId(paintcraft$current.getType()));
        if (c == null) return;
        args.set(4, (float) args.get(4) * ((c[0] >> 16) & 255) / 255f);
        args.set(5, (float) args.get(5) * ((c[0] >> 8) & 255) / 255f);
        args.set(6, (float) args.get(6) * (c[0] & 255) / 255f);
    }
}
