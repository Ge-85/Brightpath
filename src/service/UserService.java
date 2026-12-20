package service;

import model.*;
import java.util.ArrayList;
import java.util.stream.Collectors;

public class UserService {
    private final StorageService storage;

    public UserService(StorageService storage) {
        this.storage = storage;
    }

    public User registerFamily(String name, String email, String phone,
                               String password, String address)
            throws InvalidInputException {
        validateNewEmail(email);
        Family family = new Family(nextUserId(), name, email, phone, password, address);
        addUser(family);
        return family;
    }

    public User registerTutor(String name, String email, String phone, String password,
                              String subjects, String gradeLevels, double hourlyRate,
                              String location, String availability)
            throws InvalidInputException {
        validateNewEmail(email);
        Tutor tutor = new Tutor(nextUserId(), name, email, phone, password,
                subjects, gradeLevels, hourlyRate, location, availability);
        addUser(tutor);
        return tutor;
    }

    public User registerAgent(String name, String email, String phone,
                              String password, String department)
            throws InvalidInputException {
        validateNewEmail(email);
        Agent agent = new Agent(nextUserId(), name, email, phone, password, department);
        addUser(agent);
        return agent;
    }

    public User registerAdministrator(String name, String email, String phone,
                                      String password) throws InvalidInputException {
        validateNewEmail(email);
        Administrator administrator =
                new Administrator(nextUserId(), name, email, phone, password);
        addUser(administrator);
        return administrator;
    }

    private void validateNewEmail(String email) throws InvalidInputException {
        if (email == null || email.trim().isEmpty()) {
            throw new InvalidInputException("Email is required.");
        }
        if (storage.getEmails().contains(email.trim().toLowerCase())) {
            throw new InvalidInputException("An account already exists with that email.");
        }
    }

    private void addUser(User user) {
        storage.getUsers().add(user);
        storage.getUserMap().put(user.getId(), user);
        storage.getEmails().add(user.getEmail().toLowerCase());
        storage.save();
    }

    public User login(String email, String password)
            throws InvalidInputException, RecordNotFoundException {
        if (email == null || email.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            throw new InvalidInputException("Email and password are required.");
        }
        for (User user : storage.getUsers()) {
            if (user.getEmail().equalsIgnoreCase(email.trim())
                    && user.getPassword().equals(password)) {
                return user;
            }
        }
        throw new RecordNotFoundException("Email or password is incorrect.");
    }

    public User getUser(int id) throws RecordNotFoundException {
        User user = storage.getUserMap().get(id);
        if (user == null) {
            throw new RecordNotFoundException("User not found.");
        }
        return user;
    }

    public ArrayList<User> getUsers() {
        return storage.getUsers();
    }

    public ArrayList<User> searchUsers(String keyword) {
        java.util.List<User> result = storage.getUsers().stream()
                .filter(user -> user.matches(keyword))
                .collect(Collectors.toList());
        return new ArrayList<User>(result);
    }

    public void updateUser(User user) throws RecordNotFoundException {
        getUser(user.getId());
        storage.save();
    }

    public void deleteUser(int id) throws RecordNotFoundException {
        User user = getUser(id);
        storage.getUsers().remove(user);
        storage.getUserMap().remove(id);
        storage.getEmails().remove(user.getEmail().toLowerCase());
        storage.save();
    }

    private int nextUserId() {
        int max = 0;
        for (User user : storage.getUsers()) {
            if (user.getId() > max) max = user.getId();
        }
        return max + 1;
    }
}
