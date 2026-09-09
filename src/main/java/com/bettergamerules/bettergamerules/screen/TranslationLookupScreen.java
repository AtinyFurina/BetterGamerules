package com.bettergamerules.bettergamerules.screen;

import com.bettergamerules.bettergamerules.util.GameruleHelper;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraftforge.fml.ModList;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Screen offering online lookup of a modded gamerule's translation.
 * Opens the system browser to search MC百科 / CurseForge / Minecraft Wiki
 * using the owning mod's display name as the query.
 * Stays open after a search so the player can try another site.
 */
public class TranslationLookupScreen extends Screen {

    private static final Component TITLE = Component.translatable("screen.bettergamerules.lookup_title");

    private final Screen parentScreen;
    private final String ruleId;
    private final String namespace;
    private final String modDisplayName; // resolved once in constructor, may be null

    public TranslationLookupScreen(Screen parentScreen, String ruleId) {
        super(TITLE);
        this.parentScreen = parentScreen;
        this.ruleId = ruleId;
        this.namespace = GameruleHelper.getRuleNamespace(ruleId);
        this.modDisplayName = resolveModDisplayName();
    }

    private String resolveModDisplayName() {
        if (namespace == null) return null;
        return ModList.get().getModContainerById(namespace)
                .map(container -> container.getModInfo().getDisplayName())
                .orElse(null);
    }

    /** Search query: mod display name, else namespace, else the raw rule ID. */
    private String query() {
        if (modDisplayName != null) return modDisplayName;
        return namespace != null ? namespace : ruleId;
    }

    private static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    @Override
    protected void init() {
        String q = enc(query());
        int cx = this.width / 2;
        int bw = 220;
        int y = this.height / 2 - 30;

        // Three search entries — each opens the system browser; screen stays open
        // MC百科: filter=0&mold=1 selects the advanced search — the plain
        // key-only search returns nothing useful
        this.addRenderableWidget(Button.builder(
                Component.translatable("screen.bettergamerules.lookup_mcmod"),
                b -> Util.getPlatform().openUri("https://search.mcmod.cn/s?key=" + q + "&site=&filter=0&mold=1")
        ).pos(cx - bw / 2, y).size(bw, 20).build());
        this.addRenderableWidget(Button.builder(
                Component.translatable("screen.bettergamerules.lookup_curseforge"),
                b -> Util.getPlatform().openUri("https://www.curseforge.com/minecraft/search?query=" + q)
        ).pos(cx - bw / 2, y + 24).size(bw, 20).build());
        this.addRenderableWidget(Button.builder(
                Component.translatable("screen.bettergamerules.lookup_wiki"),
                b -> Util.getPlatform().openUri("https://zh.minecraft.wiki/w/Special:Search?search=" + q)
        ).pos(cx - bw / 2, y + 48).size(bw, 20).build());

        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose())
                .pos(cx - 50, y + 76).size(100, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);

        g.drawCenteredString(font, title, width / 2, 20, GameruleHelper.COLOR_TEXT_WHITE);
        g.drawCenteredString(font, Component.literal(modDisplayName != null ? modDisplayName : ruleId),
                width / 2, 36, 0xAAAAAA);
        g.drawCenteredString(font, Component.literal(ruleId), width / 2, 48, 0x888888);

        super.render(g, mx, my, pt);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    /** Done button and Esc both return to the gamerule screen. */
    @Override
    public void onClose() {
        this.minecraft.setScreen(parentScreen);
    }
}
