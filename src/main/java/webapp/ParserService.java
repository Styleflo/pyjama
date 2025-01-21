package webapp;

import AS.ASVisualizer;
import AS.Parser;
import AS.ParserResult;
import org.springframework.stereotype.Service;

@Service
public class ParserService {
    public ParserResult parse(String code) {
        Parser parser = new Parser(code);
        ASVisualizer.printMermaidCode(parser.tree);
        parser.tree.elagate();
        return parser.getResult();
    }
}
