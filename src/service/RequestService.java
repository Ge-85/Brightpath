package service;

import model.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.stream.Collectors;

public class RequestService {
    private final StorageService storage;

    public RequestService(StorageService storage) {
        this.storage = storage;
    }

    public TutorRequest createRequest(int familyId, String subject, String gradeLevel,
                                      String location, double budget,
                                      LocalDate date, String description)
            throws InvalidInputException {
        if (familyId < 1) throw new InvalidInputException("Family ID is required.");
        if (date == null) throw new InvalidInputException("Preferred date is required.");
        TutorRequest request = new TutorRequest(nextRequestId(), familyId,
                subject, gradeLevel, location, budget, date, description);
        storage.getRequests().add(request);
        storage.save();
        return request;
    }

    public TutorRequest getRequest(int id) throws RecordNotFoundException {
        for (TutorRequest request : storage.getRequests()) {
            if (request.getId() == id) return request;
        }
        throw new RecordNotFoundException("Tutor request not found.");
    }

    public ArrayList<TutorRequest> getAllRequests() {
        return storage.getRequests();
    }

    public ArrayList<TutorRequest> getRequestsByFamily(int familyId) {
        java.util.List<TutorRequest> result = storage.getRequests().stream()
                .filter(request -> request.getFamilyId() == familyId)
                .collect(Collectors.toList());
        return new ArrayList<TutorRequest>(result);
    }

    public ArrayList<TutorRequest> getOpenRequests() {
        java.util.List<TutorRequest> result = storage.getRequests().stream()
                .filter(request -> request.getStatus() == RequestStatus.OPEN)
                .collect(Collectors.toList());
        return new ArrayList<TutorRequest>(result);
    }

    public ArrayList<TutorRequest> searchRequests(String keyword) {
        java.util.List<TutorRequest> result = storage.getRequests().stream()
                .filter(request -> request.matches(keyword))
                .collect(Collectors.toList());
        return new ArrayList<TutorRequest>(result);
    }

    public void updateStatus(int requestId, RequestStatus status)
            throws RecordNotFoundException {
        TutorRequest request = getRequest(requestId);
        request.setStatus(status);
        storage.save();
    }

    public void deleteRequest(int id) throws RecordNotFoundException {
        TutorRequest request = getRequest(id);
        storage.getRequests().remove(request);
        storage.save();
    }

    private int nextRequestId() {
        int max = 0;
        for (TutorRequest request : storage.getRequests()) {
            if (request.getId() > max) max = request.getId();
        }
        return max + 1;
    }
}
