package model;

import java.io.Serializable;

public class TutorApplication implements Serializable, Searchable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int tutorId;
    private int requestId;
    private String proposal;
    private ApplicationStatus status;

    public TutorApplication(int id, int tutorId, int requestId, String proposal) {
        setId(id);
        setTutorId(tutorId);
        setRequestId(requestId);
        setProposal(proposal);
        this.status = ApplicationStatus.PENDING;
    }

    public int getId() { return id; }
    public void setId(int id) {
        if (id < 1) throw new IllegalArgumentException("Application ID must be positive.");
        this.id = id;
    }

    public int getTutorId() { return tutorId; }
    public void setTutorId(int tutorId) {
        if (tutorId < 1) throw new IllegalArgumentException("Tutor ID must be positive.");
        this.tutorId = tutorId;
    }

    public int getRequestId() { return requestId; }
    public void setRequestId(int requestId) {
        if (requestId < 1) throw new IllegalArgumentException("Request ID must be positive.");
        this.requestId = requestId;
    }

    public String getProposal() { return proposal; }
    public void setProposal(String proposal) {
        if (proposal == null || proposal.trim().isEmpty()) throw new IllegalArgumentException("Proposal cannot be empty.");
        this.proposal = proposal.trim();
    }

    public ApplicationStatus getStatus() { return status; }
    public void setStatus(ApplicationStatus status) {
        if (status == null) throw new IllegalArgumentException("Status is required.");
        this.status = status;
    }

    @Override
    public boolean matches(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return true;
        String value = keyword.toLowerCase();
        return proposal.toLowerCase().contains(value) || status.toString().toLowerCase().contains(value);
    }
}
