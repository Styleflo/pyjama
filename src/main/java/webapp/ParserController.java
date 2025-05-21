package webapp;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import parser.ParserResult;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;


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

    @PostMapping("/execute-llvm")
    public Map<String, String> executeLLVM(@RequestBody Map<String, String> request) {
        String llvmCode = request.get("llvm_code");
        Map<String, String> response = new HashMap<>();

        try {
            // Save LLVM code to temporary file
            Path tempFile = Files.createTempFile("program", ".ll");
            Files.writeString(tempFile, llvmCode);

            // Execute using lli (LLVM interpreter)
            ProcessBuilder pb = new ProcessBuilder("lli", tempFile.toString());
            Process process = pb.start();

            // Get output and errors
            String output = new String(process.getInputStream().readAllBytes());
            String errors = new String(process.getErrorStream().readAllBytes());

            // Clean up
            Files.delete(tempFile);

            response.put("output", output);
            response.put("errors", errors);
            response.put("success", String.valueOf(process.waitFor() == 0));
        } catch (Exception e) {
            response.put("success", "false");
            response.put("errors", e.getMessage());
        }

        return response;
    }

    @PostMapping("/compile-llvm")
    public Map<String, String> compileLLVM(@RequestBody Map<String, String> request) {
        String llvmCode = request.get("llvm_code");
        Map<String, String> response = new HashMap<>();

        try {
            // Save LLVM code to temporary file
            Path tempLlvmFile = Files.createTempFile("program", ".ll");
            Path tempAsmFile = Files.createTempFile("program", ".s");
            Files.writeString(tempLlvmFile, llvmCode);

            // Execute llc to compile LLVM IR to assembly
            ProcessBuilder pb = new ProcessBuilder("llc", "-o", tempAsmFile.toString(), tempLlvmFile.toString());
            Process process = pb.start();

            int exitCode = process.waitFor();
            if (exitCode == 0) {
                // Read the assembly code
                String assemblyCode = Files.readString(tempAsmFile);
                response.put("assembly", assemblyCode);
                response.put("success", "true");
            } else {
                String errors = new String(process.getErrorStream().readAllBytes());
                response.put("success", "false");
                response.put("errors", errors);
            }

            // Clean up
            Files.delete(tempLlvmFile);
            Files.delete(tempAsmFile);
        } catch (Exception e) {
            response.put("success", "false");
            response.put("errors", e.getMessage());
        }

        return response;
    }
}
