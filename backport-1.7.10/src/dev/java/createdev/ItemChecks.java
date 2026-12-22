package createdev;

import java.util.List;
import java.util.UUID;

import net.minecraft.block.Block;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.world.item.HoneycombItem;
import com.akashic.modern.world.level.block.WeatheringCopper;
import com.mojang.authlib.GameProfile;

/** Confere no servidor o que os itens do port fazem no corpo, na mesa de encantar, no chão e na boca. */
final class ItemChecks {

    private ItemChecks() {}

    static ItemStack stack(String name) {
        return new ItemStack((Item) Item.itemRegistry.getObject("create:" + name));
    }

    static void run() {
        WorldServer world = MinecraftServer.getServer().worldServers[0];
        enchantments();
        attributes(world);
        fire(world);
        food(world);
        armor(world);
        // Quem conta os efeitos é o item de teste.
        if (!RealItemCheck.REAL) useEffects(world);
        copper(world);
        WorkstationChecks.run(world, new Tester(world));
        Prova.resumo("itens");
        if (RealItemCheck.REAL) RealItemCheck.run();
    }

    private static Enchantment enchantment(String name) {
        return BuiltInRegistries.ENCHANTMENT.get(new ResourceLocation(name))
            .legacy();
    }

    private static void enchant(String item, String enchantment, boolean anvil, boolean table) {
        Enchantment e = enchantment(enchantment);
        Prova.igual(enchantment + " na bigorna em " + item, e.canApply(stack(item)), anvil);
        Prova.igual(enchantment + " na mesa em " + item, e.canApplyAtEnchantingTable(stack(item)), table);
    }

    private static void enchantments() {
        for (String e : List.of("protection", "fire_protection", "unbreaking")) for (String part : List
            .of("cardboard_helmet", "cardboard_chestplate", "cardboard_leggings", "cardboard_boots")) enchant(part, e, true, true);
        enchant("cardboard_helmet", "respiration", true, true);
        enchant("cardboard_chestplate", "respiration", false, false);
        enchant("cardboard_boots", "feather_falling", true, true);
        enchant("cardboard_helmet", "feather_falling", false, false);
        enchant("cardboard_helmet", "thorns", true, false);
        enchant("cardboard_chestplate", "thorns", true, true);
        enchant("cardboard_helmet", "sharpness", false, false);
        for (String e : List.of("power", "punch", "flame", "unbreaking")) enchant("potato_cannon", e, true, true);
        // O do Create recusa este encantamento.
        enchant("potato_cannon", "infinity", !RealItemCheck.REAL, !RealItemCheck.REAL);
        enchant("potato_cannon", "efficiency", false, false);
        enchant("bar_of_chocolate", "unbreaking", false, false);
        // Sem dono no port: seguem as regras do 1.7.10.
        Prova.igual("espada do jogo", enchantment("sharpness").canApply(new ItemStack(Items.iron_sword)), true);
        ItemStack helmet = stack("cardboard_helmet");
        helmet.addEnchantment(enchantment("respiration"), 2);
        Prova.igual(
            "nível lido pelo jogo",
            EnchantmentHelper.getEnchantmentLevel(enchantment("respiration").effectId, helmet),
            2);
        List<?> offers = EnchantmentHelper.buildEnchantmentList(new java.util.Random(7), stack("cardboard_boots"), 30);
        System.out.println("CREATEDEV mesa, botas, nível 30: " + offers.stream()
            .map(o -> ((net.minecraft.enchantment.EnchantmentData) o).enchantmentobj.getName())
            .toList());
    }

    private static double resistance(WorldServer world, int slot, ItemStack stack) {
        EntityZombie zombie = new EntityZombie(world);
        zombie.setPosition(0.5, 200, 0.5);
        zombie.setCurrentItemOrArmor(slot, stack);
        zombie.onUpdate();
        return Math.round(
            zombie.getEntityAttribute(SharedMonsterAttributes.knockbackResistance)
                .getAttributeValue() * 1000)
            / 1000D;
    }

    private static void attributes(WorldServer world) {
        Prova.igual("resistência com as botas nos pés", resistance(world, 1, stack("netherite_diving_boots")), 0.1);
        Prova.igual("resistência com as botas na mão", resistance(world, 0, stack("netherite_diving_boots")), 0D);
        EntityZombie zombie = new EntityZombie(world);
        double bare = zombie.getEntityAttribute(SharedMonsterAttributes.attackDamage)
            .getAttributeValue();
        zombie.setPosition(0.5, 200, 0.5);
        zombie.setCurrentItemOrArmor(0, stack("cardboard_sword"));
        zombie.onUpdate();
        Prova.igual(
            "dano somado pela espada",
            zombie.getEntityAttribute(SharedMonsterAttributes.attackDamage)
                .getAttributeValue() - bare,
            RealItemCheck.REAL ? 5D : 3D);
        zombie.setCurrentItemOrArmor(0, null);
        zombie.onUpdate();
        Prova.igual(
            "dano sem a espada",
            zombie.getEntityAttribute(SharedMonsterAttributes.attackDamage)
                .getAttributeValue(),
            bare);
    }

    private static void fire(WorldServer world) {
        EntityItem plain = new EntityItem(world, 0.5, 200, 0.5, stack("cardboard_boots"));
        plain.attackEntityFrom(DamageSource.inFire, 5);
        Prova.igual("item comum queima", plain.isDead, true);
        EntityItem proof = new EntityItem(world, 0.5, 200, 0.5, stack("netherite_diving_boots"));
        proof.attackEntityFrom(DamageSource.inFire, 5);
        Prova.igual("item de netherita resiste", proof.isDead, false);

        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) for (int y = 199; y <= 203; y++) {
            boolean wall = Math.abs(x) == 2 || Math.abs(z) == 2 || y == 199;
            Block block = wall ? Blocks.stone : y <= 201 ? Blocks.lava : Blocks.air;
            world.setBlock(x, y, z, block, 0, 2);
        }
        proof.setPosition(0.5, 200.2, 0.5);
        proof.motionX = proof.motionY = proof.motionZ = 0;
        double top = 0;
        for (int i = 0; i < 400; i++) {
            proof.onUpdate();
            top = Math.max(top, proof.posY);
        }
        Prova.igual("item de netherita sobrevive na lava", proof.isDead, false);
        Prova.igual("não pega fogo", proof.isBurning(), false);
        System.out.println("CREATEDEV na lava: altura " + proof.posY + ", a maior " + top + ", de 200.2");
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++)
            for (int y = 199; y <= 203; y++) world.setBlock(x, y, z, Blocks.air, 0, 2);
    }

    private static ItemStack eat(EntityPlayer player, ItemStack stack) {
        player.inventory.setInventorySlotContents(player.inventory.currentItem, stack);
        ItemStack after = stack.useItemRightClick(player.worldObj, player);
        if (!player.isUsingItem()) return null;
        Prova.igual("duração de comer", stack.getMaxItemUseDuration(),
            RealItemCheck.REAL && stack.getItem() == stack("builders_tea").getItem() ? 42 : 32);
        player.clearItemInUse();
        return after.onFoodEaten(player.worldObj, player);
    }

    /** O método que muda a fome direto só existe no cliente. */
    private static void hunger(EntityPlayer player, int level) {
        NBTTagCompound saved = new NBTTagCompound();
        saved.setInteger("foodLevel", level);
        player.getFoodStats()
            .readNBT(saved);
    }

    private static void food(WorldServer world) {
        EntityPlayer player = new Tester(world);
        player.capabilities.disableDamage = false;
        hunger(player, 20);
        Prova.igual("chocolate de barriga cheia", eat(player, stack("bar_of_chocolate")), null);
        hunger(player, 10);
        ItemStack chocolate = stack("bar_of_chocolate");
        chocolate.stackSize = 3;
        ItemStack left = eat(player, chocolate);
        Prova.igual("fome depois do chocolate", player.getFoodStats()
            .getFoodLevel(), 16);
        Prova.igual("chocolates que sobram", left == null ? null : left.stackSize, 2);
        hunger(player, 20);
        ItemStack bottle = eat(player, stack("builders_tea"));
        Prova.igual("chá deixa a garrafa", bottle == null ? null : bottle.getItem(), Items.glass_bottle);
        Prova.igual("chá dá pressa", player.isPotionActive(Potion.digSpeed), true);
        player.clearActivePotions();
        player.inventory.clearInventory(null, -1);
    }

    private static void armor(WorldServer world) {
        EntityPlayer player = new Tester(world);
        String[] parts = { "boots", "leggings", "chestplate", "helmet" };
        for (int i = 0; i < 4; i++) {
            ItemStack part = stack("cardboard_" + parts[i]);
            Prova.igual(
                "vestir " + parts[i],
                part.getItem()
                    .isValidArmor(part, 3 - i, player),
                true);
            Prova.igual(
                "não vestir em outro lugar: " + parts[i],
                part.getItem()
                    .isValidArmor(part, i, player),
                false);
            player.inventory.armorInventory[i] = part;
        }
        Prova.igual("pontos de armadura", player.getTotalArmorValue(), 4);
        player.inventory.clearInventory(null, -1);
    }

    private static int effects(EntityPlayer player, ItemStack stack) {
        player.inventory.setInventorySlotContents(player.inventory.currentItem, stack);
        TestItems.effects = 0;
        player.setItemInUse(stack, stack.getMaxItemUseDuration());
        for (int i = 0; i < 40 && player.isUsingItem(); i++) player.onUpdate();
        player.clearItemInUse();
        return TestItems.effects;
    }

    private static void useEffects(WorldServer world) {
        EntityPlayer player = new Ticking(world);
        // 32 tiques: de quatro em quatro a partir do oitavo, mais os do fim.
        Prova.igual("efeitos no ritmo do jogo", effects(player, stack("sweet_roll")), 7);
        Prova.igual("efeitos a cada tique", effects(player, stack("honeyed_apple")), 33);
        player.inventory.clearInventory(null, -1);
    }

    private static String click(EntityPlayer player, ItemStack stack) {
        player.inventory.setInventorySlotContents(player.inventory.currentItem, stack);
        PlayerInteractEvent event = ForgeEventFactory.onPlayerInteract(
            player,
            PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK,
            0,
            200,
            0,
            1,
            player.worldObj);
        ItemStack left = player.inventory.getCurrentItem();
        String name = Block.blockRegistry.getNameForObject(player.worldObj.getBlock(0, 200, 0));
        return name.substring(name.indexOf(':') + 1) + (event.isCanceled() ? " usado " : " parado ")
            + (left == null ? "nada" : left.stackSize + "/" + left.getItemDamage());
    }

    /** Os degraus da oxidação e a cera vêm dos mapas de dados do Create. */
    private static void copper(WorldServer world) {
        Item comb = (Item) Item.itemRegistry.getObject("etfuturum:honeycomb");
        Block[] chain = List.of("copper_shingles", "exposed_copper_shingles", "waxed_exposed_copper_shingles")
            .stream()
            .map(n -> (Block) Block.blockRegistry.getObject("create:" + n))
            .toArray(Block[]::new);
        if (comb == null || List.of(chain)
            .contains(Blocks.air)) {
            System.out.println("CREATEDEV cobre: não conferido, falta " + (comb == null ? "o favo" : "bloco"));
            return;
        }
        Prova.igual("oxidação lida do jar", WeatheringCopper.NEXT.get(chain[0]), chain[1]);
        Prova.igual("cera lida do jar", HoneycombItem.WAXED.get(chain[1]), chain[2]);
        EntityPlayer player = new Tester(world);
        world.setBlock(0, 200, 0, chain[1], 0, 2);
        ItemStack axe = new ItemStack(Items.iron_axe);
        Prova.igual("picareta não raspa", click(player, new ItemStack(Items.iron_pickaxe)),
            "exposed_copper_shingles parado 1/0");
        Prova.igual("encerar", click(player, new ItemStack(comb, 3)), "waxed_exposed_copper_shingles usado 2/0");
        Prova.igual("encerar de novo", click(player, new ItemStack(comb, 3)), "waxed_exposed_copper_shingles parado 3/0");
        Prova.igual("tirar a cera", click(player, axe), "exposed_copper_shingles usado 1/1");
        Prova.igual("raspar", click(player, axe), "copper_shingles usado 1/2");
        Prova.igual("nada a raspar", click(player, axe), "copper_shingles parado 1/2");
        world.setBlock(0, 200, 0, chain[1], 0, 2);
        Prova.igual("último favo", click(player, new ItemStack(comb)), "waxed_exposed_copper_shingles usado nada");
        world.setBlock(0, 200, 0, Blocks.air, 0, 2);
        player.inventory.clearInventory(null, -1);
    }

    /** O jogador falso do Forge não passa pelos tiques. */
    private static final class Ticking extends EntityPlayer {

        Ticking(WorldServer world) {
            super(world, new GameProfile(new UUID(7, 8), "[Conferencia2]"));
        }

        @Override
        public void addChatMessage(IChatComponent message) {}

        @Override
        public boolean canCommandSenderUseCommand(int level, String command) {
            return false;
        }

        @Override
        public ChunkCoordinates getPlayerCoordinates() {
            return new ChunkCoordinates(0, 200, 0);
        }
    }

    /** Jogador sem ninguém do outro lado, para quem o jogo não pode avisar dos efeitos. */
    private static final class Tester extends FakePlayer {

        Tester(WorldServer world) {
            super(world, new GameProfile(new UUID(7, 7), "[Conferencia]"));
        }

        @Override
        protected void onNewPotionEffect(PotionEffect effect) {}

        @Override
        protected void onChangedPotionEffect(PotionEffect effect, boolean reapply) {}

        @Override
        protected void onFinishedPotionEffect(PotionEffect effect) {}
    }
}
