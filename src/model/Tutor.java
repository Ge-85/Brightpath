package model;

public class Tutor extends User {
    private String subjects;
    private String gradeLevels;
    private double hourlyRate;
    private String location;
    private String availability;

    public Tutor(int id, String name, String email, String phone, String password,
                 String subjects, String gradeLevels, double hourlyRate,
                 String location, String availability) {
        super(id, name, email, phone, password);
        setSubjects(subjects);
        setGradeLevels(gradeLevels);
        setHourlyRate(hourlyRate);
        setLocation(location);
        setAvailability(availability);
    }

    public String getSubjects() { return subjects; }
    public void setSubjects(String subjects) {
        if (subjects == null || subjects.trim().isEmpty()) {
            throw new IllegalArgumentException("Subjects cannot be empty.");
        }
        this.subjects = subjects.trim();
    }

    public String getGradeLevels() { return gradeLevels; }
    public void setGradeLevels(String gradeLevels) {
        if (gradeLevels == null || gradeLevels.trim().isEmpty()) {
            throw new IllegalArgumentException("Grade levels cannot be empty.");
        }
        this.gradeLevels = gradeLevels.trim();
    }

    public double getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(double hourlyRate) {
        if (hourlyRate < 0) {
            throw new IllegalArgumentException("Hourly rate cannot be negative.");
        }
        this.hourlyRate = hourlyRate;
    }

    public String getLocation() { return location; }
    public void setLocation(String location) {
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("Location cannot be empty.");
        }
        this.location = location.trim();
    }

    public String getAvailability() { return availability; }
    public void setAvailability(String availability) {
        if (availability == null || availability.trim().isEmpty()) {
            throw new IllegalArgumentException("Availability cannot be empty.");
        }
        this.availability = availability.trim();
    }

    @Override
    public String getRole() {
        return "Tutor";
    }

    @Override
    public boolean matches(String keyword) {
        if (keyword == null) return true;
        String value = keyword.toLowerCase();
        return super.matches(value)
                || subjects.toLowerCase().contains(value)
                || gradeLevels.toLowerCase().contains(value)
                || location.toLowerCase().contains(value)
                || availability.toLowerCase().contains(value);
    }
}
