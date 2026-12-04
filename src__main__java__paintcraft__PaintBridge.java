package paintcraft;

import java.util.function.Consumer;

/** Мост common -> client: клиент подставляет сюда открытие экрана рисовалки. */
public final class PaintBridge {
    public static Consumer<String> opener = key -> {};
    private PaintBridge() {}
}
