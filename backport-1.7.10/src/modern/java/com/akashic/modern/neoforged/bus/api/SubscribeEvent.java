package com.akashic.modern.neoforged.bus.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Marca um método que recebe um evento, para {@link IEventBus#register}. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface SubscribeEvent {

    EventPriority priority() default EventPriority.NORMAL;

    /** Se o método também recebe eventos que alguém já cancelou. */
    boolean receiveCanceled() default false;
}
