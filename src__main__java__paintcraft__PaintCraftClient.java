package paintcraft;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

public class PaintCraftClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        PaintData.load();
        PaintBridge.opener = key -> MinecraftClient.getInstance().setScreen(new PaintScreen(key));
        ModelLoadingPlugin.register(ctx -> ctx.modifyModelAfterBake().register((model, context) -> wrap(model, context.id())));
    }

    private static BakedModel wrap(BakedModel model, Identifier fullId) {
        if (!(fullId instanceof ModelIdentifier id)) return model;
        Identifier rid = new Identifier(id.getNamespace(), id.getPath());
        String key;
        if ("inventory".equals(id.getVariant())) {
            Item it = Registries.ITEM.get(rid);
            if (it == Items.AIR) return model;
            key = it instanceof BlockItem bi ? "block:" + Registries.BLOCK.getId(bi.getBlock()) : "item:" + rid;
        } else {
            if (!Registries.BLOCK.containsId(rid)) return model;
            key = "block:" + rid;
        }
        return new PaintedModel(model, key);
    }
}
