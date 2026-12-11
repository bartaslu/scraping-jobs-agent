package jobscraperagent.jobagent.source;

import jobscraperagent.jobagent.Job;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@Component
public class JobicySource implements JobSource{
        private static final String FEED = "/api/jobs?geo=europe&industry=engineering&count=100";

        private final RestClient restClient;

        public JobicySource(RestClient.Builder builder){
            this.restClient = builder.baseUrl("https://jobicy.com").build();
        }

        @Override
        public String getSourceName(){
            return "Jobicy";
        }

        @Override
        public List<Job> fetchJobs(){
            List<Job> jobs = new ArrayList<>();
            String cursor = "";

            do{
                var request = restClient.get();
                JsonNode page = (cursor.isEmpty()
                        ? request.uri(FEED)
                        : request.uri(FEED + "&cursor={cursor}", cursor))
                        .retrieve()
                        .body(JsonNode.class);

                if(page == null || !page.path("jobs").isArray()){
                    throw new IllegalStateException("Invalid response from Jobicy API");
                }

                for (JsonNode item : page.path("jobs")){
                    long id = item.path("id").asLong(-1);
                    String title = item.path("jobTitle").asString("").strip();
                    String company = item.path("companyName").asString("").strip();
                    String url = item.path("url").asString("").strip();

                    if(id <= 0 || title.isEmpty() || company.isEmpty() || url.isEmpty()){
                        continue;
                    }

                    String region = item.path("jobGeo").asString("").strip();
                    String location = region.isEmpty() ? "Remote" : "Remote - " + region;

                    jobs.add(new Job(
                            getSourceName(),
                            Long.toString(id),
                            title,
                            company,
                            url,
                            location,
                            "Remote",
                            url,
                            item.path("jobDescription").asString(""),
                            null,
                            null,
                            parsePublishedeDate(item.path("pubDate").asString()),
                            null
                    ));
                }

                cursor = page.path("nextCursor").asString("");
            } while (!cursor.isEmpty());

            return jobs;
        }

    private LocalDate parsePublishedeDate(String value) {
        try{
            return OffsetDateTime.parse(value).toLocalDate();
        }catch (DateTimeParseException ignored)
        {
            return null;
        }
    }
}
