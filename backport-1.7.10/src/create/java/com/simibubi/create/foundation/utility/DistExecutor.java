package com.simibubi.create.foundation.utility;

import java.util.concurrent.Callable;
import java.util.function.Supplier;

import cpw.mods.fml.relauncher.Side;
import com.akashic.modern.neoforged.fml.loading.FMLLoader;
@Deprecated(forRemoval = true, since = "1.21")
public class DistExecutor {
	/**
	 * This will be removed once there is more time to refactor its uses, this is not considered API,
	 * it is only for internal use and legacy reasons, this WILL be removed shortly, and you should not rely on or copy this code
	 */
	@Deprecated(forRemoval = true, since = "1.21")
	public static <T> T unsafeCallWhenOn(Side dist, Supplier<Callable<T>> toRun) {
		if (FMLLoader.getDist() == dist) {
			try {
				return toRun.get().call();
			} catch (Exception e) {
				throw new RuntimeException(e);
			}
		}
		return null;
	}
}
