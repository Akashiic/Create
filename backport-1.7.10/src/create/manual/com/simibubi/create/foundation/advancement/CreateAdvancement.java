package com.simibubi.create.foundation.advancement;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

import com.akashic.modern.advancements.AdvancementPage;
import com.akashic.modern.advancements.ModernAdvancement;
import com.akashic.modern.advancements.ModernAdvancement.Display;
import com.akashic.modern.advancements.TreeLayout;
import com.akashic.modern.tags.TagKey;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.level.ItemLike;
import com.simibubi.create.Create;
import com.tterrag.registrate.util.entry.ItemProviderEntry;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.AchievementPage;

/**
 * Escrita à mão porque o 1.7.10 não tem os progressos do jogo moderno: aqui cada um vira uma conquista. A declaração em
 * {@link AllAdvancements} é a original; os gatilhos (AllTriggers e as classes dele) não são necessários.
 */
public class CreateAdvancement {

	static final ResourceLocation BACKGROUND = Create.asResource("textures/gui/advancements.png");
	static final String LANG = "advancement." + Create.ID + ".";

	private CreateAdvancement parent;
	private final Builder createBuilder = new Builder();
	private final String id;
	/** Existe depois de {@link #registerAll}, que precisa de todos os progressos para montar a árvore. */
	private ModernAdvancement achievement;

	public CreateAdvancement(String id, UnaryOperator<Builder> b) {
		this.id = id;
		b.apply(createBuilder);
		AllAdvancements.ENTRIES.add(this);
	}

	static void registerAll(List<CreateAdvancement> entries) {
		Map<CreateAdvancement, TreeLayout.Position> layout = TreeLayout.of(inTreeOrder(entries), entry -> entry.parent);
		List<ModernAdvancement> page = new ArrayList<>();
		for (CreateAdvancement entry : entries) {
			TreeLayout.Position at = layout.get(entry);
			Builder builder = entry.createBuilder;
			entry.achievement = new ModernAdvancement(Create.asResource(entry.id), LANG + entry.id, at.column(), at.row(),
				builder.icon, entry.parent == null ? null : entry.parent.achievement, builder.type.display, builder.items);
			entry.achievement.registerStat();
			page.add(entry.achievement);
		}
		AchievementPage.registerAchievementPage(new AdvancementPage(Create.NAME, BACKGROUND, page));
	}

	/**
	 * A ordem em que o jogo moderno monta a árvore, que decide qual ramo fica em cima. Ela sai de uma tabela de espalhamento
	 * com todos os progressos do jogo e do Create (entre 1.537 e 3.072, então 4.096 posições), e os zeros no fim de alguns
	 * nomes existem para acertar a posição nela.
	 */
	private static List<CreateAdvancement> inTreeOrder(List<CreateAdvancement> entries) {
		Map<ResourceLocation, CreateAdvancement> table = new HashMap<>(4096, 1);
		for (CreateAdvancement entry : entries)
			table.put(Create.asResource(entry.id), entry);
		List<CreateAdvancement> waiting = new ArrayList<>(table.values());
		Set<CreateAdvancement> placed = new LinkedHashSet<>();
		while (waiting.removeIf(entry -> (entry.parent == null || placed.contains(entry.parent)) && placed.add(entry)))
			;
		return List.copyOf(placed);
	}

	public boolean isAlreadyAwardedTo(EntityPlayer player) {
		if (!(player instanceof EntityPlayerMP sp) || achievement == null)
			return true;
		return achievement.isAwardedTo(sp);
	}

	public void awardTo(EntityPlayer player) {
		if (!(player instanceof EntityPlayerMP sp))
			return;
		if (!createBuilder.items.isEmpty())
			throw new UnsupportedOperationException(
				"Advancement " + id + " uses external Triggers, it cannot be awarded directly");
		if (achievement != null)
			achievement.award(sp);
	}

	enum TaskType {

		SILENT(false, false, false, false),
		NORMAL(false, true, false, false),
		NOISY(false, true, true, false),
		EXPERT(true, true, true, false),
		SECRET(true, true, true, true),

		;

		private final Display display;

		TaskType(boolean goal, boolean toast, boolean announce, boolean hide) {
			display = new Display(goal, toast, announce, hide);
		}
	}

	class Builder {

		private TaskType type = TaskType.NORMAL;
		private ItemStack icon;
		private final List<Predicate<ItemStack>> items = new ArrayList<>();

		Builder special(TaskType type) {
			this.type = type;
			return this;
		}

		Builder after(CreateAdvancement other) {
			CreateAdvancement.this.parent = other;
			return this;
		}

		Builder icon(ItemProviderEntry<?, ?> item) {
			return icon(item.asStack());
		}

		Builder icon(ItemLike item) {
			return icon(ItemStacks.of(item));
		}

		Builder icon(ItemStack stack) {
			icon = stack;
			return this;
		}

		/** O texto vem do arquivo de idioma do jar oficial. */
		Builder title(String title) {
			return this;
		}

		Builder description(String description) {
			return this;
		}

		Builder whenIconCollected() {
			ItemStack wanted = icon;
			items.add(stack -> ItemStacks.isSameItem(stack, wanted));
			return this;
		}

		Builder whenItemCollected(ItemProviderEntry<?, ?> item) {
			ItemStack wanted = item.asStack();
			items.add(stack -> ItemStacks.isSameItem(stack, wanted));
			return this;
		}

		Builder whenItemCollected(TagKey<Item> tag) {
			items.add(stack -> stack.is(tag));
			return this;
		}

		Builder awardedForFree() {
			items.add(stack -> true);
			return this;
		}

	}

}
