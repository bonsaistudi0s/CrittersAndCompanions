package io.github.bonsaistudi0s.crittersandcompanions.client.renderer.geo;

import io.github.bonsaistudi0s.crittersandcompanions.CrittersAndCompanions;
import io.github.bonsaistudi0s.crittersandcompanions.common.item.AcornHatItem;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.jspecify.annotations.NullMarked;
import software.bernie.geckolib.model.DefaultedItemGeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.renderer.base.GeoRenderState;

@NullMarked
public class AcornArmorRenderer<R extends HumanoidRenderState & GeoRenderState> extends GeoArmorRenderer<AcornHatItem, R> {

    public AcornArmorRenderer() {
        super(new DefaultedItemGeoModel<>(CrittersAndCompanions.createId("armor/acorn")));
    }
}
