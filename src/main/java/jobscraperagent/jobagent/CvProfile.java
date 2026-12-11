package jobscraperagent.jobagent;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class CvProfile {
    static final long PROFILE_ID = 1L;

    @Id
    private Long id;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String notes;

    protected CvProfile(){}

    CvProfile(String notes){
        this.id = PROFILE_ID;
        this.notes = notes;
    }

    public String getNotes(){
        return notes;
    }
}
