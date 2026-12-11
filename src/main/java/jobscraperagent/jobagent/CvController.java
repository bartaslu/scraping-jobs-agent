package jobscraperagent.jobagent;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/cv")
public class CvController {
    private final ClaudeJobScoringService scoringService;

    public CvController(ClaudeJobScoringService scoringService) {
        this.scoringService = scoringService;
    }

    @PutMapping(consumes = "application/pdf", produces = "text/plain")
    public String importPdf(@RequestBody byte[] pdf){
        if(pdf.length == 0){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        return scoringService.importPdf(pdf);
    }

    @PutMapping(consumes = "text/plain", produces = "text/plain")
    public String importCv(@RequestBody String cv){
        if(cv.isBlank() || cv.length() > 80_000){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Supply CV text between 1 and 80000 characters"
            );
        }

        return scoringService.importCv(cv);
    }
}
