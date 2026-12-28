import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

// JavaFX UI with login scene switching, card navigation, banner feedback, and 4 views.
public class InternshipTrackerApp extends Application {

    private static final String DEMO_USER = "admin";
    private static final String DEMO_PASS = "admin123";

    private Stage primaryStage;
    private Scene loginScene;
    private Scene mainScene;

    private PlacementManager manager = new PlacementManager();

    private BorderPane mainRoot;
    private Label lblBanner;
    private HBox bannerBox;

    // Dashboard controls.
    private Label lblMetrics;
    private Rectangle rectSlotBar;
    private Label lblSlotText;

    // Positions controls.
    private TextField tfPosId;
    private TextField tfPosTitle;
    private TextField tfPosCompany;
    private TextField tfPosSlots;
    private TextField tfPosSearch;
    private ListView<InternshipPosition> lvPositions;

    // Students and mentors controls.
    private TextField tfStuId;
    private TextField tfStuName;
    private TextField tfStuEmail;
    private TextField tfStuMajor;
    private TextField tfStuCgpa;
    private TextField tfMenId;
    private TextField tfMenName;
    private TextField tfMenEmail;
    private TextField tfMenDept;
    private TextField tfMenCap;
    private ListView<String> lvPeople;

    // Placements controls.
    private ComboBox<StudentApplicant> cboStudent;
    private ComboBox<InternshipPosition> cboPosition;
    private ComboBox<Mentor> cboMentor;
    private ListView<PlacementRecord> lvRecords;
    private Button btComplete;
    private Button btCancel;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.loginScene = buildLoginScene();
        this.mainScene = buildMainScene();

        stage.setTitle("Campus Internship & Placement Tracker");
        stage.setScene(loginScene);
        stage.show();
    }

    // Builds the standalone coordinator login screen.
    private Scene buildLoginScene() {
        Label lblTitle = new Label("Coordinator Login");
        lblTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        TextField tfUser = new TextField();
        tfUser.setPromptText("Username (admin)");
        PasswordField pfPass = new PasswordField();
        pfPass.setPromptText("Password (admin123)");

        Label lblLoginMsg = new Label("Demo credentials: admin / admin123");
        Button btLogin = new Button("Login");

        btLogin.setOnAction(e -> {
            String u = tfUser.getText().trim();
            String p = pfPass.getText();
            if (DEMO_USER.equals(u) && DEMO_PASS.equals(p)) {
                tfUser.clear();
                pfPass.clear();
                lblLoginMsg.setText("");
                refreshAll();
                setBanner("Logged in as Admin.", false);
                primaryStage.setScene(mainScene);
            } else {
                lblLoginMsg.setText("Invalid username or password.");
                lblLoginMsg.setTextFill(Color.RED);
            }
        });

    VBox card = new VBox(10, 
    			lblTitle, 
    			new Label("Username:"), tfUser,
                new Label("Password:"), pfPass, btLogin, lblLoginMsg);
        		card.setPadding(new Insets(24));
        		card.setMaxWidth(320);
        		card.setMaxHeight(Region.USE_PREF_SIZE);
        		card.setStyle("-fx-border-color: gray;");

        		StackPane root = new StackPane(card);
        		root.setAlignment(Pos.CENTER);
        		return new Scene(root, 660, 440);
    }

    // Builds the main screen with header, navigation buttons, center panel, and banner.
    private Scene buildMainScene() {
        mainRoot = new BorderPane();
        mainRoot.setPadding(new Insets(12));

        Label lblBrand = new Label("Campus Placement Tracker");
        lblBrand.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        Label lblBadge = new Label("Admin");
        lblBadge.setTextFill(Color.DARKGREEN);

        Button btLogout = new Button("Logout");
        btLogout.setOnAction(e -> primaryStage.setScene(loginScene));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox topBar = new HBox(10, lblBrand, lblBadge, spacer, btLogout);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(0, 0, 10, 0));

        lblBanner = new Label("Ready.");
        lblBanner.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        bannerBox = new HBox(lblBanner);
        bannerBox.setPadding(new Insets(10, 14, 10, 14));
        setBanner("Ready.", false);

        VBox dashPane = buildDashboardPane();
        VBox posPane = buildPositionsPane();
        VBox peoplePane = buildPeoplePane();
        VBox placePane = buildPlacementsPane();
        VBox homeCards = buildCardHome(dashPane, posPane, peoplePane, placePane);

        Button btHome = new Button("Overview Cards");
        Button btDash = new Button("Dashboard");
        Button btPos = new Button("Positions");
        Button btPeople = new Button("Students & Mentors");
        Button btPlace = new Button("Placements");

        btHome.setOnAction(e -> {
            refreshAll();
            mainRoot.setCenter(homeCards);
        });
        btDash.setOnAction(e -> {
            refreshAll();
            mainRoot.setCenter(dashPane);
        });
        btPos.setOnAction(e -> {
            refreshAll();
            mainRoot.setCenter(posPane);
        });
        btPeople.setOnAction(e -> {
            refreshAll();
            mainRoot.setCenter(peoplePane);
        });
        btPlace.setOnAction(e -> {
            refreshAll();
            mainRoot.setCenter(placePane);
        });

        HBox navBar = new HBox(8, btHome, btDash, btPos, btPeople, btPlace);
        navBar.setPadding(new Insets(0, 0, 10, 0));

        VBox topSection = new VBox(topBar, navBar);
        mainRoot.setTop(topSection);
        mainRoot.setCenter(homeCards);
        mainRoot.setBottom(bannerBox);

        return new Scene(mainRoot, 1280, 680);
    }

    // Builds the 4 navigation cards without external images.
    private VBox buildCardHome(VBox dashPane, VBox posPane, VBox peoplePane, VBox placePane) {
        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(16);
        grid.setPadding(new Insets(16));

        grid.add(createNavCard("Dashboard", "View counts and slot bar", () -> {
            refreshAll();
            mainRoot.setCenter(dashPane);
        }), 0, 0);

        grid.add(createNavCard("Positions", "Add, search, or delete roles", () -> {
            refreshAll();
            mainRoot.setCenter(posPane);
        }), 1, 0);

        grid.add(createNavCard("Students & Mentors", "Register applicants and mentors", () -> {
            refreshAll();
            mainRoot.setCenter(peoplePane);
        }), 0, 1);

        grid.add(createNavCard("Placements", "Assign, complete, or cancel", () -> {
            refreshAll();
            mainRoot.setCenter(placePane);
        }), 1, 1);

		grid.setAlignment(Pos.CENTER);
        VBox wrapper = new VBox(grid);
        wrapper.setAlignment(Pos.CENTER);
        wrapper.setPadding(new Insets(10));
        return wrapper;
    }

    private VBox createNavCard(String title, String subtitle, Runnable action) {
        Label lblTitle = new Label(title);
        lblTitle.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        Label lblSub = new Label(subtitle);
        lblSub.setTextFill(Color.DIMGREY);
        Button btOpen = new Button("Open");
        btOpen.setOnAction(e -> action.run());

        VBox card = new VBox(8, lblTitle, lblSub, btOpen);
        card.setPadding(new Insets(18));
        card.setPrefWidth(420);
        card.setPrefHeight(150);
        card.setStyle("-fx-border-color: gray;");;
        return card;
    }

    private VBox buildDashboardPane() {
        lblMetrics = new Label();
        lblMetrics.setFont(Font.font("Arial", 13));

        Rectangle bgBar = new Rectangle(420, 24, Color.LIGHTGRAY);
        rectSlotBar = new Rectangle(0, 24, Color.STEELBLUE);
        StackPane barStack = new StackPane(bgBar, rectSlotBar);
        barStack.setAlignment(Pos.CENTER_LEFT);

        lblSlotText = new Label();
        VBox box = new VBox(12, new Label("Dashboard Overview"), lblMetrics, barStack, lblSlotText);
        box.setPadding(new Insets(10));
        return box;
    }

    private VBox buildPositionsPane() {
        tfPosId = new TextField();
        tfPosId.setPromptText("ID (P003)");
        tfPosTitle = new TextField();
        tfPosTitle.setPromptText("Title");
        tfPosCompany = new TextField();
        tfPosCompany.setPromptText("Company");
        tfPosSlots = new TextField();
        tfPosSlots.setPromptText("Slots (1-20)");
        Button btAdd = new Button("Add Position");
        Button btDelete = new Button("Delete Selected");

        btAdd.setOnAction(e -> {
            try {
                int slots = Integer.parseInt(tfPosSlots.getText().trim());
                InternshipPosition p = new InternshipPosition(
                        tfPosId.getText(), tfPosTitle.getText(), tfPosCompany.getText(), slots);
                manager.addPosition(p);
                tfPosId.clear();
                tfPosTitle.clear();
                tfPosCompany.clear();
                tfPosSlots.clear();
                refreshAll();
                setBanner("Added position " + p.getPositionId() + ".", false);
            } catch (NumberFormatException ex) {
                setBanner("Slots must be a valid integer (1-20).", true);
            } catch (Exception ex) {
                setBanner(ex.getMessage(), true);
            }
        });

        btDelete.setOnAction(e -> {
            try {
                InternshipPosition selected = lvPositions.getSelectionModel().getSelectedItem();
                if (selected == null) {
                    setBanner("Select a position to delete.", true);
                    return;
                }
                InternshipPosition removed = manager.deletePosition(selected.getPositionId());
                refreshAll();
                setBanner("Deleted position " + removed.getPositionId() + ".", false);
            } catch (Exception ex) {
                setBanner(ex.getMessage(), true);
            }
        });

        tfPosSearch = new TextField();
        tfPosSearch.setPromptText("Search keyword...");
        Button btSearch = new Button("Search");
        btSearch.setOnAction(e -> {
            InternshipPosition[] matches = manager.searchPositions(tfPosSearch.getText());
            lvPositions.getItems().clear();
            for (int i = 0; i < matches.length; i++) {
                lvPositions.getItems().add(matches[i]);
            }
            setBanner("Search completed.", false);
        });

        lvPositions = new ListView<InternshipPosition>();
        HBox form = new HBox(6, tfPosId, tfPosTitle, tfPosCompany, tfPosSlots, btAdd, btDelete);
        HBox search = new HBox(6, tfPosSearch, btSearch);
        VBox box = new VBox(10, form, search, lvPositions);
        box.setPadding(new Insets(10));
        return box;
    }

    private VBox buildPeoplePane() {
        tfStuId = new TextField();
        tfStuId.setPromptText("Stu ID");
        tfStuName = new TextField();
        tfStuName.setPromptText("Name");
        tfStuEmail = new TextField();
        tfStuEmail.setPromptText("Email");
        tfStuMajor = new TextField();
        tfStuMajor.setPromptText("Major");
        tfStuCgpa = new TextField();
        tfStuCgpa.setPromptText("CGPA (0-4)");
        Button btAddStu = new Button("Add Student");
        btAddStu.setOnAction(e -> {
            try {
                double cgpa = Double.parseDouble(tfStuCgpa.getText().trim());
                StudentApplicant s = new StudentApplicant(
                        tfStuId.getText(), tfStuName.getText(), tfStuEmail.getText(), tfStuMajor.getText(), cgpa);
                manager.addStudent(s);
                tfStuId.clear();
                tfStuName.clear();
                tfStuEmail.clear();
                tfStuMajor.clear();
                tfStuCgpa.clear();
                refreshAll();
                setBanner("Added student " + s.getId() + ".", false);
            } catch (NumberFormatException ex) {
                setBanner("CGPA must be a valid number (0.0-4.0).", true);
            } catch (Exception ex) {
                setBanner(ex.getMessage(), true);
            }
        });

        tfMenId = new TextField();
        tfMenId.setPromptText("Mentor ID");
        tfMenName = new TextField();
        tfMenName.setPromptText("Name");
        tfMenEmail = new TextField();
        tfMenEmail.setPromptText("Email");
        tfMenDept = new TextField();
        tfMenDept.setPromptText("Dept");
        tfMenCap = new TextField();
        tfMenCap.setPromptText("Max (1-10)");
        Button btAddMen = new Button("Add Mentor");
        btAddMen.setOnAction(e -> {
            try {
                int cap = Integer.parseInt(tfMenCap.getText().trim());
                Mentor m = new Mentor(
                        tfMenId.getText(), tfMenName.getText(), tfMenEmail.getText(), tfMenDept.getText(), cap);
                manager.addMentor(m);
                tfMenId.clear();
                tfMenName.clear();
                tfMenEmail.clear();
                tfMenDept.clear();
                tfMenCap.clear();
                refreshAll();
                setBanner("Added mentor " + m.getId() + ".", false);
            } catch (NumberFormatException ex) {
                setBanner("Mentor capacity must be an integer (1-10).", true);
            } catch (Exception ex) {
                setBanner(ex.getMessage(), true);
            }
        });

        lvPeople = new ListView<String>();
        HBox stuRow = new HBox(6, tfStuId, tfStuName, tfStuEmail, tfStuMajor, tfStuCgpa, btAddStu);
        HBox menRow = new HBox(6, tfMenId, tfMenName, tfMenEmail, tfMenDept, tfMenCap, btAddMen);
        VBox box = new VBox(10, stuRow, menRow, lvPeople);
        box.setPadding(new Insets(10));
        return box;
    }

    private VBox buildPlacementsPane() {
        cboStudent = new ComboBox<StudentApplicant>();
        cboPosition = new ComboBox<InternshipPosition>();
        cboMentor = new ComboBox<Mentor>();
        Button btAssign = new Button("Assign Placement");

        btAssign.setOnAction(e -> {
            try {
                StudentApplicant s = cboStudent.getValue();
                InternshipPosition p = cboPosition.getValue();
                Mentor m = cboMentor.getValue();
                PlacementRecord rec = manager.assignPlacement(s, p, m);
                refreshAll();
                setBanner("Created placement " + rec.getRecordId() + ".", false);
            } catch (Exception ex) {
                setBanner(ex.getMessage(), true);
            }
        });

        lvRecords = new ListView<PlacementRecord>();
        btComplete = new Button("Mark Completed");
        btCancel = new Button("Cancel Placement");
        btComplete.setDisable(true);
        btCancel.setDisable(true);

        lvRecords.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selected) -> {
            boolean isAssigned = selected != null && PlacementRecord.STATUS_ASSIGNED.equals(selected.getStatus());
            btComplete.setDisable(!isAssigned);
            btCancel.setDisable(!isAssigned);
        });

        btComplete.setOnAction(e -> {
            try {
                PlacementRecord rec = lvRecords.getSelectionModel().getSelectedItem();
                manager.completePlacement(rec);
                refreshAll();
                setBanner("Completed " + rec.getRecordId() + " (slots kept).", false);
            } catch (Exception ex) {
                setBanner(ex.getMessage(), true);
            }
        });

        btCancel.setOnAction(e -> {
            try {
                PlacementRecord rec = lvRecords.getSelectionModel().getSelectedItem();
                manager.cancelPlacement(rec);
                refreshAll();
                setBanner("Cancelled " + rec.getRecordId() + " (slot and student released).", false);
            } catch (Exception ex) {
                setBanner(ex.getMessage(), true);
            }
        });

        HBox assignRow = new HBox(8, cboStudent, cboPosition, cboMentor, btAssign);
        HBox actionRow = new HBox(8, btComplete, btCancel);
        VBox box = new VBox(10, assignRow, lvRecords, actionRow);
        box.setPadding(new Insets(10));
        return box;
    }

    // Updates all lists, combo boxes, button states, and dashboard metrics.
    private void refreshAll() {
        StudentApplicant[] students = manager.getStudents();
        Mentor[] mentors = manager.getMentors();
        InternshipPosition[] positions = manager.getPositions();
        PlacementRecord[] records = manager.getRecords();

        if (lvPositions != null) {
            lvPositions.getItems().clear();
            for (int i = 0; i < positions.length; i++) {
                lvPositions.getItems().add(positions[i]);
            }
        }
        if (lvRecords != null) {
            lvRecords.getItems().clear();
            for (int i = 0; i < records.length; i++) {
                lvRecords.getItems().add(records[i]);
            }
        }
        if (btComplete != null && btCancel != null) {
            btComplete.setDisable(true);
            btCancel.setDisable(true);
        }
        if (lvPeople != null) {
            lvPeople.getItems().clear();
            for (int i = 0; i < students.length; i++) {
                lvPeople.getItems().add("[Student] " + students[i].getSummary());
            }
            for (int i = 0; i < mentors.length; i++) {
                lvPeople.getItems().add("[Mentor] " + mentors[i].getSummary());
            }
        }
        if (cboStudent != null) {
            cboStudent.getItems().clear();
            for (int i = 0; i < students.length; i++) {
                cboStudent.getItems().add(students[i]);
            }
        }
        if (cboPosition != null) {
            cboPosition.getItems().clear();
            for (int i = 0; i < positions.length; i++) {
                cboPosition.getItems().add(positions[i]);
            }
        }
        if (cboMentor != null) {
            cboMentor.getItems().clear();
            for (int i = 0; i < mentors.length; i++) {
                cboMentor.getItems().add(mentors[i]);
            }
        }

        int total = manager.getTotalSlots();
        int remaining = manager.getRemainingSlots();
        int used = total - remaining;
        double ratio = (total == 0) ? 0 : (double) used / total;

        if (lblMetrics != null) {
            lblMetrics.setText("Students: " + students.length
                    + " | Mentors: " + mentors.length
                    + " | Positions: " + positions.length
                    + " | Confirmed Placements: " + manager.getConfirmedPlacementsCount());
        }
        if (rectSlotBar != null) {
            rectSlotBar.setWidth(420 * Math.min(1.0, ratio));
            rectSlotBar.setFill(ratio >= 0.85 ? Color.ORANGE : Color.STEELBLUE);
        }
        if (lblSlotText != null) {
            lblSlotText.setText("Slots Used: " + used + " / " + total + " (Remaining: " + remaining + ")");
        }
    }

    private void setBanner(String message, boolean isError) {
        if (lblBanner != null && bannerBox != null) {
            lblBanner.setText(message);
            if (isError) {
                lblBanner.setTextFill(Color.RED);
                bannerBox.setStyle("-fx-background-color: mistyrose; -fx-border-color: red;");
            } else {
                lblBanner.setTextFill(Color.DARKGREEN);
                bannerBox.setStyle("-fx-background-color: honeydew; -fx-border-color: green;");
            }
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}