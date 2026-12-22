package com.akashic.modern.server.packs.resources;

import java.util.List;

/** Um pacote de recursos que sabe dizer quais arquivos tem. Os do 1.7.10 só respondem por um nome de cada vez. */
public interface ListsFiles {

    /** @param prefix começo do caminho, a partir da raiz do pacote, como {@code assets/create/lang/} */
    List<String> listFiles(String prefix);
}
