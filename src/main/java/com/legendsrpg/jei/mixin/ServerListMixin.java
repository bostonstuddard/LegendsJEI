package com.legendsrpg.jei.mixin;

import com.legendsrpg.jei.config.LegendsConfig;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Locale;

@Mixin(ServerList.class)
public abstract class ServerListMixin {
	private static final String LEGENDS_ADDRESS = "legendsrpg.minehut.gg";

	@Shadow @Final private List<ServerData> serverList;

	@Inject(method = "load", at = @At("TAIL"))
	private void legendsrpg$pinServerAfterLoad(CallbackInfo callback) {
		legendsrpg$pinServer();
	}

	@Inject(method = "save", at = @At("HEAD"))
	private void legendsrpg$keepServerPinnedWhenSaving(CallbackInfo callback) {
		legendsrpg$pinServer();
	}

	private void legendsrpg$pinServer() {
		LegendsConfig config = LegendsConfig.get();
		if (!config.enabled() || !config.pinLegendsServer() || serverList.size() < 2) return;
		for (int index = 0; index < serverList.size(); index++) {
			ServerData server = serverList.get(index);
			if (!isLegendsServer(server)) continue;
			if (index > 0) {
				serverList.remove(index);
				serverList.add(0, server);
			}
			return;
		}
	}

	private static boolean isLegendsServer(ServerData server) {
		if (server == null || server.ip == null) return false;
		String address = server.ip.trim().toLowerCase(Locale.ROOT);
		if (address.startsWith("minecraft://")) address = address.substring("minecraft://".length());
		int slash = address.indexOf('/');
		if (slash >= 0) address = address.substring(0, slash);
		int colon = address.lastIndexOf(':');
		if (colon >= 0) address = address.substring(0, colon);
		while (address.endsWith(".")) address = address.substring(0, address.length() - 1);
		return address.equals(LEGENDS_ADDRESS);
	}
}
