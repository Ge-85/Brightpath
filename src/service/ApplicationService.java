package service;

import model.*;
import java.util.ArrayList;
import java.util.stream.Collectors;

public class ApplicationService {
    private final StorageService storage;

    public ApplicationService(StorageService storage) {
        this.storage = storage;
    }

    public TutorApplication apply(int tutorId, int requestId, String proposal)
            throws InvalidInputException {
        if (proposal == null || proposal.trim().isEmpty()) {
            throw new InvalidInputException("Proposal cannot be empty.");
        }
        for (TutorApplication application : storage.getApplications()) {
            if (application.getTutorId() == tutorId
                    && application.getRequestId() == requestId) {
                throw new InvalidInputException("This tutor has already applied.");
            }
        }
        TutorApplication application =
                new TutorApplication(nextApplicationId(), tutorId, requestId, proposal);
        storage.getApplications().add(application);
        storage.save();
        return application;
    }

    public TutorApplication getApplication(int id) throws RecordNotFoundException {
        for (TutorApplication application : storage.getApplications()) {
            if (application.getId() == id) return application;
        }
        throw new RecordNotFoundException("Tutor application not found.");
    }

    public ArrayList<TutorApplication> getApplicationsByRequest(int requestId) {
        java.util.List<TutorApplication> result = storage.getApplications().stream()
                .filter(application -> application.getRequestId() == requestId)
                .collect(Collectors.toList());
        return new ArrayList<TutorApplication>(result);
    }

    public ArrayList<TutorApplication> getApplicationsByTutor(int tutorId) {
        java.util.List<TutorApplication> result = storage.getApplications().stream()
                .filter(application -> application.getTutorId() == tutorId)
                .collect(Collectors.toList());
        return new ArrayList<TutorApplication>(result);
    }

    public ArrayList<TutorApplication> getAllApplications() {
        return storage.getApplications();
    }

    public void updateStatus(int applicationId, ApplicationStatus status)
            throws RecordNotFoundException {
        TutorApplication application = getApplication(applicationId);
        application.setStatus(status);
        storage.save();
    }

    public void acceptApplication(int applicationId)
            throws RecordNotFoundException {
        updateStatus(applicationId, ApplicationStatus.ACCEPTED);
    }

    public void rejectApplication(int applicationId)
            throws RecordNotFoundException {
        updateStatus(applicationId, ApplicationStatus.REJECTED);
    }

    private int nextApplicationId() {
        int max = 0;
        for (TutorApplication application : storage.getApplications()) {
            if (application.getId() > max) max = application.getId();
        }
        return max + 1;
    }
}
