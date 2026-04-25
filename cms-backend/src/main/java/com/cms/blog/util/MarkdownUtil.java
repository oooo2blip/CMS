package com.cms.blog.util;

import org.commonmark.Extension;
import org.commonmark.ext.gfm.tables.TablesExtension;
import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Set;

@Component
public class MarkdownUtil {

    private final Parser parser;
    private final HtmlRenderer renderer;

    public MarkdownUtil() {
        List<Extension> extensions = Collections.singletonList(TablesExtension.create());
        this.parser = Parser.builder()
                .extensions(extensions)
                .build();
        this.renderer = HtmlRenderer.builder()
                .extensions(extensions)
                .escapeHtml(true)
                .sanitizeUrls(true)
                .build();
    }

    public String toHtml(String markdown) {
        if (markdown == null || markdown.isEmpty()) {
            return "";
        }
        Node document = parser.parse(markdown);
        return renderer.render(document);
    }

    public String extractSummary(String markdown, int maxLength) {
        if (markdown == null || markdown.isEmpty()) {
            return "";
        }
        String text = markdown
                .replaceAll("#+\\s+", "")
                .replaceAll("`[^`]+`", "")
                .replaceAll("\\*\\*[^*]+\\*\\*", "")
                .replaceAll("\\*[^*]+\\*", "")
                .replaceAll("!\\[[^\\]]*\\]\\([^)]+\\)", "")
                .replaceAll("\\[[^\\]]+\\]\\([^)]+\\)", "")
                .replaceAll("```[\\s\\S]*?```", "")
                .replaceAll("\\n+", " ")
                .replaceAll("\\s+", " ")
                .trim();

        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength) + "...";
    }
}
