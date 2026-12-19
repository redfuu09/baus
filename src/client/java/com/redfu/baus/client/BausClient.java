package com.redfu.baus.client;

import com.redfu.baus.BauMenu;
import com.redfu.baus.BausMod;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screens.MenuScreens;

import java.lang.reflect.Method;

public class BausClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        registerScreen();
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                BausMod.CHEST_TYPE, BauChestRenderer::new);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void registerScreen() {
        try {
            Class<?> constructorClass = null;
            for (Class<?> inner : MenuScreens.class.getDeclaredClasses()) {
                if (inner.getSimpleName().equals("ScreenConstructor")) constructorClass = inner;
            }
            Object constructor = java.lang.reflect.Proxy.newProxyInstance(
                    getClass().getClassLoader(), new Class<?>[]{constructorClass},
                    (proxy, method, args) -> new BauScreen(
                            (BauMenu) args[0],
                            (net.minecraft.world.entity.player.Inventory) args[1],
                            (net.minecraft.network.chat.Component) args[2]));
            Method register = MenuScreens.class.getDeclaredMethod("register",
                    net.minecraft.world.inventory.MenuType.class, constructorClass);
            register.setAccessible(true);
            register.invoke(null, BausMod.CHEST_MENU, constructor);
        } catch (Exception e) {
            throw new RuntimeException("Falha ao registrar tela do Baus", e);
        }
    }
}
