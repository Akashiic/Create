package createdev;

import static createdev.ServerChecks.say;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

import net.minecraft.block.Block;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.item.EntityMinecartEmpty;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntityCommandBlock;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayer;

import com.akashic.modern.commands.CommandSourceStack;
import com.akashic.modern.commands.Commands;
import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.CommandDispatcher;

import cpw.mods.fml.common.FMLCommonHandler;

/** Manda os comandos do Create pelo mesmo caminho do chat do 1.7.10 e confere a resposta e o que mudou no mundo. */
final class CommandCheck {

    private static final int Y = 5;

    private final WorldServer world;
    private final MinecraftServer server = MinecraftServer.getServer();
    private final List<String> heard = new ArrayList<>();
    private int passed, failed;

    private CommandCheck(WorldServer world) {
        this.world = world;
    }

    /** Registra os comandos do Create, enquanto o mod ainda não os registra sozinho. */
    static void register(MinecraftServer server) {
        if (server.getCommandManager()
            .getCommands()
            .containsKey("create")) return;
        Commands.startServer(server, dispatcher -> {
            try {
                Method register = Class.forName("com.simibubi.create.infrastructure.command.AllCommands")
                    .getMethod("register", CommandDispatcher.class);
                register.invoke(null, dispatcher);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        });
    }

    /** As duas colas que a conferência deixa no mundo. */
    private static final List<String> GLUE = List
        .of("box[0.0, 5.0, 0.0 -> 3.0, 7.0, 3.0]", "box[0.0, 8.0, 0.0 -> 3.0, 10.0, 3.0]");

    static void run(WorldServer world) {
        new CommandCheck(world).all();
    }

    private final ICommandSender operator = new ICommandSender() {

        @Override
        public String getCommandSenderName() {
            return "Conferente";
        }

        @Override
        public IChatComponent func_145748_c_() {
            return new ChatComponentText("Conferente");
        }

        @Override
        public void addChatMessage(IChatComponent message) {
            heard.add(message.getUnformattedText());
        }

        @Override
        public boolean canCommandSenderUseCommand(int level, String command) {
            return true;
        }

        @Override
        public ChunkCoordinates getPlayerCoordinates() {
            return new ChunkCoordinates(0, Y, 0);
        }

        @Override
        public World getEntityWorld() {
            return world;
        }
    };

    private void expect(ICommandSender sender, String command, String answer) {
        heard.clear();
        server.getCommandManager()
            .executeCommand(sender, command);
        String got = String.join(" / ", heard);
        check(
            Pattern.compile(answer)
                .matcher(got)
                .find(),
            command + " respondeu: " + got);
    }

    private void check(boolean ok, String what) {
        if (ok) passed++;
        else failed++;
        say("%s %s", ok ? "ok" : "ERRADO", what);
    }

    private void complete(String typed, String... wanted) {
        List<?> got = server.getCommandManager()
            .getPossibleCommands(operator, typed);
        boolean ok = got != null;
        for (String w : wanted) ok = ok && got.contains(w);
        check(ok, "Tab em \"" + typed + "\": " + got);
    }

    private void all() {
        for (int x = -16; x <= 16; x++) for (int z = -16; z <= 16; z++) for (int y = Y; y < Y + 6; y++)
            world.setBlock(x, y, z, Blocks.air, 0, 2);
        // Na segunda vez no mesmo mundo, a cola da primeira tem de ter voltado do disco.
        List<Entity> saved = glue();
        if (Boolean.getBoolean("createdev.restarted"))
            check(boxes(saved).equals(GLUE), "cola depois de reiniciar o servidor: " + boxes(saved));
        saved.forEach(world::removePlayerEntityDangerously);
        cloning();
        commandBlocks();
        errors();
        entities();
        coupling();
        completions();
        say("comandos: %d certos, %d errados", passed, failed);
    }

    private void cloning() {
        world.setBlock(0, Y, 0, Blocks.chest, 5, 2);
        world.setBlockMetadataWithNotify(0, Y, 0, 5, 2);
        ((IInventory) world.getTileEntity(0, Y, 0)).setInventorySlotContents(3, new ItemStack(Items.diamond, 7));
        world.setBlock(1, Y, 0, Blocks.stone_stairs, 6, 2);
        world.setBlock(2, Y, 0, Blocks.wool, 14, 2);
        expect(operator, "/create clone", "Clones all blocks");
        expect(operator, "/create clone 0 5 0 2 5 0 5 6 5", "cloned 3 Blocks.*applied glue 0 times");
        check(same(5, Y + 1, 5, Blocks.chest, 5), "baú clonado olha para o mesmo lado");
        IInventory chest = world.getTileEntity(5, Y + 1, 5) instanceof IInventory i ? i : null;
        ItemStack kept = chest == null ? null : chest.getStackInSlot(3);
        check(kept != null && kept.getItem() == Items.diamond && kept.stackSize == 7, "baú clonado tem " + kept);
        check(same(6, Y + 1, 5, Blocks.stone_stairs, 6), "escada clonada");
        check(same(7, Y + 1, 5, Blocks.wool, 14), "lã clonada");
        expect(operator, "/create clone ~ ~ ~ ~2 ~ ~ ~ ~1 ~8", "cloned 3 Blocks");
        check(same(2, Y + 1, 8, Blocks.wool, 14), "posições com til");
        expect(operator, "/create clone 0 5 0 2 5 0 -5 6 -5 skipBlocks", "^Successfully applied glue 0 times");
        check(world.isAirBlock(-5, Y + 1, -5), "skipBlocks não copia blocos");
        expect(operator, "/create clone -16 0 -16 15 40 15 -16 60 -16", "41984");
        expect(operator, "/create clone 0 5 0 1 5 1 900000 5 900000", ".");
        expect(operator, "/create glue 0 5 0 2 6 2", "^$");
        expect(operator, "/create clone 0 5 0 2 6 2 0 8 0", "applied glue 1 times");
        List<String> boxes = boxes(glue());
        check(boxes.equals(GLUE), "cola posta e clonada: " + boxes);
    }

    private List<Entity> glue() {
        List<Entity> found = new ArrayList<>();
        for (Object o : world.loadedEntityList)
            if (o instanceof Entity e && "create:super_glue".equals(EntityList.getEntityString(e))) found.add(e);
        return found;
    }

    private static List<String> boxes(List<Entity> entities) {
        return entities.stream()
            .map(e -> e.boundingBox.toString())
            .sorted()
            .toList();
    }

    private boolean same(int x, int y, int z, Block block, int meta) {
        return world.getBlock(x, y, z) == block && world.getBlockMetadata(x, y, z) == meta;
    }

    private void commandBlocks() {
        world.setBlock(0, Y, 4, Blocks.command_block, 0, 2);
        ((TileEntityCommandBlock) world.getTileEntity(0, Y, 4)).func_145993_a()
            .func_145752_a("say oi mundo");
        expect(operator, "/create util replaceInCommandBlocks 0 5 4 1 5 4 \"oi mundo\" tchau", "Replaced occurrences in 1 blocks");
        String now = ((TileEntityCommandBlock) world.getTileEntity(0, Y, 4)).func_145993_a()
            .func_145753_i();
        check(now.equals("say tchau"), "bloco de comando agora diz: " + now);
        expect(operator, "/create u replaceInCommandBlocks 0 5 4 1 5 4 nada x", "Couldn't find \"nada\" anywhere");
        expect(operator, "/c util replaceInCommandBlocks 0 5 4 1 5 4 nada x", "Couldn't find \"nada\" anywhere");
    }

    private void errors() {
        expect(operator, "/create", "HERE|<--");
        expect(operator, "/create naoexiste", "<--");
        expect(operator, "/create clone 0 5", "<--");
        expect(operator, "/create clone a b c", "<--");
        expect(operator, "/create debuginfo", ".");
        FakePlayer guest = new FakePlayer(world, new GameProfile(new UUID(1, 1), "Visita")) {

            @Override
            public void addChatMessage(IChatComponent message) {
                heard.add(message.getUnformattedText());
            }

            @Override
            public boolean canCommandSenderUseCommand(int level, String command) {
                return level == 0;
            }
        };
        expect(guest, "/create clone 0 5 0 1 5 1 5 6 5", "<--");
        List<?> offered = server.getCommandManager()
            .getPossibleCommands(guest, "create ");
        check(offered != null && !offered.contains("clone"), "Tab de quem não é operador: " + offered);
    }

    private void entities() {
        EntityPig pig = new EntityPig(world);
        pig.setPosition(3.5, Y, 3.5);
        world.spawnEntityInWorld(pig);
        EntityMinecartEmpty cart = new EntityMinecartEmpty(world, 5.5, Y, 3.5);
        world.spawnEntityInWorld(cart);
        expect(operator, "/create passenger @e[type=pig,limit=1,sort=nearest] @e[type=minecart,limit=1,sort=nearest]", "^$");
        check(pig.ridingEntity == cart, "porco montou no carrinho: " + pig.ridingEntity);
        expect(operator, "/create passenger @e[type=boat] " + cart.getUniqueID(), ".");
        expect(operator, "/create coupling add " + cart.getUniqueID() + " " + pig.getUniqueID(), "Only Minecarts can be coupled");
        expect(operator, "/create coupling removeAll " + cart.getUniqueID(), "no Couplings Attached");
        expect(operator, "/create trains", ".");
        expect(operator, "/create train remove " + new UUID(7, 7), "No Train with id");
        pig.setDead();
        cart.setDead();
    }

    /** Dois carrinhos num trilho, acoplados pelo comando: o puxado segue o outro, e solto fica para trás. */
    private void coupling() {
        // Sem os chunks em volta, o jogo não move entidade nenhuma.
        for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) world.getChunkFromChunkCoords(x, z);
        List<EntityMinecartEmpty> carts = carts();
        if (Boolean.getBoolean("createdev.restarted")) {
            tick(2);
            check(carts.size() == 2, "carrinhos que voltaram do disco: " + carts.size());
            if (carts.size() == 2) {
                double gap = pull(carts.get(0), carts.get(1));
                check(Math.abs(gap - 3) < 0.5, "acoplados depois de reiniciar, a " + gap + " blocos");
                expect(operator, "/create coupling removeAll " + carts.get(0).getUniqueID(), "Removed 1 couplings");
            }
        }
        carts.forEach(Entity::setDead);
        for (int x = -15; x <= 15; x++) {
            world.setBlock(x, Y - 1, 12, Blocks.stone, 0, 2);
            world.setBlock(x, Y, 12, Blocks.rail, 1, 2);
        }
        EntityMinecartEmpty first = new EntityMinecartEmpty(world, -5.5, Y + 0.5, 12.5);
        EntityMinecartEmpty second = new EntityMinecartEmpty(world, -8.5, Y + 0.5, 12.5);
        world.spawnEntityInWorld(first);
        world.spawnEntityInWorld(second);
        tick(3);
        String both = first.getUniqueID() + " " + second.getUniqueID();
        expect(operator, "/create coupling remove " + both, "no Couplings Attached");
        expect(operator, "/create coupling add " + both, "^$");
        double gap = pull(first, second);
        check(first.posX > -4 && Math.abs(gap - 3) < 0.5, "acoplado, o de trás segue a " + gap + " blocos, em x=" + first.posX);
        expect(operator, "/create coupling remove " + both, "^$");
        gap = pull(first, second);
        check(gap > 3.5, "solto, o de trás ficou a " + gap + " blocos");
        expect(operator, "/create coupling removeAll " + first.getUniqueID(), "no Couplings Attached");
        first.setPosition(-5.5, Y + 0.5, 12.5);
        second.setPosition(-8.5, Y + 0.5, 12.5);
        first.motionX = second.motionX = 0;
        expect(operator, "/create coupling add " + both, "^$");
    }

    private double pull(Entity first, Entity second) {
        second.motionX = 0;
        first.motionX = 0.3;
        tick(20);
        return first.posX - second.posX;
    }

    private List<EntityMinecartEmpty> carts() {
        List<EntityMinecartEmpty> found = new ArrayList<>();
        for (Object o : world.loadedEntityList) if (o instanceof EntityMinecartEmpty e && !e.isDead) found.add(e);
        found.sort((a, b) -> Double.compare(b.posX, a.posX));
        return found;
    }

    private void tick(int times) {
        for (int i = 0; i < times; i++) {
            FMLCommonHandler.instance()
                .onPreWorldTick(world);
            world.updateEntities();
            FMLCommonHandler.instance()
                .onPostWorldTick(world);
        }
    }

    private void completions() {
        complete("create ", "clone", "glue", "passenger", "coupling", "util", "u", "highlight", "train", "trains");
        complete("create cl", "clone");
        complete("create clone ", "~");
        complete("create coupling ", "add", "remove", "removeAll");
        complete("create util ", "replaceInCommandBlocks");
        complete("create passenger @", "@e", "@p");
        complete("c cl", "clone");
    }
}
