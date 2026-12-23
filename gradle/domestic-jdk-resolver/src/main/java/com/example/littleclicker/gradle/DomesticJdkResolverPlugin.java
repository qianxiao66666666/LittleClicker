package com.example.littleclicker.gradle;

import org.gradle.api.Plugin;
import org.gradle.api.initialization.Settings;
import org.gradle.api.internal.SettingsInternal;
import org.gradle.jvm.toolchain.JavaToolchainResolverRegistry;

public class DomesticJdkResolverPlugin implements Plugin<Settings> {
    @Override
    public void apply(Settings settings) {
        System.clearProperty("org.gradle.java.installations.auto-download");
        settings.getPluginManager().apply("jvm-toolchain-management");
        SettingsInternal internalSettings = (SettingsInternal) settings;
        internalSettings.getServices()
                .get(JavaToolchainResolverRegistry.class)
                .register(DomesticJdkToolchainResolver.class);
    }
}
