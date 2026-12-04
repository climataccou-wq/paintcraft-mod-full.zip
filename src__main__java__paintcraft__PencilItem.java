package paintcraft;

import net.minecraft.block.Block;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

/** Цель карандаша хранится в NBT: "block:ns:id", "item:ns:id", "mob:ns:id", "fluid:minecraft:water". */
public class PencilItem extends Item {
    public PencilItem(Settings settings) { super(settings); }

    public static ItemStack create(String key) {
        ItemStack s = new ItemStack(PaintCraft.PENCIL);
        s.getOrCreateNbt().putString("Target", key);
        return s;
    }

    public static String target(ItemStack s) {
        NbtCompound n = s.getNbt();
        return n == null ? "" : n.getString("Target");
    }

    public static Text displayName(String key) {
        int i = key.indexOf(':');
        if (i < 0) return Text.literal("?");
        String kind = key.substring(0, i);
        Identifier id = Identifier.tryParse(key.substring(i + 1));
        if (id == null) return Text.literal("?");
        switch (kind) {
            case "block": return Registries.BLOCK.get(id).getName();
            case "item":  return Registries.ITEM.get(id).getName();
            case "mob":   return Registries.ENTITY_TYPE.get(id).getName();
            case "fluid": return Text.literal("Вода");
            default:      return Text.literal("?");
        }
    }

    @Override
    public Text getName(ItemStack stack) {
        String t = target(stack);
        if (t.isEmpty()) return super.getName(stack);
        return Text.literal("Карандаш (").append(displayName(t)).append(")");
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext ctx) {
        String t = target(ctx.getStack());
        if (t.startsWith("block:")) {
            Block b = ctx.getWorld().getBlockState(ctx.getBlockPos()).getBlock();
            if (t.equals("block:" + Registries.BLOCK.getId(b))) {
                if (ctx.getWorld().isClient) PaintBridge.opener.accept(t);
                return ActionResult.success(ctx.getWorld().isClient);
            }
        }
        return ActionResult.PASS;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        String t = target(stack);
        if (t.startsWith("item:")) {
            if (world.isClient) PaintBridge.opener.accept(t);
            return TypedActionResult.success(stack, world.isClient);
        }
        if (t.startsWith("fluid:")) {
            BlockHitResult hit = raycast(world, user, RaycastContext.FluidHandling.SOURCE_ONLY);
            if (hit.getType() == HitResult.Type.BLOCK && world.getFluidState(hit.getBlockPos()).isIn(FluidTags.WATER)) {
                if (world.isClient) PaintBridge.opener.accept(t);
                return TypedActionResult.success(stack, world.isClient);
            }
        }
        return TypedActionResult.pass(stack);
    }

    @Override
    public ActionResult useOnEntity(ItemStack stack, PlayerEntity user, LivingEntity entity, Hand hand) {
        String t = target(stack);
        if (t.equals("mob:" + Registries.ENTITY_TYPE.getId(entity.getType()))) {
            if (user.getWorld().isClient) PaintBridge.opener.accept(t);
            return ActionResult.success(user.getWorld().isClient);
        }
        return ActionResult.PASS;
    }
}
