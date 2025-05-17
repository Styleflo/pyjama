package TDS;

import TDS.Symbols.FunctionSymbol;
import TDS.Symbols.SymbolType;

import java.util.Map;

public class TDSVisualizer {
    public static String generateHtml(SymbolTable symbolTable) {
        StringBuilder html = new StringBuilder();
        html.append("<div class=\"symbol-table-container\">");
        html.append("<h3>Global Symbol Table</h3>");
        html.append("<table class=\"symbol-table-view\">");
        html.append("<thead><tr><th>Name</th><th>Type</th><th>Line</th><th>Address</th><th>Value</th></tr></thead>");
        html.append("<tbody>");

        // Add all symbols from the global table
        for (Map.Entry<String, Symbol> entry : symbolTable.globalSymbols.entrySet()) {
            Symbol symbol = entry.getValue();
            html.append(generateSymbolRow(symbol));

            // Handle function symbols (with nested tables)
            if (symbol.getType() == SymbolType.FUNCTION) {
                FunctionSymbol functionSymbol = (FunctionSymbol) symbol;
                if (functionSymbol.getLocalSymbolTable() != null) {
                    html.append("<tr><td colspan=\"5\" class=\"nested-table\">");
                    html.append("<h4>Local Symbol Table for function: ").append(symbol.getName()).append("</h4>");

                    html.append("<table class=\"symbol-table-view nested\">");
                    html.append("<thead><tr><th>Name</th><th>Type</th><th>Line</th><th>Address</th><th>Value</th></tr></thead>");
                    html.append("<tbody>");

                    // Add parameters
                    if (functionSymbol.getParameters() != null) {
                        for (Symbol param : functionSymbol.getParameters()) {
                            html.append(generateSymbolRow(param));
                        }
                    }

                    // Add local variables
                    // This would need access to the local symbols in FunctionSymbolTable

                    html.append("</tbody></table>");
                    html.append("</td></tr>");
                }
            }
        }

        html.append("</tbody></table>");
        html.append("</div>");

        // Add some CSS for nicer display
        html.append("<style>");
        html.append(".symbol-table-container { margin-bottom: 20px; }");
        html.append(".symbol-table-view { width: 100%; border-collapse: collapse; }");
        html.append(".symbol-table-view th, .symbol-table-view td { border: 1px solid var(--border-color); padding: 8px; text-align: left; }");
        html.append(".symbol-table-view th { background-color: rgba(128, 128, 128, 0.2); }");
        html.append(".nested-table { padding: 15px !important; }");
        html.append(".symbol-table-view.nested { margin-left: 20px; width: calc(100% - 20px); }");
        html.append("</style>");

        return html.toString();
    }

    private static String generateSymbolRow(Symbol symbol) {
        StringBuilder row = new StringBuilder("<tr>");

        // Name
        row.append("<td>").append(symbol.getName()).append("</td>");

        // Type
        row.append("<td>").append(symbol.getType() != null ? symbol.getType() : "N/A").append("</td>");

        // Line
        row.append("<td>").append(symbol.getLine()).append("</td>");

        // Address
        row.append("<td>").append(symbol.getAddress() != null ? symbol.getAddress() : "N/A").append("</td>");

        // Value (based on symbol type)
        row.append("<td>");
        if (symbol.getType() != null) {
            switch (symbol.getType()) {
                case INTEGER:
                    row.append("Integer Value"); // You'll need to access the actual value
                    break;
                case STRING:
                    row.append("String Value"); // You'll need to access the actual value
                    break;
                case BOOLEAN:
                    row.append("Boolean Value"); // You'll need to access the actual value
                    break;
                case FUNCTION:
                    FunctionSymbol funcSymbol = (FunctionSymbol) symbol;
                    row.append("Return: ").append(funcSymbol.getReturnType() != null ? funcSymbol.getReturnType() : "void");
                    if (funcSymbol.getParameters() != null && !funcSymbol.getParameters().isEmpty()) {
                        row.append(", Params: ").append(funcSymbol.getParameters().size());
                    }
                    break;
                default:
                    row.append("N/A");
            }
        } else {
            row.append("N/A");
        }
        row.append("</td>");

        row.append("</tr>");
        return row.toString();
    }
}
