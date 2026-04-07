package com.example.md2word.util;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Entities;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

public class HtmlPreprocessor {

    private HtmlPreprocessor() {
    }

    public static String buildXhtml(String htmlBody, Path resourceBaseDir) {
        String html = "<html>" +
                "<head>" +
                "<meta charset=\"UTF-8\" />" +
                "<style>" + defaultCss() + "</style>" +
                "</head>" +
                "<body>" +
                htmlBody +
                "</body>" +
                "</html>";

        Document doc = Jsoup.parse(html);

        Element htmlElement = doc.selectFirst("html");
        if (htmlElement != null) {
            htmlElement.attr("xmlns", "http://www.w3.org/1999/xhtml");
        }

        // 处理图片相对路径
        for (Element img : doc.select("img")) {
            String src = img.attr("src");
            if (src != null && !src.trim().isEmpty()) {
                img.attr("src", resolveImageSrc(src, resourceBaseDir));
                appendStyle(img, "max-width:100%;height:auto;");
            }
        }

        // 表格增强处理
        for (Element table : doc.select("table")) {
            // 传统HTML属性（对docx4j更稳）
            table.attr("border", "1");
            table.attr("cellspacing", "0");
            table.attr("cellpadding", "0");

            appendStyle(table,
                    "border-collapse:collapse;" +
                            "border:1px solid #999;" +
                            "width:100%;" +
                            "margin:8px 0;" +
                            "table-layout:auto;");
        }

        for (Element th : doc.select("th")) {
            appendStyle(th,
                    "border:1px solid #999;" +
                            "padding:6px;" +
                            "background-color:#F2F2F2;" +
                            "font-weight:bold;" +
                            "vertical-align:top;");
            applyAlignAttrToStyle(th);
        }

        for (Element td : doc.select("td")) {
            appendStyle(td,
                    "border:1px solid #999;" +
                            "padding:6px;" +
                            "vertical-align:top;" +
                            "word-wrap:break-word;");
            applyAlignAttrToStyle(td);
        }

        // 单元格内部段落去默认外边距，防止行高异常
        for (Element p : doc.select("th p, td p")) {
            appendStyle(p, "margin:0;");
        }

        // 代码块换行
        for (Element pre : doc.select("pre")) {
            appendStyle(pre, "white-space:pre-wrap;");
        }

        doc.outputSettings().syntax(Document.OutputSettings.Syntax.xml);
        doc.outputSettings().escapeMode(Entities.EscapeMode.xhtml);
        doc.outputSettings().charset(StandardCharsets.UTF_8);
        doc.outputSettings().prettyPrint(false);

        return doc.outerHtml();
    }

    private static void applyAlignAttrToStyle(Element cell) {
        String align = cell.attr("align");
        if (align != null && !align.trim().isEmpty()) {
            appendStyle(cell, "text-align:" + align.trim() + ";");
        }
    }

    private static String resolveImageSrc(String src, Path resourceBaseDir) {
        String lower = src.toLowerCase();

        if (lower.startsWith("http://")
                || lower.startsWith("https://")
                || lower.startsWith("file:")
                || lower.startsWith("data:")) {
            return src;
        }

        if (resourceBaseDir != null) {
            return resourceBaseDir.resolve(src).normalize().toUri().toString();
        }

        return src;
    }

    private static void appendStyle(Element element, String style) {
        String oldStyle = element.attr("style");
        if (oldStyle == null || oldStyle.trim().isEmpty()) {
            element.attr("style", style);
        } else {
            if (!oldStyle.trim().endsWith(";")) {
                oldStyle = oldStyle + ";";
            }
            element.attr("style", oldStyle + style);
        }
    }

    private static String defaultCss() {
        return "body {"
                + "font-family:'SimSun','宋体','Microsoft YaHei',Arial,sans-serif;"
                + "font-size:10.5pt;"
                + "line-height:1.6;"
                + "color:#222;"
                + "}"
                + "h1 {font-size:22pt;border-bottom:1px solid #D0D7DE;padding-bottom:6px;}"
                + "h2 {font-size:18pt;border-bottom:1px solid #D0D7DE;padding-bottom:4px;}"
                + "h3 {font-size:15pt;}"
                + "h4 {font-size:13pt;}"
                + "h5 {font-size:12pt;}"
                + "h6 {font-size:11pt;color:#666;}"
                + "p {margin:6px 0;}"
                + "blockquote {"
                + "border-left:4px solid #D0D7DE;"
                + "padding-left:10px;"
                + "color:#555;"
                + "margin:8px 0;"
                + "}"
                + "pre {"
                + "background-color:#F6F8FA;"
                + "border:1px solid #D0D7DE;"
                + "padding:8px;"
                + "font-family:Consolas,'Courier New',monospace;"
                + "}"
                + "code {"
                + "font-family:Consolas,'Courier New',monospace;"
                + "background-color:#F6F8FA;"
                + "}"
                + "table {margin-top:8px;margin-bottom:8px;}"
                + "ul, ol {margin:6px 0 6px 24px;}"
                + "img {margin:8px 0;}";
    }
}