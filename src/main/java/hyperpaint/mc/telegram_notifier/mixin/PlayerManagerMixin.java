package hyperpaint.mc.telegram_notifier.mixin;

import hyperpaint.mc.telegram_notifier.TelegramNotifierMod;
import net.minecraft.network.ClientConnection;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.network.ConnectedClientData;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerManager.class)
public class PlayerManagerMixin {
    // Срабатывает при подключении, при входе в игру
    @Inject(method = "onPlayerConnect(Lnet/minecraft/network/ClientConnection;Lnet/minecraft/server/network/ServerPlayerEntity;Lnet/minecraft/server/network/ConnectedClientData;)V", at = @At("RETURN"))
    private void onPlayerConnect(ClientConnection connection, ServerPlayerEntity player, ConnectedClientData clientData, CallbackInfo callback) {
        TelegramNotifierMod.playerJoined(player.getGameProfile().name());
    }

    // Срабатывает при отключении, при выходе из игры
    @Inject(method = "remove(Lnet/minecraft/server/network/ServerPlayerEntity;)V", at = @At("RETURN"))
    private void onPlayerDisconnect(ServerPlayerEntity player, CallbackInfo callback) {
        TelegramNotifierMod.playerLeft(player.getGameProfile().name());
    }
}
