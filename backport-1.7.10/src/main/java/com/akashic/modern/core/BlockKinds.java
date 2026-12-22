package com.akashic.modern.core;

import java.util.Map;

import net.minecraft.launchwrapper.IClassTransformer;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.tree.ClassNode;

/**
 * Faz os blocos do jogo responderem ao {@code instanceof} com o nome moderno: acrescenta à classe do 1.7.10 a interface
 * da camada que faz o papel da classe do 1.21. As interfaces só têm constantes e métodos prontos, então a classe não
 * ganha código nenhum. É uma tabela em vez de um mixin vazio para cada bloco.
 */
public class BlockKinds implements IClassTransformer {

    private static final String LAYER = "com/akashic/modern/world/level/block/";

    private static final Map<String, String> KINDS = Map.of(
        "net.minecraft.block.BlockLiquid",
        "LiquidBlock",
        "net.minecraftforge.fluids.BlockFluidBase",
        "LiquidBlock",
        "net.minecraft.block.BlockFarmland",
        "FarmBlock",
        "net.minecraft.block.BlockReed",
        "SugarCaneBlock",
        "net.minecraft.block.BlockChest",
        "ChestBlock");

    @Override
    public byte[] transform(String name, String transformedName, byte[] basicClass) {
        String kind = KINDS.get(transformedName);
        if (kind == null || basicClass == null) return basicClass;
        ClassNode node = new ClassNode();
        new ClassReader(basicClass).accept(node, 0);
        String type = LAYER + kind;
        if (!node.interfaces.contains(type)) node.interfaces.add(type);
        ClassWriter writer = new ClassWriter(0);
        node.accept(writer);
        return writer.toByteArray();
    }
}
