package createdev;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Flattening;
import com.akashic.modern.world.level.block.CampfireBlock;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Lado do servidor da {@link CenaAgua}: monta tudo quando alguém entra e leva a pessoa a cada ponto de vista. */
public class PalcoAgua {

    static final String[] PHOTOS = { "agua-tanque", "fluido", "fluido-dentro", "agua-mudou" };

    static final int Y = 4;
    /** Tempo para os chunks chegarem ao cliente. */
    private static final int BUILD_AT = 20, FIRST_PHOTO = 150, BETWEEN = 40;

    private static final int FAR = 250;

    private int ticks = -1;
    private BlockPos start;

    /** Tique do cliente em que a foto é tirada. */
    static int photoAt(int photo) {
        return FIRST_PHOTO + BETWEEN * photo;
    }

    @SubscribeEvent
    public void joined(PlayerEvent.PlayerLoggedInEvent event) {
        event.player.setGameType(WorldSettings.GameType.CREATIVE);
        ticks = 0;
    }

    @SubscribeEvent
    public void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ticks < 0 || world().playerEntities.isEmpty()) return;
        ticks++;
        // De longe: quem tem o chunk precisa saber da água, esteja onde estiver.
        if (ticks == BUILD_AT - 10) go(player().posX, FAR, player().posZ, 0, 0);
        if (ticks == BUILD_AT) build();
        // Logo depois de cada foto, com alguma folga porque os dois lados não contam juntos.
        if (ticks == photoAt(0) + 10) go(start.getX() + 11.5, Y + 3, start.getZ() + 5, 180, 30);
        if (ticks == photoAt(1) + 10) go(start.getX() + 11.5, Y + 0.1, start.getZ() + 0.5, 180, 10);
        if (ticks == photoAt(2) + 10) {
            trocar();
            go(start.getX() + 4.5, Y + 0.5, start.getZ() + 6, 180, 5);
        }
    }

    /** Seca os blocos da direita, um a um sim e outro não, sem trocar o bloco. Só a água muda no que vai pela rede. */
    private void trocar() {
        for (int i = 5; i < 9; i += 2) {
            BlockPos pos = start.offset(i, 0, 0);
            world().setBlock(
                pos,
                world().getBlockState(pos)
                    .setValue(BlockStateProperties.WATERLOGGED, false),
                3);
        }
    }

    private static WorldServer world() {
        return MinecraftServer.getServer().worldServers[0];
    }

    private static EntityPlayerMP player() {
        return (EntityPlayerMP) world().playerEntities.get(0);
    }

    private static void go(double x, double y, double z, float yaw, float pitch) {
        player().playerNetServerHandler.setPlayerLocation(x, y, z, yaw, pitch);
    }

    private static void box(WorldServer world, int x, int z, int width, int depth, int height) {
        for (int i = -1; i <= width; i++) for (int k = -1; k <= depth; k++) for (int j = 0; j < height; j++)
            if (i < 0 || k < 0 || i == width || k == depth) world.setBlock(x + i, Y + j, z + k, Blocks.glass);
    }

    private void build() {
        WorldServer world = world();
        EntityPlayerMP player = player();
        world.setWorldTime(6000);
        int x = (int) player.posX - 5, z = (int) player.posZ - 7;
        start = new BlockPos(x, Y, z);

        // Metade do tanque com água em volta, metade com água só dentro dos blocos.
        box(world, x, z, 9, 1, 2);
        for (int i = 0; i < 5; i++) for (int j = 0; j < 2; j++) world.setBlock(x + i, Y + j, z, Blocks.water, 0, 2);
        String[] names = { "campfire", "lightning_rod", "tube_coral", "scaffolding", null, "campfire", "lightning_rod",
            "fire_coral", "scaffolding" };
        for (int i = 0; i < names.length; i++) {
            if (names[i] == null) {
                world.setBlock(x + i, Y, z, Blocks.glass);
                world.setBlock(x + i, Y + 1, z, Blocks.glass);
                continue;
            }
            BlockState state = Flattening.block(names[i])
                .defaultBlockState()
                .setValue(BlockStateProperties.WATERLOGGED, true);
            if (state.hasProperty(CampfireBlock.LIT)) state = state.setValue(CampfireBlock.LIT, false);
            world.setBlock(new BlockPos(x + i, Y, z), state, 2);
        }

        // Uma poça funda e uma fonte solta que escorre.
        BlockState fluid = ProvaFluidos.fonte();
        box(world, x + 11, z, 2, 2, 2);
        for (int i = 0; i < 2; i++) for (int k = 0; k < 2; k++) for (int j = 0; j < 2; j++)
            world.setBlock(new BlockPos(x + 11 + i, Y + j, z + k), fluid, 2);
        world.setBlock(x + 16, Y, z, Blocks.stone);
        world.setBlock(new BlockPos(x + 16, Y + 1, z), fluid, 3);

        player.inventory.setInventorySlotContents(0, new ItemStack(ProvaFluidos.balde()));
        player.inventory.setInventorySlotContents(1, new ItemStack(Items.water_bucket));
        player.capabilities.isFlying = true;
        player.sendPlayerAbilities();
        go(x + 4.5, Y + 0.5, z + 6, 180, 5);
    }
}
