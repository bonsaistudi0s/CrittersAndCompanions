package io.github.bonsaistudi0s.crittersandcompanions.client.renderer.geo.entity;

import io.github.bonsaistudi0s.crittersandcompanions.CrittersAndCompanions;
import io.github.bonsaistudi0s.crittersandcompanions.common.entity.DragonflyEntity;
import io.github.bonsaistudi0s.crittersandcompanions.common.item.DragonflyArmorItem;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import software.bernie.geckolib.constant.dataticket.DataTicket;
import software.bernie.geckolib.renderer.base.GeoRenderState;
import software.bernie.geckolib.renderer.base.GeoRenderer;
import software.bernie.geckolib.renderer.layer.builtin.TextureLayerGeoLayer;

public class DragonflyArmorLayer<R extends GeoRenderState> extends TextureLayerGeoLayer<DragonflyEntity, Void, R> {

    private static final DataTicket<Identifier> TEXTURE_TICKET = DataTicket.create("dragonfly_armor_texture", Identifier.class);

    public DragonflyArmorLayer(GeoRenderer<DragonflyEntity, Void, R> renderer) {
        super(renderer, CrittersAndCompanions.createId("dragonfly_armor_fallback"));
    }

    @Override
    public void addRenderData(DragonflyEntity animatable, @Nullable Void relatedObject, @NonNull R renderState, float partialTick) {
        if (animatable.getArmor().getItem() instanceof DragonflyArmorItem item) {
            renderState.addGeckolibData(TEXTURE_TICKET, item.getTexture());
        }
    }

    @Override
    protected @Nullable RenderType getRenderType(R renderState) {
        var texture = renderState.getGeckolibData(TEXTURE_TICKET);
        if (texture == null) {
            return null;
        }
        return RenderTypes.entityCutoutNoCull(texture);
    }
}
