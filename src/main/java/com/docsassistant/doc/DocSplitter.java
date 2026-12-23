package com.docsassistant.doc;

import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class DocSplitter {

    // makes one chunk from each paragraph, list item, table and code block
    public List<Chunk> split(String path, String content) {
        if (path.endsWith(".md")) {
            content = markdownToHtml(content);
        }
        Document page = Jsoup.parse(content);
        page.select("nav, svg, button").remove();

        List<Chunk> chunks = new ArrayList<>();
        String heading = "";
        for (Element element : page.select("h1, h2, h3, p, li, table, pre")) {
            // a paragraph inside a list item or table is already part of that chunk
            Element parent = element.parent();
            boolean nested = parent != null && parent.closest("li, table") != null;

            if (element.is("h1, h2, h3")) {
                heading = element.text();
            } else if (!nested && element.hasText()) {
                chunks.add(new Chunk(path, heading, element.text()));
            }
        }
        return chunks;
    }

    private String markdownToHtml(String markdown) {
        Parser parser = Parser.builder().build();
        HtmlRenderer renderer = HtmlRenderer.builder().build();
        return renderer.render(parser.parse(markdown));
    }
}
