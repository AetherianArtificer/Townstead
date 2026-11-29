package com.aetherianartificer.townstead.packcheck;

import com.aetherianartificer.townstead.compat.mca.McaBuildingNbt;
import com.aetherianartificer.townstead.compat.mca.McaBuildings;
import net.conczin.mca.server.world.data.Building;
import net.conczin.mca.server.world.data.Village;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * An open-air site (a pen) saved in a village must load back as an external building. MCA's
 * loader quarantines external buildings of non-grouped types and then refuses to save the village.
 * A plain room type in the same place must still be quarantined, so the check can fail.
 */
@GameTestHolder("townstead_pack_check")
@PrefixGameTestTemplate(false)
public final class OpenAirVillageSaveGameTests {

    @GameTest(template = "empty")
    public static void penSurvivesVillageReload(GameTestHelper h) {
        Village loaded = roundTrip(h, "pen");
        Building pen = loaded.getExternalBuildingMap().get(1);
        if (pen == null || !"pen".equals(pen.getType())) {
            h.fail("pen external building was dropped on reload: " + loaded.getExternalBuildingMap().keySet());
            return;
        }
        Village control = roundTrip(h, "house");
        if (control.getExternalBuildingMap().containsKey(1)) {
            h.fail("a non-grouped room type loaded as an external building; the check cannot fail");
            return;
        }
        h.succeed();
    }

    private static Village roundTrip(GameTestHelper h, String type) {
        Village village = new Village(9001, h.getLevel());
        BlockPos min = h.absolutePos(new BlockPos(0, 1, 0));
        BlockPos max = min.offset(4, 1, 4);
        CompoundTag tag = new CompoundTag();
        tag.putInt("id", 1);
        tag.putInt("size", 16);
        tag.putInt("pos0X", min.getX());
        tag.putInt("pos0Y", min.getY());
        tag.putInt("pos0Z", min.getZ());
        tag.putInt("pos1X", max.getX());
        tag.putInt("pos1Y", max.getY());
        tag.putInt("pos1Z", max.getZ());
        tag.putInt("posX", min.getX() + 2);
        tag.putInt("posY", min.getY());
        tag.putInt("posZ", min.getZ() + 2);
        tag.putBoolean("isTypeForced", true);
        tag.putBoolean("strictScan", false);
        tag.putString("type", type);
        McaBuildingNbt.putDetachedDefaults(tag);
        tag.put("blocks", new CompoundTag());
        McaBuildings.putSynthetic(village, 1, tag);
        return new Village(village.save(), h.getLevel());
    }
}
