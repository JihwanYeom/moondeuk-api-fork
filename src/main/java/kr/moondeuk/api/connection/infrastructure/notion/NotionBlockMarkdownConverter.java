package kr.moondeuk.api.connection.infrastructure.notion;

import tools.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;
import java.util.stream.StreamSupport;

// 순수 변환기 — Spring 빈이 아니다
public class NotionBlockMarkdownConverter {

    public String toMarkdown(List<BlockNode> blocks) {
        List<String> rendered = new ArrayList<>();
        for (BlockNode block : blocks) {
            String text = render(block);
            if (!text.isBlank()) {
                rendered.add(text);
            }
        }
        return String.join("\n\n", rendered);
    }

    private String render(BlockNode node) {
        String type = node.json().path("type").asText();
        JsonNode body = node.json().path(type);
        String text = plainText(body);

        String self = switch (type) {
            case "paragraph", "toggle" -> text;
            case "heading_1" -> "# " + text;
            case "heading_2" -> "## " + text;
            case "heading_3" -> "### " + text;
            case "bulleted_list_item" -> "- " + text;
            case "numbered_list_item" -> "1. " + text;
            case "to_do" -> (body.path("checked").asBoolean(false) ? "- [x] " : "- [ ] ") + text;
            case "quote", "callout" -> "> " + text;
            case "code" -> "```" + body.path("language").asText("") + "\n" + text + "\n```";
            case "divider" -> "---";
            // 미지원 타입은 rich_text 평문 폴백 (없으면 건너뜀)
            default -> text;
        };

        if (self.isBlank() && node.children().isEmpty()) {
            return "";
        }

        StringJoiner joiner = new StringJoiner("\n\n");
        if (!self.isBlank()) {
            joiner.add(self);
        }
        for (BlockNode child : node.children()) {
            String childText = render(child);
            if (!childText.isBlank()) {
                joiner.add(childText.indent(2).stripTrailing());
            }
        }
        return joiner.toString();
    }

    private String plainText(JsonNode body) {
        JsonNode richText = body.path("rich_text");
        if (!richText.isArray()) {
            return "";
        }
        return StreamSupport.stream(richText.spliterator(), false)
                .map(rt -> rt.path("plain_text").asText(""))
                .reduce("", String::concat);
    }
}
