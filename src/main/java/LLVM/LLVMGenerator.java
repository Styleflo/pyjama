package LLVM;

import AST.AST;
import AST.ASTNode;
import AST.ASTNodeType;
import TDS.FunctionSymbolTable;
import TDS.Symbol;
import TDS.SymbolTableBuilder;
import TDS.Symbols.FunctionSymbol;
import TDS.Symbols.SymbolType;

import java.util.*;

public class LLVMGenerator {
    private final SymbolTableBuilder symbolTableBuilder;
    private final StringBuilder moduleAttributes;
    private final StringBuilder llvmIr;
    // Maps string literal content to its global LLVM variable name (e.g., @.str.1)
    private final Map<String, String> globalStringLiterals;
    // Maps local variable name to its LLVM pointer register (e.g., %var.addr)
    private final Map<String, String> localAllocaMap;
    private int tempCounter;
    private int labelCounter;
    private int stringLiteralCounter;
    private String currentFunctionName;
    private SymbolType currentFunctionReturnType;


    public LLVMGenerator(SymbolTableBuilder symbolTableBuilder) {
        this.symbolTableBuilder = symbolTableBuilder;
        this.moduleAttributes = new StringBuilder();
        this.llvmIr = new StringBuilder();
        this.localAllocaMap = new HashMap<>();
        this.globalStringLiterals = new HashMap<>();
        this.tempCounter = 0;
        this.labelCounter = 0;
        this.stringLiteralCounter = 0;
    }

    private static String getTargetTriple(String osName, String osArch) {
        String targetTriple;

        if (osName.contains("mac") || osName.contains("darwin")) {
            targetTriple = "x86_64-apple-darwin";
        } else if (osName.contains("win")) {
            targetTriple = "x86_64-pc-windows-msvc";
        } else {
            // Default to Linux
            targetTriple = "x86_64-unknown-linux-gnu";
        }

        // For ARM architectures
        if (osArch.contains("aarch64") || osArch.contains("arm64")) {
            if (osName.contains("mac")) {
                targetTriple = "arm64-apple-darwin";
            } else if (osName.contains("win")) {
                targetTriple = "aarch64-pc-windows-msvc";
            } else {
                targetTriple = "aarch64-unknown-linux-gnu";
            }
        }
        return targetTriple;
    }

    private String newTemp() {
        return "%t" + tempCounter++;
    }

    private String newLabel(String prefix) {
        return prefix + labelCounter++;
    }

    private String getGlobalStringLabel(String strContent) {
        if (globalStringLiterals.containsKey(strContent)) {
            return globalStringLiterals.get(strContent);
        }
        String label = "@.str." + stringLiteralCounter++;
        globalStringLiterals.put(strContent, label);

        // Prepend this definition to the IR or collect and prepend later
        // For simplicity, let's assume a section where these are added.
        // A more robust way is to collect all string literals first or have a dedicated section in llvmIr.
        StringBuilder strDef = new StringBuilder();
        // LLVM strings are null-terminated. Handle escape sequences properly.
        String escapedContent = strContent.replace("\n", "\\0A"); // Basic example for newline

        // Calculate the true byte length of the string, considering escape sequences
        int len = getLen(escapedContent);

        strDef.append(label).append(" = private unnamed_addr constant [").append(len)
                .append(" x i8] c\"").append(escapedContent).append("\\00\", align 1\n");

        // This is a common place for such definitions in the generated IR
        // We will insert this definition at a specific place (e.g., beginning) later.
        // For now, we store it and will manually add it to the top section of IR.
        // A better approach would be to have a separate StringBuilder for string constants.
        llvmIr.insert(0, strDef); // Simplified: prepending; can be inefficient.

        return label;
    }

    private static int getLen(String escapedContent) {
        int len = 0;
        for (int i = 0; i < escapedContent.length(); i++) {
            if (escapedContent.charAt(i) == '\\' && i + 1 < escapedContent.length()) {
                char nextChar = escapedContent.charAt(i + 1);
                if (nextChar == '0' && i + 2 < escapedContent.length() &&
                        (escapedContent.charAt(i + 2) == '0' || escapedContent.charAt(i + 2) == 'A')) {
                    // Handle \00 (null) or \0A (newline) as single byte
                    i += 2; // Skip the next two characters as they're part of this escape sequence
                } else {
                    i++; // Skip the next character for regular escape sequences
                }
                len++;
            } else {
                len++;
            }
        }
        len += 1;
        return len;
    }

    private String getLLVMType(SymbolType type) {
        if (type == null) return "void"; // For functions that don't return a value
        return switch (type) {
            case INTEGER -> "i32";
            case BOOLEAN -> "i1";
            // Add other type mappings as needed, e.g., STRING -> i8*
            default ->
                // For now, unhandled types might default or throw error
                    "i32"; // Defaulting, but should be more specific
        };
    }

    private String getLLVMType(ASTNodeType type) {
        return switch (type) {
            case Integer -> "i32";
            case Boolean -> // If ASTNodeType.Boolean represents a type
                    "i1";
            default -> "i32"; // Fallback
        };
    }

    public String generate() {
        llvmIr.setLength(0); // Clear previous content
        globalStringLiterals.clear();
        stringLiteralCounter = 0;

        // Get target triple based on current system or configuration
        String osName = System.getProperty("os.name").toLowerCase();
        String osArch = System.getProperty("os.arch").toLowerCase();
        String targetTriple = getTargetTriple(osName, osArch);

        moduleAttributes.append("target triple = \"").append(targetTriple).append("\"\n");
        // Data layout should match the target triple
        // For simplicity, using a common layout that works for most 64-bit systems
        moduleAttributes.append("target datalayout = \"e-m:e-p270:32:32-p271:32:32-p272:64:64-i64:64-f80:128-n8:16:32:64-S128\"\n\n");

        // Declare external functions like printf
        // Check if print is actually used before declaring it to be more optimal
        llvmIr.append("declare i32 @printf(i8* nocapture readonly, ...)\n\n");
        // Pre-define common format strings
        getGlobalStringLabel("%d\\0A"); // For printing integers followed by a newline


        // Pass 1: Global variable declarations from the main symbol table
        for (Symbol symbol : symbolTableBuilder.main_table.globalSymbols.values()) {
            if (symbol.getType() == SymbolType.INTEGER || symbol.getType() == SymbolType.IDENTIFIER) { // As per requirement: vars are only integers
                llvmIr.append("@").append(symbol.getName()).append(" = common global i32 0, align 4\n");
            }//HERE
            // Handle other global types if necessary in the future
        }
        llvmIr.append("\n");

        // Pass 2: Function definitions
        // AST structure: Root -> FunctionsDeclarations, Statements
        AST functionsDeclarationsNode = symbolTableBuilder.ast.getChildren().get(0);
        for (AST funcDeclAst : functionsDeclarationsNode.getChildren()) {
            if (funcDeclAst.getRoot().getType() == ASTNodeType.FunctionDeclaration) { //
                generateFunction(funcDeclAst);
                llvmIr.append("\n");
            }
        }

        // Pass 3: Generate @main for global statements
        AST globalStatementsNode = symbolTableBuilder.ast.getChildren().get(1);
        if (!globalStatementsNode.getChildren().isEmpty()) {
            this.currentFunctionName = "main";
            this.currentFunctionReturnType = SymbolType.INTEGER; // main conventionally returns an int
            this.localAllocaMap.clear();
            this.tempCounter = 0; // Reset for main

            llvmIr.append("define i32 @main() {\n");
            llvmIr.append("entry:\n");

            for (AST stmtAst : globalStatementsNode.getChildren()) {
                generateStatement(stmtAst, null, true); // null FST, isMainContext = true
            }

            llvmIr.append("  ret i32 0\n"); // Default return for main
            llvmIr.append("}\n");
        }

        // Collect all global string literal definitions at the top
        // This part is simplified; ideally, string defs are collected and prepended once.
        // The current getGlobalStringLabel prepends them one by one.

        return moduleAttributes.toString() + llvmIr;
    }

    private void generateFunction(AST funcDeclAst) {
        String funcName = funcDeclAst.getChildren().getFirst().getRoot().getValue(); //
        FunctionSymbol funcSymbol = (FunctionSymbol) symbolTableBuilder.main_table.lookup(funcName);

        this.currentFunctionName = funcName;
        this.currentFunctionReturnType = funcSymbol.getReturnType();
        this.localAllocaMap.clear();
        this.tempCounter = 0; // Reset for each function

        FunctionSymbolTable localTable = funcSymbol.getLocalSymbolTable(); //

        SymbolType returnType = funcSymbol.getReturnType();
        String llvmReturnType = getLLVMType(returnType);

        List<String> llvmParams = new ArrayList<>();
        List<Symbol> paramsSymbols = funcSymbol.getParameters(); //
        AST paramsNode = funcDeclAst.getChildren().get(1); // FunctionsParameters node

        for (int i = 0; i < paramsSymbols.size(); i++) {
            Symbol paramSymbol = paramsSymbols.get(i);
            // The AST param node value might be slightly different if it's just an identifier
            // String paramNameInAST = paramsNode.getChildren().get(i).getRoot().getValue();
            llvmParams.add(getLLVMType(paramSymbol.getType()) + " %" + paramSymbol.getName());
        }

        llvmIr.append("define ").append(llvmReturnType).append(" @").append(funcName)
                .append("(").append(String.join(", ", llvmParams)).append(") {\n");
        llvmIr.append("entry:\n");

        // Allocate space for parameters and store initial values
        for (int i = 0; i < paramsSymbols.size(); i++) {
            Symbol paramSymbol = paramsSymbols.get(i);
            String paramName = paramSymbol.getName();
            String llvmType = getLLVMType(paramSymbol.getType());

            String paramAddr = "%" + paramName + ".addr";
            llvmIr.append("  ").append(paramAddr).append(" = alloca ").append(llvmType).append(", align 4\n");
            llvmIr.append("  store ").append(llvmType).append(" %").append(paramName).append(", ").append(llvmType).append("* ").append(paramAddr).append(", align 4\n");
            localAllocaMap.put(paramName, paramAddr);
        }

        // Process statements in the function body
        AST functionBody = funcDeclAst.getChildren().get(2); // Statements node
        for (AST stmtAst : functionBody.getChildren()) {
            generateStatement(stmtAst, localTable, false);
        }

        // Ensure functions have a return, especially void ones or if last statement isn't a return
        if (returnType == null) { // Void function
            // Check if the last generated instruction was a terminator (like ret or br)
            if (!llvmIr.toString().endsWith("ret void\n") && !llvmIr.toString().endsWith("}\n")) { // Basic check
                llvmIr.append("  ret void\n");
            }
        } else if (returnType == SymbolType.INTEGER) {
            // For non-void, compiler should ensure all paths return.
            // If not, LLVM will complain. We might add a default ret 0 if no ret is found,
            // but this often hides bugs in source. For now, assume valid source.
            if (!llvmIr.toString().trim().endsWith("ret i32 %" + (tempCounter - 1)) && !llvmIr.toString().trim().endsWith("}")) {
                // A bit of a heuristic, if the IR doesn't end with a return, and it's an int function,
                // this could be an issue. A proper CFG analysis would be needed.
                // For simplicity, let's assume the AST guarantees a return for non-void functions.
            }
        }

        llvmIr.append("}\n");
    }

    private void generateStatement(AST stmtAst, FunctionSymbolTable localTable, boolean isMainContext) {
        ASTNodeType type = stmtAst.getRoot().getType(); //

        switch (type) {
            case VariableAssignment: //
                generateVariableAssignment(stmtAst, localTable, isMainContext);
                break;
            case Return: //
                generateReturn(stmtAst, localTable, isMainContext);
                break;
            case FunctionCall:
            case Print:
                // A function call can be a statement (e.g. `foo();` or `print(x);`)
                generateExpression(stmtAst, localTable, isMainContext); // Generate and discard result if it's a statement
                break;
            case If: //
                generateIfStatement(stmtAst, localTable, isMainContext);
                break;
            case For: //
                generateForLoop(stmtAst, localTable, isMainContext);
                break;
            // Other statements (Print is handled as a FunctionCall)
            default:
                llvmIr.append("  ; Unhandled statement type: ").append(type).append("\n");
                break;
        }
    }

    private void generateVariableAssignment(AST assignmentAst, FunctionSymbolTable localTable, boolean isMainContext) {
        AST identifierNode = assignmentAst.getChildren().get(0);
        String varName = identifierNode.getRoot().getValue(); //
        AST valueAst = assignmentAst.getChildren().get(1);

        String rhsLlvmValue = generateExpression(valueAst, localTable, isMainContext);

        Symbol symbol = null;
        String varAddr;

        if (!isMainContext && localTable != null) {
            symbol = localTable.lookup(varName); // Check local scope first
        }
        if (symbol == null) { // Either global or in main context referring to a global
            symbol = symbolTableBuilder.main_table.lookup(varName);
            if (symbol == null) {
                llvmIr.append("  ; Error: Undefined variable '").append(varName).append("' in assignment.\n");
                return;
            }
        }

        String llvmType = getLLVMType(symbol.getType());

        if (localTable != null && localTable.getLocalSymbols().containsKey(varName)) { // It's a local variable
            varAddr = localAllocaMap.get(varName);
            if (varAddr == null) { // First assignment, needs alloca
                varAddr = "%" + varName + ".addr";
                // Insert alloca at the beginning of the entry block of the current function.
                // This is a simplification. A better way is to collect all allocas.
                // For now, we assume this variable was declared and alloca'd if it's a parameter.
                // If it's a new local var, it needs an alloca.
                // SymbolTableBuilder for local symbols populates them.
                // We should ensure allocas are made for all *declared* local vars at func entry.

                // Let's refine: allocas should happen at the start of the function.
                // For now, if it's not a parameter, it means it's a new local var.
                if (!localAllocaMap.containsKey(varName)) { // Truly new local variable
                    // Prepend alloca to the current function's entry block (complex to do perfectly here)
                    // Simplified: Assume allocas are handled or this is an update.
                    // A common strategy is to make a first pass for all local var declarations in a function.
                    // The current SymbolTableBuilder adds symbols as it finds assignments.
                    // We will assume if it's in localTable, it implies an alloca should exist or be created.
                    llvmIr.insert(llvmIr.indexOf("entry:\n") + "entry:\n".length(), // Hacky insertion
                            "  " + varAddr + " = alloca " + llvmType + ", align 4\n");
                    localAllocaMap.put(varName, varAddr);
                }
            }
        } else { // Global variable
            varAddr = "@" + varName;
        }
        //HERE
        llvmIr.append("  store ").append(llvmType).append(" ").append(rhsLlvmValue)
                .append(", ").append(llvmType).append("* ").append(varAddr).append(", align 4\n");
    }

    private void generateReturn(AST returnAst, FunctionSymbolTable localTable, boolean isMainContext) {
        if (currentFunctionReturnType == null || getLLVMType(currentFunctionReturnType).equals("void")) {
            llvmIr.append("  ret void\n");
        } else {
            AST returnValueAst = returnAst.getChildren().get(0); //
            String llvmReturnValue = generateExpression(returnValueAst, localTable, isMainContext);
            llvmIr.append("  ret ").append(getLLVMType(currentFunctionReturnType)).append(" ").append(llvmReturnValue).append("\n");
        }
    }

    private String generateExpression(AST exprAst, FunctionSymbolTable localTable, boolean isMainContext) {
        ASTNode rootNode = exprAst.getRoot();
        ASTNodeType type = rootNode.getType(); //

        switch (type) {
            case Integer: //
                return rootNode.getValue(); // Integer literal
            case Identifier:
                String varName = rootNode.getValue();
                String varAddr;
                Symbol symbol = null;

                // First check if this is a local variable we've allocated
                if (!isMainContext && localAllocaMap.containsKey(varName)) {
                    varAddr = localAllocaMap.get(varName);
                    symbol = localTable != null ? localTable.lookup(varName) : null;
                    if (symbol == null) {
                        // For loop iterators might not be in symbol table
                        symbol = symbolTableBuilder.main_table.lookup(varName);
                    }
                } else if (!isMainContext && localTable != null && localTable.getLocalSymbols().containsKey(varName)) {
                    // Regular local variable
                    symbol = localTable.lookup(varName);
                    varAddr = localAllocaMap.get(varName);
                } else {
                    // Global variable
                    symbol = symbolTableBuilder.main_table.lookup(varName);
                    varAddr = "@" + varName;
                }

                String llvmType = getLLVMType(symbol.getType());
                String tempLoad = newTemp();
                llvmIr.append("  ").append(tempLoad).append(" = load ").append(llvmType)
                        .append(", ").append(llvmType).append("* ").append(varAddr).append(", align 4\n");
                return tempLoad;

            case Plus:

            case Multiply:
            case Divide: //
            case Modulo:
                return generateBinaryOperation(exprAst, localTable, isMainContext, type);
            case Minus:
                return generateUnaryOperation(exprAst, localTable, isMainContext, type);
            case Equals:
            case NotEquals:
            case LessThan:
            case GreaterThan:
            case LessThanOrEqual:
            case GreaterThanOrEqual: //
                return generateComparisonOperation(exprAst, localTable, isMainContext, type);

            case FunctionCall:
                return generateFunctionCall(exprAst, localTable, isMainContext);
            case Print:
                return generatePrint(exprAst, localTable, isMainContext);

            case True:
                return "true";
            case False:
                return "false";
            case ListCreation:
                return generateList(exprAst, localTable, isMainContext);
            case ListAccess:
                return generateListAccess(exprAst, localTable, isMainContext);
            case ListAccessIndex:
                return generateListAccessIndex(exprAst, localTable, isMainContext);
            case Not: // Logical not
                AST operandNot = exprAst.getChildren().getFirst();
                String valNot = generateExpression(operandNot, localTable, isMainContext);
                String tempNot = newTemp();
                // Assuming valNot is i1: %tempNot = xor i1 %valNot, true
                // If valNot is i32 (0 or 1): %tempNot = icmp eq i32 %valNot, 0
                // For now, assume boolean operations are on i1 type.
                // If your language uses integers for booleans, adjust comparison.
                llvmIr.append("  ").append(tempNot).append(" = icmp eq ").append(getLLVMType(ASTNodeType.Boolean))
                        .append(" ").append(valNot).append(", false\n");
                return tempNot;

            default:
                llvmIr.append("  ; Unhandled expression type: ").append(type).append("\n");
                return "0"; // Default error value
        }
    }

    private String generateFunctionCall(AST callAst, FunctionSymbolTable localTable, boolean isMainContext) {
        String funcName = callAst.getChildren().getFirst().getRoot().getValue(); //
        AST argsContainerNode = callAst.getChildren().getLast(); // FunctionCallArguments

        FunctionSymbol funcSymbol;

        try {
            Symbol sym = symbolTableBuilder.main_table.lookup(funcName);
            if (sym instanceof FunctionSymbol) {
                funcSymbol = (FunctionSymbol) sym;
            } else {
                llvmIr.append("  ; Error: '").append(funcName).append("' is not a function.\n");
                return "0"; // Error value
            }
        } catch (IllegalArgumentException e) {
            llvmIr.append("  ; Error: Function '").append(funcName).append("' not found.\n");
            return "0"; // Error value
        }

        List<String> argTypesForCall = new ArrayList<>();
        int argIdx = 0;
        for (AST argAst : argsContainerNode.getChildren()) {
            String argVal = generateExpression(argAst, localTable, isMainContext);
            if (argIdx < funcSymbol.getParameters().size()) {
                String llvmType = getLLVMType(funcSymbol.getParameters().get(argIdx).getType());
                argTypesForCall.add(llvmType + " " + argVal);
            }
            argIdx++;
        }

        String callTemp = newTemp();
        String funcLlvmReturnType;

        funcLlvmReturnType = getLLVMType(funcSymbol.getReturnType());

        if (funcLlvmReturnType.equals("void")) {
            llvmIr.append("  call void @").append(funcName).append("(")
                    .append(String.join(", ", argTypesForCall)).append(")\n");
            return ""; // No return value for void call if used as statement
        } else {
            llvmIr.append("  ").append(callTemp).append(" = call ").append(funcLlvmReturnType).append(" @").append(funcName).append("(")
                    .append(String.join(", ", argTypesForCall)).append(")\n");
        }

        return callTemp;
    }

    private String generatePrint(AST printAst, FunctionSymbolTable localTable, boolean isMainContext) {
        // Existing code to get arguments
        if (printAst.getChildren().isEmpty()) {
            llvmIr.append("  ; Error: Print node has no arguments child.\n");
            return "0"; // Error value
        }
        AST argumentsNode = printAst.getChildren().getFirst();

        if (argumentsNode.getRoot().getType() != ASTNodeType.FunctionCallArguments) {
            llvmIr.append("  ; Error: Expected FunctionCallArguments as child of Print node.\n");
            return "0";
        }

        if (argumentsNode.getChildren().isEmpty()) {
            llvmIr.append("  ; Error: Print arguments node is empty.\n");
            return "0";
        }

        AST argToPrintAst = argumentsNode.getChildren().getFirst();

        // Check if we're printing a string literal
        if (argToPrintAst.getRoot().getType() == ASTNodeType.String) {
            return generatePrintStringLiteral(argToPrintAst.getRoot().getValue());
        } else {
            // Existing integer printing logic
            String llvmArgValue = generateExpression(argToPrintAst, localTable, isMainContext);
            String formatStrLabel = getGlobalStringLabel("%d\\0A");
            String formatStrPtr = newTemp();
            int formatStrLen = 4; // "%d\n\0"

            llvmIr.append("  ").append(formatStrPtr).append(" = getelementptr inbounds [")
                    .append(formatStrLen).append(" x i8], [").append(formatStrLen).append(" x i8]* ")
                    .append(formatStrLabel).append(", i64 0, i64 0\n");

            String callResultTemp = newTemp();
            llvmIr.append("  ").append(callResultTemp)
                    .append(" = call i32 (i8*, ...) @printf(i8* ")
                    .append(formatStrPtr).append(", i32 ").append(llvmArgValue).append(")\n");

            return callResultTemp;
        }
    }

    private String generatePrintStringLiteral(String stringLiteral) {
        // Create global constant for the string literal
        String strLabel = getGlobalStringLabel(stringLiteral);

        // Create format string for "%s\n"
        String formatStrLabel = getGlobalStringLabel("%s\\0A");

        // Get pointers to both strings
        String formatStrPtr = newTemp();
        llvmIr.append("  ").append(formatStrPtr).append(" = getelementptr inbounds [")
                .append(4).append(" x i8], [4 x i8]* ")  // "%s\n\0" is 4 chars
                .append(formatStrLabel).append(", i64 0, i64 0\n");

        String strLiteralPtr = newTemp();
        int strLen = stringLiteral.length() + 1; // +1 for null terminator
        llvmIr.append("  ").append(strLiteralPtr).append(" = getelementptr inbounds [")
                .append(strLen).append(" x i8], [").append(strLen).append(" x i8]* ")
                .append(strLabel).append(", i64 0, i64 0\n");

        // Call printf with string format and string literal
        String callResultTemp = newTemp();
        llvmIr.append("  ").append(callResultTemp)
                .append(" = call i32 (i8*, ...) @printf(i8* ")
                .append(formatStrPtr).append(", i8* ").append(strLiteralPtr).append(")\n");

        return callResultTemp;
    }

    private String generateBinaryOperation(AST exprAst, FunctionSymbolTable localTable, boolean isMainContext, ASTNodeType opType) {
        AST lhsAst = exprAst.getChildren().get(0);
        AST rhsAst = exprAst.getChildren().get(1);

        String lhsVal = generateExpression(lhsAst, localTable, isMainContext);
        String rhsVal = generateExpression(rhsAst, localTable, isMainContext);

        String resultTemp = newTemp();
        String llvmOp = "";
        // Assuming integer operations for now
        String opIrType = "i32";

        switch (opType) {
            case Plus:
                llvmOp = "add nsw";
                break;
            case Minus:
                llvmOp = "sub nsw";
                break;
            case Multiply:
                llvmOp = "mul nsw";
                break;
            case Divide:
                llvmOp = "sdiv";
                break; // Signed division
            case Modulo:
                llvmOp = "srem";
                break; // Signed remainder
            default:
                llvmIr.append("  ; Unsupported binary operator: ").append(opType).append("\n");
                return "0";
        }
        llvmIr.append("  ").append(resultTemp).append(" = ").append(llvmOp).append(" ")
                .append(opIrType).append(" ").append(lhsVal).append(", ").append(rhsVal).append("\n");
        return resultTemp;
    }

    private String generateUnaryOperation(AST exprAst, FunctionSymbolTable localTable, boolean isMainContext, ASTNodeType opType) {
        AST operandAst = exprAst.getChildren().getFirst();
        String operandVal = generateExpression(operandAst, localTable, isMainContext);

        String resultTemp = newTemp();
        String llvmOp = "";

        if (Objects.requireNonNull(opType) == ASTNodeType.Minus) {
            llvmOp = "sub nsw"; // Unary minus
        } else {
            llvmIr.append("  ; Unsupported unary operator: ").append(opType).append("\n");
            return "0";
        }
        llvmIr.append("  ").append(resultTemp).append(" = ").append(llvmOp).append(" i32 0, ").append(operandVal).append("\n");
        return resultTemp;
    }

    private String generateComparisonOperation(AST exprAst, FunctionSymbolTable localTable, boolean isMainContext, ASTNodeType opType) {
        AST lhsAst = exprAst.getChildren().get(0);
        AST rhsAst = exprAst.getChildren().get(1);

        String lhsVal = generateExpression(lhsAst, localTable, isMainContext);
        String rhsVal = generateExpression(rhsAst, localTable, isMainContext);

        String resultTemp = newTemp();
        String llvmCond = "";
        // Assuming integer comparisons for now
        String cmpIrType = "i32";

        switch (opType) {
            case Equals:
                llvmCond = "eq";
                break;
            case NotEquals:
                llvmCond = "ne";
                break;
            case LessThan:
                llvmCond = "slt";
                break; // Signed less than
            case GreaterThan:
                llvmCond = "sgt";
                break; // Signed greater than
            case LessThanOrEqual:
                llvmCond = "sle";
                break; // Signed less than or equal
            case GreaterThanOrEqual:
                llvmCond = "sge";
                break; // Signed greater than or equal
            default:
                llvmIr.append("  ; Unsupported comparison operator: ").append(opType).append("\n");
                return "false"; // Default to false for error
        }
        llvmIr.append("  ").append(resultTemp).append(" = icmp ").append(llvmCond).append(" ")
                .append(cmpIrType).append(" ").append(lhsVal).append(", ").append(rhsVal).append("\n");
        return resultTemp; // Result is i1 (boolean)
    }

    private void generateIfStatement(AST ifAst, FunctionSymbolTable localTable, boolean isMainContext) {
        // AST: If -> IfCondition -> Expr ; ThenStatements ; ElseStatements (optional)
        AST conditionAst = ifAst.getChildren().getFirst().getChildren().getFirst();
        String condValue = generateExpression(conditionAst, localTable, isMainContext); // Should be i1

        String thenLabel = newLabel("if.then");
        String elseLabel = newLabel("if.else");
        String endIfLabel = newLabel("if.end");

        // If there's no else branch, jump directly to endIfLabel if condition is false
        boolean hasElse = ifAst.getChildren().size() > 2 && ifAst.getChildren().get(2).getRoot().getType() == ASTNodeType.ElseStatements;
        String falseBranchLabel = hasElse ? elseLabel : endIfLabel;

        llvmIr.append("  br i1 ").append(condValue).append(", label %").append(thenLabel)
                .append(", label %").append(falseBranchLabel).append("\n");

        // Then block
        llvmIr.append(thenLabel).append(":\n");
        AST thenStatementsNode = ifAst.getChildren().get(1); // ThenStatements node
        for (AST stmt : thenStatementsNode.getChildren()) {
            generateStatement(stmt, localTable, isMainContext);
        }
        llvmIr.append("  br label %").append(endIfLabel).append("\n");

        // Else block (if exists)
        if (hasElse) {
            llvmIr.append(elseLabel).append(":\n");
            AST elseStatementsNode = ifAst.getChildren().get(2); // ElseStatements node
            for (AST stmt : elseStatementsNode.getChildren()) {
                generateStatement(stmt, localTable, isMainContext);
            }
            llvmIr.append("  br label %").append(endIfLabel).append("\n");
        }

        llvmIr.append(endIfLabel).append(":\n");
    }

    private void generateForLoop(AST forAst, FunctionSymbolTable localTable, boolean isMainContext) {
        // AST: For -> ForIterator -> Identifier ; ForIterable -> Range -> Args -> Integer/Identifier ; Statements
        AST iteratorNode = forAst.getChildren().getFirst().getChildren().getFirst();
        String iteratorName = iteratorNode.getRoot().getValue();

        AST iterableNode = forAst.getChildren().get(1).getChildren().getFirst(); // Range node
        AST rangeArgNode = iterableNode.getChildren().getFirst().getChildren().getFirst();

        if (iterableNode.getRoot().getType() != ASTNodeType.Range || iterableNode.getChildren().isEmpty() ||
                iterableNode.getChildren().getFirst().getChildren().isEmpty()) {
            llvmIr.append("  ; Pour l'instant, on a que range(INTEGER_LITERAL) ou range(IDENTIFIER).\n");
            return;
        }

        String loopHeaderLabel = newLabel("for.header");
        String loopBodyLabel = newLabel("for.body");
        String loopExitLabel = newLabel("for.exit");

        // Allocate iterator variable
        String iteratorAddr;
        if (isMainContext) {
            iteratorAddr = "@" + iteratorName;
        } else {
            iteratorAddr = "%" + iteratorName + ".addr";
            llvmIr.insert(llvmIr.lastIndexOf("entry:\n") + "entry:\n".length(),
                    "  " + iteratorAddr + " = alloca i32, align 4\n");
        }
        localAllocaMap.put(iteratorName, iteratorAddr);

        // Initialize iterator to 0
        llvmIr.append("  store i32 0, i32* ").append(iteratorAddr).append(", align 4\n");

        // Get range limit value based on the type of range argument
        String rangeLimitValue;
        if (rangeArgNode.getRoot().getType() == ASTNodeType.Integer) {
            // If range argument is an integer literal
            rangeLimitValue = rangeArgNode.getRoot().getValue();
            llvmIr.append("  br label %").append(loopHeaderLabel).append("\n");
        } else if (rangeArgNode.getRoot().getType() == ASTNodeType.Identifier) {
            // If range argument is an identifier
            rangeLimitValue = generateExpression(rangeArgNode, localTable, isMainContext);
            llvmIr.append("  br label %").append(loopHeaderLabel).append("\n");
        } else {
            llvmIr.append("  ; Error: Range argument must be an integer literal or identifier.\n");
            return;
        }

        // Loop Header
        llvmIr.append(loopHeaderLabel).append(":\n");
        String currentIterVal = newTemp();
        llvmIr.append("  ").append(currentIterVal).append(" = load i32, i32* ").append(iteratorAddr).append(", align 4\n");
        String condTemp = newTemp();
        llvmIr.append("  ").append(condTemp).append(" = icmp slt i32 ").append(currentIterVal).append(", ").append(rangeLimitValue).append("\n");
        llvmIr.append("  br i1 ").append(condTemp).append(", label %").append(loopBodyLabel).append(", label %").append(loopExitLabel).append("\n");

        // Loop Body
        llvmIr.append(loopBodyLabel).append(":\n");
        AST bodyStatementsNode = forAst.getChildren().get(2); // Statements node
        for (AST stmt : bodyStatementsNode.getChildren()) {
            generateStatement(stmt, localTable, isMainContext);
        }

        // Increment iterator
        String nextIterVal = newTemp();
        llvmIr.append("  ").append(nextIterVal).append(" = add nsw i32 ").append(currentIterVal).append(", 1\n");
        llvmIr.append("  store i32 ").append(nextIterVal).append(", i32* ").append(iteratorAddr).append(", align 4\n");
        llvmIr.append("  br label %").append(loopHeaderLabel).append("\n");

        // Loop Exit
        llvmIr.append(loopExitLabel).append(":\n");
    }


    private String generateList(AST listAst, FunctionSymbolTable localTable, boolean isMainContext) {
        int size = listAst.getChildren().size();
        String sizeStr = String.valueOf(size);

        // Alloue un tableau local sur la pile
        String listPtr = newTemp();
        llvmIr.append("  ").append(listPtr).append(" = alloca [")
                .append(sizeStr).append(" x i32], align 4\n");

        // Remplit chaque case du tableau
        List<String> elemPtrs = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            AST elemAst = listAst.getChildren().get(i);
            String value = generateExpression(elemAst, localTable, isMainContext);

            String elemPtr = newTemp();
            elemPtrs.add(elemPtr);
            llvmIr.append("  ").append(elemPtr)
                    .append(" = getelementptr inbounds [").append(sizeStr).append(" x i32], [")
                    .append(sizeStr).append(" x i32]* ").append(listPtr)
                    .append(", i32 0, i32 ").append(i).append("\n");
            llvmIr.append("  store i32 ").append(value)
                    .append(", i32* ").append(elemPtr).append(", align 4\n");
        }

        // Si la liste est affectée à une variable globale, il faut copier chaque élément
        // Cette logique doit être appelée dans generateVariableAssignment, pas ici directement.
        // Ici, on retourne juste le pointeur du tableau local.
        return listPtr;
    }


    private String generateListAccess(AST listAccessAst, FunctionSymbolTable localTable, boolean isMainContext) {
        // Assuming listAccessAst is a ListAccess node
        // This is a simplified version. The actual implementation would depend on the language's list semantics.
        // For now, let's assume we access an integer list.

        String listName = listAccessAst.getChildren().get(0).getRoot().getValue(); // e.g., %list
        String indexValue = generateExpression(listAccessAst.getChildren().get(1), localTable, isMainContext); // e.g., %index

        String resultTemp = newTemp();
        llvmIr.append("  ").append(resultTemp).append(" = getelementptr inbounds [10 x i32], [10 x i32]* ").append(listName).append(", i32 0, i32 ").append(indexValue).append("\n");
        llvmIr.append("  ").append(resultTemp).append(" = load i32, i32* ").append(resultTemp).append(", align 4\n");

        return resultTemp; // Return the LLVM representation of the accessed element
    }

    private String generateListAccessIndex(AST listAccessIndexAst, FunctionSymbolTable localTable, boolean isMainContext) {

        return ""; // Placeholder for list access by index
    }

}
