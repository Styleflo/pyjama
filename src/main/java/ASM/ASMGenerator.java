package ASM;

import AST.AST;
import AST.ASTNode;
import AST.ASTNodeType;
import TDS.Symbol;
import TDS.SymbolTable;
import TDS.Symbols.SymbolType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ASMGenerator {
    // ARM Subroutines from PDF (simplified for brevity, ensure full versions are used)
    private static final String PRINT_SUBROUTINE =
            """
                    print_sub
                        PUSH {r1-r3, lr}      ; Save r1-r3 and lr (original had r0-r2, but r0 is param)
                        MOV r3, r0            ; r3 = address of string to print
                        LDR r1, =_str_out     ; r1 = address of the output buffer
                    _print_loop
                        LDRB r2, [r3], #1     ; Load byte from string, increment pointer
                        STRB r2, [r1], #1     ; Store byte to output buffer, increment pointer
                        CMP r2, #0            ; Check for null terminator
                        BNE _print_loop
                        POP {r1-r3, pc}       ; Restore registers and return (pc gets lr)
                    """;
    private static final String PRINTLN_SUBROUTINE =
            """
                    println_sub
                        PUSH {r0-r3, lr}      ; Save r0-r3 and lr
                        MOV r3, r0            ; r3 = address of string to print
                        LDR r1, =_str_out     ; r1 = address of the output buffer
                    _println_loop
                        LDRB r2, [r3], #1     ; Load byte from string, increment pointer
                        STRB r2, [r1], #1     ; Store byte to output buffer, increment pointer
                        CMP r2, #0            ; Check for null terminator
                        BNE _println_loop
                        MOV r2, #10           ; ASCII for newline
                        STRB r2, [r1], #1     ; Store newline
                        MOV r2, #0            ; Null terminate the buffer string
                        STRB r2, [r1]
                        POP {r0-r3, pc}       ; Restore registers and return
                    """;
    private static final String MUL_SUBROUTINE =
            """
                    mul_sub ; R0 = R1 * R2
                        PUSH {r1-r3, lr} ; Save r1, r2, r3, lr
                        ; R1 and R2 are already parameters
                        MOV r3, #0       ; Accumulator for result (r0 will be overwritten by POP)
                    _mul_loop
                        CMP r2, #0
                        BEQ _mul_end
                        LSRS r2, r2, #1    ; Shift R2 right, set carry if LSB was 1
                        ADDCS r3, r3, r1   ; If carry set (LSB was 1), add R1 to result
                        LSL r1, r1, #1     ; Shift R1 left
                        B _mul_loop
                    _mul_end
                        MOV r0, r3         ; Move result to R0
                        POP {r1-r3, pc}
                    """;
    private static final String DIV_SUBROUTINE =
            """
                    div_sub ; R0 = R1 / R2 (quotient), R1 = R1 % R2 (remainder)
                        PUSH {r2-r5, lr}
                        ; R1 = dividend, R2 = divisor
                        MOV r0, #0      ; Quotient
                        MOV r3, #0      ; Sign flag (0 for positive result, 1 for negative)
                    
                        CMP r1, #0
                        RSBLT r1, r1, #0 ; Make dividend positive
                        EORLT r3, r3, #1 ; Toggle sign flag if dividend was negative
                    
                        CMP r2, #0
                        BEQ _div_error  ; Division by zero
                        RSBLT r2, r2, #0 ; Make divisor positive
                        EORLT r3, r3, #1 ; Toggle sign flag if divisor was negative
                    
                        MOV r4, r2      ; Current multiple of divisor
                        MOV r5, #1      ; Corresponding power of 2 for r4
                    
                    _div_max_loop
                        CMP r4, r1      ; While (divisor_multiple <= dividend)
                        LSLHI r4, r4, #1  ; Double divisor_multiple (unsigned higher)
                        LSLHI r5, r5, #1  ; Double power_of_2 (unsigned higher)
                        BHI _div_max_loop ; If r4 was not > r1 (overflow check implied by LSLHI not changing if too big)
                        CMP r4, r1      ; Check if r4 overshot (became > r1 or overflowed)
                        LSRGT r4, r4, #1  ; If r4 > r1, halve them back
                        LSRGT r5, r5, #1
                    
                    _div_loop
                        CMP r1, r4      ; If dividend >= current_divisor_multiple
                        SUBCS r1, r1, r4  ; Subtract current_divisor_multiple from dividend
                        ADDCS r0, r0, r5  ; Add power_of_2 to quotient
                        LSRS r4, r4, #1   ; Halve current_divisor_multiple
                        LSRS r5, r5, #1   ; Halve power_of_2
                        CMP r5, #0
                        BNE _div_loop     ; Continue if power_of_2 is not zero
                    
                        CMP r3, #1        ; Check sign flag
                        RSBNE r0, r0, #0  ; If sign is 1 (negative result), negate quotient
                        ; Remainder r1 has the sign of the original dividend (implicitly handled if dividend was made positive)
                        B _div_exit
                    _div_error
                        ; Handle division by zero - perhaps set R0 to a specific error or loop infinitely
                        ; For now, just exit. A proper error handling mechanism is better.
                    _div_exit
                        POP {r2-r5, pc}
                    """;
    private static final String ITOA_SUBROUTINE =
            """
                    itoa_sub ; Converts integer in R1 to string, stores at address in R2
                        PUSH {r0-r10, lr}
                        MOV r9, r2             ; R9 = buffer pointer
                        MOV r3, r1             ; R3 = number to convert
                        MOV r4, #10            ; Divisor
                        MOV r8, #0             ; Digit counter / current string length
                        MOV r5, #0             ; Temp for sign / first char
                        MOV r10, #0            ; Flag for is_negative / characters in current word
                    
                        CMP r3, #0
                        MOVLT r5, #'-'         ; Store '-' if negative
                        MOVLT r10, #1          ; Negative sign takes one char slot
                        RSBLT r3, r3, #0       ; Make number positive
                    
                        MOV r0, r9             ; R0 = start of buffer for reversing later
                    _itoa_loop
                        MOV r1, r3             ; Dividend for div_sub
                        MOV r2, r4             ; Divisor for div_sub (10)
                        PUSH {r0, r3, r4, r9, r10} ; Save registers that div_sub might clobber or we need
                        BL div_sub             ; R0 = R3 / 10, R1 = R3 % 10 (remainder)
                        POP {r0, r3, r4, r9, r10}  ; Restore registers
                        MOV r3, r0             ; Update number to R3 / 10
                        ADD r1, r1, #'0'        ; Convert remainder to ASCII digit
                        STRB r1, [r9], #1      ; Store digit in buffer, increment buffer ptr
                        ADD r8, r8, #1         ; Increment digit count
                        CMP r3, #0
                        BNE _itoa_loop
                    
                        CMP r10, #1            ; Was it negative?
                        STRBEQ r5, [r9], #1    ; If yes, store '-' sign
                        ADDEQ r8, r8, #1       ; Increment count for sign
                    
                        STRB r3, [r9], #0      ; Null terminate the string (r3 is 0 here)
                    
                        ; Reverse the string in place (from r0 to r9-1)
                        MOV r1, r0             ; r1 = start of string
                        MOV r2, r9
                        SUB r2, r2, #1         ; r2 = end of string (before null)
                    _itoa_reverse_loop
                        CMP r1, r2
                        BHS _itoa_reverse_end  ; Branch if higher or same (pointers crossed or met)
                        LDRB r3, [r1]
                        LDRB r4, [r2]
                        STRB r3, [r2], #-1
                        STRB r4, [r1], #1
                        B _itoa_reverse_loop
                    _itoa_reverse_end
                        MOV r0, r0             ; Return original buffer start address in R0
                        POP {r0-r10, pc}
                    """;
    private final AST ast;
    private final SymbolTable globalSymbolTable; // Global symbol table
    private final SymbolTable currentSymbolTable; // For current scope (global or function)
    private final StringBuilder code;
    private final StringBuilder dataSegment; // For string literals and other data
    private final Map<String, String> stringLiterals; // Map<actual_string, label>
    private int labelCounter = 0;
    private int stringLabelCounter = 0;


    public ASMGenerator(AST ast, SymbolTable symbolTable) {
        this.ast = ast;
        this.globalSymbolTable = symbolTable;
        this.currentSymbolTable = symbolTable; // Initially global
        this.code = new StringBuilder();
        this.dataSegment = new StringBuilder();
        this.stringLiterals = new HashMap<>();
    }

    private String createLabel(String prefix) {
        return prefix + "_" + (labelCounter++);
    }

    private String getOrAddStringLiteral(String value) {
        if (stringLiterals.containsKey(value)) {
            return stringLiterals.get(value);
        }
        String label = "_str_" + (stringLabelCounter++);
        stringLiterals.put(value, label);

        // Convert string to DCD format (hex words, little-endian bytes within words)
        // Example: "Hello!" -> 0x6C6C6548, 0x00216F6C (assuming H e l l o !)
        // VisUAL PDF shows: _str_1 DCD 0x6C6C6548, 0x216F -> "Hello!" (page 5)
        // This implies bytes are reversed within each 4-byte word for little-endian interpretation.
        // H=48, e=65, l=6C, l=6C -> 48656C6C -> 0x6C6C6548 (reversed)
        // o=6F, !=21, \0=00, \0=00 -> 6F210000 -> 0x0000216F (reversed)
        // Let's try to match the PDF's DCD generation style.

        List<String> hexWords = new ArrayList<>();
        byte[] bytes = value.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        int len = bytes.length;
        for (int i = 0; i < len; i += 4) {
            int word = 0;
            // Construct word in little-endian byte order
            word |= (bytes[i] & 0xFF);
            if (i + 1 < len) word |= (bytes[i + 1] & 0xFF) << 8;
            if (i + 2 < len) word |= (bytes[i + 2] & 0xFF) << 16;
            if (i + 3 < len) word |= (bytes[i + 3] & 0xFF) << 24;
            hexWords.add(String.format("0x%08X", word));
        }
        // Add null terminator if not naturally aligned
        if (len % 4 != 0 || len == 0) { // Ensure null termination is captured
            int lastWordIdx = hexWords.isEmpty() ? -1 : hexWords.size() - 1;
            int lastByteInString = len > 0 ? bytes[len - 1] : -1;

            boolean needsExplicitNullDCD = len <= 0 || lastByteInString != 0 || (len % 4 != 1);

            // String ends with \0 and it's the only byte in the last DCD part


            if (len == 0) { // Empty string
                hexWords.add("0x00000000");
            } else if (needsExplicitNullDCD && (len % 4 != 0 || bytes[len - 1] != 0)) {
                // If the string length is not a multiple of 4, the last word already contains padding zeros if we used calloc-like behavior.
                // We need to ensure the explicit null terminator is present.
                // If the string length IS a multiple of 4, but the last char is not \0, add a new DCD for \0.
                if (len % 4 == 0 && bytes[len - 1] != 0) {
                    hexWords.add("0x00000000");
                } else if (len % 4 != 0) {
                    // The current last word might not have a \0 if the original string filled it.
                    // Example: "abc" -> 0x00636261. Needs a separate 0x00000000 for null term.
                    // Or, ensure the existing last partial word has its remaining bytes as 0.
                    // The loop for (int i = 0; i < len; i += 4) already handles this by only ORing existing bytes.
                    // We just need to ensure the *next* byte is zero if the string doesn't end on a word boundary.
                    // The simplest is to ensure the byte array passed to DCD logic is null-terminated.
                    // Let's re-do the byte array to be explicitly null-terminated.

                    byte[] nullTerminatedBytes = new byte[len + 1];
                    System.arraycopy(bytes, 0, nullTerminatedBytes, 0, len);
                    nullTerminatedBytes[len] = 0; // Explicit null terminator

                    hexWords.clear();
                    for (int i = 0; i < nullTerminatedBytes.length; i += 4) {
                        int word = 0;
                        if (i < nullTerminatedBytes.length) word |= (nullTerminatedBytes[i] & 0xFF);
                        if (i + 1 < nullTerminatedBytes.length) word |= (nullTerminatedBytes[i + 1] & 0xFF) << 8;
                        if (i + 2 < nullTerminatedBytes.length) word |= (nullTerminatedBytes[i + 2] & 0xFF) << 16;
                        if (i + 3 < nullTerminatedBytes.length) word |= (nullTerminatedBytes[i + 3] & 0xFF) << 24;
                        hexWords.add(String.format("0x%08X", word));
                    }
                }
            }
        }
        if (hexWords.isEmpty()) { // Should not happen if string is "" due to above logic
            hexWords.add("0x00000000"); // For empty string, one word of zeros
        }


        dataSegment.append(label).append(" DCD ").append(String.join(", ", hexWords)).append("\n");
        return label;
    }


    public String generate() {
        // Emit subroutines first
        code.append("; Subroutines\n");
        code.append(PRINT_SUBROUTINE).append("\n");
        code.append(PRINTLN_SUBROUTINE).append("\n");
        code.append(MUL_SUBROUTINE).append("\n");
        code.append(DIV_SUBROUTINE).append("\n");
        code.append(ITOA_SUBROUTINE).append("\n");
        code.append("\n");

        // Standard data definitions
        dataSegment.append("; Data Segment\n");
        dataSegment.append("_str_out FILL 0x1000 ; Buffer for print subroutines\n");
        dataSegment.append("_int_buffer FILL 12 ; Buffer for itoa (11 digits for 32-bit int + sign + null)\n"); // Added buffer for itoa


        // Main program prologue
        code.append("main\n");
        code.append("    PUSH {lr, r12}    ; Save Link Register and old Base Pointer (r12)\n");
        code.append("    MOV r12, sp       ; Set new Base Pointer\n");

        // Calculate total size for local variables in the main scope
        // This assumes globalSymbolTable is for the 'main' function's scope or global scope treated as main's locals
        int mainLocalsSize = globalSymbolTable.globalSymbols.size();
        if (mainLocalsSize > 0) {
            code.append(String.format("    SUB sp, sp, #%d   ; Allocate space for main's local variables\n", mainLocalsSize));
        }

        // Process the main part of the AST (typically global statements)
        // The AST structure is Root -> {FunctionsDeclarations, Statements}
        if (ast.getRoot().getType() == ASTNodeType.Root) {
            for (AST child : ast.getChildren()) {
                if (child.getRoot().getType() == ASTNodeType.Statements) {
                    processStatements(child);
                }
                // Add processing for FunctionsDeclarations if you have them at global level
            }
        } else {
            // Fallback if root is not as expected, or handle direct statements
            processNode(ast);
        }


        // Main program epilogue
        if (mainLocalsSize > 0) {
            code.append(String.format("    ADD sp, sp, #%d   ; Deallocate main's local variables\n", mainLocalsSize));
        }
        code.append("    MOV r0, #0        ; Return 0 from main\n");
        code.append("    POP {pc, r12}     ; Restore PC (from LR) and old Base Pointer, then return\n\n");


        // Append collected data segment items (string literals)
        code.append(dataSegment);
        code.append("\n");
        code.append("END\n");

        return code.toString();
    }

    private void processStatements(AST statementsNode) {
        for (AST statement : statementsNode.getChildren()) {
            processNode(statement);
        }
    }

    private void processNode(AST node) {
        if (node == null || node.getRoot() == null) {
            code.append("    ; WARN: Null node or root encountered in processNode\n");
            return;
        }
        ASTNode rootNode = node.getRoot();
        ASTNodeType type = rootNode.getType();
        code.append("    ; Processing AST Node: ").append(type).append(rootNode.getValue() != null ? " (" + rootNode.getValue() + ")" : "").append("\n");

        switch (type) {
            case Root: // Should be handled by generate()
                for (AST child : node.getChildren()) {
                    processNode(child);
                }
                break;
            case Statements:
                processStatements(node);
                break;

            case VariableAssignment:
                // Child 0: Identifier, Child 1: Value/Expression
                AST varIdentifierNode = node.getChildren().get(0);
                AST valueNode = node.getChildren().get(1);
                String varName = varIdentifierNode.getRoot().getValue();
                Symbol symbol = currentSymbolTable.lookup(varName);

                if (symbol == null) {
                    code.append("    ; ERROR: Symbol not found for variable: ").append(varName).append("\n");
                    return;
                }
                int offset = symbol.getOffset();

                // Evaluate the right-hand side, result expected in R0
                processExpression(valueNode, "r0");

                // Store the result (from R0) into the variable's stack location
                code.append(String.format("    STR r0, [r12, #%d] ; Store value in %s\n", offset, varName));
                break;

            case Print: // This is a special node from your AST pruning for print()
                // Child 0: FunctionCallArguments, Child 0 of that: Actual Argument
                AST argNode = node.getChildren().getFirst().getChildren().getFirst();
                SymbolType argType = getNodeType(argNode); // Helper to determine if int or string

                processExpression(argNode, "r0"); // Argument value/address in R0

                if (argType == SymbolType.INTEGER) {
                    code.append("    MOV r1, r0             ; R1 = integer value to print\n");
                    code.append("    LDR r2, =_int_buffer   ; R2 = buffer for itoa\n");
                    code.append("    BL itoa_sub            ; Convert int to string, R0 = address of string in _int_buffer\n");
                    // R0 already contains the address of the string from itoa_sub
                    code.append("    BL println_sub         ; Print the string with newline\n");
                } else if (argType == SymbolType.STRING) {
                    // R0 should already contain the address of the string literal
                    code.append("    BL println_sub         ; Print the string with newline\n");
                } else {
                    code.append("    ; ERROR: Unsupported type for print\n");
                }
                break;

            case If:
                // Child 0: Condition, Child 1: ThenStatements, Child 2 (optional): ElseStatements
                String elseLabel = createLabel("if_else");
                String endIfLabel = createLabel("if_end");

                AST conditionNode = node.getChildren().getFirst();
                processExpression(conditionNode, "r0"); // Condition result in R0 (0 for false, non-zero for true)
                code.append("    CMP r0, #0           ; Compare condition result with 0\n");

                boolean hasElse = node.getChildren().size() > 2 && node.getChildren().get(2) != null;
                if (hasElse) {
                    code.append(String.format("    BEQ %s          ; Branch to else if condition is false\n", elseLabel));
                } else {
                    code.append(String.format("    BEQ %s          ; Branch to end_if if condition is false and no else\n", endIfLabel));
                }

                // Then block
                AST thenStatementsNode = node.getChildren().get(1);
                processStatements(thenStatementsNode);

                if (hasElse) {
                    code.append(String.format("    B %s            ; Branch to end_if after then block\n", endIfLabel));
                    code.append(String.format("%s:\n", elseLabel));
                    AST elseStatementsNode = node.getChildren().get(2);
                    processStatements(elseStatementsNode);
                }
                code.append(String.format("%s:\n", endIfLabel));
                break;

            // Expressions are handled by processExpression, not directly here unless they are top-level statements (e.g. function call)
            case FunctionCall: // For function calls that are statements
                processFunctionCall(node, null); // No destination register for statement calls
                break;

            default:
                code.append("    ; Unimplemented AST node type in processNode: ").append(type).append("\n");
        }
    }

    // Processes an expression and leaves the result in the specified destination register
    private void processExpression(AST exprNode, String destRegister) {
        ASTNode rootNode = exprNode.getRoot();
        ASTNodeType type = rootNode.getType();
        code.append("    ; Processing Expression Node: ").append(type).append(rootNode.getValue() != null ? " (" + rootNode.getValue() + ")" : "").append(" for reg ").append(destRegister).append("\n");


        switch (type) {
            case Integer:
                String intValue = rootNode.getValue();
                code.append(String.format("    LDR %s, =%s\n", destRegister, intValue));
                break;
            case True:
                code.append(String.format("    MOV %s, #1\n", destRegister));
                break;
            case False:
                code.append(String.format("    MOV %s, #0\n", destRegister));
                break;
            case String: // String literal
                String strValue = rootNode.getValue();
                String strLabel = getOrAddStringLiteral(strValue);
                code.append(String.format("    LDR %s, =%s ; Load address of string '%s'\n", destRegister, strLabel, strValue.length() > 15 ? strValue.substring(0, 12) + "..." : strValue));
                break;
            case Identifier:
                String varName = rootNode.getValue();
                Symbol symbol = currentSymbolTable.lookup(varName);
                if (symbol != null) {
                    int offset = symbol.getOffset();
                    code.append(String.format("    LDR %s, [r12, #%d] ; Load %s from stack\n", destRegister, offset, varName));
                } else {
                    code.append(String.format("    ; ERROR: Symbol %s not found in processExpression\n", varName));
                    code.append(String.format("    MOV %s, #0 ; Default to 0 for undefined var\n", destRegister));
                }
                break;

            case Plus:
            case Minus:
            case Multiply:
            case Divide:
                handleArithmetic(exprNode, destRegister);
                break;

            case Equals:
            case NotEquals:
            case LessThan:
            case GreaterThan:
            case LessThanOrEqual:
            case GreaterThanOrEqual:
                handleComparison(exprNode, destRegister);
                break;

            case FunctionCall:
                processFunctionCall(exprNode, destRegister);
                break;


            default:
                code.append(String.format("    ; Unimplemented AST node type in processExpression: %s\n", type));
                code.append(String.format("    MOV %s, #-1 ; Default error value for unimplemented expression\n", destRegister));

        }
    }

    private void handleArithmetic(AST arithNode, String destRegister) {
        AST leftNode = arithNode.getChildren().get(0);
        AST rightNode = arithNode.getChildren().get(1);

        // Process right operand first, result in r1 (or pushed if destRegister is r1)
        String rightReg = "r1";
        if (destRegister.equals("r1")) { // Avoid clobbering if dest is r1
            processExpression(rightNode, "r2"); // temp use r2
            rightReg = "r2";
        } else {
            processExpression(rightNode, "r1");
        }


        // Process left operand, result in destRegister (e.g., r0)
        processExpression(leftNode, destRegister);

        // Now, destRegister has left operand, rightReg (r1 or r2) has right operand
        // Perform operation: op destRegister, destRegister, rightReg

        switch (arithNode.getRoot().getType()) {
            case Plus:
                code.append(String.format("    ADD %s, %s, %s\n", destRegister, destRegister, rightReg));
                break;
            case Minus:
                code.append(String.format("    SUB %s, %s, %s\n", destRegister, destRegister, rightReg));
                break;
            case Multiply:
                // mul_sub expects R1 = operand1, R2 = operand2. Result in R0.
                // Current: destRegister has left, rightReg has right.
                // We need to ensure operands are in R1 and R2 for the call.
                // Result will be in R0. If destRegister is not R0, move R0 to destRegister.
                code.append(String.format("    PUSH {%s, %s, lr} ; Save caller regs and lr\n", destRegister, rightReg)); // Save original values if they are r0-r3
                if (!destRegister.equals("r1"))
                    code.append(String.format("    MOV r1, %s ; Operand 1 for mul_sub\n", destRegister));
                if (!rightReg.equals("r2"))
                    code.append(String.format("    MOV r2, %s ; Operand 2 for mul_sub\n", rightReg));

                code.append("    BL mul_sub\n");
                if (!destRegister.equals("r0")) { // If result needs to be in a reg other than r0
                    code.append(String.format("    MOV %s, r0 ; Move result from r0 to %s\n", destRegister, destRegister));
                }
                code.append(String.format("    POP {%s, %s, lr} ; Restore caller regs and lr\n", destRegister, rightReg));
                break;
            case Divide:
                // div_sub expects R1 = dividend, R2 = divisor. Result (quotient) in R0.
                code.append(String.format("    PUSH {%s, %s, lr} ; Save caller regs and lr\n", destRegister, rightReg));
                if (!destRegister.equals("r1"))
                    code.append(String.format("    MOV r1, %s ; Dividend for div_sub\n", destRegister));
                if (!rightReg.equals("r2"))
                    code.append(String.format("    MOV r2, %s ; Divisor for div_sub\n", rightReg));

                code.append("    BL div_sub\n");
                if (!destRegister.equals("r0")) { // If result needs to be in a reg other than r0
                    code.append(String.format("    MOV %s, r0 ; Move quotient from r0 to %s\n", destRegister, destRegister));
                }
                code.append(String.format("    POP {%s, %s, lr} ; Restore caller regs and lr\n", destRegister, rightReg));
                break;
            default:
                code.append("    ; ERROR: Unknown arithmetic op\n");
        }
    }

    private void handleComparison(AST compNode, String destRegister) {
        AST leftNode = compNode.getChildren().get(0);
        AST rightNode = compNode.getChildren().get(1);

        processExpression(rightNode, "r1"); // Right operand in R1
        processExpression(leftNode, "r0");  // Left operand in R0

        code.append("    CMP r0, r1         ; Compare R0 and R1\n");

        String trueLabel = createLabel("comp_true");
        String endCompLabel = createLabel("comp_end");

        // Set destRegister to 1 if true, 0 if false
        switch (compNode.getRoot().getType()) {
            case Equals:
                code.append(String.format("    MOVEQ %s, #1       ; Set to 1 if equal\n", destRegister));
                code.append(String.format("    MOVNE %s, #0       ; Set to 0 if not equal\n", destRegister));
                break;
            case NotEquals:
                code.append(String.format("    MOVNE %s, #1       ; Set to 1 if not equal\n", destRegister));
                code.append(String.format("    MOVEQ %s, #0       ; Set to 0 if equal\n", destRegister));
                break;
            case LessThan: // r0 < r1
                code.append(String.format("    MOVLT %s, #1       ; Signed less than\n", destRegister));
                code.append(String.format("    MOVGE %s, #0\n", destRegister));
                break;
            case GreaterThan: // r0 > r1
                code.append(String.format("    MOVGT %s, #1       ; Signed greater than\n", destRegister));
                code.append(String.format("    MOVLE %s, #0\n", destRegister));
                break;
            case LessThanOrEqual: // r0 <= r1
                code.append(String.format("    MOVLE %s, #1       ; Signed less than or equal\n", destRegister));
                code.append(String.format("    MOVGT %s, #0\n", destRegister));
                break;
            case GreaterThanOrEqual: // r0 >= r1
                code.append(String.format("    MOVGE %s, #1       ; Signed greater than or equal\n", destRegister));
                code.append(String.format("    MOVLT %s, #0\n", destRegister));
                break;
            default:
                code.append("    ; ERROR: Unknown comparison op\n");
                code.append(String.format("    MOV %s, #0 ; Default to false for unknown comparison\n", destRegister));
        }
    }


    private void processFunctionCall(AST callNode, String destRegister) {
        // Child 0: Identifier (function name)
        // Child 1: FunctionCallArguments
        String funcName = callNode.getChildren().get(0).getRoot().getValue();
        AST argsContainerNode = callNode.getChildren().get(1);
        List<AST> argNodes = argsContainerNode.getChildren();

        code.append(String.format("    ; Preparing for function call to %s\n", funcName));

        // Evaluate arguments and push them onto the stack in reverse order (or pass via R0-R3 if convention allows)
        // For simplicity, let's assume stack-based argument passing for now, as per some PDF examples.
        // ARM EABI typically uses R0-R3 then stack. Subroutines here use R0, R1, R2.
        // Let's assume simple functions might take args in R0, R1...
        // If it's a known subroutine like print, mul, div, itoa, their conventions are fixed.

        // For general function calls, we'd need to know their signature.
        // For now, let's assume we PUSH arguments and the callee cleans them up, or we clean them up.
        // The PDF examples for class methods (e.g., Voiture::Voiture) use STMFA SP!, {args} then ADD SP, SP, #size
        // and then STR [SP, #-offset] for params. This is complex.

        // Let's simplify: push args right-to-left.
        int totalArgSize = 0;
        for (int i = argNodes.size() - 1; i >= 0; i--) {
            processExpression(argNodes.get(i), "r0"); // Arg value in R0
            code.append("    PUSH {r0}          ; Push argument\n");
            totalArgSize += 4; // Assuming all args are 4 bytes
        }

        code.append(String.format("    BL %s_func         ; Call function %s (assuming label format)\n", funcName, funcName));

        // Clean up stack (caller cleans)
        if (totalArgSize > 0) {
            code.append(String.format("    ADD sp, sp, #%d    ; Pop arguments from stack\n", totalArgSize));
        }

        // If the function call is part of an expression, result is expected in destRegister (usually R0 from callee)
        if (destRegister != null && !destRegister.equals("r0")) {
            code.append(String.format("    MOV %s, r0         ; Move result from R0 to %s\n", destRegister, destRegister));
        }
        // If destRegister is null, it's a statement, result in R0 is ignored.
    }


    // Helper to get the type of an ASTNode (e.g., for print argument)
    // This is a simplification; type checking should ideally happen before ASM generation.
    private SymbolType getNodeType(AST astNode) {
        if (astNode == null || astNode.getRoot() == null) return SymbolType.VOID; // Or some other default/error type

        ASTNodeType type = astNode.getRoot().getType();
        return switch (type) {
            case Integer -> SymbolType.INTEGER;
            case String -> SymbolType.STRING;
            case True, False -> SymbolType.BOOLEAN;
            case Identifier -> {
                Symbol symbol = currentSymbolTable.lookup(astNode.getRoot().getValue());
                yield (symbol != null) ? symbol.getType() : SymbolType.VOID;
            }
            // For expressions like Plus, Minus, etc., the type would be the result type (e.g. INTEGER)
            // This requires more sophisticated type inference. For now, assume simple cases.
            case Plus, Minus, Multiply, Divide -> SymbolType.INTEGER; // Assuming integer arithmetic
            default -> SymbolType.VOID; // Unknown
        };
    }
}
