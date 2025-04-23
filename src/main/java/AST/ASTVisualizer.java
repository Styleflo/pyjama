package AST;

import AS.AS;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class ASTVisualizer {
    private static final Random random = new Random();

    public static String generateMermaidCode(AST tree) {
        StringBuilder mermaidCode = new StringBuilder();
        mermaidCode.append("graph TD\n");
        generateMermaidCode(tree, "0", mermaidCode);
        return mermaidCode.toString();
    }

    private static String generateValidMermaidLink(String root, String root_id, String child, String child_id) {
        return "    " + root_id + "[\"" + escapeMarkdownChars(root)
                + "\"] --> " + child_id + "[\"" + escapeMarkdownChars(child) + "\"]";
    }

    private static String escapeMarkdownChars(String input) {
        Map<Character, String> markdownEscapeMap = new HashMap<>();
        markdownEscapeMap.put('"', "#quot;");
        markdownEscapeMap.put('#', "#35;");
        markdownEscapeMap.put('<', "#lt;");
        markdownEscapeMap.put('>', "#gt;");
        markdownEscapeMap.put('&', "#amp;");
        markdownEscapeMap.put('\'', "#apos;");
        markdownEscapeMap.put('♥', "#9829;");
        markdownEscapeMap.put(' ', "#32;");
        markdownEscapeMap.put('!', "#33;");
        markdownEscapeMap.put('$', "#36;");
        markdownEscapeMap.put('%', "#37;");
        markdownEscapeMap.put('(', "#40;");
        markdownEscapeMap.put(')', "#41;");
        markdownEscapeMap.put('*', "#42;");
        markdownEscapeMap.put('+', "#43;");
        markdownEscapeMap.put(',', "#44;");
        markdownEscapeMap.put('-', "#45;");
        markdownEscapeMap.put('.', "#46;");
        markdownEscapeMap.put('/', "#47;");
        markdownEscapeMap.put(':', "#58;");
        markdownEscapeMap.put(';', "#59;");
        markdownEscapeMap.put('=', "#61;");
        markdownEscapeMap.put('?', "#63;");
        markdownEscapeMap.put('@', "#64;");
        markdownEscapeMap.put('[', "#91;");
        markdownEscapeMap.put('\\', "#92;");
        markdownEscapeMap.put(']', "#93;");
        markdownEscapeMap.put('^', "#94;");
        markdownEscapeMap.put('_', "#95;");
        markdownEscapeMap.put('`', "#96;");
        markdownEscapeMap.put('{', "#123;");
        markdownEscapeMap.put('|', "#124;");
        markdownEscapeMap.put('}', "#125;");
        markdownEscapeMap.put('~', "#126;");

        StringBuilder escapedString = new StringBuilder();
        for (char c : input.toCharArray()) {
            if (markdownEscapeMap.containsKey(c)) {
                escapedString.append(markdownEscapeMap.get(c));
            } else {
                escapedString.append(c);
            }
        }
        return escapedString.toString();
    }

    private static void generateMermaidCode(AST tree, String root_id, StringBuilder mermaidCode) {
        if (!tree.getChildren().isEmpty()) {
            for (AST child : tree.getChildren()) {
                String child_id = Integer.toHexString(random.nextInt());
                String name = generateValidMermaidLink(tree.getRoot().toString(), root_id, child.getRoot().toString(), child_id);
                mermaidCode.append(name).append("\n");
                generateMermaidCode(child, child_id, mermaidCode);
            }
        }
    }

    public static void printMermaidCode(AST tree) {
        System.out.println("----- MERMAID CODE -----");
        System.out.println(generateMermaidCode(tree));
        System.out.println("------------------------");
    }
}
