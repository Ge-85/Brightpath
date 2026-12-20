package model;

import java.io.Serializable;

public class AgentAssistance implements Serializable, Searchable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int familyId;
    private int agentId;
    private int requestId;
    private String notes;
    private boolean completed;

    public AgentAssistance(int id, int familyId, int agentId, int requestId, String notes) {
        setId(id);
        setFamilyId(familyId);
        setAgentId(agentId);
        setRequestId(requestId);
        setNotes(notes);
        this.completed = false;
    }

    public int getId() { return id; }
    public void setId(int id) {
        if (id < 1) throw new IllegalArgumentException("Assistance ID must be positive.");
        this.id = id;
    }
    public int getFamilyId() { return familyId; }
    public void setFamilyId(int familyId) {
        if (familyId < 1) throw new IllegalArgumentException("Family ID must be positive.");
        this.familyId = familyId;
    }
    public int getAgentId() { return agentId; }
    public void setAgentId(int agentId) {
        if (agentId < 1) throw new IllegalArgumentException("Agent ID must be positive.");
        this.agentId = agentId;
    }
    public int getRequestId() { return requestId; }
    public void setRequestId(int requestId) {
        if (requestId < 1) throw new IllegalArgumentException("Request ID must be positive.");
        this.requestId = requestId;
    }
    public String getNotes() { return notes; }
    public void setNotes(String notes) {
        if (notes == null || notes.trim().isEmpty()) throw new IllegalArgumentException("Notes cannot be empty.");
        this.notes = notes.trim();
    }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    @Override
    public boolean matches(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return true;
        return notes.toLowerCase().contains(keyword.toLowerCase());
    }
}
