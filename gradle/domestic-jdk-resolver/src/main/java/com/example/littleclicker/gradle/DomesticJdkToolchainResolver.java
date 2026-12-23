package com.example.littleclicker.gradle;

import org.gradle.jvm.toolchain.JavaToolchainDownload;
import org.gradle.jvm.toolchain.JavaToolchainRequest;
import org.gradle.jvm.toolchain.JavaToolchainResolver;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public abstract class DomesticJdkToolchainResolver implements JavaToolchainResolver {
    private static final Pattern LINK_PATTERN = Pattern.compile("href=\"([^\"]+)\"");

    @Override
    public Optional<JavaToolchainDownload> resolve(JavaToolchainRequest request) {
        if (request.getJavaToolchainSpec().getLanguageVersion().get().asInt() != 21) {
            return Optional.empty();
        }

        String os = osName(request.getBuildPlatform().getOperatingSystem().toString());
        String architecture = architectureName(request.getBuildPlatform().getArchitecture().toString());
        if (os == null || architecture == null) {
            return Optional.empty();
        }

        String extension = "windows".equals(os) ? ".zip" : ".tar.gz";
        String archivePrefix = "OpenJDK21U-jdk_" + architecture + "_" + os + "_hotspot_";
        List<String> mirrorIndexes = List.of(
                "https://mirrors.tuna.tsinghua.edu.cn/Adoptium/21/jdk/"
                        + architecture + "/" + os + "/",
                "https://mirrors.ustc.edu.cn/adoptium/releases/temurin21-binaries/LatestRelease/"
        );

        for (String mirrorIndex : mirrorIndexes) {
            Optional<String> archive = findArchive(mirrorIndex, archivePrefix, extension);
            if (archive.isPresent() && isDownloadAvailable(archive.get())) {
                return Optional.of(JavaToolchainDownload.fromUri(URI.create(archive.get())));
            }
        }

        System.setProperty("org.gradle.java.installations.auto-download", "false");
        System.out.println("国内 JDK 镜像均不可用，跳过自动下载并使用本地 JDK。");
        return Optional.empty();
    }

    private static String osName(String name) {
        String normalized = name.toLowerCase(Locale.ROOT);
        if (normalized.contains("windows")) {
            return "windows";
        }
        if (normalized.contains("mac")) {
            return "mac";
        }
        if (normalized.contains("linux")) {
            return "linux";
        }
        return null;
    }

    private static String architectureName(String name) {
        String normalized = name.toLowerCase(Locale.ROOT);
        if (normalized.contains("aarch64") || normalized.contains("arm64")) {
            return "aarch64";
        }
        if (normalized.contains("x86_64") || normalized.contains("x86-64")
                || normalized.contains("amd64")) {
            return "x64";
        }
        return null;
    }

    private static boolean isDownloadAvailable(String address) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) URI.create(address).toURL().openConnection();
            connection.setRequestMethod("HEAD");
            connection.setConnectTimeout(2_000);
            connection.setReadTimeout(2_000);
            int responseCode = connection.getResponseCode();
            return responseCode >= 200 && responseCode < 300;
        } catch (IOException ignored) {
            return false;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private static Optional<String> findArchive(
            String indexAddress,
            String archivePrefix,
            String extension
    ) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) URI.create(indexAddress).toURL().openConnection();
            connection.setConnectTimeout(2_000);
            connection.setReadTimeout(2_000);
            int responseCode = connection.getResponseCode();
            if (responseCode < 200 || responseCode >= 300) {
                return Optional.empty();
            }

            String html;
            try (var input = connection.getInputStream()) {
                html = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            }
            Matcher links = LINK_PATTERN.matcher(html);
            while (links.find()) {
                URI candidate = URI.create(indexAddress).resolve(links.group(1));
                String filename = candidate.getPath();
                if (filename == null) {
                    continue;
                }
                filename = filename.substring(filename.lastIndexOf('/') + 1);
                if (filename.startsWith(archivePrefix) && filename.endsWith(extension)) {
                    return Optional.of(candidate.toString());
                }
            }
        } catch (IOException ignored) {
            return Optional.empty();
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
        return Optional.empty();
    }
}
