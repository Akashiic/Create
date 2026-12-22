package createdev;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;

import com.akashic.modern.core.registries.BuiltInRegistries;

import codechicken.nei.ItemList;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.GuiCraftingRecipe;
import codechicken.nei.recipe.GuiUsageRecipe;
import codechicken.nei.recipe.ICraftingHandler;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Confere que o NEI mostra as receitas de bancada do Create, e fotografa algumas. */
public class NeiScene {

    private static final String[] MADE = { "shaft", "large_cogwheel", "andesite_alloy", "netherite_backtank",
        "cardboard_sword" };
    private static final String[] USED = { "zinc_ingot", "andesite_alloy" };

    private int ticks = -1;
    private int ready = -1;

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (ticks < 0) {
            if (!(mc.currentScreen instanceof GuiMainMenu)) return;
            ticks = 0;
            mc.gameSettings.pauseOnLostFocus = false;
            mc.gameSettings.renderDistanceChunks = 2;
            mc.launchIntegratedServer(
                "nei" + System.currentTimeMillis(),
                "nei",
                new WorldSettings(1, WorldSettings.GameType.CREATIVE, false, false, WorldType.FLAT));
            return;
        }
        if (mc.theWorld == null || mc.thePlayer == null) return;
        ticks++;
        if (ready < 0) {
            // O NEI monta a lista de itens noutra linha de execução depois que o mundo abre.
            if (ticks > 40 && ItemList.loadFinished || ticks > 800) ready = ticks;
            return;
        }
        try {
            step(mc, ticks - ready);
        } catch (Throwable e) {
            e.printStackTrace(System.out);
            FMLCommonHandler.instance()
                .exitJava(1, false);
        }
    }

    private static void step(Minecraft mc, int tick) {
        mc.guiAchievement.func_146257_b();
        if (tick == 1) count();
        for (int i = 0; i < MADE.length; i++) {
            if (tick == 5 + i * 10 && !GuiCraftingRecipe.openRecipeGui("item", ItemChecks.stack(MADE[i])))
                System.out.println("CREATEDEV nei: sem tela para " + MADE[i]);
            if (tick == 13 + i * 10) shot("nei-faz-" + MADE[i]);
        }
        int next = 5 + MADE.length * 10;
        for (int i = 0; i < USED.length; i++) {
            if (tick == next + i * 10 && !GuiUsageRecipe.openRecipeGui("item", ItemChecks.stack(USED[i])))
                System.out.println("CREATEDEV nei: sem usos para " + USED[i]);
            if (tick == next + 8 + i * 10) shot("nei-usa-" + USED[i]);
        }
        if (tick == next + USED.length * 10) FMLCommonHandler.instance()
            .exitJava(0, false);
    }

    /** Toda receita de bancada vinda dos arquivos precisa aparecer entre as que o NEI acha para o que ela faz. */
    private static void count() {
        Map<String, List<IRecipe>> made = new TreeMap<>();
        int hidden = 0;
        for (Object o : CraftingManager.getInstance()
            .getRecipeList()) {
            if (!o.getClass()
                .getName()
                .startsWith("com.akashic.")) continue;
            ItemStack out = ((IRecipe) o).getRecipeOutput();
            if (out == null || out.getItem() == null) hidden++;
            else made.computeIfAbsent(
                BuiltInRegistries.ITEM.getKey(out.getItem()) + "/" + out.getItemDamage(),
                k -> new ArrayList<>())
                .add((IRecipe) o);
        }
        int recipes = 0, shown = 0;
        TreeSet<String> missing = new TreeSet<>(), empty = new TreeSet<>();
        for (Map.Entry<String, List<IRecipe>> e : made.entrySet()) {
            int found = 0;
            for (ICraftingHandler handler : GuiCraftingRecipe.getCraftingHandlers(
                "item",
                e.getValue()
                    .get(0)
                    .getRecipeOutput())) {
                if (!handler.getClass()
                    .getSimpleName()
                    .startsWith("Shape")) continue;
                found += handler.numRecipes();
                for (int i = 0; i < handler.numRecipes(); i++) {
                    List<PositionedStack> in = handler.getIngredientStacks(i);
                    if (in.isEmpty() || in.stream()
                        .anyMatch(s -> s.items.length == 0)) empty.add(e.getKey());
                }
            }
            int wanted = e.getValue()
                .size();
            recipes += wanted;
            shown += Math.min(found, wanted);
            if (found < wanted) missing.add(e.getKey() + " " + found + "/" + wanted);
        }
        System.out.println("CREATEDEV nei: " + shown + " de " + recipes + " receitas à vista, " + hidden + " sem resultado fixo");
        if (!missing.isEmpty()) System.out.println("CREATEDEV FALHA nei: faltam " + missing);
        if (!empty.isEmpty()) System.out.println("CREATEDEV FALHA nei: ingrediente vazio em " + empty);
    }

    private static void shot(String name) {
        Minecraft mc = Minecraft.getMinecraft();
        ScreenShotHelper
            .saveScreenshot(mc.mcDataDir, name + ".png", mc.displayWidth, mc.displayHeight, mc.getFramebuffer());
    }
}
