package top.qiguaiaaaa.youranaddition.mixin.temperature;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import top.qiguaiaaaa.youranaddition.inter.IYouranTemperatureDebugger;
import top.qiguaiaaaa.youranaddition.inter.IYouranTemperatureModifierContext;
import toughasnails.api.temperature.IModifierMonitor;
import toughasnails.temperature.TemperatureDebugger;

import java.util.Map;

@Mixin(value= TemperatureDebugger.class,remap = false)
public class MixinTemperatureDebugger implements IYouranTemperatureDebugger {
    @Shadow
    public Map<String, IModifierMonitor.Context> modifiers;

    /**
     * @author QiguaiAAAA
     * @reason
     */
    @Overwrite
    public void addEntry(IModifierMonitor.Context context) {
        ((IYouranTemperatureModifierContext)context).applyTranslationKey();
        int difference = -(context.startTemperature.getRawValue() - context.endTemperature.getRawValue());
        if (difference != 0) {
            this.modifiers.put(context.modifierId, context);
        }
    }

    @Unique
    @Override
    public void applyTranslationKeys() {
        for(Map.Entry<String, IModifierMonitor.Context> entry:modifiers.entrySet()){
            ((IYouranTemperatureModifierContext)entry.getValue()).applyTranslationKey();
        }
    }
}
