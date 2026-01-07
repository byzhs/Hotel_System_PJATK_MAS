package model;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.HashSet;

public class GuestBookingGUI {
    private static final Color PRIMARY_COLOR = new Color(45, 45, 39);
    private static final Color BACKGROUND_COLOR = new Color(250, 250, 245);
    private static final Color ACCENT_COLOR = new Color(90, 75, 54);

    public static void main(String[] args) throws ParseException {

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        try {
            ObjectPlus.loadAll("data.ser");
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Failed to load data: " + e.getMessage());
        }

        try {
            Guest.rebuildIndexes();
        } catch (Exception ignore) { }

        if (Guest.getExtent().isEmpty()) {
            Guest g1 = new Guest("G001", "Alice", "alice@example.com", "1234567890");
            Guest g2 = new Guest("G002", "Bob", "bob@example.com", "0987654321");

            FacilityRoom room1 = new FacilityRoom("Room A", "Standard", true, "place1");
            PrivateRoom room2 = new PrivateRoom("VIP Room", "Relaxation Zone", true,"place2", "Massage Zone", "SPA Area");

            Booking b1 = new Booking("B001", sdf.parse("2025-06-01"), sdf.parse("2025-06-07"), 2, BookingStatus.PENDING, g1);
            b1.addService(new GroomingService("S001", "Haircut", 50.0, 30, GroomingType.HAIRCUT, room1));
            b1.addService(new MassageService("S002", "Swedish Massage", 120.0, 60, MassageType.SWEDISH, "Medium", true, true, room2));
            b1.completePayment();

            Booking b2 = new Booking("B002", sdf.parse("2025-06-10"), sdf.parse("2025-06-15"), 1, BookingStatus.PENDING, g2);
            // create distinct ServiceType instances for each Service (one-to-one composition)
            FacilityRoom room1b = new FacilityRoom("Room A - slot2", "Standard", true, "place1");
            FacilityRoom room1c = new FacilityRoom("Room A - slot3", "Standard", true, "place1");
            b2.addService(new GroomingService("S003", "Beard Trim", 30.0, 20, GroomingType.BEARD_TRIM, room1b));
            b2.addService(new GroomingService("S00", "Beard Trim", 30.0, 20, GroomingType.BEARD_TRIM, room1c));

            try { ObjectPlus.saveAll("data.ser"); } catch (IOException ex) { System.out.println("Save failed: " + ex.getMessage()); }
        }

        SwingUtilities.invokeLater(() -> new GuestBookingGUI().createGUI());

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                ObjectPlus.saveAll("data.ser");
            } catch (IOException e) {
                System.out.println("Failed to save guests: " + e.getMessage());
            }
        }));
    }

    public void createGUI() {
        JFrame frame = new JFrame("HOTEL DATABASE");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().setBackground(PRIMARY_COLOR);
        frame.setLayout(new BorderLayout());

        JLabel header = createTitleLabel("HOTEL DATABASE");
        JButton showGuestsButton = new JButton("View Guests");
        styleButton(showGuestsButton);
        showGuestsButton.addActionListener(e -> {
            frame.dispose();
            openGuestSelection();
        });

        frame.add(header, BorderLayout.NORTH);
        frame.add(showGuestsButton, BorderLayout.SOUTH);
        frame.setSize(600, 200);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void openGuestSelection() {
        JFrame guestFrame = new JFrame("Select Guest");
        guestFrame.setLayout(new BorderLayout());
        guestFrame.getContentPane().setBackground(BACKGROUND_COLOR);

        JLabel title = createTitleLabel("GUESTS");
        String[] columns = {"ID", "Name", "Email", "Phone"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        for (Guest g : Guest.getExtent()) {
            model.addRow(new Object[]{g.getGuestId(), g.getName(), g.getEmail(), g.getPhoneNumber()});
        }

        JTable table = createStyledTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        JButton continueButton = new JButton("Continue");
        styleButton(continueButton);
        continueButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                String guestId = (String) model.getValueAt(row, 0);
                Guest selected = Guest.getExtent()
                        .stream().filter(g -> g.getGuestId().equals(guestId)).findFirst().orElse(null);
                if (selected != null) {
                    guestFrame.dispose();
                    openBookingWindow(selected);
                }
            }
        });

        guestFrame.add(title, BorderLayout.NORTH);
        guestFrame.add(scrollPane, BorderLayout.CENTER);
        guestFrame.add(continueButton, BorderLayout.SOUTH);
        guestFrame.setSize(700, 300);
        guestFrame.setLocationRelativeTo(null);
        guestFrame.setVisible(true);
    }

    private void openBookingWindow(Guest guest) {
        JFrame bookingFrame = new JFrame("Bookings of: " + guest.getName());
        bookingFrame.setLayout(new BorderLayout());
        bookingFrame.getContentPane().setBackground(BACKGROUND_COLOR);

        JLabel title = createTitleLabel("BOOKINGS");
        String[] columns = {"Booking ID", "Status", "Check-in", "Check-out", "Guests"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        for (Booking b : guest.getAllBookings()) {
            model.addRow(new Object[]{
                    b.getBookingId(),
                    b.getBookingStatus(),
                    b.getCheckInDate(),
                    b.getCheckOutDate(),
                    b.getNumberOfGuests()
            });
        }

        JTable table = createStyledTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        JButton viewServicesButton = new JButton("View Services");
        styleButton(viewServicesButton);
        viewServicesButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                String bookingId = (String) model.getValueAt(row, 0);
                Booking selected = guest.getAllBookings().stream()
                        .filter(b -> b.getBookingId().equals(bookingId)).findFirst().orElse(null);
                if (selected != null) {
                    bookingFrame.dispose();
                    openServiceWindow(selected);
                }
            }
        });

        JButton editBookingButton = new JButton("Edit Booking");
        styleButton(editBookingButton);
        editBookingButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                String bookingId = (String) model.getValueAt(row, 0);
                Booking selected = guest.getAllBookings().stream()
                        .filter(b -> b.getBookingId().equals(bookingId)).findFirst().orElse(null);
                if (selected != null) {
                    JTextField guestField = new JTextField(String.valueOf(selected.getNumberOfGuests()));
                    JTextField checkInField = new JTextField(new SimpleDateFormat("yyyy-MM-dd").format(selected.getCheckInDate()));
                    JTextField checkOutField = new JTextField(new SimpleDateFormat("yyyy-MM-dd").format(selected.getCheckOutDate()));

                    JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
                    panel.add(new JLabel("Guests:"));
                    panel.add(guestField);
                    panel.add(new JLabel("Check-in:"));
                    panel.add(checkInField);
                    panel.add(new JLabel("Check-out:"));
                    panel.add(checkOutField);

                    int result = JOptionPane.showConfirmDialog(bookingFrame, panel, "Edit Booking", JOptionPane.OK_CANCEL_OPTION);
                    if (result == JOptionPane.OK_OPTION) {
                        try {
                            int guests = Integer.parseInt(guestField.getText());
                            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                            selected.setNumberOfGuests(guests);
                            selected.setCheckInDate(sdf.parse(checkInField.getText()));
                            selected.setCheckOutDate(sdf.parse(checkOutField.getText()));

                            model.setValueAt(selected.getBookingId(), row, 0);
                            model.setValueAt(selected.getBookingStatus(), row, 1);
                            model.setValueAt(selected.getCheckInDate(), row, 2);
                            model.setValueAt(selected.getCheckOutDate(), row, 3);
                            model.setValueAt(guests, row, 4);

                            try { ObjectPlus.saveAll("data.ser"); } catch (IOException ex) { System.out.println("Save failed: " + ex.getMessage()); }
                        } catch (Exception ex) {
                            JOptionPane.showMessageDialog(bookingFrame, "Invalid input. Please use correct formats.");
                        }
                    }
                }
            }
        });

        JButton confirmButton = new JButton("Mark as Paid");
        styleButton(confirmButton);
        confirmButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                String bookingId = (String) model.getValueAt(row, 0);
                Booking selected = guest.getAllBookings().stream()
                        .filter(b -> b.getBookingId().equals(bookingId)).findFirst().orElse(null);
                if (selected != null) {
                    try {
                        selected.completePayment();
                        model.setValueAt(selected.getBookingStatus(), row, 1);
                        try { ObjectPlus.saveAll("data.ser"); } catch (IOException ex) { System.out.println("Save failed: " + ex.getMessage()); }
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(bookingFrame, ex.getMessage());
                    }
                }
            }
        });

        JButton cancelButton = new JButton("Cancel Booking");
        styleButton(cancelButton);
        cancelButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                String bookingId = (String) model.getValueAt(row, 0);
                Booking selected = guest.getAllBookings().stream()
                        .filter(b -> b.getBookingId().equals(bookingId)).findFirst().orElse(null);
                if (selected != null) {
                    selected.cancelBooking();
                    model.setValueAt(selected.getBookingStatus(), row, 1);
                    try { ObjectPlus.saveAll("data.ser"); } catch (IOException ex) { System.out.println("Save failed: " + ex.getMessage()); }
                }
            }
        });

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(viewServicesButton);
        buttonPanel.add(editBookingButton);
        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);

        bookingFrame.add(title, BorderLayout.NORTH);
        bookingFrame.add(scrollPane, BorderLayout.CENTER);
        bookingFrame.add(buttonPanel, BorderLayout.SOUTH);
        bookingFrame.setSize(900, 320);
        bookingFrame.setLocationRelativeTo(null);
        bookingFrame.setVisible(true);
    }

    private void openServiceWindow(Booking booking) {
        JFrame serviceFrame = new JFrame("Services for Booking ID: " + booking.getBookingId());
        serviceFrame.setLayout(new BorderLayout());
        serviceFrame.getContentPane().setBackground(BACKGROUND_COLOR);

        JLabel title = createTitleLabel("SERVICES");
        String[] columns = {"ID", "Name", "Type", "Price", "Duration (min)"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        for (Service s : booking.getServices()) {
            String type = s instanceof MassageService ? "Massage" : s instanceof GroomingService ? "Grooming" : "Unknown";
            model.addRow(new Object[]{s.getServiceId(), s.getServiceName(), type, s.getBasePrice(), s.getDurationMin()});
        }

        JTable table = createStyledTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        JButton deleteButton = new JButton("Delete Service");
        styleButton(deleteButton);
        deleteButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                int confirm = JOptionPane.showConfirmDialog(serviceFrame, "Are you sure you want to delete this service?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    String serviceId = (String) model.getValueAt(row, 0);
                    Service toRemove = null;
                    for (Service s : new HashSet<>(booking.getServices())) {
                        if (s.getServiceId().equals(serviceId)) {
                            toRemove = s;
                            break;
                        }
                    }
                    if (toRemove != null) {
                        booking.removeService(toRemove);
                        model.removeRow(row);
                        try { ObjectPlus.saveAll("data.ser"); } catch (IOException ex) { System.out.println("Save failed: " + ex.getMessage()); }
                    }
                }
            }
        });

        JButton exitButton = new JButton("Exit");
        styleButton(exitButton);
        exitButton.addActionListener(e -> serviceFrame.dispose());

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(BACKGROUND_COLOR);
        buttonPanel.add(deleteButton);
        buttonPanel.add(exitButton);

        serviceFrame.add(title, BorderLayout.NORTH);
        serviceFrame.add(scrollPane, BorderLayout.CENTER);
        serviceFrame.add(buttonPanel, BorderLayout.SOUTH);
        serviceFrame.setSize(800, 350);
        serviceFrame.setLocationRelativeTo(null);
        serviceFrame.setVisible(true);
    }

    private JLabel createTitleLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("SansSerif", Font.BOLD, 26));
        label.setOpaque(true);
        label.setBackground(PRIMARY_COLOR);
        label.setForeground(Color.WHITE);
        label.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        return label;
    }

    private void styleButton(JButton button) {
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setBackground(Color.WHITE);
        button.setForeground(ACCENT_COLOR);
        button.setFocusPainted(false);
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.setRowHeight(24);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 15));
        table.getTableHeader().setBackground(new Color(230, 230, 230));
        table.setGridColor(Color.LIGHT_GRAY);
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
        return table;
    }
}
