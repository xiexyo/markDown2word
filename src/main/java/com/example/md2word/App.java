package com.example.md2word;

import com.example.md2word.service.MarkdownToWordService;
import com.example.md2word.util.MermaidOptions;

import java.nio.file.Path;
import java.nio.file.Paths;

public class App {

    public static void main(String[] args) {
        if (args.length < 2) {
            printUsage();
            System.exit(0);
        }

        Path inputPath = Paths.get(args[0]);
        Path outputPath = Paths.get(args[1]);

        MermaidOptions mermaidOptions = new MermaidOptions();

        for (int i = 2; i < args.length; i++) {
            String arg = args[i];

            if (arg.startsWith("--mmdc=")) {
                mermaidOptions.setMmdcCommand(arg.substring("--mmdc=".length()));
            } else if (arg.startsWith("--theme=")) {
                mermaidOptions.setTheme(arg.substring("--theme=".length()));
            } else if (arg.startsWith("--scale=")) {
                mermaidOptions.setScale(Double.parseDouble(arg.substring("--scale=".length())));
            } else if (arg.startsWith("--bg=")) {
                mermaidOptions.setBackgroundColor(arg.substring("--bg=".length()));
            } else if (arg.startsWith("--timeout=")) {
                mermaidOptions.setTimeoutSeconds(Long.parseLong(arg.substring("--timeout=".length())));
            } else if ("--strict-mermaid".equals(arg)) {
                mermaidOptions.setFailOnError(true);
            } else if ("--keep-mmd".equals(arg)) {
                mermaidOptions.setKeepMmdSource(true);
            }
        }

        try {
            MarkdownToWordService service = new MarkdownToWordService(mermaidOptions);
            service.convert(inputPath, outputPath);
            System.out.println("转换成功： " + outputPath.toAbsolutePath());
        } catch (Exception e) {
            System.err.println("转换失败: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static void printUsage() {
        System.out.println("用法：");
        System.out.println("java -jar markdown-to-word-1.0.0.jar <输入markdown文件> <输出docx文件> [可选参数]");
        System.out.println();
        System.out.println("可选参数：");
        System.out.println("  --mmdc=<路径>          指定 mmdc 命令路径（优先于 PATH）");
        System.out.println("  --theme=<主题>         Mermaid 主题：default/neutral/dark/forest");
        System.out.println("  --scale=<缩放>         Mermaid 渲染缩放，例如 1.0 / 1.5");
        System.out.println("  --bg=<背景色>          Mermaid 背景色，例如 white/transparent");
        System.out.println("  --timeout=<秒>         mmdc 超时时间，默认120");
        System.out.println("  --strict-mermaid       Mermaid渲染失败时终止转换（默认不中断）");
        System.out.println("  --keep-mmd             保留中间 .mmd 文件");
        System.out.println();
        System.out.println("示例：");
        System.out.println("java -jar markdown-to-word-1.0.0.jar sample.md out.docx --theme=default --scale=1.2");
    }
}