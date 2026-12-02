package top.qiguaiaaaa.youranaddition.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import top.qiguaiaaaa.youranaddition.Test;

/**
 * @author QiguaiAAAA
 */
@Mixin(value = Test.class ,remap = false,priority = 1)
public class TestMixin {

    /**
     * @author
     * @reason
     */
    @Overwrite(remap = false)
    public static String test(){
        return "The check for whether Mixin Environment is good or not succeeded.";
    }
}
