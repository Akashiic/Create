package net.createmod.catnip.lang;

import java.text.BreakIterator;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import com.google.common.base.Strings;

import net.createmod.catnip.data.Couple;
import net.createmod.catnip.platform.CatnipClientServices;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.chat.MutableComponent;
import com.akashic.modern.network.chat.Style;

public final class FontHelper {

	public static final int MAX_WIDTH_PER_LINE = 200;

	private FontHelper() {
	}

	public static Style styleFromColor(EnumChatFormatting color) {
		return Style.EMPTY.applyFormat(color);
	}

	public static Style styleFromColor(int hex) {
		return Style.EMPTY.withColor(hex);
	}

	public static List<Component> cutStringTextComponent(String s, Palette palette) {
		return cutTextComponent(Component.literal(s), palette);
	}

	public static List<Component> cutTextComponent(Component c, Palette palette) {
		return cutTextComponent(c, palette.primary(), palette.highlight());
	}

	public static List<Component> cutStringTextComponent(String s, Style primaryStyle,
														 Style highlightStyle) {
		return cutTextComponent(Component.literal(s), primaryStyle, highlightStyle);
	}

	public static List<Component> cutTextComponent(Component c, Style primaryStyle,
												   Style highlightStyle) {
		return cutTextComponent(c, primaryStyle, highlightStyle, 0);
	}

	public static List<Component> cutStringTextComponent(String c, Style primaryStyle,
														 Style highlightStyle, int indent) {
		return cutTextComponent(Component.literal(c), primaryStyle, highlightStyle, indent);
	}

	public static List<Component> cutTextComponent(Component c, Style primaryStyle,
												   Style highlightStyle, int indent) {
		String s = c.getString();

		// Split words
		List<String> words = new LinkedList<>();
		BreakIterator iterator = BreakIterator.getLineInstance(CatnipClientServices.CLIENT_HOOKS.getCurrentLocale());
		iterator.setText(s);
		int start = iterator.first();
		for (int end = iterator.next(); end != BreakIterator.DONE; start = end, end = iterator.next()) {
			String word = s.substring(start, end);
			words.add(word);
		}

		// Apply hard wrap
		FontRenderer font = Minecraft.getMinecraft().fontRenderer;
		List<String> lines = new LinkedList<>();
		StringBuilder currentLine = new StringBuilder();
		int width = 0;
		for (String word : words) {
			int newWidth = font.width(word.replaceAll("_", ""));
			if (width + newWidth > MAX_WIDTH_PER_LINE) {
				if (width > 0) {
					String line = currentLine.toString();
					lines.add(line);
					currentLine = new StringBuilder();
					width = 0;
				} else {
					lines.add(word);
					continue;
				}
			}
			currentLine.append(word);
			width += newWidth;
		}
		if (width > 0) {
			lines.add(currentLine.toString());
		}

		// Format
		MutableComponent lineStart = Component.literal(Strings.repeat(" ", indent));
		lineStart.withStyle(primaryStyle);
		List<Component> formattedLines = new ArrayList<>(lines.size());
		Couple<Style> styles = Couple.create(highlightStyle, primaryStyle);

		boolean currentlyHighlighted = false;
		for (String string : lines) {
			MutableComponent currentComponent = lineStart.plainCopy();
			String[] split = string.split("_");
			for (String part : split) {
				currentComponent.append(Component.literal(part).withStyle(styles.get(currentlyHighlighted)));
				currentlyHighlighted = !currentlyHighlighted;
			}

			formattedLines.add(currentComponent);
			currentlyHighlighted = !currentlyHighlighted;
		}

		return formattedLines;
	}

	public record Palette(Style primary, Style highlight) {
		public static final Palette STANDARD_CREATE = new Palette(styleFromColor(0xC9974C), styleFromColor(0xF1DD79));

		public static final Palette BLUE = ofColors(EnumChatFormatting.BLUE, EnumChatFormatting.AQUA);
		public static final Palette GREEN = ofColors(EnumChatFormatting.DARK_GREEN, EnumChatFormatting.GREEN);
		public static final Palette YELLOW = ofColors(EnumChatFormatting.GOLD, EnumChatFormatting.YELLOW);
		public static final Palette RED = ofColors(EnumChatFormatting.DARK_RED, EnumChatFormatting.RED);
		public static final Palette PURPLE = ofColors(EnumChatFormatting.DARK_PURPLE, EnumChatFormatting.LIGHT_PURPLE);
		public static final Palette GRAY = ofColors(EnumChatFormatting.DARK_GRAY, EnumChatFormatting.GRAY);

		public static final Palette ALL_GRAY = ofColors(EnumChatFormatting.GRAY, EnumChatFormatting.GRAY);
		public static final Palette GRAY_AND_BLUE = ofColors(EnumChatFormatting.GRAY, EnumChatFormatting.BLUE);
		public static final Palette GRAY_AND_WHITE = ofColors(EnumChatFormatting.GRAY, EnumChatFormatting.WHITE);
		public static final Palette GRAY_AND_GOLD = ofColors(EnumChatFormatting.GRAY, EnumChatFormatting.GOLD);
		public static final Palette GRAY_AND_RED = ofColors(EnumChatFormatting.GRAY, EnumChatFormatting.RED);

		public static Palette ofColors(EnumChatFormatting primary, EnumChatFormatting highlight) {
			return new Palette(styleFromColor(primary), styleFromColor(highlight));
		}
	}

}
