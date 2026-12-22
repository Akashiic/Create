package createdev;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.item.EntityMinecartEmpty;
import net.minecraft.entity.item.EntityMinecartFurnace;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayerFactory;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.ext.MinecartExt;
import com.akashic.modern.world.level.block.BaseRailBlock;
import com.akashic.modern.world.level.block.LegacyRail;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.StateDefinition;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.Property;
import com.akashic.modern.world.level.block.state.properties.RailShape;
import com.akashic.modern.world.phys.Vec3;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.registry.GameRegistry;

/**
 * Prova que os carrinhos do 1.7.10 andam em trilhos da camada, retos e em subida, passando de uns para os outros, e que
 * os métodos modernos dos carrinhos dão o mesmo que os do jogo.
 */
public final class RailCheck {

    private static final int X = 1100;
    private static final int Y = 200;
    private static final int Z = 1000;
    private static final int LENGTH = 20;

    private static TestRail rail;

    private final WorldServer world;
    private final List<String> path = new ArrayList<>();
    private int ticks;
    private int right;
    private int wrong;
    private EntityMinecart cart;
    private boolean wentUp;

    private RailCheck(WorldServer world) {
        this.world = world;
    }

    static void register() {
        rail = new TestRail(ModernBlock.Properties.of().noCollission());
        GameRegistry.registerBlock(rail, "rail");
    }

    static void run(WorldServer world) {
        FMLCommonHandler.instance()
            .bus()
            .register(new RailCheck(world));
    }

    /** Um trilho reto da camada, como o de controle do Create. */
    private static final class TestRail extends BaseRailBlock {

        private int passes;

        TestRail(Properties properties) {
            super(true, properties);
            registerDefaultState(
                defaultBlockState().setValue(BlockStateProperties.RAIL_SHAPE_STRAIGHT, RailShape.NORTH_SOUTH)
                    .setValue(WATERLOGGED, false));
        }

        @Override
        public Property<RailShape> getShapeProperty() {
            return BlockStateProperties.RAIL_SHAPE_STRAIGHT;
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder builder) {
            builder.add(BlockStateProperties.RAIL_SHAPE_STRAIGHT, WATERLOGGED);
        }

        @Override
        public void onMinecartPass(BlockState state, World level, BlockPos pos, EntityMinecart cart) {
            passes++;
        }
    }

    private void check(String what, boolean ok) {
        if (ok) right++;
        else wrong++;
        ServerChecks.say("%s %s", ok ? "certo " : "ERRADO", what);
    }

    @SubscribeEvent
    public void tick(TickEvent.WorldTickEvent event) {
        if (event.world != world || event.phase != TickEvent.Phase.END) return;
        ticks++;
        try {
            if (ticks == 5) build();
            if (ticks == 10) connections();
            if (ticks == 11) positions();
            if (ticks == 12) helpers();
            if (ticks == 13) start();
            if (ticks > 13 && cart != null) follow();
        } catch (RuntimeException e) {
            e.printStackTrace();
            check("sem erro: " + e, false);
            cart = null;
        }
    }

    private void build() {
        for (int cx = -2; cx <= 3; cx++)
            for (int cz = -2; cz <= 2; cz++) world.theChunkProviderServer.loadChunk((X >> 4) + cx, (Z >> 4) + cz);
        for (int dx = -5; dx < 45; dx++) for (int dz = -8; dz < 9; dz++) {
            world.setBlock(X + dx, Y - 1, Z + dz, Blocks.stone, 0, 2);
            for (int y = 0; y < 4; y++) world.setBlockToAir(X + dx, Y + y, Z + dz);
        }
        // Plano, uma subida em trilho da camada, plano em cima e uma descida em trilho do jogo.
        for (int dx = 7; dx < 11; dx++) world.setBlock(X + dx, Y, Z, Blocks.stone, 0, 3);
        for (int dx = 0; dx < LENGTH; dx++) {
            boolean up = dx >= 7 && dx < 11;
            int y = Y + (up ? 1 : 0);
            if (dx >= 4 && dx < 10) place(X + dx, y, Z);
            else world.setBlock(X + dx, y, Z, Blocks.rail, 0, 3);
        }
    }

    private void place(int x, int y, int z) {
        world.setBlock(new BlockPos(x, y, z), rail.defaultBlockState(), 3);
    }

    private RailShape shape(int x, int y, int z) {
        BlockState state = world.getBlockState(new BlockPos(x, y, z));
        if (state.getBlock() == rail) return state.getValue(rail.getShapeProperty());
        return RailShape.values()[world.getBlockMetadata(x, y, z)];
    }

    private void connections() {
        check("trilho da camada reto ligou ao do jogo: " + shape(X + 4, Y, Z), shape(X + 4, Y, Z) == RailShape.EAST_WEST);
        check("trilho da camada subiu: " + shape(X + 6, Y, Z), shape(X + 6, Y, Z) == RailShape.ASCENDING_EAST);
        check("trilho do jogo desceu: " + shape(X + 11, Y, Z), shape(X + 11, Y, Z) == RailShape.ASCENDING_WEST);
        check(
            "trilho do jogo em cima ligou ao da camada: " + shape(X + 10, Y + 1, Z),
            shape(X + 10, Y + 1, Z) == RailShape.EAST_WEST);
        // Um da camada ao norte e um do jogo a leste: o do meio vira curva.
        place(X + 30, Y, Z - 1);
        world.setBlock(X + 31, Y, Z, Blocks.rail, 0, 3);
        world.setBlock(X + 30, Y, Z, Blocks.rail, 0, 3);
        check("curva entre os dois tipos: " + shape(X + 30, Y, Z), shape(X + 30, Y, Z) == RailShape.NORTH_EAST);
        // Um da camada, sozinho e virado para o outro lado, gira para se ligar ao do jogo posto depois.
        world.setBlock(
            new BlockPos(X + 36, Y, Z),
            rail.defaultBlockState()
                .setValue(rail.getShapeProperty(), RailShape.EAST_WEST),
            2);
        world.setBlock(X + 36, Y, Z + 1, Blocks.rail, 1, 3);
        check("o da camada girou: " + shape(X + 36, Y, Z), shape(X + 36, Y, Z) == RailShape.NORTH_SOUTH);
        check("o do jogo também: " + shape(X + 36, Y, Z + 1), shape(X + 36, Y, Z + 1) == RailShape.NORTH_SOUTH);
        check("as duas outras propriedades ficaram", world.getBlockState(new BlockPos(X + 36, Y, Z)).getBlock() == rail);
    }

    /** Compara com as contas do jogo em cada forma de trilho, nos dois tipos. */
    private void positions() {
        EntityMinecart probe = new EntityMinecartEmpty(world);
        int x = X + 25, y = Y, z = Z + 5;
        double[] inside = { 0.1, 0.5, 0.93 };
        int same = 0, total = 0;
        for (RailShape shape : RailShape.values()) for (boolean modern : new boolean[] { false, true }) {
            if (modern && !rail.getShapeProperty()
                .getPossibleValues()
                .contains(shape)) continue;
            if (modern) world.setBlock(
                new BlockPos(x, y, z),
                rail.defaultBlockState()
                    .setValue(rail.getShapeProperty(), shape),
                2);
            else world.setBlock(x, y, z, Blocks.rail, shape.ordinal(), 2);
            for (double dx : inside) for (double dz : inside) for (double dy : new double[] { 0.15, 1.05 }) {
                Vec3 ours = probe.getPos(x + dx, y + dy, z + dz);
                net.minecraft.util.Vec3 game = probe.func_70489_a(x + dx, y + dy + probe.yOffset, z + dz);
                total++;
                if (same(ours, game, probe)) same++;
                else if (total - same < 5) ServerChecks.say("getPos %s: %s e %s", shape, ours, game);
                if (!FMLCommonHandler.instance()
                    .getSide()
                    .isClient()) continue;
                for (double offset : new double[] { 0.3, -0.3 }) {
                    total++;
                    ours = probe.getPosOffs(x + dx, y + dy, z + dz, offset);
                    game = probe.func_70495_a(x + dx, y + dy + probe.yOffset, z + dz, offset);
                    if (same(ours, game, probe)) same++;
                    else if (total - same < 5) ServerChecks.say("getPosOffs %s %s: %s e %s", shape, offset, ours, game);
                }
            }
        }
        world.setBlockToAir(x, y, z);
        check("pontos do trilho iguais aos do jogo: " + same + " de " + total, same == total);
        check("fora de trilho não há ponto", probe.getPos(x, y + 0.15, z) == null);
    }

    private static boolean same(Vec3 ours, net.minecraft.util.Vec3 game, EntityMinecart cart) {
        if (ours == null || game == null) return ours == null && game == null;
        return ours.distanceTo(new Vec3(game.xCoord, game.yCoord - cart.yOffset, game.zCoord)) < 1.0E-6;
    }

    private void helpers() {
        ItemStack named = new ItemStack(Items.minecart);
        named.setStackDisplayName("Trem");
        EntityMinecart furnace = MinecartExt
            .createMinecart(world, X + 0.5, Y + 0.0625, Z + 0.5, MinecartExt.Type.FURNACE, named, null);
        check("tipo certo", furnace instanceof EntityMinecartFurnace && MinecartExt.Type.of(furnace) == MinecartExt.Type.FURNACE);
        check("pés onde pediu: " + furnace.getY(), Math.abs(furnace.getY() - Y - 0.0625) < 1.0E-6);
        check("nome do item", "Trem".equals(furnace.func_95999_t()));
        ((EntityMinecartFurnace) furnace).create$setFuel(77);
        check("combustível", ((EntityMinecartFurnace) furnace).create$getFuel() == 77);
        furnace.setHurtTime(5);
        furnace.setHurtDir(-1);
        check("balanço", furnace.getRollingAmplitude() == 5 && furnace.getRollingDirection() == -1);
        check("bloco de baixo do trilho", furnace.getCurrentRailPosition().equals(new BlockPos(X, Y - 1, Z)));
        check("velocidade fora da água", Math.abs(furnace.getMaxSpeedWithRail() - 0.4) < 1.0E-6);
        check("altura anterior", Math.abs(furnace.getPreviousY() - furnace.getY()) < 1.0E-6);

        EntityPlayer player = FakePlayerFactory.getMinecraft(world);
        boolean used = Items.minecart.onItemUse(new ItemStack(Items.minecart), player, world, X + 5, Y, Z, 1, 0, 0, 0);
        List<EntityMinecartEmpty> placed = carts();
        check("item de carrinho no trilho da camada", used && placed.size() == 1);
        placed.forEach(Entity::setDead);
        check("o trilho do jogo não mudou", LegacyRail.view(Blocks.rail) == Blocks.rail);
    }

    private List<EntityMinecartEmpty> carts() {
        List<EntityMinecartEmpty> all = new ArrayList<>();
        for (Object e : world.loadedEntityList)
            if (e instanceof EntityMinecartEmpty c && !c.isDead && c.posX > X - 10 && c.posX < X + 60) all.add(c);
        return all;
    }

    private void start() {
        cart = MinecartExt
            .createMinecart(world, X + 0.5, Y + 0.0625, Z + 0.5, MinecartExt.Type.RIDEABLE, null, null);
        world.spawnEntityInWorld(cart);
        rail.passes = 0;
    }

    private void follow() {
        cart.motionX = 0.4;
        double x = cart.posX - X;
        if (ticks % 5 == 0) path.add(String.format(Locale.ROOT, "%.1f/%.2f", x, cart.getY() - Y));
        if (x > 7.5 && x < 10.5 && Math.abs(cart.getY() - Y - 1.15) < 0.02) wentUp = true;
        if (x < LENGTH - 2 && ticks < 200) return;
        ServerChecks.say("caminho (x/altura): %s", path);
        check("o carrinho atravessou os trilhos", x >= LENGTH - 2);
        check("subiu e andou em cima", wentUp);
        check("desceu", Math.abs(cart.getY() - Y - 0.15) < 0.02);
        check("os trilhos da camada sentiram o carrinho: " + rail.passes, rail.passes > 5);
        cart.setDead();
        cart = null;
        ServerChecks.say("trilhos: %d certas, %d erradas", right, wrong);
    }
}
