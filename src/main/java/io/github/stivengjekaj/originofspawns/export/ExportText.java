package io.github.stivengjekaj.originofspawns.export;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.network.chat.contents.TranslatableContents;

/**
 * Makes the English text of a component for the export. A dedicated server has the vanilla English texts but not the
 * texts of the mod, so this class reads the en_us file of the mod from the mod jar.
 */
public final class ExportText {
	private static final Pattern ARGUMENT = Pattern.compile("%(?:(\\d+)\\$)?([sd%])");
	private static Map<String, String> mod;

	private ExportText() {
	}

	private static synchronized Map<String, String> mod() {
		if (mod == null) {
			Map<String, String> texts = new HashMap<>();
			try (InputStream stream = ExportText.class.getResourceAsStream("/assets/originofspawns/lang/en_us.json")) {
				if (stream != null) {
					JsonObject json = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8))
							.getAsJsonObject();
					json.entrySet().forEach(entry -> texts.put(entry.getKey(), entry.getValue().getAsString()));
				}
			} catch (Exception exception) {
				io.github.stivengjekaj.originofspawns.OriginOfSpawns.LOGGER.warn("Cannot read the texts of the mod",
						exception);
			}
			mod = texts;
		}
		return mod;
	}

	/**
	 * Returns the English text of the key, or empty if no language has it.
	 */
	public static String key(String key) {
		String text = mod().get(key);
		if (text != null) {
			return text;
		}
		Language language = Language.getInstance();
		return language.has(key) ? language.getOrDefault(key) : null;
	}

	/**
	 * Returns the English text of the component.
	 */
	public static String text(Component component) {
		StringBuilder out = new StringBuilder();
		append(out, component);
		return out.toString();
	}

	private static void append(StringBuilder out, Component component) {
		if (component.getContents() instanceof TranslatableContents translatable) {
			String template = key(translatable.getKey());
			if (template == null) {
				template = translatable.getFallback() != null ? translatable.getFallback() : translatable.getKey();
			}
			out.append(format(template, translatable.getArgs()));
		} else if (component.getContents() instanceof PlainTextContents plain) {
			out.append(plain.text());
		}
		for (Component sibling : component.getSiblings()) {
			append(out, sibling);
		}
	}

	private static String format(String template, Object[] args) {
		StringBuilder out = new StringBuilder();
		Matcher matcher = ARGUMENT.matcher(template);
		int next = 0;
		int last = 0;
		while (matcher.find()) {
			out.append(template, last, matcher.start());
			if (matcher.group(2).equals("%")) {
				out.append('%');
			} else {
				int index = matcher.group(1) != null ? Integer.parseInt(matcher.group(1)) - 1 : next++;
				if (index >= 0 && index < args.length) {
					Object arg = args[index];
					out.append(arg instanceof Component part ? text(part) : String.valueOf(arg));
				}
			}
			last = matcher.end();
		}
		out.append(template.substring(last));
		return out.toString();
	}
}
