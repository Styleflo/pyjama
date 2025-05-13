package ASM;

import AST.AST;
import TDS.SymbolTable;

public class ASMGenerator {
    private final AST ast;
    private final SymbolTable symbolTable;
    private final StringBuilder code;
    private int labelCounter = 0;

    public ASMGenerator(AST ast, SymbolTable symbolTable) {
        this.ast = ast;
        this.symbolTable = symbolTable;
        this.code = new StringBuilder();
    }

    public String generate() {
        emitPrologue();
        processNode(ast);
        emitEpilogue();
        return code.toString();
    }

    private void emitPrologue() {
        code.append("; ARM généré par Pyjama\n");
        code.append(".text\n");
        code.append("main:\n");
        code.append("    PUSH {lr}\n");
    }

    private void emitEpilogue() {
        code.append("\n    MOV r0, #0\n");
        code.append("    POP {pc}\n");
        code.append("    END");
    }

    private void processNode(AST node) {
        code.append("    ; Unimplemented AST node: ")
                .append(node.getRoot().getType())
                .append("\n");
    }

    private String createLabel(String prefix) {
        return prefix + "_" + (labelCounter++);
    }
}
