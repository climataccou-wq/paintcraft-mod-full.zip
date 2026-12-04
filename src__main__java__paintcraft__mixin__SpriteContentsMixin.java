package paintcraft.mixin;

import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.SpriteContents;
import net.minecraft.client.texture.SpriteDimensions;
import net.minecraft.resource.metadata.ResourceMetadata;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Делает все текстуры блоков (block/*) белыми, сохраняя прозрачность. */
@Mixin(SpriteContents.class)
public abstract class SpriteContentsMixin {
    @Shadow @Final private NativeImage image;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void paintcraft$whiten(Identifier id, SpriteDimensions dims, NativeImage img, ResourceMetadata meta, CallbackInfo ci) {
        String p = id.getPath();
        if (!p.startsWith("block/") || p.contains("destroy_stage")) return;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int c = image.getColor(x, y); // ABGR
                image.setColor(x, y, (c & 0xFF000000) | 0x00FFFFFF);
            }
        }
    }
}
