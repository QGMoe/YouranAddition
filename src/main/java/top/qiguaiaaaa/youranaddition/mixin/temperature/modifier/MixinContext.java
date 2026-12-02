package top.qiguaiaaaa.youranaddition.mixin.temperature.modifier;

import net.minecraft.client.resources.I18n;
import org.spongepowered.asm.mixin.*;
import top.qiguaiaaaa.youranaddition.YouranAddition;
import top.qiguaiaaaa.youranaddition.inter.IYouranTemperatureModifierContext;
import toughasnails.api.temperature.IModifierMonitor;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Mixin(value = IModifierMonitor.Context.class,remap = false)
public class MixinContext implements IYouranTemperatureModifierContext {

    @Shadow
    @Final
    public String modifierId;
    @Shadow
    @Final
    @Mutable
    public String description;

    private String primaryDescription;

    private boolean isFirstTranslating = true;

    @Unique
    private String translationKey = null;

    @Override
    public void applyTranslationKey() {
        if(modifierId == null || modifierId == ""){
            return;
        }
        if(isFirstTranslating){
            primaryDescription = description;
            isFirstTranslating =false;
        }
        String addition = "";
        if(modifierId == "weather"){
            addition = primaryDescription.toLowerCase();
        }
        Pattern pattern = Pattern.compile("\\b[a-zA-Z_-]+\\b");
        Matcher matcher = pattern.matcher(modifierId);
        if(matcher.find()&&translationKey==null){
            translationKey = "toughasnails.temperature.modifier."+this.modifierId.toLowerCase()+((addition == "")?"":"."+addition);
        }
        try{
            description = I18n.format(translationKey);
        }catch (NullPointerException e){
            YouranAddition.getLogger().error("Cannot find the translation for "+translationKey);
        }
    }
}
