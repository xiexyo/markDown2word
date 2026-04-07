package com.example.md2word.util;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MermaidBlockProcessor {

    // 匹配 ```mermaid ... ```
    private static final Pattern MERMAID_BLOCK =
            Pattern.compile("(?s)```\\s*mermaid\\s*\\R(.*?)\\R?```");

    private MermaidBlockProcessor() {
    }

    public static String renderMermaidToImages(String markdown, Path resourceBaseDir) throws Exception {
        return renderMermaidToImages(markdown, resourceBaseDir, new MermaidOptions());
    }

    public static String renderMermaidToImages(String markdown, Path resourceBaseDir, MermaidOptions options) throws Exception {
        if (markdown == null || markdown.trim().isEmpty()) {
            return markdown == null ? "" : markdown;
        }
        if (options == null) {
            options = new MermaidOptions();
        }

        Matcher matcher = MERMAID_BLOCK.matcher(markdown);
        StringBuffer sb = new StringBuffer();

        Path imageDir = null;
        int index = 1;

        while (matcher.find()) {
            if (imageDir == null) {
                imageDir = initImageDir(resourceBaseDir);
            }

            String mermaidSource = matcher.group(1);
            String id = UUID.randomUUID().toString().replace("-", "");
            Path mmdFile = imageDir.resolve("mermaid-" + index + "-" + id + ".mmd");
            Path pngFile = imageDir.resolve("mermaid-" + index + "-" + id + ".png");

            String replacement;
            try {
                Files.write(mmdFile, mermaidSource.getBytes(StandardCharsets.UTF_8));
                runMmdc(mmdFile, pngFile, imageDir, options);

                String imgSrc = toImageSrc(pngFile, resourceBaseDir);
                replacement = "\n\n<img src=\"" + imgSrc + "\" alt=\"mermaid-" + index + "\" />\n\n";

                if (!options.isKeepMmdSource()) {
                    Files.deleteIfExists(mmdFile);
                }
            } catch (Exception ex) {
                if (options.isFailOnError()) {
                    throw ex;
                }
                // 不中断：保留原 mermaid 代码块
                replacement = "\n\n> ⚠ Mermaid 渲染失败（已保留源码）\n\n```mermaid\n"
                        + mermaidSource + "\n```\n\n";
                System.err.println("[WARN] Mermaid block #" + index + " 渲染失败: " + ex.getMessage());
            }

            matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
            index++;
        }

        matcher.appendTail(sb);
        return sb.toString();
    }

    private static Path initImageDir(Path resourceBaseDir) throws Exception {
        Path dir;
        if (resourceBaseDir != null) {
            dir = resourceBaseDir.resolve(".md2word-mermaid");
            Files.createDirectories(dir);
        } else {
            dir = Files.createTempDirectory("md2word-mermaid-");
        }
        return dir;
    }

    private static String toImageSrc(Path pngFile, Path resourceBaseDir) {
        if (resourceBaseDir != null) {
            try {
                return resourceBaseDir.relativize(pngFile).toString().replace('\\', '/');
            } catch (Exception ignore) {
                // 不同盘符等情况，降级为 file:///
            }
        }
        return pngFile.toUri().toString();
    }

    private static void runMmdc(Path inputMmd, Path outputPng, Path workingDir, MermaidOptions options) throws Exception {
        List<String> cmd = new ArrayList<String>();
        cmd.add(resolveMmdcCommand(options));
        cmd.add("-i");
        cmd.add(inputMmd.toAbsolutePath().toString());
        cmd.add("-o");
        cmd.add(outputPng.toAbsolutePath().toString());

        if (notBlank(options.getTheme())) {
            cmd.add("-t");
            cmd.add(options.getTheme());
        }
        if (options.getScale() != null && options.getScale() > 0) {
            cmd.add("-s");
            cmd.add(String.valueOf(options.getScale()));
        }
        if (notBlank(options.getBackgroundColor())) {
            cmd.add("-b");
            cmd.add(options.getBackgroundColor());
        }

        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.directory(workingDir.toFile());
        pb.redirectErrorStream(true);

        Process process;
        try {
            process = pb.start();
        } catch (Exception e) {
            throw new RuntimeException("无法启动 mmdc，请检查路径或 PATH。命令: " + cmd.get(0), e);
        }

        String logs;
        try (InputStream in = process.getInputStream()) {
            logs = readAll(in);
        }

        boolean finished = process.waitFor(options.getTimeoutSeconds(), TimeUnit.SECONDS);
        if (!finished) {
            process.destroyForcibly();
            throw new RuntimeException("mmdc 执行超时(" + options.getTimeoutSeconds() + "s): " + inputMmd);
        }

        if (process.exitValue() != 0 || !Files.exists(outputPng)) {
            throw new RuntimeException("mmdc 渲染失败，exitCode=" + process.exitValue() + "\n日志:\n" + logs);
        }
    }

    private static String resolveMmdcCommand(MermaidOptions options) {
        if (options != null && notBlank(options.getMmdcCommand())) {
            return stripQuotes(options.getMmdcCommand().trim());
        }
        String env = System.getenv("MMDC_CMD");
        if (notBlank(env)) {
            return stripQuotes(env.trim());
        }
        return isWindows() ? "mmdc.cmd" : "mmdc";
    }

    private static String stripQuotes(String s) {
        if (s == null || s.length() < 2) {
            return s;
        }
        if ((s.startsWith("\"") && s.endsWith("\"")) || (s.startsWith("'") && s.endsWith("'"))) {
            return s.substring(1, s.length() - 1);
        }
        return s;
    }

    private static boolean notBlank(String s) {
        return s != null && !s.trim().isEmpty();
    }

    private static boolean isWindows() {
        String os = System.getProperty("os.name");
        return os != null && os.toLowerCase().contains("win");
    }

    private static String readAll(InputStream in) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int len;
        while ((len = in.read(buf)) != -1) {
            baos.write(buf, 0, len);
        }
        return new String(baos.toByteArray(), StandardCharsets.UTF_8);
    }
}