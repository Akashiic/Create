package createdev;

import java.util.Set;
import java.util.TreeSet;

import com.akashic.modern.server.packs.DataFiles;
import com.akashic.modern.server.packs.DataFiles.DataFile;
import com.akashic.modern.world.item.ModernItem;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.tterrag.registrate.AbstractRegistrate;

/**
 * Registra um item simples para cada nome do Create citado nas receitas e tags e ainda não registrado. Serve para
 * conferir a leitura dos arquivos de dados antes de o código dos itens entrar no jar.
 */
public final class StubItems {

    private StubItems() {}

    public static void register(AbstractRegistrate<?> registrate, Set<String> existing) {
        Set<String> names = new TreeSet<>();
        for (DataFile file : DataFiles.json("recipe")) collect(file.json(), names);
        for (DataFile file : DataFiles.json("tags/item")) if (file.json() instanceof JsonObject o)
            for (JsonElement e : o.getAsJsonArray("values")) name(e instanceof JsonObject v ? v.get("id") : e, names);
        names.removeAll(existing);
        for (String name : names) registrate.item(name, ModernItem::new)
            .register();
        System.out.println("CREATEDEV itens de mentira: " + names.size());
    }

    private static void collect(JsonElement json, Set<String> names) {
        if (json instanceof JsonArray a) for (JsonElement e : a) collect(e, names);
        if (!(json instanceof JsonObject o)) return;
        for (var e : o.entrySet()) {
            if (e.getKey()
                .equals("item")
                || e.getKey()
                    .equals("id"))
                name(e.getValue(), names);
            else collect(e.getValue(), names);
        }
    }

    private static void name(JsonElement value, Set<String> names) {
        if (!value.isJsonPrimitive()) return;
        String name = value.getAsString();
        if (name.startsWith("create:")) names.add(name.substring("create:".length()));
    }
}
