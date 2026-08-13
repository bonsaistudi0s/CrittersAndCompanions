package io.github.bonsaistudi0s.crittersandcompanions.client.renderer.geo.entity;

import com.google.common.collect.ImmutableMap;
import io.github.bonsaistudi0s.crittersandcompanions.CrittersAndCompanions;
import io.github.bonsaistudi0s.crittersandcompanions.client.model.geo.AgingGeoModel;
import io.github.bonsaistudi0s.crittersandcompanions.common.api.CACColors;
import io.github.bonsaistudi0s.crittersandcompanions.common.entity.FerretEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import software.bernie.geckolib.constant.dataticket.DataTicket;
import software.bernie.geckolib.renderer.base.GeoRenderState;
import software.bernie.geckolib.renderer.base.GeoRenderer;
import software.bernie.geckolib.renderer.base.RenderPassInfo;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

import java.util.Map;

@NullMarked
public class FerretOverlayerLayer<R extends LivingEntityRenderState & GeoRenderState> extends GeoRenderLayer<FerretEntity, Void, R> {

    public static final DataTicket<DyeColor> COLLAR_COLOR = DataTicket.create("collar_color", DyeColor.class);

    private static final Map<DyeColor, Identifier> TEXTURES = createTextures(false);
    private static final Map<DyeColor, Identifier> BABY_TEXTURES = createTextures(true);

    private static Map<DyeColor, Identifier> createTextures(boolean baby) {
        var base = baby ? "baby_ferret" : "ferret";

        var map = new ImmutableMap.Builder<DyeColor, Identifier>();
        CACColors.supported().forEach(dye -> {
            var id = CrittersAndCompanions.createId("textures/entity/%s_tamed_overlay_%s.png".formatted(base, dye.getSerializedName()));
            map.put(dye, id);
        });
        return map.build();
    }

    public FerretOverlayerLayer(GeoRenderer<FerretEntity, Void, R> renderer) {
        super(renderer);
    }

    @Override
    public void addRenderData(FerretEntity animatable, @Nullable Void relatedObject, R renderState, float partialTick) {
        var collarColor = animatable.getCollarColor();
        if (collarColor != null) {
            renderState.addGeckolibData(COLLAR_COLOR, collarColor);
        }
    }

    @Nullable
    protected Identifier getOverlayTexture(R renderState) {
        var color = renderState.getGeckolibData(COLLAR_COLOR);
        if (color == null) return null;
        var map = renderState.getOrDefaultGeckolibData(AgingGeoModel.IS_BABY, false) ? BABY_TEXTURES : TEXTURES;
        return map.get(color);
    }

    @Override
    public void submitRenderTask(RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks) {
        if (!renderPassInfo.willRender()) return;
        
        var texture = getOverlayTexture(renderPassInfo.renderState());
        if (texture == null) return;
        
        var renderType = RenderTypes.entityCutout(texture);
        this.renderer.submitRenderTasks(renderPassInfo, renderTasks.order(1), renderType);
    }
}
