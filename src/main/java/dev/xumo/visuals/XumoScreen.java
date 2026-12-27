
package dev.xumo.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.List;

public final class XumoScreen extends Screen {
    private String tab = "Visuals";
    private final List<Row> rows = new ArrayList<>();

    private record Row(
        String name,
        java.util.function.BooleanSupplier get,
        java.util.function.Consumer<Boolean> set
    ) {}

    public XumoScreen() {
        super(Text.literal("XumoVisuals"));
    }

    @Override
    protected void init() {
        rebuild();
    }

    private void rebuild() {
        clearChildren();
        rows.clear();

        XumoConfig c = XumoConfig.get();

        if (tab.equals("Visuals") || tab.equals("Pulse")) {
            add("Hit particles", () -> c.hitParticles, v -> c.hitParticles = v);
            add("Damage numbers", () -> c.damageNumbers, v -> c.damageNumbers = v);
            add("Hit marker", () -> c.hitMarker, v -> c.hitMarker = v);
            add("Low health warning", () -> c.lowHealthWarning, v -> c.lowHealthWarning = v);
            add("Custom crosshair", () -> c.customCrosshair, v -> c.customCrosshair = v);
            add("Armor HUD", () -> c.armorHud, v -> c.armorHud = v);
            add("Potion HUD", () -> c.potionHud, v -> c.potionHud = v);
            add("Ambient snow", () -> c.snow, v -> c.snow = v);
        }

        if (tab.equals("Cosmetics")) {
            add("Cosmetic preview: None", () -> true, v -> c.selectedCosmetic = "None");
            add("Open resource-pack settings", () -> false, v -> {
                if (client != null) {
                    client.setScreen(
                        new net.minecraft.client.gui.screen.option.OptionsScreen(this, client.options)
                    );
                }
            });
        }

        int y = height / 2 - 75;

        for (Row row : rows) {
            final Row selected = row;

            addDrawableChild(
                net.minecraft.client.gui.widget.ButtonWidget.builder(
                    Text.literal(row.name() + "  " + (row.get().getAsBoolean() ? "ON" : "OFF")),
                    b -> {
                        selected.set().accept(!selected.get().getAsBoolean());
                        XumoConfig.save();
                        rebuild();
                    }
                ).dimensions(width / 2 - 105, y, 210, 20).build()
            );

            y += 25;
        }

        String[] tabs = {"Home", "Visuals", "Pulse", "Cosmetics"};
        int x = width / 2 - 150;

        for (String t : tabs) {
            final String chosen = t;

            addDrawableChild(
                net.minecraft.client.gui.widget.ButtonWidget.builder(
                    Text.literal(t),
                    b -> {
                        tab = chosen;
                        rebuild();
                    }
                ).dimensions(x, height / 2 - 112, 74, 20).build()
            );

            x += 77;
        }

        addDrawableChild(
            net.minecraft.client.gui.widget.ButtonWidget.builder(
                Text.literal("Close"),
                b -> close()
            ).dimensions(width / 2 - 45, height / 2 + 105, 90, 20).build()
        );
    }

    private void add(
        String n,
        java.util.function.BooleanSupplier g,
        java.util.function.Consumer<Boolean> s
    ) {
        rows.add(new Row(n, g, s));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // ИЗМЕНЕНО: обычное затемнение вместо renderBackground()
        ctx.fill(0, 0, width, height, 0x99000000);

        int left = width / 2 - 165;
        int top = height / 2 - 125;

        ctx.fill(left, top, left + 330, top + 270, 0xE8171B28);
        ctx.fill(left, top, left + 330, top + 3, 0xFF8B5CF6);

        ctx.drawTextWithShadow(
            textRenderer, "XUMOVISUALS", left + 14, top + 12, 0xFFFFFFFF
        );

        ctx.drawTextWithShadow(
            textRenderer, tab, left + 14, top + 34, 0xFFB9A5FF
        );

        if (tab.equals("Home")) {
            ctx.drawTextWithShadow(
                textRenderer, "Client-side visual customization",
                left + 18, top + 88, 0xFFE5E7EB
            );

            ctx.drawTextWithShadow(
                textRenderer, "Right Shift  |  Open menu",
                left + 18, top + 108, 0xFF9CA3AF
            );

            ctx.drawTextWithShadow(
                textRenderer, "Visuals are local; server rules still apply.",
                left + 18, top + 140, 0xFF9CA3AF
            );
        }

        if (tab.equals("Cosmetics")) {
            ctx.fill(
                width / 2 + 15, top + 65,
                width / 2 + 145, top + 190,
                0xFF242B3B
            );

            ctx.drawCenteredTextWithShadow(
                textRenderer, "PLAYER PREVIEW",
                width / 2 + 80, top + 78, 0xFFFFFFFF
            );

            ctx.drawCenteredTextWithShadow(
                textRenderer, "3D preview planned",
                width / 2 + 80, top + 125, 0xFFB9A5FF
            );

            ctx.drawTextWithShadow(
                textRenderer, "Select local resource packs in Minecraft settings.",
                left + 12, top + 205, 0xFF9CA3AF
            );
        }

        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void close() {
        XumoConfig.save();
        super.close();
    }
}
