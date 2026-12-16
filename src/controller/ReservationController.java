package controller;

import dao.MemberDAO;
import dao.ReservationDAO;
import dao.ReservationDAO.ReservableBook;
import model.Member;
import model.Reservation;
import view.ReservationsPanel;

import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.List;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class ReservationController {

    private final ReservationsPanel view;
    private final ReservationDAO reservationDAO;
    private final MemberDAO memberDAO;

    public ReservationController(ReservationsPanel view) {

        this.view = view;
        this.reservationDAO = new ReservationDAO();
        this.memberDAO = new MemberDAO();

        initializeListeners();
        loadReservations();
    }

    private void initializeListeners() {

        view.getReserveButton().addActionListener(e -> reserveBook());

        view.getCancelButton().addActionListener(e -> cancelReservation());

        view.getRefreshButton().addActionListener(e -> loadReservations());
    }

    private void loadReservations() {

        try {

            List<Reservation> reservations =
                    reservationDAO.getAllReservations();

            DefaultTableModel model =
                    new DefaultTableModel(
                            new String[]{
                                "ID",
                                "Member",
                                "Book",
                                "Reserved on",
                                "Status"
                            }, 0) {

                        @Override
                        public boolean isCellEditable(int row, int column) {
                            return false;
                        }
                    };

            SimpleDateFormat dateFormat =
                    new SimpleDateFormat("yyyy-MM-dd HH:mm");

            for (Reservation reservation : reservations) {

                String reservedDate = reservation.getReservedAt() == null
                        ? ""
                        : dateFormat.format(reservation.getReservedAt());

                model.addRow(new Object[]{
                    reservation.getId(),
                    reservation.getMemberName(),
                    reservation.getBookTitle(),
                    reservedDate,
                    reservation.getStatus()
                });
            }

            view.getReservationTable().setModel(model);

        } catch (SQLException e) {

            showError("Unable to load reservations: " + e.getMessage());
        }
    }

    private void reserveBook() {

        try {

            List<Member> members = memberDAO.getAllMembers();

            DefaultComboBoxModel<MemberOption> memberModel =
                    new DefaultComboBoxModel<>();

            for (Member member : members) {

                if (member.getStatus() != null
                        && member.getStatus().equalsIgnoreCase("ACTIVE")) {

                    memberModel.addElement(
                            new MemberOption(
                                    member.getId(),
                                    member.getName()
                            )
                    );
                }
            }

            if (memberModel.getSize() == 0) {
                JOptionPane.showMessageDialog(
                        view,
                        "There are no active members available.",
                        "No Active Members",
                        JOptionPane.INFORMATION_MESSAGE
                );
                return;
            }

            List<ReservableBook> books =
                    reservationDAO.getUnavailableBooks();

            if (books.isEmpty()) {
                JOptionPane.showMessageDialog(
                        view,
                        "There are currently no unavailable books to reserve.",
                        "No Books Available for Reservation",
                        JOptionPane.INFORMATION_MESSAGE
                );
                return;
            }

            JComboBox<MemberOption> memberCombo =
                    new JComboBox<>(memberModel);

            JComboBox<ReservableBook> bookCombo =
                    new JComboBox<>(books.toArray(new ReservableBook[0]));

            javax.swing.JPanel panel = new javax.swing.JPanel(
                    new java.awt.GridLayout(0, 1, 5, 5)
            );

            panel.add(new javax.swing.JLabel("Select Member:"));
            panel.add(memberCombo);
            panel.add(new javax.swing.JLabel("Select Unavailable Book:"));
            panel.add(bookCombo);

            int result = JOptionPane.showConfirmDialog(
                    view,
                    panel,
                    "Create Reservation",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (result != JOptionPane.OK_OPTION) {
                return;
            }

            MemberOption selectedMember =
                    (MemberOption) memberCombo.getSelectedItem();

            ReservableBook selectedBook =
                    (ReservableBook) bookCombo.getSelectedItem();

            if (selectedMember == null || selectedBook == null) {
                return;
            }

            boolean created = reservationDAO.createReservation(
                    selectedMember.getId(),
                    selectedBook.getId()
            );

            if (created) {

                JOptionPane.showMessageDialog(
                        view,
                        "Reservation created successfully.",
                        "Reservation Successful",
                        JOptionPane.INFORMATION_MESSAGE
                );

                loadReservations();
            }

        } catch (SQLException e) {

            showError(e.getMessage());

        } catch (Exception e) {

            showError("Unable to create reservation: " + e.getMessage());
        }
    }

    private void cancelReservation() {

        int selectedRow =
                view.getReservationTable().getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    view,
                    "Please select a reservation to cancel.",
                    "No Reservation Selected",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        selectedRow =
                view.getReservationTable().convertRowIndexToModel(selectedRow);

        int reservationId = Integer.parseInt(
                view.getReservationTable()
                        .getModel()
                        .getValueAt(selectedRow, 0)
                        .toString()
        );

        String status = view.getReservationTable()
                .getModel()
                .getValueAt(selectedRow, 4)
                .toString();

        if (!"ACTIVE".equalsIgnoreCase(status)) {

            JOptionPane.showMessageDialog(
                    view,
                    "Only active reservations can be cancelled.",
                    "Invalid Reservation",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(
                view,
                "Are you sure you want to cancel this reservation?",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            boolean cancelled =
                    reservationDAO.cancelReservation(reservationId);

            if (cancelled) {

                JOptionPane.showMessageDialog(
                        view,
                        "Reservation cancelled successfully.",
                        "Cancellation Successful",
                        JOptionPane.INFORMATION_MESSAGE
                );

            } else {

                JOptionPane.showMessageDialog(
                        view,
                        "This reservation is no longer active.",
                        "Cancellation Failed",
                        JOptionPane.WARNING_MESSAGE
                );
            }

            loadReservations();

        } catch (SQLException e) {

            showError("Unable to cancel reservation: " + e.getMessage());
        }
    }

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                view,
                message,
                "Reservation Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private static class MemberOption {

        private final int id;
        private final String name;

        public MemberOption(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() {
            return id;
        }

        @Override
        public String toString() {
            return name + " (ID: " + id + ")";
        }
    }
}
