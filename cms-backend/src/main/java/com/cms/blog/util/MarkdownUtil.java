package com.cms.blog.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.commonmark.Extension;
import org.commonmark.ext.gfm.tables.TablesExtension;
import org.commonmark.node.AbstractVisitor;
import org.commonmark.node.Heading;
import org.commonmark.node.Node;
import org.commonmark.node.Text;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

@Component
public class MarkdownUtil {

    private final Parser parser;
    private final HtmlRenderer renderer;
    private final ObjectMapper objectMapper;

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
        this.objectMapper = new ObjectMapper();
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

    public List<TocItem> parseToc(String markdown) {
        List<TocItem> toc = new ArrayList<>();
        if (markdown == null || markdown.isEmpty()) {
            return toc;
        }

        Node document = parser.parse(markdown);
        document.accept(new AbstractVisitor() {
            private int index = 0;

            @Override
            public void visit(Heading heading) {
                String text = extractText(heading);
                if (text != null && !text.isEmpty()) {
                    TocItem item = new TocItem();
                    item.setLevel(heading.getLevel());
                    item.setText(text);
                    item.setId("heading-" + index++);
                    toc.add(item);
                }
                super.visit(heading);
            }

            private String extractText(Node node) {
                StringBuilder sb = new StringBuilder();
                node.accept(new AbstractVisitor() {
                    @Override
                    public void visit(Text text) {
                        sb.append(text.getLiteral());
                    }
                });
                return sb.toString().trim();
            }
        });

        return toc;
    }

    public String parseTocToJson(String markdown) {
        List<TocItem> toc = parseToc(markdown);
        try {
            return objectMapper.writeValueAsString(toc);
        } catch (JsonProcessingException e) {
            return "[]";
        }
    }

    public String highlightKeyword(String text, String keyword) {
        if (text == null || text.isEmpty() || keyword == null || keyword.isEmpty()) {
            return text;
        }
        String regex = "(?i)" + Pattern.quote(keyword);
        return text.replaceAll(regex, "<mark>$0</mark>");
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TocItem {
        private int level;
        private String text;
        private String id;
    }
}
