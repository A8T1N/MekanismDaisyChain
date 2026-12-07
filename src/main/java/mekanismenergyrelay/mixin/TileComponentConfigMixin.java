package mekanismenergyrelay.mixin;

import mekanism.common.lib.transmitter.TransmissionType;
import mekanism.common.tile.component.TileComponentConfig;
import mekanism.common.tile.component.config.ConfigInfo;
import mekanism.common.tile.component.config.DataType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = TileComponentConfig.class, remap = false)
public abstract class TileComponentConfigMixin {

    /**
     * Energy Inputの設定が完了した後に
     * Energy Outputの設定を追加する。
     */
    @Inject(
            method =
                    "setupInputConfig(" +
                            "Lmekanism/common/lib/transmitter/TransmissionType;" +
                            "Ljava/lang/Object;" +
                            ")" +
                            "Lmekanism/common/tile/component/config/ConfigInfo;",
            at = @At("RETURN"),
            remap = false,
            require = 1
    )
    private void mekanismenergyrelay$addEnergyOutput(
            TransmissionType type,
            Object container,
            CallbackInfoReturnable<ConfigInfo> cir
    ) {

        // Energy以外は変更しない
        if (type != TransmissionType.ENERGY) {
            return;
        }

        ConfigInfo config = cir.getReturnValue();

        if (config == null) {
            return;
        }

        // 既にOUTPUTが登録されている場合は変更しない
        if (config.supports(DataType.OUTPUT)) {
            return;
        }

        TileComponentConfig self = (TileComponentConfig) (Object) this;

        // 既存のEnergyContainerを利用してOutput情報を追加
        self.setupOutputConfig(
                TransmissionType.ENERGY,
                container
        );
    }
}