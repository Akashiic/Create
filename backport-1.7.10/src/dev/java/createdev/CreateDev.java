package createdev;

import net.minecraft.server.MinecraftServer;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartedEvent;

/** Mod de desenvolvimento: monta cenas para conferir o port sem ninguém na frente. Não vai no jar do mod. */
@Mod(modid = "createdev", name = "Create Dev", version = "1", dependencies = "required-after:create")
public class CreateDev {

    private static final boolean EVENTS = Boolean.getBoolean("createdev.events");
    static final boolean NETWORK = Boolean.getBoolean("createdev.network");
    private static final boolean PROVAS = Boolean.getBoolean("createdev.provas");

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        ProvaFluidos.registrar();
        if (Boolean.getBoolean("createdev.blocosantigos") && event.getSide()
            .isClient()) FMLCommonHandler.instance()
                .bus()
                .register(new LegacyBlockScene());
        if (Boolean.getBoolean("createdev.telasdocreate")) CreateScreens.registerConfigs();
        if (Boolean.getBoolean("createdev.ponder") && event.getSide()
            .isClient()) PonderScreens.registerConfigs();
        if (Boolean.getBoolean("createdev.entities") || Boolean.getBoolean("createdev.riding")) TestEntities.register();
        if (Boolean.getBoolean("createdev.rails")) RailCheck.register();
        if (Boolean.getBoolean("createdev.pose")) PoseScene.register();
        if (Boolean.getBoolean("createdev.particles") && event.getSide()
            .isClient()) ParticleScene.registerCreateSprites();
    }

    @Mod.EventHandler
    public void serverStarted(FMLServerStartedEvent event) {
        if (PROVAS) FMLCommonHandler.instance()
            .bus()
            .register(new ProvaFluidos());
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        if (Boolean.getBoolean("createdev.menus")) {
            RemoteMenus.register();
            if (event.getSide()
                .isClient()) RemoteMenusClient.register();
        }
        if (PROVAS) {
            ProvaBlocos.rodar();
            ProvaPocoes.rodar();
        }
        if (NETWORK && event.getSide()
            .isClient()) FMLCommonHandler.instance()
                .bus()
                .register(new NetworkCheck());
        // As cenas só podem ser carregadas no cliente.
        if (Boolean.getBoolean("createdev.scene") && event.getSide()
            .isClient()) FMLCommonHandler.instance()
                .bus()
                .register(
                    EVENTS ? new ClientEventCheck() : ModelProbe.ON ? new ModelCheck() : new ClientScene());
        if (Boolean.getBoolean("createdev.screens") && event.getSide()
            .isClient()) FMLCommonHandler.instance()
                .bus()
                .register(new ScreenScene());
        if (Boolean.getBoolean("createdev.ponder") && event.getSide()
            .isClient()) FMLCommonHandler.instance()
                .bus()
                .register(new PonderScreens());
        if (Boolean.getBoolean("createdev.particles") && event.getSide()
            .isClient()) FMLCommonHandler.instance()
                .bus()
                .register(new ParticleScene());
        if (Boolean.getBoolean("createdev.telasdocreate") && event.getSide()
            .isClient()) FMLCommonHandler.instance()
                .bus()
                .register(new CreateScreens());
        if (Boolean.getBoolean("createdev.items") && event.getSide()
            .isClient()) FMLCommonHandler.instance()
                .bus()
                .register(new ItemScene());
        if (Boolean.getBoolean("createdev.riding") && event.getSide()
            .isClient()) FMLCommonHandler.instance()
                .bus()
                .register(new RidingScene());
        if (Boolean.getBoolean("createdev.parrot") && event.getSide()
            .isClient()) FMLCommonHandler.instance()
                .bus()
                .register(new ParrotScene());
        // Precisa do NEI na pasta de mods.
        if (Boolean.getBoolean("createdev.nei") && event.getSide()
            .isClient()) FMLCommonHandler.instance()
                .bus()
                .register(new NeiScene());
        // O mesmo nome liga os dois lados: um servidor dedicado e um cliente que entra nele.
        if (Boolean.getBoolean("createdev.join")) FMLCommonHandler.instance()
            .bus()
            .register(
                event.getSide()
                    .isClient() ? new JoinScene() : new JoinCheck());
        if (Boolean.getBoolean("createdev.pose") && event.getSide()
            .isClient()) FMLCommonHandler.instance()
                .bus()
                .register(new PoseScene());
        if (Boolean.getBoolean("createdev.glow") && event.getSide()
            .isClient()) FMLCommonHandler.instance()
                .bus()
                .register(new GlowScene());
        if (Boolean.getBoolean("createdev.reach") && event.getSide()
            .isClient()) FMLCommonHandler.instance()
                .bus()
                .register(new ReachScene());
        if (Boolean.getBoolean("createdev.sounds") && event.getSide()
            .isClient()) FMLCommonHandler.instance()
                .bus()
                .register(new SoundScene());
        if (Boolean.getBoolean("createdev.ausentes") && event.getSide()
            .isClient()) FMLCommonHandler.instance()
                .bus()
                .register(new CenaAusentes());
        if (Boolean.getBoolean("createdev.agua")) FMLCommonHandler.instance()
            .bus()
            .register(new PalcoAgua());
        if (Boolean.getBoolean("createdev.agua") && event.getSide()
            .isClient()) FMLCommonHandler.instance()
                .bus()
                .register(new CenaAgua());
    }

    @Mod.EventHandler
    public void started(FMLServerStartedEvent event) {
        if (NETWORK) NetworkProbe.serverStarted();
        if (Boolean.getBoolean("createdev.data")) {
            DataCheck.run();
            ItemChecks.run();
        }
        if (TestMachine.ON) InventoryCheck.run(MinecraftServer.getServer());
        if (EVENTS && event.getSide()
            .isServer()) EventCheck.run(MinecraftServer.getServer());
        if (Boolean.getBoolean("createdev.entities") && event.getSide()
            .isServer()) EntityCheck.run(MinecraftServer.getServer().worldServers[0]);
        if (Boolean.getBoolean("createdev.virtuais")) VirtualWorldCheck.run(MinecraftServer.getServer());
        if (Boolean.getBoolean("createdev.rails")) RailCheck.run(MinecraftServer.getServer().worldServers[0]);
        if (Boolean.getBoolean("createdev.mobs") && event.getSide()
            .isServer()) MobCheck.run(MinecraftServer.getServer().worldServers[0]);
    }
}
