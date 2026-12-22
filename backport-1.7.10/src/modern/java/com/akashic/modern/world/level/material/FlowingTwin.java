package com.akashic.modern.world.level.material;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraftforge.fluids.Fluid;

import com.akashic.modern.neoforge.fluids.FluidType;

/**
 * Versão "correndo" de um fluido que não é do port. Existe só como objeto: nunca entra no FluidRegistry nem dentro de um
 * tanque, porque para o 1.7.10 só há a fonte.
 */
public final class FlowingTwin extends Fluid {

    private static final Map<Fluid, Fluid> TWINS = new ConcurrentHashMap<>();

    private final Fluid source;

    private FlowingTwin(Fluid source) {
        super(nameFor(source.getName()));
        this.source = source;
        setLuminosity(source.getLuminosity());
        setDensity(source.getDensity());
        setTemperature(source.getTemperature());
        setViscosity(source.getViscosity());
        setGaseous(source.isGaseous());
        setUnlocalizedName(
            source.getUnlocalizedName()
                .replaceFirst("^fluid\\.", ""));
    }

    public static Fluid of(Fluid source) {
        return TWINS.computeIfAbsent(source, FlowingTwin::new);
    }

    /** "create:honey" vira "create:flowing_honey". */
    public static String nameFor(String source) {
        int colon = source.indexOf(':') + 1;
        return source.substring(0, colon) + "flowing_" + source.substring(colon);
    }

    @Override
    public Fluid getSource() {
        return source;
    }

    @Override
    public Fluid getFlowing() {
        return this;
    }

    @Override
    public FluidType getFluidType() {
        return source.getFluidType();
    }
}
