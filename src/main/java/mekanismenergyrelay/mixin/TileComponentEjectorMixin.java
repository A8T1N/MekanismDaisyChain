package mekanismenergyrelay.mixin;

import mekanism.common.lib.transmitter.TransmissionType;
import mekanism.common.tile.component.TileComponentConfig;
import mekanism.common.tile.component.TileComponentEjector;
import mekanism.common.tile.component.config.ConfigInfo;
import mekanism.common.tile.component.config.DataType;
import mekanism.common.tile.component.config.slot.EnergySlotInfo;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

@Mixin(value = TileComponentEjector.class, remap = false)
public abstract class TileComponentEjectorMixin {

    /**
     * Ejectorが管理している搬出設定。隣接ブロックへ給電するのに使用
     */
    @Shadow
    @Final
    private Map<TransmissionType, ConfigInfo> configInfo;

    /**
     * 既存の搬出設定登録後にEnergyを追加する。
     */
    @Inject(
            method =
                    "setOutputData(" +
                            "Lmekanism/common/tile/component/TileComponentConfig;" +
                            "[Lmekanism/common/lib/transmitter/TransmissionType;" +
                            ")" +
                            "Lmekanism/common/tile/component/TileComponentEjector;",
            at = @At("TAIL"),
            remap = false,
            require = 1
    )
    private void mekanismenergyrelay$registerEnergyOutput(
            TileComponentConfig config,
            TransmissionType[] types,
            CallbackInfoReturnable<TileComponentEjector> cir
    ) {

        ConfigInfo energyConfig = config.getConfig(TransmissionType.ENERGY);

        if (energyConfig == null) {
            return;
        }

        // 通常のEnergyContainerによるOutputか確認する
        if (!(energyConfig.getSlotInfo(DataType.OUTPUT) instanceof EnergySlotInfo)) {
            return;
        }

        // GUIからAuto Ejectを操作できるようにする
        energyConfig.setCanEject(true);

        // Ejectorの搬出対象にENERGYを登録
        configInfo.put(
                TransmissionType.ENERGY,
                energyConfig
        );
    }
}