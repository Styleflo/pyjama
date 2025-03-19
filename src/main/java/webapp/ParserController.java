package webapp;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import parser.ParserResult;


@RestController
@RequestMapping("/api")
public class ParserController {
    @Autowired
    private ParserService parserService;

    @PostMapping("/parse")
    public CompilerResponse parseCode(@RequestBody CodeRequest codeRequest) {
        ParserResult result = parserService.parse(codeRequest.getCode());
        return new CompilerResponse(result);
    }
}
