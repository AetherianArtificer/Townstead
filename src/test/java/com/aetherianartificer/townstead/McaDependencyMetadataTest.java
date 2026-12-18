package com.aetherianartificer.townstead;

import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import org.apache.maven.artifact.versioning.VersionRange;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class McaDependencyMetadataTest {
    //? if neoforge {
    private static final String METADATA = "/META-INF/neoforge.mods.toml";
    private static final List<String> REFUSED = List.of("7.8.2+1.21.1", "7.8.5+1.21.1",
            "7.9.0-beta.1+1.21.1", "7.9.0+1.21.1", "1.21.1-SNAPSHOT");
    //?} else if forge {
    /*private static final String METADATA = "/META-INF/mods.toml";
    private static final List<String> REFUSED = List.of("7.7.4+1.20.1", "7.7.6+1.20.1",
            "7.8.0+1.20.1", "1.20.1-SNAPSHOT");
    *///?}

    /** Uses the version classes the loader itself checks dependencies with. */
    @Test
    void acceptsOnlyTheSupportedReleases() throws Exception {
        List<String> supported = List.of(System.getProperty("townstead.mcaSupportedVersions").split(","));
        assertTrue(supported.contains(System.getProperty("townstead.mcaVersion")), "the release we compile against");

        String metadata = read(METADATA);
        var range = Pattern.compile("modId = \"mca\".*?versionRange = \"([^\"]+)\"", Pattern.DOTALL).matcher(metadata);
        assertTrue(range.find(), "MCA dependency block is missing");
        VersionRange accepted = VersionRange.createFromVersionSpec(range.group(1));
        for (String version : supported) {
            assertTrue(accepted.containsVersion(new DefaultArtifactVersion(version)), version);
        }
        for (String version : REFUSED) {
            assertFalse(accepted.containsVersion(new DefaultArtifactVersion(version)), version);
        }
        assertFalse(metadata.contains("SNAPSHOT"), "players must not see a snapshot version");
        assertEquals("supportedVersions=" + String.join(",", supported),
                read("/META-INF/townstead-mca.properties").trim());
    }

    private static String read(String path) throws Exception {
        try (var stream = McaDependencyMetadataTest.class.getResourceAsStream(path)) {
            assertNotNull(stream, path + " must be on the test classpath");
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
