package createdev;

import java.lang.reflect.Field;
import java.util.List;

import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.levelgen.structure.templatesystem.StructureTemplate;
import com.akashic.modern.world.level.levelgen.structure.templatesystem.StructureTemplate.Palette;
import com.akashic.modern.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

/** Os blocos de uma estrutura, que o jogo moderno também não mostra. */
final class StructureTemplateAccess {

    private StructureTemplateAccess() {}

    @SuppressWarnings("unchecked")
    static List<StructureBlockInfo> blocks(StructureTemplate template) {
        try {
            Field field = StructureTemplate.class.getDeclaredField("palettes");
            field.setAccessible(true);
            List<Palette> palettes = (List<Palette>) field.get(template);
            return palettes.isEmpty() ? List.of()
                : palettes.get(0)
                    .blocks();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    static BlockState first(StructureTemplate template) {
        List<StructureBlockInfo> blocks = blocks(template);
        return blocks.isEmpty() ? null
            : blocks.get(0)
                .state();
    }
}
