package paintcraft;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypeFilter;

import java.util.List;

public class PaintCraft implements ModInitializer {
    public static final String MOD_ID = "paintcraft";
    public static final Item PENCIL = Registry.register(Registries.ITEM, new Identifier(MOD_ID, "pencil"),
            new PencilItem(new FabricItemSettings().maxCount(1)));

    @Override
    public void onInitialize() {
        // Стак блоков в инвентаре -> карандаш этого блока; прыжок в воду -> карандаш воды
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 10 != 0) return;
            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                PlayerInventory inv = p.getInventory();
                for (int i = 0; i < inv.main.size(); i++) {
                    ItemStack s = inv.main.get(i);
                    if (s.isEmpty() || s.isOf(PENCIL)) continue;
                    if (s.getItem() instanceof BlockItem bi && s.getMaxCount() > 1 && s.getCount() >= s.getMaxCount()) {
                        String key = "block:" + Registries.BLOCK.getId(bi.getBlock());
                        inv.setStack(i, ItemStack.EMPTY);
                        if (!hasPencil(inv, key)) inv.offerOrDrop(PencilItem.create(key));
                    }
                }
                if (p.isTouchingWater() && p.addCommandTag("pc_water")) {
                    inv.offerOrDrop(PencilItem.create("fluid:minecraft:water"));
                }
            }
        });

        // Предметы, брошенные в воду ровно в количестве стака -> карандаш предмета
        ServerTickEvents.END_WORLD_TICK.register(world -> {
            if (world.getTime() % 10 != 0) return;
            List<ItemEntity> list = world.getEntitiesByType(TypeFilter.instanceOf(ItemEntity.class), e -> e.isTouchingWater());
            for (ItemEntity e : list) {
                ItemStack s = e.getStack();
                if (s.isOf(PENCIL) || s.getCount() < s.getMaxCount()) continue;
                Item it = s.getItem();
                if (it instanceof BlockItem && s.getMaxCount() > 1) continue; // блоки идут через инвентарь
                String key = it instanceof BlockItem bi2
                        ? "block:" + Registries.BLOCK.getId(bi2.getBlock())
                        : "item:" + Registries.ITEM.getId(it);
                e.discard();
                world.spawnEntity(new ItemEntity(world, e.getX(), e.getY(), e.getZ(), PencilItem.create(key)));
            }
        });

        // Убил моба -> карандаш этого моба (один раз на тип)
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (source.getAttacker() instanceof ServerPlayerEntity p && !(entity instanceof PlayerEntity)) {
                String key = "mob:" + Registries.ENTITY_TYPE.getId(entity.getType());
                if (p.addCommandTag("pc_" + key.replace(':', '_'))) {
                    p.getInventory().offerOrDrop(PencilItem.create(key));
                }
            }
        });
    }

    private static boolean hasPencil(PlayerInventory inv, String key) {
        for (int i = 0; i < inv.size(); i++) {
            ItemStack s = inv.getStack(i);
            if (s.isOf(PENCIL) && PencilItem.target(s).equals(key)) return true;
        }
        return false;
    }
}
