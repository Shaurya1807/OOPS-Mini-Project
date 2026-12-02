import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

public class TravelPlanner {

    // ================= COLOURS =================

    static Color NAVY = new Color(25, 40, 70);
    static Color BLUE = new Color(45, 105, 190);
    static Color TEAL = new Color(20, 155, 145);
    static Color BACKGROUND = new Color(242, 246, 250);
    static Color WHITE = Color.WHITE;
    static Color TEXT = new Color(45, 55, 75);
    static Color RED = new Color(190, 55, 55);

    static ArrayList<Trip> trips = new ArrayList<>();

    static JFrame frame;
    static JTable tripTable;
    static DefaultTableModel tableModel;

    static JComboBox<Trip> bookingTrip;
    static JComboBox<Trip> activityTrip;
    static JComboBox<Trip> detailsTrip;

    static JTextArea detailsArea;

    static JLabel totalTripsLabel;
    static JLabel totalBudgetLabel;
    static JLabel totalExpenseLabel;

    // ================= INTERFACE =================

    interface Displayable {
        String getDetails();
    }

    // ================= ABSTRACT CLASS =================

    abstract static class Booking implements Serializable, Displayable {

        private String name;
        private double cost;

        Booking(String name, double cost) {
            this.name = name;
            this.cost = cost;
        }

        public String getName() {
            return name;
        }

        public double getCost() {
            return cost;
        }

        abstract String getType();

        public String getDetails() {
            return getType() + ": " + name + " | AED " + cost;
        }
    }

    // ================= INHERITANCE =================

    static class Hotel extends Booking {

        Hotel(String name, double cost) {
            super(name, cost);
        }

        String getType() {
            return "Hotel";
        }
    }

    static class Transport extends Booking {

        Transport(String name, double cost) {
            super(name, cost);
        }

        String getType() {
            return "Transport";
        }
    }

    // ================= ACTIVITY CLASS =================

    static class Activity implements Serializable, Displayable {

        private String name;
        private double cost;

        Activity(String name, double cost) {
            this.name = name;
            this.cost = cost;
        }

        public double getCost() {
            return cost;
        }

        public String getDetails() {
            return "Activity: " + name + " | AED " + cost;
        }
    }

    // ================= TRIP CLASS =================

    static class Trip implements Serializable, Displayable {

        private String destination;
        private LocalDate startDate;
        private LocalDate endDate;
        private double budget;

        private ArrayList<Booking> bookings = new ArrayList<>();
        private ArrayList<Activity> activities = new ArrayList<>();

        Trip(String destination, LocalDate startDate,
             LocalDate endDate, double budget) {

            this.destination = destination;
            this.startDate = startDate;
            this.endDate = endDate;
            this.budget = budget;
        }

        public String getDestination() {
            return destination;
        }

        public double getBudget() {
            return budget;
        }

        public void addBooking(Booking booking) {
            bookings.add(booking);
        }

        public void addActivity(Activity activity) {
            activities.add(activity);
        }

        public double calculateExpenses() {

            double total = 0;

            for (Booking b : bookings) {
                total += b.getCost();
            }

            for (Activity a : activities) {
                total += a.getCost();
            }

            return total;
        }

        public String getDetails() {

            String result = "TRIP TO " + destination.toUpperCase();

            result += "\n----------------------------------";
            result += "\nStart Date: " + startDate;
            result += "\nEnd Date: " + endDate;
            result += "\nBudget: AED " + budget;

            result += "\n\nBOOKINGS\n";

            if (bookings.isEmpty()) {
                result += "No bookings added yet.\n";
            }

            for (Booking b : bookings) {
                result += b.getDetails() + "\n";
            }

            result += "\nACTIVITIES\n";

            if (activities.isEmpty()) {
                result += "No activities added yet.\n";
            }

            for (Activity a : activities) {
                result += a.getDetails() + "\n";
            }

            double expenses = calculateExpenses();

            result += "\n----------------------------------";
            result += "\nTotal Expenses: AED " + expenses;
            result += "\nRemaining Budget: AED " + (budget - expenses);

            return result;
        }

        public String toString() {
            return destination;
        }
    }

    // ================= MAIN METHOD =================

    public static void main(String[] args) {

        loadTrips();

        SwingUtilities.invokeLater(() -> createGUI());
    }

    // ================= GUI DESIGN =================

    static void createGUI() {

        frame = new JFrame("Travel Expense Manager");

        frame.setSize(850, 650);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        // Header

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(18, 25, 18, 25));

        JLabel heading = new JLabel("TRAVEL EXPENSE MANAGER");
        heading.setForeground(WHITE);
        heading.setFont(new Font("Arial", Font.BOLD, 25));

        JLabel subtitle = new JLabel("Travel Smart. Spend Smarter.");
        subtitle.setForeground(new Color(195, 215, 235));
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));

        JPanel headingPanel = new JPanel(new GridLayout(2, 1));
        headingPanel.setOpaque(false);
        headingPanel.add(heading);
        headingPanel.add(subtitle);

        header.add(headingPanel, BorderLayout.WEST);

        // Tabs

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Arial", Font.BOLD, 13));
        tabs.setBackground(WHITE);

        tabs.addTab("Dashboard", createDashboard());
        tabs.addTab("Create Trip", createTripPanel());
        tabs.addTab("Bookings", createBookingPanel());
        tabs.addTab("Activities", createActivityPanel());
        tabs.addTab("Trip Details", createDetailsPanel());

        frame.add(header, BorderLayout.NORTH);
        frame.add(tabs, BorderLayout.CENTER);

        refreshAll();

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // ================= HELPER METHODS =================

    static JPanel createPanel() {

        JPanel panel = new JPanel();

        panel.setBackground(BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        return panel;
    }

    static JLabel title(String text) {

        JLabel label = new JLabel(text);

        label.setFont(new Font("Arial", Font.BOLD, 21));
        label.setForeground(NAVY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        return label;
    }

    static JTextField textField() {

        JTextField field = new JTextField(18);

        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(200, 35));

        return field;
    }

    static JButton button(String text, Color color) {

        JButton btn = new JButton(text);

        btn.setBackground(color);
        btn.setForeground(WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 13));
        btn.setFocusPainted(false);

        // Force Swing to paint the custom background colour.
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return btn;
    }

    static JPanel formPanel() {

        JPanel panel = new JPanel(new GridLayout(0, 2, 15, 15));

        panel.setBackground(WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        return panel;
    }

    static void addField(JPanel panel, String label, JComponent field) {

        JLabel text = new JLabel(label);

        text.setFont(new Font("Arial", Font.BOLD, 13));
        text.setForeground(TEXT);

        panel.add(text);
        panel.add(field);
    }

    // ================= DASHBOARD =================

    static JPanel createDashboard() {

        JPanel panel = createPanel();

        panel.add(title("Dashboard"));
        panel.add(Box.createVerticalStrut(18));

        // Summary cards

        JPanel cards = new JPanel(new GridLayout(1, 3, 15, 0));

        cards.setBackground(BACKGROUND);
        cards.setMaximumSize(new Dimension(800, 90));

        totalTripsLabel = new JLabel("0", SwingConstants.CENTER);
        totalBudgetLabel = new JLabel("AED 0", SwingConstants.CENTER);
        totalExpenseLabel = new JLabel("AED 0", SwingConstants.CENTER);

        cards.add(summaryCard("TOTAL TRIPS", totalTripsLabel, BLUE));
        cards.add(summaryCard("TOTAL BUDGET", totalBudgetLabel, TEAL));
        cards.add(summaryCard("TOTAL EXPENSES", totalExpenseLabel, NAVY));

        panel.add(cards);
        panel.add(Box.createVerticalStrut(25));

        JLabel tableTitle = title("Your Trips");
        panel.add(tableTitle);
        panel.add(Box.createVerticalStrut(12));

        String[] columns = {
            "Destination", "Start Date", "End Date", "Budget", "Expenses"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tripTable = new JTable(tableModel);

        tripTable.setRowHeight(30);
        tripTable.setFont(new Font("Arial", Font.PLAIN, 13));
        tripTable.getTableHeader().setBackground(NAVY);
        tripTable.getTableHeader().setForeground(WHITE);
        tripTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));

        JScrollPane scroll = new JScrollPane(tripTable);
        scroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(scroll);
        panel.add(Box.createVerticalStrut(15));

        JButton delete = button("Delete Selected Trip", RED);
        delete.setAlignmentX(Component.LEFT_ALIGNMENT);

        delete.addActionListener(e -> deleteTrip());

        panel.add(delete);

        return panel;
    }

    static JPanel summaryCard(String heading, JLabel value, Color color) {

        JPanel card = new JPanel(new GridLayout(2, 1));

        card.setBackground(color);
        card.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel name = new JLabel(heading, SwingConstants.CENTER);

        name.setForeground(WHITE);
        name.setFont(new Font("Arial", Font.BOLD, 12));

        value.setForeground(WHITE);
        value.setFont(new Font("Arial", Font.BOLD, 20));

        card.add(name);
        card.add(value);

        return card;
    }

    // ================= CREATE TRIP =================

    static JPanel createTripPanel() {

        JPanel panel = createPanel();

        panel.add(title("Create a New Trip"));
        panel.add(Box.createVerticalStrut(20));

        JTextField destination = textField();
        JTextField start = textField();
        JTextField end = textField();
        JTextField budget = textField();

        start.setText("2026-12-10");
        end.setText("2026-12-15");

        JPanel form = formPanel();

        addField(form, "Destination:", destination);
        addField(form, "Start Date (YYYY-MM-DD):", start);
        addField(form, "End Date (YYYY-MM-DD):", end);
        addField(form, "Budget (AED):", budget);

        panel.add(form);
        panel.add(Box.createVerticalStrut(20));

        JButton create = button("Create Trip", RED);
        create.setAlignmentX(Component.LEFT_ALIGNMENT);

        create.addActionListener(e -> {

            try {

                String place = destination.getText().trim();

                if (place.isEmpty()) {
                    throw new IllegalArgumentException(
                        "Enter a destination.");
                }

                LocalDate startDate = LocalDate.parse(start.getText());
                LocalDate endDate = LocalDate.parse(end.getText());

                double money = Double.parseDouble(budget.getText());

                if (money < 0) {
                    throw new IllegalArgumentException(
                        "Budget cannot be negative.");
                }

                if (endDate.isBefore(startDate)) {
                    throw new IllegalArgumentException(
                        "End date cannot be before start date.");
                }

                trips.add(new Trip(place, startDate, endDate, money));

                saveTrips();
                refreshAll();

                JOptionPane.showMessageDialog(frame,
                    "Trip created successfully!");

                destination.setText("");
                budget.setText("");

            } catch (DateTimeParseException ex) {

                showError("Enter dates in YYYY-MM-DD format.");

            } catch (NumberFormatException ex) {

                showError("Enter a valid budget.");

            } catch (IllegalArgumentException ex) {

                showError(ex.getMessage());

            } catch (IOException ex) {

                showError("Could not save trip.");
            }
        });

        panel.add(create);

        return panel;
    }

    // ================= ADD BOOKING =================

    static JPanel createBookingPanel() {

        JPanel panel = createPanel();

        panel.add(title("Add a Booking"));
        panel.add(Box.createVerticalStrut(20));

        bookingTrip = new JComboBox<>();

        JComboBox<String> type = new JComboBox<>(
            new String[]{"Hotel", "Transport"}
        );

        JTextField name = textField();
        JTextField cost = textField();

        JPanel form = formPanel();

        addField(form, "Select Trip:", bookingTrip);
        addField(form, "Booking Type:", type);
        addField(form, "Hotel / Transport Name:", name);
        addField(form, "Cost (AED):", cost);

        panel.add(form);
        panel.add(Box.createVerticalStrut(20));

        JButton add = button("Add Booking", BLUE);
        add.setAlignmentX(Component.LEFT_ALIGNMENT);

        add.addActionListener(e -> {

            try {

                Trip selected = (Trip) bookingTrip.getSelectedItem();

                if (selected == null) {
                    throw new IllegalArgumentException(
                        "Create a trip first.");
                }

                String bookingName = name.getText().trim();
                double price = Double.parseDouble(cost.getText());

                if (bookingName.isEmpty() || price < 0) {
                    throw new IllegalArgumentException(
                        "Enter valid booking details.");
                }

                Booking booking;

                if (type.getSelectedItem().equals("Hotel")) {
                    booking = new Hotel(bookingName, price);
                } else {
                    booking = new Transport(bookingName, price);
                }

                selected.addBooking(booking);

                saveTrips();
                refreshAll();

                JOptionPane.showMessageDialog(frame,
                    "Booking added successfully!");

                name.setText("");
                cost.setText("");

            } catch (NumberFormatException ex) {

                showError("Enter a valid cost.");

            } catch (IllegalArgumentException ex) {

                showError(ex.getMessage());

            } catch (IOException ex) {

                showError("Could not save booking.");
            }
        });

        panel.add(add);

        return panel;
    }

    // ================= ADD ACTIVITY =================

    static JPanel createActivityPanel() {

        JPanel panel = createPanel();

        panel.add(title("Add an Activity"));
        panel.add(Box.createVerticalStrut(20));

        activityTrip = new JComboBox<>();

        JTextField name = textField();
        JTextField cost = textField();

        JPanel form = formPanel();

        addField(form, "Select Trip:", activityTrip);
        addField(form, "Activity Name:", name);
        addField(form, "Cost (AED):", cost);

        panel.add(form);
        panel.add(Box.createVerticalStrut(20));

        JButton add = button("Add Activity", TEAL);
        add.setAlignmentX(Component.LEFT_ALIGNMENT);

        add.addActionListener(e -> {

            try {

                Trip selected = (Trip) activityTrip.getSelectedItem();

                if (selected == null) {
                    throw new IllegalArgumentException(
                        "Create a trip first.");
                }

                String activityName = name.getText().trim();
                double price = Double.parseDouble(cost.getText());

                if (activityName.isEmpty() || price < 0) {
                    throw new IllegalArgumentException(
                        "Enter valid activity details.");
                }

                selected.addActivity(new Activity(activityName, price));

                saveTrips();
                refreshAll();

                JOptionPane.showMessageDialog(frame,
                    "Activity added successfully!");

                name.setText("");
                cost.setText("");

            } catch (NumberFormatException ex) {

                showError("Enter a valid cost.");

            } catch (IllegalArgumentException ex) {

                showError(ex.getMessage());

            } catch (IOException ex) {

                showError("Could not save activity.");
            }
        });

        panel.add(add);

        return panel;
    }

    // ================= TRIP DETAILS =================

    static JPanel createDetailsPanel() {

        JPanel panel = createPanel();

        JLabel detailsHeading = title("Trip Details");

        detailsHeading.setAlignmentX(Component.CENTER_ALIGNMENT);
        detailsHeading.setHorizontalAlignment(SwingConstants.CENTER);

        panel.add(detailsHeading);
        panel.add(Box.createVerticalStrut(15));

        detailsTrip = new JComboBox<>();

        panel.add(detailsTrip);
        panel.add(Box.createVerticalStrut(15));

        detailsArea = new JTextArea();

        detailsArea.setEditable(false);
        detailsArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        detailsArea.setBackground(WHITE);
        detailsArea.setForeground(TEXT);
        detailsArea.setMargin(new Insets(15, 15, 15, 15));

        JScrollPane scroll = new JScrollPane(detailsArea);

        panel.add(scroll);

        JButton view = button("View Trip Details", new Color(125, 75, 180));

        view.setAlignmentX(Component.CENTER_ALIGNMENT);

        view.addActionListener(e -> {

            Trip selected = (Trip) detailsTrip.getSelectedItem();

            if (selected != null) {
                detailsArea.setText(selected.getDetails());
            } else {
                showError("Select a trip first.");
            }
        });

        panel.add(Box.createVerticalStrut(15));
        panel.add(view);

        return panel;
    }

    // ================= REFRESH DATA =================

    static void refreshAll() {

        if (tableModel == null) {
            return;
        }

        tableModel.setRowCount(0);

        double totalBudget = 0;
        double totalExpenses = 0;

        for (Trip t : trips) {

            double expenses = t.calculateExpenses();

            tableModel.addRow(new Object[]{
                t.getDestination(),
                t.startDate,
                t.endDate,
                "AED " + t.getBudget(),
                "AED " + expenses
            });

            totalBudget += t.getBudget();
            totalExpenses += expenses;
        }

        totalTripsLabel.setText("" + trips.size());
        totalBudgetLabel.setText("AED " + totalBudget);
        totalExpenseLabel.setText("AED " + totalExpenses);

        updateCombo(bookingTrip);
        updateCombo(activityTrip);
        updateCombo(detailsTrip);
    }

    static void updateCombo(JComboBox<Trip> combo) {

        if (combo == null) {
            return;
        }

        Trip selected = (Trip) combo.getSelectedItem();

        combo.removeAllItems();

        for (Trip t : trips) {
            combo.addItem(t);
        }

        if (selected != null) {
            combo.setSelectedItem(selected);
        }
    }

    // ================= DELETE TRIP =================

    static void deleteTrip() {

        int row = tripTable.getSelectedRow();

        if (row == -1) {
            showError("Select a trip from the table first.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
            frame,
            "Are you sure you want to delete this trip?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            trips.remove(row);

            try {

                saveTrips();
                refreshAll();

                detailsArea.setText("");

                JOptionPane.showMessageDialog(frame,
                    "Trip deleted successfully!");

            } catch (IOException ex) {

                showError("Could not save changes.");
            }
        }
    }

    // ================= EXCEPTION HANDLING =================

    static void showError(String message) {

        JOptionPane.showMessageDialog(
            frame,
            message,
            "Error",
            JOptionPane.ERROR_MESSAGE
        );
    }

    // ================= FILE HANDLING =================

    static void saveTrips() throws IOException {

        ObjectOutputStream out = new ObjectOutputStream(
            new FileOutputStream("trips.dat")
        );

        out.writeObject(trips);
        out.close();
    }

    @SuppressWarnings("unchecked")
    static void loadTrips() {

        try {

            ObjectInputStream in = new ObjectInputStream(
                new FileInputStream("trips.dat")
            );

            trips = (ArrayList<Trip>) in.readObject();

            in.close();

        } catch (FileNotFoundException ex) {

            // No saved trips yet.

        } catch (IOException | ClassNotFoundException ex) {

            System.out.println("Could not load saved trips.");
        }
    }
}