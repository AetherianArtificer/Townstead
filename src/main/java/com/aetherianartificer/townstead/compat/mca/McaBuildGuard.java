package com.aetherianartificer.townstead.compat.mca;

//? if neoforge {
import net.neoforged.fml.ModList;
//?} else if forge {
/*import net.minecraftforge.fml.ModList;
*///?}

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Properties;

/** Enforces the MCA releases supported by this Townstead build. */
public final class McaBuildGuard {
    private static final String TARGET_RESOURCE = "/META-INF/townstead-mca.properties";

    private McaBuildGuard() {
    }

    public static void verify() {
        List<String> supported = loadSupported();
        var modFile = ModList.get().getModFileById("mca");
        if (modFile == null) {
            throw incompatible("MCA is not installed", supported);
        }

        String actualVersion = modFile.versionString();
        if (supported.contains(actualVersion)) {
            return;
        }
        throw incompatible("MCA reports version " + actualVersion, supported);
    }

    static List<String> loadSupported() {
        Properties properties = new Properties();
        try (InputStream stream = McaBuildGuard.class.getResourceAsStream(TARGET_RESOURCE)) {
            if (stream == null) {
                throw new IllegalStateException("Townstead is missing " + TARGET_RESOURCE);
            }
            properties.load(stream);
        } catch (IOException error) {
            throw new IllegalStateException("Townstead could not read its MCA build pin", error);
        }
        return List.of(required(properties, "supportedVersions").split(","));
    }

    private static String required(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Townstead's MCA build pin is missing " + key);
        }
        return value.trim();
    }

    private static IllegalStateException incompatible(String detail, List<String> supported) {
        return new IllegalStateException(detail + ". This Townstead build supports only MCA "
                + String.join(" or ", supported) + ".");
    }
}
