package com.akashic.modern.util;

/** O contador do commons-lang com os métodos que ele ganhou depois da versão do 1.7.10. */
public class MutableInt extends org.apache.commons.lang3.mutable.MutableInt {

    private static final long serialVersionUID = 1;

    public MutableInt() {}

    public MutableInt(int value) {
        super(value);
    }

    public int getAndIncrement() {
        int before = intValue();
        increment();
        return before;
    }

    public int incrementAndGet() {
        increment();
        return intValue();
    }

    public int getAndAdd(int amount) {
        int before = intValue();
        add(amount);
        return before;
    }

    public int addAndGet(int amount) {
        add(amount);
        return intValue();
    }
}
