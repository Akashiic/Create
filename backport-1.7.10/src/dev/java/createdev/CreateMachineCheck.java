package createdev;

import net.minecraft.entity.item.EntityMinecartEmpty;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.gen.ChunkProviderServer;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidHandler;

import com.akashic.modern.neoforge.common.NeoForge;
import com.akashic.modern.neoforge.event.tick.ServerTickEvent;

/**
 * Máquinas de verdade do Create com funis do jogo, baús e tanques, contando cada item: nada some nem se multiplica.
 * Uso: {@code CREATE=1 FICAR=60 dev/servidor.sh -Dcreatedev.machines=true}; a segunda vez confere também o que ficou
 * gravado no mundo.
 */
final class CreateMachineCheck extends CreateScript {

    /** Onde ficam as máquinas que a próxima execução confere. */
    private static final int KEPT = 40;

    private CreateMachineCheck(MinecraftServer server) {
        super(server, 220, 0);
    }

    static void run(MinecraftServer server) {
        if (!hasCreate()) {
            System.out.println("CREATEDEV máquinas: o jar não tem o Create");
            return;
        }
        CreateMachineCheck check = new CreateMachineCheck(server);
        check.plan();
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, e -> check.tick());
    }

    private IInventory hopper(int dx, int dy, int dz) {
        world.setBlock(x + dx, y + dy, z + dz, Blocks.hopper, 0, 3);
        return be(dx, dy, dz);
    }

    private void plan() {
        step(1, () -> {
            if (world.getTileEntity(x + KEPT, y, z) != null) kept("gravado: ");
            clear(-2, KEPT + 20, -4, 6, -3, 3);
        });
        depot();
        millstone();
        vault();
        basin();
        chute();
        funnels();
        tank();
        drain();
        press();
        breaking();
        unloading();
        step(0, this::keep);
    }

    private void depot() {
        IInventory[] h = new IInventory[2];
        step(80, () -> {
            put(0, 0, 0, "create:depot");
            h[0] = hopper(0, 1, 0);
            h[0].setInventorySlotContents(0, new ItemStack(Items.apple, 5));
        });
        step(80, () -> {
            same("depósito: chegaram as maçãs do funil", 5, count(h[0], Items.apple) + inside(0, 0, 0, Items.apple));
            check("depósito: recebeu do funil", inside(0, 0, 0, Items.apple) > 0);
            h[1] = hopper(0, -1, 0);
        });
        step(1, () -> same("depósito: o funil de baixo levou todas", 5, count(h[1], Items.apple)));
    }

    private void millstone() {
        IInventory[] h = new IInventory[2];
        step(10, () -> {
            put(6, -1, 1, "create:creative_motor[facing=up]");
            put(6, 0, 1, "create:cogwheel[axis=y]");
            put(6, 0, 0, "create:millstone");
        });
        step(400, () -> {
            float speed = CreateScript.<Float>call(be(6, 0, 0), "getSpeed");
            same("mó: gira pela engrenagem, ao contrário", 16F, Math.abs(speed));
            call(get(be(6, -1, 1), "generatedSpeed"), "setValue", 256);
            h[0] = hopper(6, 1, 0);
            h[0].setInventorySlotContents(0, new ItemStack(Items.wheat, 3));
            h[1] = hopper(6, -1, 0);
        });
        step(1, () -> {
            same("mó: o motor mudou de velocidade", 256F, Math.abs(CreateScript.<Float>call(be(6, 0, 0), "getSpeed")));
            same("mó: o trigo acabou", 0, count(h[0], Items.wheat) + inside(6, 0, 0, Items.wheat));
            int flour = count(h[1], item("create:wheat_flour"));
            check("mó: saíram de 3 a 9 farinhas pelo funil: " + flour, flour >= 3 && flour <= 9);
            same("mó: o funil não levou trigo sem moer", 0, count(h[1], Items.wheat));
        });
    }

    private void vault() {
        IInventory[] h = new IInventory[2];
        step(200, () -> {
            for (int i = 0; i < 3; i++) put(12 + i, 0, 0, "create:item_vault[axis=x]");
            h[0] = hopper(12, 1, 0);
            h[0].setInventorySlotContents(0, new ItemStack(Items.bone, 20));
        });
        step(200, () -> {
            same("cofre: recebeu tudo", 20, inside(12, 0, 0, Items.bone));
            same("cofre: os três blocos são um só", 20, inside(14, 0, 0, Items.bone));
            IInventory seen = be(13, 0, 0);
            same("cofre: 20 espaços por bloco", 60, seen.getSizeInventory());
            h[1] = hopper(14, -1, 0);
        });
        step(1, () -> {
            same("cofre: saiu tudo pelo outro bloco", 20, count(h[1], Items.bone));
            same("cofre: ficou vazio", 0, inside(12, 0, 0, Items.bone));
        });
    }

    private void basin() {
        IInventory[] h = new IInventory[1];
        step(100, () -> {
            put(18, 0, 0, "create:basin");
            h[0] = hopper(18, 1, 0);
            h[0].setInventorySlotContents(0, new ItemStack(Items.bone, 6));
        });
        step(1, () -> {
            same("bacia: recebeu tudo", 6, inside(18, 0, 0, Items.bone));
            int wrong = 0;
            ISidedInventory seen = be(18, 0, 0);
            for (int side = 0; side < 6; side++) wrong += seen.getAccessibleSlotsFromSide(side).length == 18 ? 0 : 1;
            same("bacia: 18 espaços em todos os lados", 0, wrong);
        });
    }

    private void chute() {
        IInventory[] h = new IInventory[1];
        step(200, () -> {
            world.setBlock(x + 24, y - 2, z, Blocks.chest, 0, 3);
            for (int dy = -1; dy <= 1; dy++) put(24, dy, 0, "create:chute");
            h[0] = hopper(24, 2, 0);
            h[0].setInventorySlotContents(0, new ItemStack(Items.apple, 10));
        });
        step(1, () -> {
            IInventory chest = be(24, -2, 0);
            same("calha: tudo desceu para o baú", 10, count(chest, Items.apple));
            same("calha: nada caiu no caminho", 0, dropped(24, 0, 0, 3, Items.apple));
        });
    }

    private void funnels() {
        step(160, () -> {
            // Tira do baú de cima, para baixo, e põe no baú de baixo.
            world.setBlock(x + 30, y + 3, z, Blocks.chest, 0, 3);
            CreateScript.<IInventory>cast(be(30, 3, 0))
                .setInventorySlotContents(4, new ItemStack(Items.bone, 7));
            put(30, 2, 0, "create:brass_funnel[facing=down,extracting=true]");
            put(30, -1, 0, "create:andesite_funnel[facing=up,extracting=false]");
            world.setBlock(x + 30, y - 2, z, Blocks.chest, 0, 3);
        });
        step(1, () -> {
            IInventory from = be(30, 3, 0), to = be(30, -2, 0);
            same("funil do Create: esvaziou o baú", 0, count(from, Items.bone));
            same("funil do Create: encheu o outro", 7, count(to, Items.bone) + dropped(30, 0, 0, 4, Items.bone));
            check("funil do Create: recolheu do ar", count(to, Items.bone) > 0);
        });
    }

    private void tank() {
        step(5, () -> {
            for (int dy = 0; dy < 2; dy++) put(6, dy, -3, "create:fluid_tank");
        });
        step(1, () -> {
            IFluidHandler top = be(6, 1, -3), bottom = be(6, 0, -3);
            FluidStack plenty = new FluidStack(FluidRegistry.WATER, 100000);
            same("tanque: cabem 8 baldes por bloco", 16000, top.fill(ForgeDirection.UP, plenty, true));
            same("tanque: cheio não aceita mais", 0, bottom.fill(ForgeDirection.UP, plenty, true));
            same("tanque: sai lava? não", null, bottom.drain(ForgeDirection.DOWN, new FluidStack(FluidRegistry.LAVA, 1), true));
            same("tanque: tira pelo outro bloco", 5000, bottom.drain(ForgeDirection.DOWN, 5000, true).amount);
            same("tanque: sobram 11 baldes", 11000, top.getTankInfo(ForgeDirection.UP)[0].fluid.amount);
        });
    }

    private void drain() {
        IInventory[] h = new IInventory[1];
        step(100, () -> {
            put(12, 0, -3, "create:item_drain");
            h[0] = hopper(12, 1, -3);
            h[0].setInventorySlotContents(0, new ItemStack(Items.water_bucket));
        });
        step(1, () -> {
            same("ralo: o balde de água foi embora", 0, count(h[0], Items.water_bucket) + inside(12, 0, -3, Items.water_bucket));
            IFluidHandler tank = be(12, 0, -3);
            FluidStack got = tank.getTankInfo(ForgeDirection.DOWN)[0].fluid;
            same("ralo: a água ficou", 1000, got == null ? 0 : got.amount);
            same("ralo: um balde vazio", 1, inside(12, 0, -3, Items.bucket) + dropped(12, 0, -3, 4, Items.bucket));
        });
    }

    private void press() {
        step(200, () -> {
            put(18, 0, -3, "create:depot");
            put(18, 2, -3, "create:mechanical_press[facing=north]");
            // O eixo da prensa segue a frente dela.
            put(18, 2, -4, "create:creative_motor[facing=south]");
            call(get(be(18, 2, -4), "generatedSpeed"), "setValue", 256);
            CreateScript.<IInventory>cast(be(18, 0, -3))
                .setInventorySlotContents(0, new ItemStack(Items.iron_ingot, 4));
        });
        step(1, () -> {
            same("prensa: gira", 256F, Math.abs(CreateScript.<Float>call(be(18, 2, -3), "getSpeed")));
            same("prensa: quatro chapas", 4, inside(18, 0, -3, item("create:iron_sheet")));
            same("prensa: nenhum lingote", 0, inside(18, 0, -3, Items.iron_ingot));
        });
    }

    private void breaking() {
        step(5, () -> {
            put(24, 0, -3, "create:item_vault[axis=x]");
            put(26, 0, -3, "create:basin");
        });
        step(5, () -> {
            CreateScript.<IInventory>cast(be(24, 0, -3))
                .setInventorySlotContents(3, new ItemStack(Items.bone, 33));
            CreateScript.<IInventory>cast(be(26, 0, -3))
                .setInventorySlotContents(0, new ItemStack(Items.apple, 12));
            world.func_147480_a(x + 24, y, z - 3, true);
            world.func_147480_a(x + 26, y, z - 3, true);
        });
        step(1, () -> {
            same("quebrar o cofre solta tudo", 33, dropped(24, 0, -3, 4, Items.bone));
            same("e o próprio cofre", 1, dropped(24, 0, -3, 4, item("create:item_vault")));
            same("quebrar a bacia solta tudo", 12, dropped(26, 0, -3, 4, Items.apple));
            same("e a própria bacia", 1, dropped(26, 0, -3, 4, item("create:basin")));
        });
    }

    // Chunk que sai da memória e volta

    private void unloading() {
        int far = 1600;
        TileEntity[] before = new TileEntity[1];
        EntityMinecartEmpty[] cart = new EntityMinecartEmpty[1];
        step(5, () -> {
            world.getChunkFromBlockCoords(x + far, z);
            put(far, 0, 0, "create:item_vault[axis=x]");
            put(far + 1, 0, 0, "create:fluid_tank");
            put(far + 2, 0, 0, "create:creative_motor[facing=up]");
            put(far + 2, 1, 0, "create:shaft[axis=y]");
            cart[0] = spawn(new EntityMinecartEmpty(world), far + 0.5, 3, 0.5);
        });
        step(60, () -> {
            CreateScript.<IInventory>cast(be(far, 0, 0))
                .setInventorySlotContents(7, new ItemStack(Items.bone, 11));
            CreateScript.<IFluidHandler>cast(be(far + 1, 0, 0))
                .fill(ForgeDirection.UP, new FluidStack(FluidRegistry.WATER, 3000), true);
            call(get(be(far + 2, 0, 0), "generatedSpeed"), "setValue", 48);
            check("o Create acompanha o carrinho", knows(cart[0]));
            before[0] = be(far, 0, 0);
            ChunkProviderServer chunks = world.theChunkProviderServer;
            chunks.unloadChunksIfNotNearSpawn(x + far >> 4, z >> 4);
            chunks.unloadChunksIfNotNearSpawn(x + far + 2 >> 4, z >> 4);
        });
        step(20, () -> {
            check("o chunk saiu da memória", !world.theChunkProviderServer.chunkExists(x + far >> 4, z >> 4));
            check("e a máquina soube", before[0].isInvalid() || CreateScript.<Boolean>call(before[0], "isChunkUnloaded"));
            check("o Create largou o carrinho", !knows(cart[0]));
            world.getChunkFromBlockCoords(x + far, z);
            world.getChunkFromBlockCoords(x + far + 2, z);
        });
        step(1, () -> {
            check("é outra máquina", be(far, 0, 0) != null && be(far, 0, 0) != before[0]);
            same("os ossos voltaram", 11, inside(far, 0, 0, Items.bone));
            IFluidHandler tank = be(far + 1, 0, 0);
            FluidStack got = tank.getTankInfo(ForgeDirection.UP)[0].fluid;
            same("a água voltou", 3000, got == null ? 0 : got.amount);
            same("o motor voltou na mesma velocidade", 48F, CreateScript.<Float>call(be(far + 2, 0, 0), "getSpeed"));
            same("e o eixo gira com ele", 48F, CreateScript.<Float>call(be(far + 2, 1, 0), "getSpeed"));
            clear(far - 1, far + 4, -1, 4, -1, 1);
        });
    }

    private boolean knows(EntityMinecartEmpty cart) {
        java.util.Map<?, ?> carts = call(
            get(type("content.contraptions.minecart.capability.CapabilityMinecartController"), "loadedMinecartsByUUID"),
            "get",
            world);
        return carts.containsKey(cart.getUniqueID());
    }

    // De uma execução para a outra

    private void keep() {
        clear(-2, 34, -4, 6, -4, 3);
        put(KEPT, 0, 0, "create:depot");
        CreateScript.<IInventory>cast(be(KEPT, 0, 0))
            .setInventorySlotContents(0, new ItemStack(Items.apple, 9));
        for (int i = 0; i < 3; i++) put(KEPT + 2 + i, 0, 0, "create:item_vault[axis=x]");
        for (int i = 0; i < 2; i++) put(KEPT + 6, i, 0, "create:fluid_tank");
        put(KEPT + 8, 0, 0, "create:creative_motor[facing=up]");
        put(KEPT + 8, 1, 0, "create:cogwheel[axis=y]");
        put(KEPT + 9, 1, 0, "create:cogwheel[axis=y]");
        put(KEPT + 11, 0, 0, "create:millstone");
        put(KEPT + 13, 0, 0, "create:basin");
        call(get(be(KEPT + 8, 0, 0), "generatedSpeed"), "setValue", 48);
        CreateScript.<IInventory>cast(be(KEPT + 11, 0, 0))
            .setInventorySlotContents(0, new ItemStack(Items.wheat, 5));
        CreateScript.<IInventory>cast(be(KEPT + 13, 0, 0))
            .setInventorySlotContents(0, new ItemStack(Items.bone, 4));
        CreateScript.<IFluidHandler>cast(be(KEPT + 13, 0, 0))
            .fill(ForgeDirection.UP, new FluidStack(FluidRegistry.LAVA, 750), true);
        step(1, () -> {
            CreateScript.<IInventory>cast(be(KEPT + 3, 0, 0))
                .setInventorySlotContents(45, new ItemStack(Items.bone, 21));
            CreateScript.<IFluidHandler>cast(be(KEPT + 6, 0, 0))
                .fill(ForgeDirection.UP, new FluidStack(FluidRegistry.WATER, 12345), true);
        });
        step(0, () -> kept("antes de gravar: "));
    }

    private void kept(String when) {
        same(when + "depósito", 9, inside(KEPT, 0, 0, Items.apple));
        for (int i = 0; i < 3; i++) same(when + "cofre, bloco " + i, 21, inside(KEPT + 2 + i, 0, 0, Items.bone));
        same(when + "lugar no cofre", 21, count(CreateScript.<IInventory>cast(be(KEPT + 2, 0, 0)), Items.bone));
        IFluidHandler tank = be(KEPT + 6, 1, 0);
        FluidStack water = tank.getTankInfo(ForgeDirection.UP)[0].fluid;
        same(when + "tanque de dois blocos", 12345, water == null ? 0 : water.amount);
        same(when + "motor", 48F, CreateScript.<Float>call(be(KEPT + 8, 0, 0), "getSpeed"));
        same(when + "engrenagem", 48F, CreateScript.<Float>call(be(KEPT + 8, 1, 0), "getSpeed"));
        same(when + "engrenagem vizinha", -48F, CreateScript.<Float>call(be(KEPT + 9, 1, 0), "getSpeed"));
        same(when + "mó parada", 5, inside(KEPT + 11, 0, 0, Items.wheat));
        same(when + "bacia", 4, inside(KEPT + 13, 0, 0, Items.bone));
        FluidStack lava = CreateScript.<IFluidHandler>cast(be(KEPT + 13, 0, 0))
            .getTankInfo(ForgeDirection.UP)[0].fluid;
        same(when + "lava na bacia", 750, lava == null ? 0 : lava.amount);
    }
}
