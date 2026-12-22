package com.simibubi.create.port;

import java.util.ArrayList;
import java.util.List;

/**
 * Provisória, enquanto há partes do Create que ainda não funcionam no 1.7.10: a inicialização roda passo a passo, e um
 * passo que falha é contado e não derruba os outros. O dev/port.py põe as chamadas; quando nada mais falhar, a regra sai
 * de lá e esta classe também.
 */
public final class Steps {

	private static final List<String> FAILED = new ArrayList<>();

	private Steps() {}

	public static void run(String name, Runnable step) {
		try {
			step.run();
		} catch (Throwable e) {
			FAILED.add(name);
			System.out.println("CREATE passo com falha: " + name + ": " + e);
			e.printStackTrace(System.out);
		}
	}

	public static List<String> failed() {
		return FAILED;
	}
}
