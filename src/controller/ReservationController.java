package controller;

import dao.MemberDAO;
import dao.ReservationDAO;
import dao.ReservationDAO.ReservableBook;
import model.Member;
import model.Reservation;
import view.ReservationsPanel;

import java.awt.Color;
import java.awt.Component;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.List;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class ReservationController
{
    private final ReservationsPanel view;
    private final ReservationDAO reservationDAO;
    private final MemberDAO memberDAO;

    public ReservationController(ReservationsPanel view)
    {
        this.view = view;
        this.reservationDAO = new ReservationDAO();
        this.memberDAO = new MemberDAO();

        styleTableForTranslucency();
        registerListeners();
        loadReservations();
    }

    public void refreshReservations()
    {
        loadReservations();
    }

    private void styleTableForTranslucency()
    {
        JTable table = view.getReservationTable();

        table.setOpaque(false);
        table.setBackground(new Color(0, 0, 0, 0));
        table.setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(71, 85, 105));
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(new Color(148, 163, 184, 100));
        table.setFillsViewportHeight(true);

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer()
        {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column)
            {
                super.getTableCellRendererComponent(
                        table,
                        value,
                        isSelected,
                        hasFocus,
                        row,
                        column
                );

                setOpaque(isSelected);

                if (isSelected)
                {
                    setBackground(new Color(71, 85, 105));
                    setForeground(Color.WHITE);
                }
                else
                {
                    setBackground(new Color(0, 0, 0, 0));
                    setForeground(Color.WHITE);
                }

                return this;
            }
        };

        table.setDefaultRenderer(Object.class, renderer);

        JTableHeader header = table.getTableHeader();

        header.setOpaque(true);
        header.setBackground(new Color(30, 41, 59));
        header.setForeground(Color.WHITE);

        header.setDefaultRenderer(new DefaultTableCellRenderer()
        {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column)
            {
                super.getTableCellRendererComponent(
                        table,
                        value,
                        isSelected,
                        hasFocus,
                        row,
                        column
                );

                setOpaque(true);
                setBackground(new Color(30, 41, 59));
                setForeground(Color.WHITE);
                setHorizontalAlignment(CENTER);

                return this;
            }
        });

        if (table.getParent() instanceof JViewport)
        {
            JViewport viewport = (JViewport) table.getParent();
            viewport.setOpaque(false);

            if (viewport.getParent() instanceof JScrollPane)
            {
                JScrollPane scrollPane =
                        (JScrollPane) viewport.getParent();

                scrollPane.setOpaque(false);
                scrollPane.getViewport().setOpaque(false);
            }
        }
    }

    private void registerListeners()
    {
        view.getReserveButton().addActionListener(e -> reserveBook());
        view.getCancelButton().addActionListener(e -> cancelReservation());

        view.getRefreshButton().addActionListener(e ->
        {
            SoundManager.playClick();
            refreshReservations();
        });

        view.getReservationTable().addMouseListener(new MouseAdapter()
        {
            @Override
            public void mouseClicked(MouseEvent e)
            {
                if (e.getClickCount() == 2)
                {
                    JTable table = view.getReservationTable();
                    int row = table.rowAtPoint(e.getPoint());

                    if (row >= 0)
                    {
                        table.setRowSelectionInterval(row, row);
                        showReservationDetails(row);
                    }
                }
            }
        });
    }

    private void showReservationDetails(int selectedRow)
    {
        JTable table = view.getReservationTable();
        int modelRow = table.convertRowIndexToModel(selectedRow);

        String id = table.getModel().getValueAt(modelRow, 0).toString();
        String member = table.getModel().getValueAt(modelRow, 1).toString();
        String book = table.getModel().getValueAt(modelRow, 2).toString();
        String reservedOn = table.getModel().getValueAt(modelRow, 3).toString();
        String status = table.getModel().getValueAt(modelRow, 4).toString();

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));

        addDetail(panel, "Reservation ID:", id);
        addDetail(panel, "Member:", member);
        addDetail(panel, "Book:", book);
        addDetail(panel, "Reserved On:", reservedOn);
        addDetail(panel, "Status:", status);

        JOptionPane.showMessageDialog(
                view,
                panel,
                "Reservation Details",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void addDetail(JPanel panel, String label, String value)
    {
        panel.add(new JLabel(label));
        panel.add(new JLabel(value == null || value.trim().isEmpty()
                ? "Not assigned" : value));
    }

    private void loadReservations()
    {
        try
        {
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
                            }, 0)
                    {
                        @Override
                        public boolean isCellEditable(int row, int column)
                        {
                            return false;
                        }
                    };

            SimpleDateFormat dateFormat =
                    new SimpleDateFormat("yyyy-MM-dd HH:mm");

            for (Reservation reservation : reservations)
            {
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
        }
        catch (SQLException e)
        {
            SoundManager.playError();
            showError("Unable to load reservations: " + e.getMessage());
        }
    }

    private void reserveBook()
    {
        try
        {
            List<Member> members = memberDAO.getAllMembers();

            DefaultComboBoxModel<MemberOption> memberModel =
                    new DefaultComboBoxModel<>();

            for (Member member : members)
            {
                if (member.getStatus() != null
                        && member.getStatus().equalsIgnoreCase("ACTIVE"))
                {
                    memberModel.addElement(
                            new MemberOption(
                                    member.getId(),
                                    member.getName()
                            )
                    );
                }
            }

            if (memberModel.getSize() == 0)
            {
                SoundManager.playWarning();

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

            if (books.isEmpty())
            {
                SoundManager.playWarning();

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

            memberCombo.addActionListener(e -> SoundManager.playClick());
            bookCombo.addActionListener(e -> SoundManager.playClick());

            JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));

            panel.add(new JLabel("Select Member:"));
            panel.add(memberCombo);
            panel.add(new JLabel("Select Unavailable Book:"));
            panel.add(bookCombo);

            SoundManager.playWarning();

            int result = JOptionPane.showConfirmDialog(
                    view,
                    panel,
                    "Create Reservation",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (result != JOptionPane.OK_OPTION)
            {
                return;
            }

            MemberOption selectedMember =
                    (MemberOption) memberCombo.getSelectedItem();

            ReservableBook selectedBook =
                    (ReservableBook) bookCombo.getSelectedItem();

            if (selectedMember == null || selectedBook == null)
            {
                SoundManager.playError();
                showError("Please select a member and a book.");
                return;
            }

            boolean created = reservationDAO.createReservation(
                    selectedMember.getId(),
                    selectedBook.getId()
            );

            if (created)
            {
                SoundManager.playSuccess();

                JOptionPane.showMessageDialog(
                        view,
                        "Reservation created successfully.",
                        "Reservation Successful",
                        JOptionPane.INFORMATION_MESSAGE
                );

                refreshReservations();
            }
            else
            {
                SoundManager.playError();
                showError("Unable to create reservation.");
            }
        }
        catch (Exception e)
        {
            SoundManager.playError();
            showError(e.getMessage() == null
                    ? "Unable to create reservation."
                    : e.getMessage());
        }
    }

    private void cancelReservation()
    {
        int selectedRow =
                view.getReservationTable().getSelectedRow();

        if (selectedRow == -1)
        {
            SoundManager.playError();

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

        if (!"ACTIVE".equalsIgnoreCase(status))
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "Only active reservations can be cancelled.",
                    "Invalid Reservation",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        SoundManager.playWarning();

        int confirmation = JOptionPane.showConfirmDialog(
                view,
                "Are you sure you want to cancel this reservation?",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirmation != JOptionPane.YES_OPTION)
        {
            return;
        }

        try
        {
            boolean cancelled =
                    reservationDAO.cancelReservation(reservationId);

            if (cancelled)
            {
                SoundManager.playSuccess();

                JOptionPane.showMessageDialog(
                        view,
                        "Reservation cancelled successfully.",
                        "Cancellation Successful",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
            else
            {
                SoundManager.playError();

                JOptionPane.showMessageDialog(
                        view,
                        "This reservation is no longer active.",
                        "Cancellation Failed",
                        JOptionPane.WARNING_MESSAGE
                );
            }

            refreshReservations();
        }
        catch (SQLException e)
        {
            SoundManager.playError();
            showError("Unable to cancel reservation: " + e.getMessage());
        }
    }

    private void showError(String message)
    {
        JOptionPane.showMessageDialog(
                view,
                message,
                "Reservation Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private static class MemberOption
    {
        private final int id;
        private final String name;

        public MemberOption(int id, String name)
        {
            this.id = id;
            this.name = name;
        }

        public int getId()
        {
            return id;
        }

        @Override
        public String toString()
        {
            return name + " (ID: " + id + ")";
        }
    }
}
