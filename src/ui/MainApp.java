package ui;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.*;
import service.*;

import java.util.ArrayList;

public class MainApp extends Application {
    private StorageService storage;
    private UserService userService;
    private RequestService requestService;
    private ApplicationService applicationService;
    private MatchingService matchingService;

    private Stage stage;
    private BorderPane dashboard;
    private User loggedInUser;

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        storage = new StorageService();
        storage.save();
        userService = new UserService(storage);
        requestService = new RequestService(storage);
        applicationService = new ApplicationService(storage);
        matchingService = new MatchingService(storage);

        showLoginScreen();
        stage.setTitle("Brightpath - Tutoring Service Management");
        stage.show();
    }

    private void showLoginScreen() {
        BorderPane root = new BorderPane();
        VBox center = new VBox(10);

        Label title = new Label("Brightpath");
        Label subtitle = new Label("Tutoring Service Management and Matching System");
        TextField email = new TextField();
        email.setPromptText("Email");
        PasswordField password = new PasswordField();
        password.setPromptText("Password");
        Button login = new Button("Login");
        Button register = new Button("Register");

        login.setOnAction(e -> {
            try {
                loggedInUser = userService.login(email.getText(), password.getText());
                showDashboard();
            } catch (Exception exception) {
                showAlert(Alert.AlertType.ERROR, "Login Failed", exception.getMessage());
            }
        });
        register.setOnAction(e -> showRegistrationScreen());

        center.getChildren().addAll(title, subtitle, email, password,
                new HBox(10, login, register));
        root.setCenter(center);
        stage.setScene(new Scene(root, 900, 600));
    }

    private void showRegistrationScreen() {
        BorderPane root = new BorderPane();
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);

        ComboBox<String> role = new ComboBox<>();
        role.setItems(FXCollections.observableArrayList(
                "Family", "Tutor", "Agent", "Administrator"));
        role.setValue("Family");

        TextField name = new TextField();
        TextField email = new TextField();
        TextField phone = new TextField();
        PasswordField password = new PasswordField();
        TextField extra = new TextField();
        extra.setPromptText("Address / Subjects / Department");
        TextField subject = new TextField();
        TextField grade = new TextField();
        TextField rate = new TextField();
        TextField location = new TextField();
        TextField availability = new TextField();

        int row = 0;
        form.add(new Label("Role"), 0, row);
        form.add(role, 1, row++);
        form.add(new Label("Name"), 0, row);
        form.add(name, 1, row++);
        form.add(new Label("Email"), 0, row);
        form.add(email, 1, row++);
        form.add(new Label("Phone"), 0, row);
        form.add(phone, 1, row++);
        form.add(new Label("Password"), 0, row);
        form.add(password, 1, row++);
        form.add(new Label("Extra / Address"), 0, row);
        form.add(extra, 1, row++);
        form.add(new Label("Subjects"), 0, row);
        form.add(subject, 1, row++);
        form.add(new Label("Grade Levels"), 0, row);
        form.add(grade, 1, row++);
        form.add(new Label("Hourly Rate"), 0, row);
        form.add(rate, 1, row++);
        form.add(new Label("Location"), 0, row);
        form.add(location, 1, row++);
        form.add(new Label("Availability"), 0, row);
        form.add(availability, 1, row++);

        Button create = new Button("Create Account");
        Button back = new Button("Back to Login");
        create.setOnAction(e -> {
            try {
                if ("Family".equals(role.getValue())) {
                    loggedInUser = userService.registerFamily(name.getText(), email.getText(),
                            phone.getText(), password.getText(), extra.getText());
                } else if ("Tutor".equals(role.getValue())) {
                    double hourlyRate = 0;
                    if (!rate.getText().trim().isEmpty()) {
                        hourlyRate = Double.parseDouble(rate.getText().trim());
                    }
                    loggedInUser = userService.registerTutor(name.getText(), email.getText(),
                            phone.getText(), password.getText(),
                            subject.getText(), grade.getText(), hourlyRate,
                            location.getText(), availability.getText());
                } else if ("Agent".equals(role.getValue())) {
                    loggedInUser = userService.registerAgent(name.getText(), email.getText(),
                            phone.getText(), password.getText(), extra.getText());
                } else {
                    loggedInUser = userService.registerAdministrator(name.getText(),
                            email.getText(), phone.getText(), password.getText());
                }
                showDashboard();
            } catch (Exception exception) {
                showAlert(Alert.AlertType.ERROR, "Registration Failed", exception.getMessage());
            }
        });
        back.setOnAction(e -> showLoginScreen());

        VBox left = new VBox(10, new Label("Registration"), form,
                new HBox(10, create, back));
        root.setCenter(left);
        stage.setScene(new Scene(root, 900, 600));
    }

    private void showDashboard() {
        dashboard = new BorderPane();
        VBox menu = new VBox(8);
        Label account = new Label(loggedInUser.getName() + " (" + loggedInUser.getRole() + ")");
        menu.getChildren().add(account);

        if (loggedInUser instanceof Family) {
            menu.getChildren().addAll(
                    dashboardButton("Request Tutor", e -> showFamilyRequestView()),
                    dashboardButton("Incoming Applications", e -> showFamilyApplicationsView()),
                    dashboardButton("Search Tutors", e -> showTutorSearchView()));
        } else if (loggedInUser instanceof Tutor) {
            menu.getChildren().addAll(
                    dashboardButton("My Profile", e -> showTutorProfileView()),
                    dashboardButton("Browse / Apply", e -> showTutorBrowseView()),
                    dashboardButton("Search Tutors", e -> showTutorSearchView()));
        } else if (loggedInUser instanceof Agent) {
            menu.getChildren().addAll(
                    dashboardButton("Assistance & Commissions",
                            e -> showAgentView()));
        } else if (loggedInUser instanceof Administrator) {
            menu.getChildren().addAll(
                    dashboardButton("Users & Requests",
                            e -> showAdministratorView()));
        }
        Button logout = dashboardButton("Logout", e -> {
            loggedInUser = null;
            showLoginScreen();
        });
        menu.getChildren().add(logout);
        dashboard.setLeft(menu);

        if (loggedInUser instanceof Family) showFamilyRequestView();
        else if (loggedInUser instanceof Tutor) showTutorProfileView();
        else if (loggedInUser instanceof Agent) showAgentView();
        else showAdministratorView();

        stage.setScene(new Scene(dashboard, 1000, 650));
    }

    private Button dashboardButton(String text, javafx.event.EventHandler<javafx.event.ActionEvent> handler) {
        Button button = new Button(text);
        button.setOnAction(handler);
        return button;
    }

    private void showFamilyRequestView() {
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        TextField subject = new TextField();
        TextField grade = new TextField();
        TextField location = new TextField();
        TextField budget = new TextField();
        DatePicker date = new DatePicker();
        TextArea description = new TextArea();
        description.setPrefRowCount(3);

        int row = 0;
        form.add(new Label("Subject"), 0, row);
        form.add(subject, 1, row++);
        form.add(new Label("Grade Level"), 0, row);
        form.add(grade, 1, row++);
        form.add(new Label("Location"), 0, row);
        form.add(location, 1, row++);
        form.add(new Label("Budget"), 0, row);
        form.add(budget, 1, row++);
        form.add(new Label("Preferred Date"), 0, row);
        form.add(date, 1, row++);
        form.add(new Label("Description"), 0, row);
        form.add(description, 1, row++);

        TableView<TutorRequest> table = new TableView<>();
        table.getColumns().add(createColumn("ID", "id"));
        table.getColumns().add(createColumn("Subject", "subject"));
        table.getColumns().add(createColumn("Grade", "gradeLevel"));
        table.getColumns().add(createColumn("Location", "preferredLocation"));
        table.getColumns().add(createColumn("Status", "status"));

        Button submit = new Button("Submit Request");
        submit.setOnAction(e -> {
            try {
                double amount = Double.parseDouble(budget.getText().trim());
                requestService.createRequest(loggedInUser.getId(), subject.getText(),
                        grade.getText(), location.getText(), amount,
                        date.getValue(), description.getText());
                refreshFamilyRequests(table);
                showAlert(Alert.AlertType.INFORMATION, "Success", "Tutor request submitted.");
            } catch (Exception exception) {
                showAlert(Alert.AlertType.ERROR, "Invalid Request", exception.getMessage());
            }
        });

        refreshFamilyRequests(table);
        VBox view = new VBox(10, new Label("Family Tutor Request"), form,
                new HBox(10, submit), table);
        dashboard.setCenter(view);
    }

    private void refreshFamilyRequests(TableView<TutorRequest> table) {
        table.setItems(FXCollections.observableArrayList(
                requestService.getRequestsByFamily(loggedInUser.getId())));
    }

    private void showFamilyApplicationsView() {
        TableView<TutorApplication> applications = new TableView<>();
        applications.getColumns().add(createColumn("ID", "id"));
        applications.getColumns().add(createColumn("Tutor", "tutorId"));
        applications.getColumns().add(createColumn("Request", "requestId"));
        applications.getColumns().add(createColumn("Proposal", "proposal"));
        applications.getColumns().add(createColumn("Status", "status"));

        ArrayList<TutorApplication> incoming = new ArrayList<TutorApplication>();
        for (TutorRequest request : requestService.getRequestsByFamily(loggedInUser.getId())) {
            incoming.addAll(applicationService.getApplicationsByRequest(request.getId()));
        }
        applications.setItems(FXCollections.observableArrayList(incoming));

        Button accept = new Button("Accept");
        Button reject = new Button("Reject");
        Button help = new Button("Request Agent Help");
        accept.setOnAction(e -> updateApplication(applications, ApplicationStatus.ACCEPTED));
        reject.setOnAction(e -> updateApplication(applications, ApplicationStatus.REJECTED));
        help.setOnAction(e -> requestAgentHelp(applications));

        VBox view = new VBox(10, new Label("Incoming Applications"), applications,
                new HBox(10, accept, reject, help));
        dashboard.setCenter(view);
    }

    private void updateApplication(TableView<TutorApplication> table,
                                   ApplicationStatus status) {
        TutorApplication application = table.getSelectionModel().getSelectedItem();
        if (application == null) {
            showAlert(Alert.AlertType.WARNING, "Selection Required",
                    "Select an application first.");
            return;
        }
        try {
            applicationService.updateStatus(application.getId(), status);
            if (status == ApplicationStatus.ACCEPTED) {
                requestService.updateStatus(application.getRequestId(), RequestStatus.IN_PROGRESS);
            }
            showFamilyApplicationsView();
        } catch (Exception exception) {
            showAlert(Alert.AlertType.ERROR, "Update Failed", exception.getMessage());
        }
    }

    private void requestAgentHelp(TableView<TutorApplication> table) {
        try {
            ArrayList<User> agents = userService.searchUsers("");
            agents = agents.stream()
                    .filter(user -> user instanceof Agent)
                    .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
            if (agents.isEmpty()) {
                throw new InvalidInputException("No agent is available.");
            }
            Agent agent = (Agent) agents.get(0);
            TutorApplication selected = table.getSelectionModel().getSelectedItem();
            int requestId = selected == null
                    ? requestService.getRequestsByFamily(loggedInUser.getId()).get(0).getId()
                    : selected.getRequestId();

            int assistanceId = storage.getAssistances().size() + 1;
            AgentAssistance assistance = new AgentAssistance(assistanceId,
                    loggedInUser.getId(), agent.getId(), requestId,
                    "Family requested agent help for tutor matching.");
            storage.getAssistances().add(assistance);
            Commission commission = new Commission(
                    storage.getCommissions().size() + 1,
                    agent.getId(), assistanceId, 150.0);
            storage.getCommissions().add(commission);
            storage.save();
            showAlert(Alert.AlertType.INFORMATION, "Agent Requested",
                    "Agent " + agent.getName() + " has been assigned.");
        } catch (Exception exception) {
            showAlert(Alert.AlertType.ERROR, "Could Not Request Help", exception.getMessage());
        }
    }

    private void showTutorProfileView() {
        Tutor tutor = (Tutor) loggedInUser;
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        TextField name = new TextField(tutor.getName());
        TextField phone = new TextField(tutor.getPhone());
        TextField subjects = new TextField(tutor.getSubjects());
        TextField grades = new TextField(tutor.getGradeLevels());
        TextField rate = new TextField(String.valueOf(tutor.getHourlyRate()));
        TextField location = new TextField(tutor.getLocation());
        TextField availability = new TextField(tutor.getAvailability());

        int row = 0;
        form.add(new Label("Name"), 0, row);
        form.add(name, 1, row++);
        form.add(new Label("Phone"), 0, row);
        form.add(phone, 1, row++);
        form.add(new Label("Subjects"), 0, row);
        form.add(subjects, 1, row++);
        form.add(new Label("Grade Levels"), 0, row);
        form.add(grades, 1, row++);
        form.add(new Label("Hourly Rate"), 0, row);
        form.add(rate, 1, row++);
        form.add(new Label("Location"), 0, row);
        form.add(location, 1, row++);
        form.add(new Label("Availability"), 0, row);
        form.add(availability, 1, row++);

        Button save = new Button("Save Profile");
        save.setOnAction(e -> {
            try {
                tutor.setName(name.getText());
                tutor.setPhone(phone.getText());
                tutor.setSubjects(subjects.getText());
                tutor.setGradeLevels(grades.getText());
                tutor.setHourlyRate(Double.parseDouble(rate.getText().trim()));
                tutor.setLocation(location.getText());
                tutor.setAvailability(availability.getText());
                userService.updateUser(tutor);
                showAlert(Alert.AlertType.INFORMATION, "Success", "Tutor profile updated.");
            } catch (Exception exception) {
                showAlert(Alert.AlertType.ERROR, "Update Failed", exception.getMessage());
            }
        });
        dashboard.setCenter(new VBox(10, new Label("Tutor Profile"), form, save));
    }

    private void showTutorBrowseView() {
        TableView<TutorRequest> table = new TableView<>();
        table.getColumns().add(createColumn("ID", "id"));
        table.getColumns().add(createColumn("Subject", "subject"));
        table.getColumns().add(createColumn("Grade", "gradeLevel"));
        table.getColumns().add(createColumn("Location", "preferredLocation"));
        table.getColumns().add(createColumn("Budget", "budget"));
        table.setItems(FXCollections.observableArrayList(requestService.getOpenRequests()));
        TextArea proposal = new TextArea();
        proposal.setPromptText("Application proposal");
        proposal.setPrefRowCount(3);
        Button apply = new Button("Apply");
        apply.setOnAction(e -> {
            TutorRequest request = table.getSelectionModel().getSelectedItem();
            if (request == null) {
                showAlert(Alert.AlertType.WARNING, "Selection Required",
                        "Select an open request.");
                return;
            }
            try {
                applicationService.apply(loggedInUser.getId(),
                        request.getId(), proposal.getText());
                showAlert(Alert.AlertType.INFORMATION, "Success",
                        "Application submitted.");
            } catch (Exception exception) {
                showAlert(Alert.AlertType.ERROR, "Application Failed",
                        exception.getMessage());
            }
        });
        dashboard.setCenter(new VBox(10, new Label("Open Tutor Requests"), table,
                proposal, apply));
    }

    private void showTutorSearchView() {
        ComboBox<String> subject = new ComboBox<>();
        subject.setItems(FXCollections.observableArrayList(
                "All", "Mathematics", "English", "Science", "Physics", "Chemistry"));
        subject.setValue("All");
        ComboBox<String> grade = new ComboBox<>();
        grade.setItems(FXCollections.observableArrayList(
                "All", "Grade 1-8", "Grade 9-12", "University"));
        grade.setValue("All");
        ComboBox<String> location = new ComboBox<>();
        location.setItems(FXCollections.observableArrayList(
                "All", "Bole", "Arada", "Yeka", "Addis Ababa"));
        location.setValue("All");
        TextField maximumRate = new TextField();
        maximumRate.setPromptText("Maximum hourly rate");

        TableView<Tutor> table = new TableView<>();
        table.getColumns().add(createColumn("Name", "name"));
        table.getColumns().add(createColumn("Subjects", "subjects"));
        table.getColumns().add(createColumn("Grades", "gradeLevels"));
        table.getColumns().add(createColumn("Rate", "hourlyRate"));
        table.getColumns().add(createColumn("Location", "location"));
        table.getColumns().add(createColumn("Availability", "availability"));

        Button search = new Button("Search");
        search.setOnAction(e -> {
            double max = 0;
            try {
                if (!maximumRate.getText().trim().isEmpty()) {
                    max = Double.parseDouble(maximumRate.getText().trim());
                }
                ArrayList<Tutor> results = matchingService.findTutors(
                        subject.getValue(), grade.getValue(),
                        location.getValue(), max);
                table.setItems(FXCollections.observableArrayList(results));
            } catch (Exception exception) {
                showAlert(Alert.AlertType.ERROR, "Search Failed", exception.getMessage());
            }
        });

        table.setItems(FXCollections.observableArrayList(
                matchingService.findTutors("All", "All", "All", 0)));
        HBox filters = new HBox(10, subject, grade, location, maximumRate, search);
        dashboard.setCenter(new VBox(10, new Label("Search & Browse Tutors"),
                filters, table));
    }

    private void showAgentView() {
        TableView<AgentAssistance> assistanceTable = new TableView<>();
        assistanceTable.getColumns().add(createColumn("ID", "id"));
        assistanceTable.getColumns().add(createColumn("Family", "familyId"));
        assistanceTable.getColumns().add(createColumn("Request", "requestId"));
        assistanceTable.getColumns().add(createColumn("Notes", "notes"));
        assistanceTable.getColumns().add(createColumn("Completed", "completed"));
        ObservableList<AgentAssistance> assistances =
                FXCollections.observableArrayList();
        for (AgentAssistance assistance : storage.getAssistances()) {
            if (assistance.getAgentId() == loggedInUser.getId()) {
                assistances.add(assistance);
            }
        }
        assistanceTable.setItems(assistances);
        Button complete = new Button("Mark Completed");
        complete.setOnAction(e -> {
            AgentAssistance assistance =
                    assistanceTable.getSelectionModel().getSelectedItem();
            if (assistance == null) {
                showAlert(Alert.AlertType.WARNING, "Selection Required",
                        "Select an assistance record.");
                return;
            }
            assistance.setCompleted(true);
            storage.save();
            showAgentView();
        });

        TableView<Commission> commissionTable = new TableView<>();
        commissionTable.getColumns().add(createColumn("ID", "id"));
        commissionTable.getColumns().add(createColumn("Assistance", "assistanceId"));
        commissionTable.getColumns().add(createColumn("Amount", "amount"));
        commissionTable.getColumns().add(createColumn("Paid", "paid"));
        ObservableList<Commission> commissions = FXCollections.observableArrayList();
        for (Commission commission : storage.getCommissions()) {
            if (commission.getAgentId() == loggedInUser.getId()) {
                commissions.add(commission);
            }
        }
        commissionTable.setItems(commissions);
        Button markPaid = new Button("Mark Commission Paid");
        markPaid.setOnAction(e -> {
            Commission commission =
                    commissionTable.getSelectionModel().getSelectedItem();
            if (commission == null) {
                showAlert(Alert.AlertType.WARNING, "Selection Required",
                        "Select a commission.");
                return;
            }
            commission.setPaid(true);
            storage.save();
            showAgentView();
        });

        dashboard.setCenter(new VBox(10,
                new Label("Agent Assistance"),
                assistanceTable, complete,
                new Label("Commissions"),
                commissionTable, markPaid));
    }

    private void showAdministratorView() {
        TableView<User> userTable = new TableView<>();
        userTable.getColumns().add(createColumn("ID", "id"));
        userTable.getColumns().add(createColumn("Name", "name"));
        userTable.getColumns().add(createColumn("Email", "email"));
        userTable.getColumns().add(createColumn("Role", "role"));
        userTable.setItems(FXCollections.observableArrayList(storage.getUsers()));

        TableView<TutorRequest> requestTable = new TableView<>();
        requestTable.getColumns().add(createColumn("ID", "id"));
        requestTable.getColumns().add(createColumn("Family", "familyId"));
        requestTable.getColumns().add(createColumn("Subject", "subject"));
        requestTable.getColumns().add(createColumn("Status", "status"));
        requestTable.setItems(FXCollections.observableArrayList(storage.getRequests()));

        ComboBox<RequestStatus> status = new ComboBox<>();
        status.setItems(FXCollections.observableArrayList(RequestStatus.values()));
        status.setValue(RequestStatus.OPEN);

        Button deleteUser = new Button("Delete Selected User");
        deleteUser.setOnAction(e -> {
            User user = userTable.getSelectionModel().getSelectedItem();
            if (user == null) {
                showAlert(Alert.AlertType.WARNING, "Selection Required",
                        "Select a user.");
                return;
            }
            try {
                userService.deleteUser(user.getId());
                showAdministratorView();
            } catch (Exception exception) {
                showAlert(Alert.AlertType.ERROR, "Delete Failed", exception.getMessage());
            }
        });
        Button updateStatus = new Button("Update Request Status");
        updateStatus.setOnAction(e -> {
            TutorRequest request =
                    requestTable.getSelectionModel().getSelectedItem();
            if (request == null) {
                showAlert(Alert.AlertType.WARNING, "Selection Required",
                        "Select a request.");
                return;
            }
            try {
                requestService.updateStatus(request.getId(), status.getValue());
                showAdministratorView();
            } catch (Exception exception) {
                showAlert(Alert.AlertType.ERROR, "Update Failed", exception.getMessage());
            }
        });
        Button deleteRequest = new Button("Delete Selected Request");
        deleteRequest.setOnAction(e -> {
            TutorRequest request =
                    requestTable.getSelectionModel().getSelectedItem();
            if (request == null) {
                showAlert(Alert.AlertType.WARNING, "Selection Required",
                        "Select a request.");
                return;
            }
            try {
                requestService.deleteRequest(request.getId());
                showAdministratorView();
            } catch (Exception exception) {
                showAlert(Alert.AlertType.ERROR, "Delete Failed", exception.getMessage());
            }
        });

        dashboard.setCenter(new VBox(10,
                new Label("User Management"), userTable, deleteUser,
                new Label("Request Management"), requestTable,
                new HBox(10, status, updateStatus, deleteRequest)));
    }

    private <S, T> TableColumn<S, T> createColumn(String title, String property) {
        TableColumn<S, T> column = new TableColumn<>(title);
        column.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>(property));
        return column;
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
