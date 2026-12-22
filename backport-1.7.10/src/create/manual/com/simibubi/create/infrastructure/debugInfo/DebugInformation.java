package com.simibubi.create.infrastructure.debugInfo;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.annotation.Nullable;

import com.google.common.collect.ImmutableMap;
import com.akashic.modern.blaze3d.platform.GlUtil;
import com.simibubi.create.Create;
import com.simibubi.create.CreateBuildInfo;
import com.simibubi.create.infrastructure.debugInfo.element.DebugInfoSection;
import com.simibubi.create.infrastructure.debugInfo.element.InfoElement;
import com.simibubi.create.infrastructure.debugInfo.element.InfoEntry;

import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.client.Minecraft;

import com.akashic.modern.neoforged.fml.ModList;
import com.akashic.modern.neoforged.neoforgespi.language.IModInfo;

/**
 * Escrito à mão porque o 1.7.10 não tem o relatório do sistema de onde o original tira os dados.
 *
 * Allows for providing easily accessible debugging information.
 * This info can be retrieved with the "/create debuginfo" command.
 * This command copies all information to the clipboard, formatted for a GitHub issue.
 * Addons are welcome to add their own sections. Registration must occur synchronously.
 */
public class DebugInformation {
	private static final List<DebugInfoSection> client = new ArrayList<>();
	private static final List<DebugInfoSection> server = new ArrayList<>();

	private static final ImmutableMap<String, String> mcSystemInfo = collectSystemInfo();

	public static void registerClientInfo(DebugInfoSection section) {
		client.add(section);
	}

	public static void registerServerInfo(DebugInfoSection section) {
		server.add(section);
	}

	public static void registerBothInfo(DebugInfoSection section) {
		registerClientInfo(section);
		registerServerInfo(section);
	}

	public static List<DebugInfoSection> getClientInfo() {
		return client;
	}

	public static List<DebugInfoSection> getServerInfo() {
		return server;
	}

	static {
		DebugInfoSection.builder(Create.NAME)
			.put("Mod Version", CreateBuildInfo.VERSION)
			.put("Mod Git Commit", CreateBuildInfo.GIT_COMMIT)
			.put("Forge Version", getVersionOfMod("Forge"))
			.put("Minecraft Version", "1.7.10")
			.buildTo(DebugInformation::registerBothInfo);

		CatnipServices.PLATFORM.executeOnClientOnly(() -> () -> {
			DebugInfoSection.builder("Graphics")
				.put("OpenGL Renderer", GlUtil::getRenderer)
				.put("OpenGL Version", GlUtil::getOpenGLVersion)
				.put("Graphics Mode", () -> Minecraft.getMinecraft().gameSettings.graphicsMode().get().name().toLowerCase(Locale.ROOT))
				.buildTo(DebugInformation::registerClientInfo);
		});

		DebugInfoSection.builder("System Information")
			.put("Operating System", getMcSystemInfo("Operating System"))
			.put("Java Version", getMcSystemInfo("Java Version"))
			.put("JVM Flags", getMcSystemInfo("JVM Flags"))
			.put("Memory", DebugInformation::getMemory)
			.put("Total Memory", getTotalRam())
			.put("CPU", getCpuInfo())
			.buildTo(DebugInformation::registerBothInfo);

		DebugInfoSection.builder("Other Mods")
			.putAll(listAllOtherMods())
			.buildTo(DebugInformation::registerBothInfo);
	}

	public static String getVersionOfMod(String id) {
		return ModList.get().getModContainerById(id)
			.map(mod -> mod.getModInfo().getVersion().toString())
			.orElse("None");
	}

	public static Collection<InfoElement> listAllOtherMods() {
		List<InfoElement> mods = new ArrayList<>();
		ModList.get().forEachModContainer((id, mod) -> {
			if (!id.equals(Create.ID) &&
				!id.equals("Forge") &&
				!id.equals("minecraft")) {
				IModInfo info = mod.getModInfo();
				String name = info.getDisplayName();
				String version = info.getVersion().toString();
				mods.add(new InfoEntry(name, version));
			}
		});
		return mods;
	}

	private static String getMemory() {
		Runtime runtime = Runtime.getRuntime();
		return String.format("%s bytes (%s MiB) / %s bytes (%s MiB) up to %s bytes (%s MiB)", runtime.freeMemory(), runtime.freeMemory() / 1048576L,
			runtime.totalMemory(), runtime.totalMemory() / 1048576L, runtime.maxMemory(), runtime.maxMemory() / 1048576L);
	}

	public static String getTotalRam() {
		Runtime runtime = Runtime.getRuntime();
		long availableMemory = runtime.freeMemory();
		long totalMemory = runtime.totalMemory();
		long usedMemory = totalMemory - availableMemory;
		return String.format("%s bytes (%s MiB) / %s bytes (%s MiB)", usedMemory, usedMemory / 1048576L, totalMemory, totalMemory / 1048576L);
	}

	public static String getCpuInfo() {
		return String.format("%s; %s threads", tryTrim(getMcSystemInfo("Processor Name")), getMcSystemInfo("Number of logical CPUs"));
	}

	/** O 1.7.10 não junta os dados do computador, então o que o Java não sabe responder fica de fora. */
	private static ImmutableMap<String, String> collectSystemInfo() {
		Runtime runtime = Runtime.getRuntime();
		Map<String, String> info = new HashMap<>();
		info.put("Operating System", System.getProperty("os.name") + " (" + System.getProperty("os.arch") + ") version " + System.getProperty("os.version"));
		info.put("Java Version", System.getProperty("java.version") + ", " + System.getProperty("java.vendor"));
		List<String> flags = ManagementFactory.getRuntimeMXBean().getInputArguments().stream()
			.filter(flag -> flag.startsWith("-X"))
			.toList();
		info.put("JVM Flags", flags.size() + " total; " + String.join(" ", flags));
		info.put("Processor Name", processorName());
		info.put("Number of logical CPUs", String.valueOf(runtime.availableProcessors()));
		return ImmutableMap.copyOf(info);
	}

	private static String processorName() {
		String windows = System.getenv("PROCESSOR_IDENTIFIER");
		if (windows != null)
			return windows;
		try (Stream<String> lines = Files.lines(Path.of("/proc/cpuinfo"))) {
			return lines.filter(line -> line.startsWith("model name"))
				.map(line -> line.substring(line.indexOf(':') + 1).trim())
				.findFirst()
				.orElse("unknown");
		} catch (IOException | UncheckedIOException e) {
			return "unknown";
		}
	}

	/** Um dado do computador, ou {@code null} se ele não é conhecido. */
	@Nullable
	public static String getMcSystemInfo(String key) {
		return mcSystemInfo.get(key);
	}

	public static String getIndent(int depth) {
		return Stream.generate(() -> "\t").limit(depth).collect(Collectors.joining());
	}

	@Nullable
	public static String tryTrim(@Nullable String s) {
		return s == null ? null : s.trim();
	}
}
