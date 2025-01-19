package webapp;

import AS.ParserResult;
import org.springframework.stereotype.Service;
import AS.Parser;

@Service
public class ParserService {
    public ParserResult parse(String code) {
        Parser parser = new Parser(code);
        return parser.getResult();
    }
}
