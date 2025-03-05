import AS.*;
import parser.*;
import java.io.IOException;
import TDS.*;

public class Main {
    public static void main(String[] args) throws IOException {
        Parser parser = new Parser("");
       // parser.parsed_text.elagate();
        AS AST=parser.getResult().getAST();
        SymbolTable symbolTable = new SymbolTable();

    }
}
