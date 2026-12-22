package com.akashic.modern.neoforged.fml;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Lê as anotações de uma classe direto dos bytes dela, sem carregá-la. Carregar no servidor uma classe que só serve ao
 * cliente quebraria o jogo, e a tabela que o FML 1.7.10 monta perde os valores de enum dentro de listas.
 */
final class ClassAnnotations {

    /** Valor de enum. */
    record EnumValue(String type, String name) {}

    private final DataInputStream in;
    private Object[] pool;

    private ClassAnnotations(byte[] bytes) {
        in = new DataInputStream(new ByteArrayInputStream(bytes));
    }

    /**
     * @return o que está escrito em cada anotação da classe, pelo nome completo dela. Listas viram {@link List}, enums
     *         viram {@link EnumValue} e o que não foi escrito, e por isso vale o padrão, não aparece.
     */
    static Map<String, Map<String, Object>> read(byte[] bytes) throws IOException {
        return new ClassAnnotations(bytes).read();
    }

    private Map<String, Map<String, Object>> read() throws IOException {
        if (in.readInt() != 0xCAFEBABE) throw new IOException("Não é uma classe");
        in.readInt();
        readPool();
        in.skipNBytes(6);
        in.skipNBytes(2L * in.readUnsignedShort());
        for (int kind = 0; kind < 2; kind++) for (int members = in.readUnsignedShort(); members > 0; members--) {
            in.skipNBytes(6);
            for (int n = in.readUnsignedShort(); n > 0; n--) {
                in.skipNBytes(2);
                skipAttribute();
            }
        }
        Map<String, Map<String, Object>> found = new HashMap<>();
        for (int n = in.readUnsignedShort(); n > 0; n--) {
            if (!"RuntimeVisibleAnnotations".equals(utf())) {
                skipAttribute();
                continue;
            }
            in.skipNBytes(4);
            for (int count = in.readUnsignedShort(); count > 0; count--) {
                String type = className(utf());
                found.put(type, annotation());
            }
        }
        return found;
    }

    private void skipAttribute() throws IOException {
        in.skipNBytes(in.readInt() & 0xFFFFFFFFL);
    }

    private void readPool() throws IOException {
        pool = new Object[in.readUnsignedShort()];
        for (int i = 1; i < pool.length; i++) {
            int tag = in.readUnsignedByte();
            switch (tag) {
                case 1 -> pool[i] = in.readUTF();
                case 3 -> pool[i] = in.readInt();
                case 4 -> pool[i] = in.readFloat();
                case 5 -> pool[i++] = in.readLong();
                case 6 -> pool[i++] = in.readDouble();
                case 7, 8, 16, 19, 20 -> in.skipNBytes(2);
                case 9, 10, 11, 12, 17, 18 -> in.skipNBytes(4);
                case 15 -> in.skipNBytes(3);
                default -> throw new IOException("Constante desconhecida na classe: " + tag);
            }
        }
    }

    private String utf() throws IOException {
        return (String) pool[in.readUnsignedShort()];
    }

    private static String className(String descriptor) {
        return descriptor.substring(1, descriptor.length() - 1)
            .replace('/', '.');
    }

    private Map<String, Object> annotation() throws IOException {
        Map<String, Object> values = new HashMap<>();
        for (int n = in.readUnsignedShort(); n > 0; n--) {
            String name = utf();
            values.put(name, value());
        }
        return values;
    }

    private Object value() throws IOException {
        char kind = (char) in.readUnsignedByte();
        switch (kind) {
            case 'e':
                String type = className(utf());
                return new EnumValue(type, utf());
            case '@':
                in.skipNBytes(2);
                return annotation();
            case '[':
                List<Object> list = new ArrayList<>();
                for (int n = in.readUnsignedShort(); n > 0; n--) list.add(value());
                return list;
            case 'Z':
                return !Integer.valueOf(0)
                    .equals(pool[in.readUnsignedShort()]);
            default:
                // Textos, números e nomes de classe já estão prontos na lista de constantes.
                return pool[in.readUnsignedShort()];
        }
    }
}
