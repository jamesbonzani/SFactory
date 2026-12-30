package com.kingcast25.sfactory;

import guideme.Guide;
import guideme.GuideItemSettings;
import guideme.compiler.PageCompiler;
import guideme.compiler.TagCompiler;
import guideme.compiler.tags.FlowTagCompiler;
import guideme.document.flow.LytFlowParent;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/** The in-game guide, client only. Its pages are in {@code assets/sfactory/guides/sfactory/guide}. */
final class SFactoryGuide {

    static final Identifier ID = Identifier.fromNamespaceAndPath(SFactory.MODID, "guide");

    private SFactoryGuide() {}

    static void register() { 
        Guide.builder(ID)
                .itemSettings(new GuideItemSettings(Optional.of(Component.literal("SFactory Guide")), List.of(), Optional.empty()))
                .extension(TagCompiler.EXTENSION_POINT, new Value())
                .build();
    }

    /** {@code <Value of="use" n="20" />}: a number that the settings of the world can change. */
    private static class Value extends FlowTagCompiler {

        @Override
        public Set<String> getTagNames() { return Set.of("Value"); }

        @Override
        protected void compile(PageCompiler compiler, LytFlowParent parent, MdxJsxElementFields el) {
            int n = Integer.parseInt(el.getAttributeString("n", "0"));
            String of = el.getAttributeString("of", "");
            String text = switch (of) {
                case "use" -> String.format("%,d", Config.powerUse(n));
                case "made" -> String.format("%,d", Config.powerMade(n));
                case "construction" -> "" + Config.CONSTRUCTION_TOOL_BLOCKS.get();
                case "construction_line" -> "" + Config.CONSTRUCTION_TOOL_LINE.get();
                case "pole" -> !Config.POLE_LIMITS.get() ? "any amount of" : String.format("%,d", Config.poleCapacity(n));
                case "lift" -> "" + Config.lift(n);
                case "flow" -> "" + Math.round(n * Config.PIPE_FLOW.get());
                case "blueprint" -> Config.BLUEPRINT_SIZE.get().toString();
                case "blueprint_aluminum" -> Config.BLUEPRINT_SIZE_ALUMINUM.get().toString();
                case "beacons" -> Config.BEACONS.get().toString();
                case "beacon_chunks" -> "" + n * Config.BEACON_CHUNKS.get();
                case "market_speed" -> Config.MARKET_SPEED.get().toString();
                case "market_price" -> String.format("%.3g", Config.MARKET_PRICE.get()).replaceAll("[.,]0+$", "");
                default -> null;
            };
            if (text == null) parent.appendError(compiler, "Unknown value " + of, el);
            else parent.appendText(text);
        }
    }
}
