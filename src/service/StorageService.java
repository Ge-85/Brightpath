package service;

import model.*;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

public class StorageService {
    private static final String DATA_FILE = "brightpath-data.ser";

    private final ArrayList<User> users;
    private final ArrayList<TutorRequest> requests;
    private final ArrayList<TutorApplication> applications;
    private final ArrayList<AgentAssistance> assistances;
    private final ArrayList<Commission> commissions;
    private final HashMap<Integer, User> userMap;
    private final HashSet<String> emails;

    public StorageService() {
        ArrayList<User> loadedUsers = null;
        ArrayList<TutorRequest> loadedRequests = null;
        ArrayList<TutorApplication> loadedApplications = null;
        ArrayList<AgentAssistance> loadedAssistances = null;
        ArrayList<Commission> loadedCommissions = null;

        DataState state = load();
        if (state != null) {
            loadedUsers = state.users;
            loadedRequests = state.requests;
            loadedApplications = state.applications;
            loadedAssistances = state.assistances;
            loadedCommissions = state.commissions;
        }

        if (loadedUsers == null) {
            loadedUsers = new ArrayList<User>();
            loadedRequests = new ArrayList<TutorRequest>();
            loadedApplications = new ArrayList<TutorApplication>();
            loadedAssistances = new ArrayList<AgentAssistance>();
            loadedCommissions = new ArrayList<Commission>();
            createSampleData(loadedUsers, loadedRequests, loadedApplications,
                    loadedAssistances, loadedCommissions);
        }

        this.users = loadedUsers;
        this.requests = loadedRequests;
        this.applications = loadedApplications;
        this.assistances = loadedAssistances;
        this.commissions = loadedCommissions;
        this.userMap = new HashMap<Integer, User>();
        this.emails = new HashSet<String>();
        for (User user : users) {
            userMap.put(user.getId(), user);
            emails.add(user.getEmail().toLowerCase());
        }
    }

    private void createSampleData(ArrayList<User> users, ArrayList<TutorRequest> requests,
                                  ArrayList<TutorApplication> applications,
                                  ArrayList<AgentAssistance> assistances,
                                  ArrayList<Commission> commissions) {
        Family family = new Family(1, "Meron Tesfaye", "family@brightpath.edu",
                "0911000001", "family123", "Bole, Addis Ababa");
        Tutor tutor = new Tutor(2, "Dawit Kebede", "tutor@brightpath.edu",
                "0911000002", "tutor123", "Mathematics", "Grade 9-12",
                350.0, "Bole", "Weekends");
        Agent agent = new Agent(3, "Selam Tadesse", "agent@brightpath.edu",
                "0911000003", "agent123", "Matching Services");
        Administrator admin = new Administrator(4, "Brightpath Admin", "admin@brightpath.edu",
                "0911000004", "admin123");
        users.add(family);
        users.add(tutor);
        users.add(agent);
        users.add(admin);

        TutorRequest request = new TutorRequest(1, 1, "Mathematics", "Grade 10",
                "Bole", 400.0, LocalDate.now().plusDays(7),
                "Need help preparing for the national entrance exam.");
        requests.add(request);

        applications.add(new TutorApplication(1, 2, 1,
                "I can provide two weekly sessions and exam practice."));
    }

    public synchronized void save() {
        DataState state = new DataState(users, requests, applications, assistances, commissions);
        try (ObjectOutputStream output =
                     new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            output.writeObject(state);
        } catch (IOException exception) {
            throw new RuntimeException("Could not save Brightpath data.", exception);
        }
    }

    private DataState load() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            return null;
        }
        try (ObjectInputStream input =
                     new ObjectInputStream(new FileInputStream(file))) {
            Object object = input.readObject();
            if (object instanceof DataState) {
                return (DataState) object;
            }
        } catch (IOException | ClassNotFoundException exception) {
            // A damaged data file is left for the next save operation to replace.
        }
        return null;
    }

    public ArrayList<User> getUsers() { return users; }
    public ArrayList<TutorRequest> getRequests() { return requests; }
    public ArrayList<TutorApplication> getApplications() { return applications; }
    public ArrayList<AgentAssistance> getAssistances() { return assistances; }
    public ArrayList<Commission> getCommissions() { return commissions; }
    public HashMap<Integer, User> getUserMap() { return userMap; }
    public HashSet<String> getEmails() { return emails; }

    private static class DataState implements Serializable {
        private static final long serialVersionUID = 1L;
        private final ArrayList<User> users;
        private final ArrayList<TutorRequest> requests;
        private final ArrayList<TutorApplication> applications;
        private final ArrayList<AgentAssistance> assistances;
        private final ArrayList<Commission> commissions;

        DataState(ArrayList<User> users, ArrayList<TutorRequest> requests,
                  ArrayList<TutorApplication> applications,
                  ArrayList<AgentAssistance> assistances,
                  ArrayList<Commission> commissions) {
            this.users = users;
            this.requests = requests;
            this.applications = applications;
            this.assistances = assistances;
            this.commissions = commissions;
        }
    }
}
