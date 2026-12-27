package net.voxelyn.entitytextures.utils;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.voxelyn.entitytextures.ETF;
import net.voxelyn.entitytextures.features.ETFManager;
import org.jspecify.annotations.Nullable;

/**
 * Helpers the property and texture code shares.
 *
 * <p>Derived from Entity Texture Features' {@code ETFUtils2} (LGPL-3.0, see NOTICE.md): the identifier, pack order,
 * properties reading and OptiFine hashing methods are upstream's; the rendering, image and GPU helpers are left out,
 * and logging goes to the game log only (upstream could also log to chat).
 */
public final class ETFUtils2 {
    private ETFUtils2() {}

    public static Identifier res(String fullPath) {
        return Identifier.parse(fullPath);
    }

    public static Identifier res(String namespace, String path) {
        return Identifier.fromNamespaceAndPath(namespace, path);
    }

    public static int optifineHashing(int x) {
        // OptiFine integer hashing algorithm
        x ^= 0x3D ^ x >> 16;
        x += x << 3;
        x ^= x >> 4;
        x *= 668265261;
        x ^= x >> 15;
        return x;
    }

    @Nullable
    public static Identifier addVariantNumberSuffix(Identifier identifier, int variant) {
        var changed = ETFUtils2.res(addVariantNumberSuffix(identifier.toString(), variant));
        return identifier.equals(changed) ? null : changed;
    }

    private static final Pattern NUMBERED_PNG = Pattern.compile("\\D+\\d+\\.png");

    public static String addVariantNumberSuffix(String identifierString, int variant) {
        if (variant < 2) return identifierString;

        String file = identifierString.endsWith(".png") ? "png" : identifierString.substring(identifierString.lastIndexOf('.') + 1);

        if ("png".equals(file) ? NUMBERED_PNG.matcher(identifierString).matches()
                : identifierString.matches("\\D+\\d+\\." + file)) {
            return identifierString.replace("." + file, "." + variant + "." + file);
        }
        return identifierString.replace("." + file, variant + "." + file);
    }

    @Nullable
    public static Identifier replaceIdentifier(Identifier id, String regex, String replace) {
        if (id == null) return null;
        try {
            return ETFUtils2.res(id.getNamespace(), id.getPath().replaceFirst(regex, replace));
        } catch (Exception ignored) {}
        return null;
    }

    @Nullable
    public static String returnNameOfHighestPackFromTheseMultiple(String[] packNameList) {
        ArrayList<String> packNames = new ArrayList<>(Arrays.asList(packNameList));
        // loop through and remove the one from the lowest pack of the first 2 entries
        // this iterates over the whole array
        final ArrayList<String> knownResourcepackOrder = ETFManager.getInstance().KNOWN_RESOURCEPACK_ORDER;
        while (packNames.size() > 1) {
            packNames.remove(knownResourcepackOrder.indexOf(packNames.get(0)) >= knownResourcepackOrder.indexOf(packNames.get(1)) ? 1 : 0);
        }
        // here the array is down to 1 entry which should be the one in the highest pack
        return packNames.get(0);
    }

    @Nullable
    public static String returnNameOfHighestPackFromTheseTwo(@Nullable String pack1, @Nullable String pack2) {
        if (pack1 == null) return null;
        if (pack1.equals(pack2) || pack2 == null) return pack1;

        return ETFManager.getInstance().KNOWN_RESOURCEPACK_ORDER.indexOf(pack1) >= ETFManager.getInstance().KNOWN_RESOURCEPACK_ORDER.indexOf(pack2) ? pack1 : pack2;
    }

    public static void loadProperties(Properties properties, InputStream in) throws IOException {
        byte[] bytes = in.readAllBytes();
        String text;
        try {
            text = StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException e) {
            // not valid UTF-8, legacy ISO-8859-1 file
            properties.load(new ByteArrayInputStream(bytes));
            return;
        }
        // strip a UTF-8 byte order mark, otherwise it becomes part of the first key
        if (!text.isEmpty() && text.charAt(0) == 0xFEFF) text = text.substring(1);
        properties.load(new StringReader(text));
    }

    @Nullable
    public static Properties readAndReturnPropertiesElseNull(Identifier path) {
        Properties props = new Properties();
        try (InputStream in = ScopedResourceManagerCache.lookup(Minecraft.getInstance().getResourceManager(), path).get().open()) {
            loadProperties(props, in);
            return props;
        } catch (Exception e) {
            return null;
        }
    }

    @Nullable
    public static List<Properties> readAndReturnAllLayeredPropertiesElseNull(Identifier path) {
        List<Properties> props = new ArrayList<>();
        try {
            var resources = Minecraft.getInstance().getResourceManager().getResourceStack(path);
            for (Resource resource : resources) {
                if (resource == null) continue;
                try (InputStream in = resource.open()) {
                    Properties prop = new Properties();
                    loadProperties(prop, in);
                    if (!prop.isEmpty()) {
                        props.add(prop);
                    }
                } catch (Exception ignored) {}
            }
            return props.isEmpty() ? null : props;
        } catch (Exception e) {
            return null;
        }
    }

    public static void logMessage(String obj) {
        ETF.LOGGER.info(obj);
    }

    public static void logMessage(String obj, boolean inChat) {
        ETF.LOGGER.info(obj);
    }

    public static void logWarn(String obj) {
        ETF.LOGGER.warn(obj);
    }

    public static void logWarn(String obj, boolean inChat) {
        ETF.LOGGER.warn(obj);
    }

    public static void logError(String obj) {
        ETF.LOGGER.error(obj);
    }

    public static void logError(String obj, boolean inChat) {
        ETF.LOGGER.error(obj);
    }
}
