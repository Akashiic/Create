package createdev;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.component.DataComponentMap;
import com.akashic.modern.core.component.DataComponentType;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.neoforge.registries.Registrar;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.world.Nameable;
import com.akashic.modern.world.level.block.EntityBlock;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.block.entity.ModernBlockEntity;
import com.akashic.modern.world.level.block.state.BlockState;
import com.mojang.serialization.Codec;
import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.util.entry.BlockEntityEntry;

/** Um bloco que guarda dados do item, com o nome e a tabela de drop da caixa de ferramentas do Create. */
public final class TestToolbox extends ModernBlock implements EntityBlock {

    static final String NAME = "brown_toolbox";
    static final DataComponentType<String> ID = type("toolbox_uuid");
    static final DataComponentType<String> CONTENTS = type("toolbox_inventory");

    private static BlockEntityEntry<Entity> entity;

    private TestToolbox(Properties properties) {
        super(properties);
    }

    private static DataComponentType<String> type(String name) {
        DataComponentType<String> type = DataComponentType.<String>builder()
            .persistent(Codec.STRING)
            .build();
        Registrar.register(Registries.DATA_COMPONENT_TYPE, new ResourceLocation("create", name), type);
        return type;
    }

    public static void register(AbstractRegistrate<?> registrate) {
        entity = registrate.blockEntity("toolbox", Entity::new)
            .validBlock(
                registrate.block(NAME, TestToolbox::new)
                    .properties(p -> p.strength(1))
                    .simpleItem()
                    .register())
            .register();
    }

    @Override
    public TileEntity newBlockEntity(BlockPos pos, BlockState state) {
        return entity.create(pos, state);
    }

    static final class Entity extends ModernBlockEntity implements Nameable {

        String id = "";
        String contents = "";
        private Component name;

        private Entity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
            super(type, pos, state);
        }

        @Override
        public Component getName() {
            return name != null ? name : Component.literal("Caixa");
        }

        @Override
        public Component getCustomName() {
            return name;
        }

        void setCustomName(Component name) {
            this.name = name;
        }

        @Override
        protected void applyImplicitComponents(DataComponentInput input) {
            id = input.getOrDefault(ID, "");
            contents = input.getOrDefault(CONTENTS, "");
        }

        @Override
        protected void collectImplicitComponents(DataComponentMap.Builder components) {
            components.set(ID, id);
            components.set(CONTENTS, contents);
        }

        @Override
        protected void loadAdditional(NBTTagCompound tag) {
            super.loadAdditional(tag);
            id = tag.getString("Id");
            contents = tag.getString("Contents");
            name = tag.hasKey("Name") ? Component.literal(tag.getString("Name")) : null;
        }

        @Override
        protected void saveAdditional(NBTTagCompound tag) {
            super.saveAdditional(tag);
            tag.setString("Id", id);
            tag.setString("Contents", contents);
            if (name != null) tag.setString("Name", name.getString());
        }
    }
}
