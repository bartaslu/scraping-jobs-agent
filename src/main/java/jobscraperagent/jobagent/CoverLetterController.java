package jobscraperagent.jobagent;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/cover-letter")
public class CoverLetterController {
    record CoverLetterRequest(
            @NotBlank @Pattern(regexp = "https?://\\S+", message = "must be an http(s) link")
            String url
    ){}

    private final CoverLetterService service;

    public  CoverLetterController(CoverLetterService service){
        this.service = service;
    }

    @GetMapping(value = "/questions", produces = "text/plain")
    public String questions(){
        return """
                What is your full name and how can an employer contact you?
                What kind of role are you looking for, and why?
                Which project are you most proud of, and what did you do in it?
                What are your strongest skills, with an example of each?
                What do you want to learn next?
                Why would a team enjoy working with you?
                When can you start, and are you open to remote or relocation?
                What tone should your letters have?
                """;
        }

    @PutMapping(value = "/answers", consumes = "text/plain")
    public void saveAnswers(@RequestBody String answers){
        service.saveAnswers(answers);
    }

    @PostMapping(produces = "text/plain;charset=UTF-8")
    public String generate(@Valid @RequestBody CoverLetterRequest request){
        return service.generate(request.url());
    }

    //
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<String> explain(ResponseStatusException e){
        return ResponseEntity.status(e.getStatusCode()).body(e.getReason());
    }
}
