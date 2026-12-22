package com.akashic.modern.neoforged.fml.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.UnmodifiableCommentedConfig;

/** Descreve o que pode haver em um arquivo de configuração. */
public interface IConfigSpec {

    boolean isEmpty();

    /** Reclama se a descrição não serve para este arquivo. */
    default void validateSpec(ModConfig config) {}

    boolean isCorrect(UnmodifiableCommentedConfig config);

    /** Troca o que está errado pelo padrão, tira o que não é conhecido e atualiza os comentários. */
    void correct(CommentedConfig config);

    /** Recebe os valores lidos, ou {@code null} quando o arquivo deixa de valer. */
    void acceptConfig(ILoadedConfig config);

    /** Valores em uso. */
    interface ILoadedConfig {

        CommentedConfig config();

        /** Grava no arquivo, se houver um, e avisa os mods. */
        void save();
    }
}
