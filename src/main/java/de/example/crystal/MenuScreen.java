package de.example.crystal;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    public MenuScreen() {
        super(Text.literal("Crystal Client"));
    }

    @Override
    protected void init() {
        int x = width / 2 - 75;
        int y = height / 2 - 22;

        addDrawableChild(ButtonWidget.builder(label("AutoTotem", CrystalClient.autoTotem), button -> {
            CrystalClient.autoTotem = !CrystalClient.autoTotem;
            button.setMessage(label("AutoTotem", CrystalClient.autoTotem));
        }).dimensions(x, y, 150, 20).build());

        addDrawableChild(ButtonWidget.builder(label("HUD", CrystalClient.hud), button -> {
            CrystalClient.hud = !CrystalClient.hud;
            button.setMessage(label("HUD", CrystalClient.hud));
        }).dimensions(x, y + 24, 150, 20).build());
    }

    private static Text label(String name, boolean on) {
        return Text.literal(name + ": " + (on ? "AN" : "AUS"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
