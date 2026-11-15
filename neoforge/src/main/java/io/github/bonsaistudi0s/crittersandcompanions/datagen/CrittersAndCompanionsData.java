package io.github.bonsaistudi0s.crittersandcompanions.datagen;

import io.github.bonsaistudi0s.crittersandcompanions.datagen.provider.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber()
public class CrittersAndCompanionsData {

    @SubscribeEvent
    public static void gatherDataClient(GatherDataEvent.Client event) {
        var output = event.getGenerator().getPackOutput();

        event.addProvider(new CACLang(output));
        event.addProvider(new CACModels(output));
    }

    @SubscribeEvent
    public static void gatherDataServer(GatherDataEvent.Server event) {
        var output = event.getGenerator().getPackOutput();
        var lookup = event.getLookupProvider();

        event.addProvider(new CACRecipes(output, lookup));
        event.addProvider(CACLootTableProvider.create(output, lookup));

        event.addProvider(new CACBlockTags(output, lookup));
        event.addProvider(new CACEntityTags(output, lookup));
        event.addProvider(new CACBiomeTags(output, lookup));
        event.addProvider(new CACItemTags(output, lookup));
        
        event.addProvider(new CACWorldGenProvider(output, lookup));
        event.addProvider(new CACDataMaps(output, lookup));
    }

}
