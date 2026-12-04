package paintcraft;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class PaintScreen extends Screen {
    private static final String[] FACE_NAMES = {"Низ", "Верх", "Север", "Юг", "Запад", "Восток"};
    private final String key;
    private final boolean faces;
    private final int[] work = new int[6];
    private int face = 0;

    public PaintScreen(String key) {
        super(Text.literal("Рисовалка"));
        this.key = key;
        this.faces = key.startsWith("block:");
        load();
    }

    private void load() {
        int[] ex = PaintData.get(key);
        for (int i = 0; i < 6; i++) work[i] = ex == null ? 0xFFFFFF : ex[i] & 0xFFFFFF;
    }

    @Override
    protected void init() {
        int cx = width / 2;
        int top = Math.max(30, height / 2 - 95);
        if (faces) {
            for (int i = 0; i < 6; i++) {
                int fi = i;
                addDrawableChild(ButtonWidget.builder(Text.literal((i == face ? "> " : "") + FACE_NAMES[i]),
                        b -> { face = fi; clearAndInit(); })
                        .dimensions(cx - 123 + (i % 3) * 83, top + (i / 3) * 22, 80, 20).build());
            }
        }
        int sy = top + (faces ? 54 : 0);
        addDrawableChild(new Channel(cx - 100, sy, "R", 16));
        addDrawableChild(new Channel(cx - 100, sy + 22, "G", 8));
        addDrawableChild(new Channel(cx - 100, sy + 44, "B", 0));
        int by = sy + 90;
        if (faces) {
            addDrawableChild(ButtonWidget.builder(Text.literal("Этот цвет на все стороны"), b -> {
                for (int i = 0; i < 6; i++) work[i] = work[face];
            }).dimensions(cx - 100, by, 200, 20).build());
            by += 22;
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Применить"), b -> apply()).dimensions(cx - 100, by, 65, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Сброс"), b -> reset()).dimensions(cx - 32, by, 65, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), b -> close()).dimensions(cx + 35, by, 65, 20).build());
    }

    private void apply() {
        int[] out = new int[6];
        for (int i = 0; i < 6; i++) out[i] = 0xFF000000 | (faces ? work[i] : work[0]);
        PaintData.set(key, out);
        refresh();
    }

    private void reset() {
        PaintData.remove(key);
        load();
        refresh();
        clearAndInit();
    }

    private void refresh() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if ((key.startsWith("block:") || key.startsWith("fluid:")) && mc.worldRenderer != null && mc.world != null) {
            mc.worldRenderer.reload();
        }
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        renderBackground(ctx);
        int cx = width / 2;
        int top = Math.max(30, height / 2 - 95);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("Рисовалка: ").append(PencilItem.displayName(key)), cx, top - 18, 0xFFFFFF);
        int sy = top + (faces ? 54 : 0);
        ctx.fill(cx - 101, sy + 66, cx + 101, sy + 86, 0xFFFFFFFF);
        ctx.fill(cx - 100, sy + 67, cx + 100, sy + 85, 0xFF000000 | work[face]);
        super.render(ctx, mx, my, delta);
    }

    private class Channel extends SliderWidget {
        private String label;
        private int shift;

        Channel(int x, int y, String label, int shift) {
            super(x, y, 200, 20, Text.empty(), ((work[face] >> shift) & 255) / 255.0);
            this.label = label;
            this.shift = shift;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            if (label == null) return;
            setMessage(Text.literal(label + ": " + (int) Math.round(value * 255)));
        }

        @Override
        protected void applyValue() {
            work[face] = (work[face] & ~(255 << shift)) | ((int) Math.round(value * 255) << shift);
        }
    }
}
