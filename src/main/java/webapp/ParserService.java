package webapp;

import org.springframework.stereotype.Service;
import parser.Parser;
import parser.ParserResult;

@Service
public class ParserService {
    public ParserResult parse(String code) {
        Parser parser = new Parser(code);
        return parser.getResult();
    }
}
