package service;

import model.Tutor;
import java.util.ArrayList;
import java.util.stream.Collectors;

public class MatchingService {
    private final StorageService storage;

    public MatchingService(StorageService storage) {
        this.storage = storage;
    }

    public ArrayList<Tutor> findTutors(String subject, String gradeLevel,
                                       String location, double maximumRate) {
        java.util.List<Tutor> result = storage.getUsers().stream()
                .filter(user -> user instanceof Tutor)
                .map(user -> (Tutor) user)
                .filter(tutor -> subject == null || subject.equals("All")
                        || tutor.getSubjects().toLowerCase().contains(subject.toLowerCase()))
                .filter(tutor -> gradeLevel == null || gradeLevel.equals("All")
                        || tutor.getGradeLevels().toLowerCase().contains(gradeLevel.toLowerCase()))
                .filter(tutor -> location == null || location.equals("All")
                        || tutor.getLocation().equalsIgnoreCase(location))
                .filter(tutor -> maximumRate <= 0 || tutor.getHourlyRate() <= maximumRate)
                .collect(Collectors.toList());
        return new ArrayList<Tutor>(result);
    }

    public ArrayList<Tutor> searchTutors(String keyword) {
        java.util.List<Tutor> result = storage.getUsers().stream()
                .filter(user -> user instanceof Tutor)
                .map(user -> (Tutor) user)
                .filter(tutor -> tutor.matches(keyword))
                .collect(Collectors.toList());
        return new ArrayList<Tutor>(result);
    }
}
