package com.akashic.modern.neoforged.fml;

/** Diz qual mod está carregando nesta thread. */
public final class ModLoadingContext {

    private static final ThreadLocal<ModLoadingContext> CONTEXT = ThreadLocal.withInitial(ModLoadingContext::new);

    private ModContainer active;

    private ModLoadingContext() {}

    public static ModLoadingContext get() {
        return CONTEXT.get();
    }

    /** @return o mod ativo, ou o próprio jogo quando nenhum está carregando */
    public ModContainer getActiveContainer() {
        return active == null ? ModList.get()
            .getModContainerById("minecraft")
            .orElseThrow() : active;
    }

    public String getActiveNamespace() {
        return active == null ? "minecraft" : active.getNamespace();
    }

    public void setActiveContainer(ModContainer container) {
        active = container;
    }

    /** Troca o mod ativo e devolve o anterior, que pode ser {@code null}. */
    ModContainer swapActiveContainer(ModContainer container) {
        ModContainer before = active;
        active = container;
        return before;
    }
}
