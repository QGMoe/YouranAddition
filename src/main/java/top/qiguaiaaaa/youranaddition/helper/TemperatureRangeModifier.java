package top.qiguaiaaaa.youranaddition.helper;

import sun.reflect.ReflectionFactory;
import top.qiguaiaaaa.youranaddition.YouranAddition;
import toughasnails.api.temperature.TemperatureScale.TemperatureRange;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.util.Arrays;

public class TemperatureRangeModifier {
    private static TemperatureRange constructNewRange(String name,int value){
        YouranAddition.getLogger().info("Start to construct new range");
        Constructor<?> ctor = TemperatureRange.class.getDeclaredConstructors()[0];
        ReflectionFactory factory = ReflectionFactory.getReflectionFactory();
        TemperatureRange newEnum = null;
        try {
            newEnum = (TemperatureRange)factory.newConstructorAccessor(ctor).newInstance(new Object[]{name, value});
        } catch (InstantiationException e) {
            throw new RuntimeException(e);
        } catch (InvocationTargetException e) {
            throw new RuntimeException(e);
        }finally {
            return newEnum;
        }
    }

    /**
     * 增加一个新的Temperature Range
     * @param name
     * @param value
     * @return
     */
    public static TemperatureRange addNewRange(String name,int value){
        YouranAddition.getLogger().info("Start to add new range:"+name+" with value "+value);
        Field values = null;
        Field modifiersField = null;
        TemperatureRange newRange = constructNewRange(name,value);
        if(newRange == null){
            YouranAddition.getLogger().info("The new Range is null so the adding failed");
            return null;
        }
        try {
            try{
                values = TemperatureRange.class.getDeclaredField("$VALUES");
            }catch(NoSuchFieldException e){
                values = TemperatureRange.class.getDeclaredField("ENUM$VALUES");
            }
            modifiersField = Field.class.getDeclaredField("modifiers");
            values.setAccessible(true);
            modifiersField.setAccessible(true);
            modifiersField.setInt(values, values.getModifiers() & ~Modifier.FINAL);
            Object[] newValues = (Object[]) values.get(null);
            newValues = Arrays.copyOf(newValues, newValues.length + 1);
            newValues[newValues.length - 1] = newRange;
            values.set(null, newValues);
            YouranAddition.getLogger().info("Adding range successfully");
            cleanCache();
        } catch (NoSuchFieldException e) {
            YouranAddition.getLogger().info("Adding range failed. Please check your JVM.");
            e.printStackTrace();
            return null;
        } catch (IllegalAccessException e) {
            YouranAddition.getLogger().info("Adding range failed.");
            e.printStackTrace();
            return null;
        }
        return newRange;
    }

    private static void cleanCache(){
        for (String cache : new String[]{"enumConstants", "enumConstantDirectory","enumVars"}) {
            for (Field field : Class.class.getDeclaredFields()) {
                if (cache.equals(field.getName())) {
                    field.setAccessible(true);
                    try {
                        field.set(TemperatureRange.class, null);
                    } catch (IllegalAccessException e) {
                        YouranAddition.getLogger().info("Clean range caches failed.");
                        e.printStackTrace();
                    }
                    break;
                }
            }
        }
    }
}
