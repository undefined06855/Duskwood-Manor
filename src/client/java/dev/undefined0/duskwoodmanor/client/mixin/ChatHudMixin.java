package dev.undefined0.duskwoodmanor.client.mixin;

import java.util.List;

import com.bawnorton.mixinsquared.api.MixinCanceller;

// wathe unhider using mixinsquared (evil, apparently)
// TODO: apply this only for hitman gamemode?
// https://github.com/doctor4t/Wathe/blob/main/src/main/java/dev/doctor4t/wathe/mixin/client/restrictions/ChatHudMixin.java
public class ChatHudMixin implements MixinCanceller {
    @Override
    public boolean shouldCancel(List<String> targetClassNames, String mixinClassName) {
        return
            mixinClassName.equals("dev.doctor4t.wathe.mixin.client.restrictions.ChatHudMixin");
            // && GameWorldComponent.KEY.get(MinecraftClient.getInstance().player.getWorld()).getGameMode() == ManorGameModes.HITMAN;
    }
}
