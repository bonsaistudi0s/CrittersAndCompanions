package io.github.bonsaistudi0s.crittersandcompanions.common.registry.fabric;

import io.github.bonsaistudi0s.crittersandcompanions.CrittersAndCompanions;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;

@SuppressWarnings("unused")
public class CACAttributesImpl {

    public static final Holder<Attribute> SWIM_SPEED = Registry.registerForHolder(
            BuiltInRegistries.ATTRIBUTE,
            CrittersAndCompanions.createId("swim_speed"),
            new RangedAttribute("attribute.name.crittersandcompanions.swim_speed", 1.0, 0.0, 1024.0).setSyncable(true)
    );

    public static Holder<Attribute> getSwimSpeed() {
        return SWIM_SPEED;
    }
}
