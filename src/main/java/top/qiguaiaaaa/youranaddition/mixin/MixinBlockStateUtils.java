package top.qiguaiaaaa.youranaddition.mixin;

import com.google.common.collect.ImmutableSet;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import toughasnails.util.BlockStateUtils;

import java.util.AbstractCollection;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Mixin(value=BlockStateUtils.class,remap = false)
public abstract class MixinBlockStateUtils {

    /**
     * @param blockState
     * @param property
     * @param valueName
     * @return
     * @author QiguaiAAAA
     * @reason
     */
    @Overwrite(remap = false)
    public static Comparable getPropertyValueByName(IBlockState blockState, IProperty property, String valueName) {
        System.out.print("ggg");
        Object values = property.getAllowedValues();
        if (values instanceof ImmutableSet<?>) {
            try {
                for (Comparable value : (ImmutableSet<Comparable>) values) {
                    if (value.toString().equals(valueName))
                        return value;
                }
            } catch (java.lang.ClassCastException ex) {
                throwErrorMessage(blockState);
                return null;
            }
        } else if (values instanceof AbstractCollection<?>) {
            try {
                for (Comparable value : (AbstractCollection<Comparable>) values) {
                    //适配IC2
                    String stringValue = value.toString();
                    Matcher matcher = Pattern.compile("\\{(.*?)\\}").matcher(stringValue);
                    if (matcher.find()) {
                        stringValue = matcher.group(1);
                    }
                    if (stringValue.equals(valueName))
                        return value;
                }
            } catch (java.lang.ClassCastException ex) {
                throwErrorMessage(blockState);
                return null;
            }
        }
        return null;
    }

    private static void throwErrorMessage(IBlockState blockState) {
        System.out.println("Error: Unable to read the properties of" + blockState.getBlock().getLocalizedName() + ". You should remove it from block_temperature.json");
    }
}
