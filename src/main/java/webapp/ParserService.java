package webapp;

import parser.Parser;
import parser.ParserResult;
import org.springframework.stereotype.Service;

@Service
public class ParserService {
    public ParserResult parse(String code) {
        Parser parser = new Parser(code);
        return parser.getResult();
    }
}
