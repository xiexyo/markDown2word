package com.example.md2word.service;

import com.example.md2word.util.HtmlPreprocessor;
import com.example.md2word.util.MermaidBlockProcessor;
import com.example.md2word.util.MermaidOptions;
//import com.vladsch.flexmark.ext.autolink.AutolinkExtension;
import com.vladsch.flexmark.ext.tables.TablesExtension;
import com.vladsch.flexmark.html.HtmlRenderer;
import com.vladsch.flexmark.parser.Parser;
import com.vladsch.flexmark.util.ast.Node;
import com.vladsch.flexmark.util.data.MutableDataSet;
import org.docx4j.convert.in.xhtml.XHTMLImporterImpl;
import org.docx4j.openpackaging.packages.WordprocessingMLPackage;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

public class MarkdownToWordService {

    private final Parser parser;
    private final HtmlRenderer renderer;
    private final MermaidOptions mermaidOptions;

    public MarkdownToWordService() {
        this(new MermaidOptions());
    }

    public MarkdownToWordService(MermaidOptions mermaidOptions) {
        MutableDataSet options = new MutableDataSet();

//        options.set(Parser.EXTENSIONS, Arrays.asList(
//                TablesExtension.create(),
//                AutolinkExtension.create()
//        ));
        options.set(HtmlRenderer.SOFT_BREAK, "<br />\n");

        this.parser = Parser.builder(options).build();
        this.renderer = HtmlRenderer.builder(options).build();
        this.mermaidOptions = mermaidOptions == null ? new MermaidOptions() : mermaidOptions;
    }

    public void convert(Path markdownPath, Path outputDocxPath) throws Exception {
        Path absInput = markdownPath.toAbsolutePath();
        String markdown = new String(Files.readAllBytes(absInput), StandardCharsets.UTF_8);
        Path resourceBaseDir = absInput.getParent();
        convert(markdown, resourceBaseDir, outputDocxPath);
    }

    public void convert(String markdown, Path resourceBaseDir, Path outputDocxPath) throws Exception {
        if (markdown == null) {
            markdown = "";
        }

        // 1) mermaid代码块 -> png -> <img>
        String processedMarkdown = MermaidBlockProcessor.renderMermaidToImages(markdown, resourceBaseDir, mermaidOptions);

        // 2) markdown -> html
        Node document = parser.parse(processedMarkdown);
        String htmlBody = renderer.render(document);

        // 3) html -> xhtml（补样式、处理图片路径）
        String xhtml = HtmlPreprocessor.buildXhtml(htmlBody, resourceBaseDir);

        // 4) xhtml -> docx
        WordprocessingMLPackage wordMLPackage = WordprocessingMLPackage.createPackage();
        XHTMLImporterImpl xhtmlImporter = new XHTMLImporterImpl(wordMLPackage);
        xhtmlImporter.setHyperlinkStyle("Hyperlink");

        String baseUrl = resourceBaseDir == null ? null : resourceBaseDir.toUri().toString();
        wordMLPackage.getMainDocumentPart()
                .getContent()
                .addAll(xhtmlImporter.convert(xhtml, baseUrl));

        if (outputDocxPath.getParent() != null) {
            Files.createDirectories(outputDocxPath.getParent());
        }

        wordMLPackage.save(outputDocxPath.toFile());
    }
}