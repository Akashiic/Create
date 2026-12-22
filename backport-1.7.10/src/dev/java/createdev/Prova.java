package createdev;

import java.util.Objects;

/** Conta o que deu diferente do esperado. O resultado sai no registro, com CREATEDEV na frente. */
final class Prova {

    private static int falhas;

    private Prova() {}

    static void igual(String what, Object real, Object esperado) {
        if (Objects.equals(esperado, real)) return;
        falhas++;
        System.out.println("CREATEDEV FALHA " + what + ": deu " + real + ", esperado " + esperado);
    }

    /** Diz como foi desde o último resumo. */
    static void resumo(String what) {
        System.out.println("CREATEDEV prova dos " + what + ": " + (falhas == 0 ? "tudo certo" : falhas + " falhas"));
        falhas = 0;
    }
}
