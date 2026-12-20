package model;

import java.io.Serializable;
import java.time.LocalDate;

public class TutorRequest implements Serializable, Searchable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int familyId;
    private String subject;
    private String gradeLevel;
    private String preferredLocation;
    private double budget;
    private LocalDate preferredDate;
    private String description;
    private RequestStatus status;

    public TutorRequest(int id, int familyId, String subject, String gradeLevel,
                        String preferredLocation, double budget, LocalDate preferredDate,
                        String description) {
        setId(id);
        setFamilyId(familyId);
        setSubject(subject);
        setGradeLevel(gradeLevel);
        setPreferredLocation(preferredLocation);
        setBudget(budget);
        setPreferredDate(preferredDate);
        setDescription(description);
        this.status = RequestStatus.OPEN;
    }

    public int getId() { return id; }
    public void setId(int id) {
        if (id < 1) throw new IllegalArgumentException("Request ID must be positive.");
        this.id = id;
    }

    public int getFamilyId() { return familyId; }
    public void setFamilyId(int familyId) {
        if (familyId < 1) throw new IllegalArgumentException("Family ID must be positive.");
        this.familyId = familyId;
    }

    public String getSubject() { return subject; }
    public void setSubject(String subject) {
        if (subject == null || subject.trim().isEmpty()) throw new IllegalArgumentException("Subject cannot be empty.");
        this.subject = subject.trim();
    }

    public String getGradeLevel() { return gradeLevel; }
    public void setGradeLevel(String gradeLevel) {
        if (gradeLevel == null || gradeLevel.trim().isEmpty()) throw new IllegalArgumentException("Grade level cannot be empty.");
        this.gradeLevel = gradeLevel.trim();
    }

    public String getPreferredLocation() { return preferredLocation; }
    public void setPreferredLocation(String preferredLocation) {
        if (preferredLocation == null || preferredLocation.trim().isEmpty()) throw new IllegalArgumentException("Location cannot be empty.");
        this.preferredLocation = preferredLocation.trim();
    }

    public double getBudget() { return budget; }
    public void setBudget(double budget) {
        if (budget < 0) throw new IllegalArgumentException("Budget cannot be negative.");
        this.budget = budget;
    }

    public LocalDate getPreferredDate() { return preferredDate; }
    public void setPreferredDate(LocalDate preferredDate) {
        if (preferredDate == null) throw new IllegalArgumentException("Preferred date is required.");
        this.preferredDate = preferredDate;
    }

    public String getDescription() { return description; }
    public void setDescription(String description) {
        if (description == null || description.trim().isEmpty()) throw new IllegalArgumentException("Description cannot be empty.");
        this.description = description.trim();
    }

    public RequestStatus getStatus() { return status; }
    public void setStatus(RequestStatus status) {
        if (status == null) throw new IllegalArgumentException("Status is required.");
        this.status = status;
    }

    @Override
    public boolean matches(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return true;
        String value = keyword.toLowerCase();
        return subject.toLowerCase().contains(value)
                || gradeLevel.toLowerCase().contains(value)
                || preferredLocation.toLowerCase().contains(value)
                || description.toLowerCase().contains(value);
    }
}
