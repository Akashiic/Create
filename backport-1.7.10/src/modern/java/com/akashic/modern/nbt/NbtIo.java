package com.akashic.modern.nbt;

import java.io.BufferedInputStream;
import java.io.DataInput;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.zip.GZIPInputStream;

import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;

/** Leitura e gravação de NBT em arquivo. O formato é o mesmo nos dois jogos. */
public final class NbtIo {

    private NbtIo() {}

    public static NBTTagCompound read(DataInput in, NbtAccounter limit) throws IOException {
        return CompressedStreamTools.func_152456_a(in, limit);
    }

    public static NBTTagCompound readCompressed(InputStream in, NbtAccounter limit) throws IOException {
        try (DataInputStream data = new DataInputStream(new BufferedInputStream(new GZIPInputStream(in)))) {
            return read(data, limit);
        }
    }

    public static void writeCompressed(NBTTagCompound tag, OutputStream out) throws IOException {
        CompressedStreamTools.writeCompressed(tag, out);
    }
}
