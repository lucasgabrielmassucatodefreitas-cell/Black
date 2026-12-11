package com.yflackk.ghoulmod.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.StringTextComponent;

/** Tela de seleção de classe, inspirada em telas de escolha de classe de RPG. */
public class GhoulCharacterScreen extends Screen {
    public GhoulCharacterScreen() { super(new StringTextComponent("Criação de personagem - Ghoul Mod")); }

    @Override
    protected void init() {
        int center = this.width / 2;
        int top = this.height / 2 - 65;
        addButton(new Button(center - 105, top, 210, 20, new StringTextComponent("Aleatório"), b -> choose("aleatorio")));
        addButton(new Button(center - 105, top + 25, 100, 20, new StringTextComponent("Ukaku"), b -> choose("ukaku")));
        addButton(new Button(center + 5, top + 25, 100, 20, new StringTextComponent("Koukaku"), b -> choose("koukaku")));
        addButton(new Button(center - 105, top + 50, 100, 20, new StringTextComponent("Rinkaku"), b -> choose("rinkaku")));
        addButton(new Button(center + 5, top + 50, 100, 20, new StringTextComponent("Bikaku"), b -> choose("bikaku")));
        addButton(new Button(center - 105, top + 78, 210, 20, new StringTextComponent("Fechar"), b -> onClose()));
    }

    private void choose(String type) {
        if (Minecraft.getInstance().player != null) Minecraft.getInstance().player.chat("/ghoul escolher " + type);
        onClose();
    }

    @Override
    public void render(MatrixStack matrix, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(matrix);
        drawCenteredString(matrix, this.font, "SELEÇÃO DE CLASSE", this.width / 2, this.height / 2 - 92, 0xFFFFFF);
        drawCenteredString(matrix, this.font, "O mundo determinou sua raça. Escolha seu Kagune:", this.width / 2, this.height / 2 - 78, 0xBBBBBB);
        super.render(matrix, mouseX, mouseY, partialTicks);
    }

    @Override public boolean isPauseScreen() { return false; }
}
