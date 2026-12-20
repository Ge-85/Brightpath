package model;

import java.io.Serializable;

public class Commission implements Serializable, Searchable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int agentId;
    private int assistanceId;
    private double amount;
    private boolean paid;

    public Commission(int id, int agentId, int assistanceId, double amount) {
        setId(id);
        setAgentId(agentId);
        setAssistanceId(assistanceId);
        setAmount(amount);
        this.paid = false;
    }

    public int getId() { return id; }
    public void setId(int id) {
        if (id < 1) throw new IllegalArgumentException("Commission ID must be positive.");
        this.id = id;
    }
    public int getAgentId() { return agentId; }
    public void setAgentId(int agentId) {
        if (agentId < 1) throw new IllegalArgumentException("Agent ID must be positive.");
        this.agentId = agentId;
    }
    public int getAssistanceId() { return assistanceId; }
    public void setAssistanceId(int assistanceId) {
        if (assistanceId < 1) throw new IllegalArgumentException("Assistance ID must be positive.");
        this.assistanceId = assistanceId;
    }
    public double getAmount() { return amount; }
    public void setAmount(double amount) {
        if (amount < 0) throw new IllegalArgumentException("Commission cannot be negative.");
        this.amount = amount;
    }
    public boolean isPaid() { return paid; }
    public void setPaid(boolean paid) { this.paid = paid; }

    @Override
    public boolean matches(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return true;
        String value = keyword.toLowerCase();
        return (paid ? "paid" : "unpaid").contains(value);
    }
}
