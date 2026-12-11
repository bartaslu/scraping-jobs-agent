package jobscraperagent.jobagent.source;

import jobscraperagent.jobagent.Job;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@Component
public class RemotiveJobSource implements JobSource {
    private final RestClient restClient;

    public RemotiveJobSource(RestClient.Builder builder){
        this.restClient = builder.baseUrl("https://remotive.com").build();
    }

    @Override
    public String getSourceName() {
        return "Remotive";
    }

    @Override
    public List<Job> fetchJobs() {
        JsonNode response = restClient.get()
                .uri("/api/remote-jobs?category=software-dev")
                .retrieve()
                .body(JsonNode.class);

        if(response == null || !response.path("jobs").isArray()){
            throw new IllegalStateException("Invalid response from Remotive API");
        }

        List<Job> jobs = new ArrayList<>();

        for(JsonNode item : response.path("jobs")){
            long id = item.path("id").asLong(-1);
            String title = item.path("title").asString("").strip();
            String company = item.path("company_name").asString("").strip();
            String postingUrl = item.path("url").asString("").strip();

            if(id <= 0 || title.isBlank() || company.isBlank() || postingUrl.isBlank()){
                continue;
            }

            String region = item.path("candidate_required_location").asString("").strip();
            String location = region.isBlank() ? "Remote" : "Remote - " + region;

            Job job = new Job(
                    getSourceName(),
                    Long.toString(id),
                    title,
                    company,
                    postingUrl,
                    location,
                    "Remote",
                    postingUrl,
                    item.path("description").asString(""),
                    null,
                    null,
                    parsePublishedDate(item.path("publication_date").asString()),
                    LocalDateTime.now()
            );

            jobs.add(job);
        }

        return jobs;
    }

    private LocalDate parsePublishedDate(String value){
        try{
            return LocalDate.parse(value, DateTimeFormatter.ISO_DATE_TIME);
        }catch(DateTimeParseException ignored) {
            return null;
        }
    }
}
