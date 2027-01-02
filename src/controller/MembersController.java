package controller;

import dao.MemberDAO;
import dao.MembershipDAO;
import dao.BorrowingDAO;
import dao.FineDAO;
import model.Member;
import model.Membership;
import model.Borrowing;
import model.Fine;
import model.FinePayment;
import model.UserSession;
import view.MembersPanel;

import java.awt.Color;
import java.awt.Component;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JViewport;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class MembersController
{
    private final MembersPanel view;
    private final MemberDAO memberDAO;
    private final MembershipDAO membershipDAO;
    private final BorrowingDAO borrowingDAO;
    private final FineDAO fineDAO;

    public MembersController(MembersPanel view)
    {
        this.view = view;
        memberDAO = new MemberDAO();
        membershipDAO = new MembershipDAO();
        borrowingDAO = new BorrowingDAO();
        fineDAO = new FineDAO();

        registerListeners();
        styleTableForTranslucency();
        loadMembers();
    }

    public void refreshMembers()
    {
        loadMembers();
    }

    private void styleTableForTranslucency()
    {
        JTable table = view.getMembersTable();

        table.setBackground(new Color(0, 0, 0, 0));
        table.setSelectionBackground(new Color(71, 85, 105));
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(new Color(148, 163, 184, 100));
        table.setShowGrid(true);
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

                if (isSelected)
                {
                    setOpaque(true);
                    setBackground(new Color(71, 85, 105));
                    setForeground(Color.WHITE);
                }
                else
                {
                    setOpaque(false);
                    setForeground(new Color(248, 250, 252));
                }

                return this;
            }
        };

        table.setDefaultRenderer(Object.class, renderer);

        JTableHeader header = table.getTableHeader();

        if (header != null)
        {
            header.setOpaque(true);
            header.setBackground(new Color(30, 41, 59));
            header.setForeground(Color.WHITE);

            DefaultTableCellRenderer headerRenderer =
                    new DefaultTableCellRenderer();

            headerRenderer.setHorizontalAlignment(JLabel.CENTER);
            headerRenderer.setOpaque(true);
            headerRenderer.setBackground(new Color(30, 41, 59));
            headerRenderer.setForeground(Color.WHITE);

            header.setDefaultRenderer(headerRenderer);
        }

        if (table.getParent() instanceof JViewport)
        {
            JViewport viewport = (JViewport) table.getParent();
            viewport.setOpaque(false);
            viewport.setBackground(new Color(0, 0, 0, 0));

            if (viewport.getParent() instanceof JScrollPane)
            {
                JScrollPane scrollPane =
                        (JScrollPane) viewport.getParent();

                scrollPane.setOpaque(false);
                scrollPane.setBackground(new Color(0, 0, 0, 0));
                scrollPane.getViewport().setOpaque(false);
                scrollPane.getViewport().setBackground(
                        new Color(0, 0, 0, 0)
                );
            }
        }
    }

    private void registerListeners()
    {
        view.addMemberListener(e -> addMember());
        view.editMemberListener(e -> editMember());
        view.deleteMemberListener(e -> deleteMember());

        view.refreshMemberListener(e ->
        {
            SoundManager.playClick();
            refreshMembers();
        });

        view.addFilterChangeListener(e ->
        {
            SoundManager.playClick();
            loadMembers();
        });

        view.addSortChangeListener(e ->
        {
            SoundManager.playClick();
            loadMembers();
        });

        view.addSearchListener(e ->
        {
            SoundManager.playClick();
            searchMembers();
        });

        view.addSearchFieldClickListener(new MouseAdapter()
        {
            @Override
            public void mouseClicked(MouseEvent e)
            {
                SoundManager.playClick();
            }
        });

        view.addClearListener(e ->
        {
            SoundManager.playClick();
            view.clearFilters();
            loadMembers();
        });

        view.addSuspendReactivateListener(e -> suspendOrReactivateMember());

        view.addMemberTableListener(new MouseAdapter()
        {
            @Override
            public void mouseClicked(MouseEvent e)
            {
                if (e.getClickCount() == 2)
                {
                    int row = view.getMembersTable().rowAtPoint(e.getPoint());

                    if (row >= 0)
                    {
                        view.getMembersTable().setRowSelectionInterval(row, row);
                        showMemberProfile(row);
                    }
                }
            }
        });
    }

    private void suspendOrReactivateMember()
    {
        if (!UserSession.isAdmin())
        {
            SoundManager.playWarning();

            JOptionPane.showMessageDialog(
                    view,
                    "Access denied. Administrator access required.",
                    "Permission Denied",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        JTable table = view.getMembersTable();
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1)
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "Please select a member first.",
                    "No Member Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int row = table.convertRowIndexToModel(selectedRow);

        int memberId = Integer.parseInt(
                table.getModel().getValueAt(row, 0).toString()
        );

        String memberName = table.getModel().getValueAt(row, 2).toString();
        String currentStatus = table.getModel().getValueAt(row, 7).toString();

        if ("ACTIVE".equalsIgnoreCase(currentStatus))
        {
            suspendMember(memberId, memberName);
        }
        else if ("INACTIVE".equalsIgnoreCase(currentStatus))
        {
            reactivateMember(memberId, memberName);
        }
        else
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "The selected member has an invalid account status.",
                    "Invalid Status",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void suspendMember(int memberId, String memberName)
    {
        JTextField reasonField = new JTextField();

        reasonField.addMouseListener(new MouseAdapter()
        {
            @Override
            public void mouseClicked(MouseEvent e)
            {
                SoundManager.playClick();
            }
        });

        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        panel.add(new JLabel("Suspend member: " + memberName));
        panel.add(new JLabel("Reason for suspension:"));
        panel.add(reasonField);

        int result = JOptionPane.showConfirmDialog(
                view,
                panel,
                "Suspend Member",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION)
        {
            return;
        }

        String reason = reasonField.getText().trim();

        if (reason.isEmpty())
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "Please enter a reason for suspension.",
                    "Reason Required",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (reason.length() > 255)
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "The reason cannot exceed 255 characters.",
                    "Invalid Reason",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        SoundManager.playWarning();

        int confirmation = JOptionPane.showConfirmDialog(
                view,
                "Are you sure you want to suspend " + memberName + "?",
                "Confirm Suspension",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirmation != JOptionPane.YES_OPTION)
        {
            return;
        }

        changeMemberStatus(
                memberId,
                "INACTIVE",
                reason,
                "Member suspended successfully."
        );
    }

    private void reactivateMember(int memberId, String memberName)
    {
        SoundManager.playWarning();

        int confirmation = JOptionPane.showConfirmDialog(
                view,
                "Are you sure you want to reactivate " + memberName + "?",
                "Confirm Reactivation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirmation != JOptionPane.YES_OPTION)
        {
            return;
        }

        changeMemberStatus(
                memberId,
                "ACTIVE",
                "",
                "Member reactivated successfully."
        );
    }

    private void changeMemberStatus(
            int memberId,
            String status,
            String reason,
            String successMessage)
    {
        try
        {
            boolean success = memberDAO.changeMemberStatus(
                    memberId,
                    status,
                    reason
            );

            if (!success)
            {
                SoundManager.playError();

                JOptionPane.showMessageDialog(
                        view,
                        "The member's status could not be changed. "
                        + "The member may already have this status.",
                        "Status Update Failed",
                        JOptionPane.WARNING_MESSAGE
                );

                loadMembers();
                return;
            }

            SoundManager.playSuccess();
            loadMembers();

            JOptionPane.showMessageDialog(
                    view,
                    successMessage,
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
        catch (RuntimeException e)
        {
            reportDatabaseFailure(e);
        }
    }

    private void searchMembers()
    {
        loadMembers(true);
    }

    private void showMemberProfile(int selectedRow)
    {
        JTable table = view.getMembersTable();
        int row = table.convertRowIndexToModel(selectedRow);

        int memberId = Integer.parseInt(
                table.getModel().getValueAt(row, 0).toString()
        );

        showMemberProfileById(memberId);
    }

    public void showMemberProfileById(int memberId)
    {
        if (!UserSession.isLoggedIn())
        {
            SoundManager.playWarning();

            JOptionPane.showMessageDialog(
                    view,
                    "Please log in to access member profiles.",
                    "Access Denied",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try
        {
            Member member = null;

            for (Member m : memberDAO.getAllMembers())
            {
                if (m.getId() == memberId)
                {
                    member = m;
                    break;
                }
            }

            if (member == null)
            {
                SoundManager.playError();

                JOptionPane.showMessageDialog(
                        view,
                        "Member profile could not be retrieved.",
                        "Profile Error",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            List<Membership> memberships =
                    membershipDAO.getAllMemberships();

            Membership selectedMembership = null;

            for (Membership membership : memberships)
            {
                if (membership.getTypeName().equalsIgnoreCase(
                        member.getMembershipType()))
                {
                    selectedMembership = membership;
                    break;
                }
            }

            if (selectedMembership == null)
            {
                SoundManager.playError();

                JOptionPane.showMessageDialog(
                        view,
                        "Membership information could not be retrieved.",
                        "Profile Error",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            List<Borrowing> activeBorrowings =
                    borrowingDAO.getActiveBorrowingsForMember(memberId);

            int borrowLimit = selectedMembership.getBorrowLimit();
            int activeLoanCount = activeBorrowings.size();
            int remainingLoans = Math.max(0, borrowLimit - activeLoanCount);

            JPanel profilePanel = new JPanel(new GridLayout(0, 1, 5, 6));

            profilePanel.add(new JLabel("PERSONAL DETAILS"));
            profilePanel.add(new JLabel("Member ID: " + member.getMemberId()));
            profilePanel.add(new JLabel("Full Name: " + member.getName()));
            profilePanel.add(new JLabel("Email: " + member.getEmail()));
            profilePanel.add(new JLabel("Phone: " + member.getPhone()));
            profilePanel.add(new JLabel("Address: " + member.getAddress()));
            profilePanel.add(new JLabel(
                    "Membership Type: " + member.getMembershipType()
            ));
            profilePanel.add(new JLabel(
                    "Account Status: " + member.getStatus()
            ));

            profilePanel.add(new JLabel(" "));
            profilePanel.add(new JLabel("BORROWING INFORMATION"));
            profilePanel.add(new JLabel(
                    "Borrowing Limit: " + borrowLimit + " books"
            ));
            profilePanel.add(new JLabel(
                    "Currently Borrowed: " + activeLoanCount + " books"
            ));
            profilePanel.add(new JLabel(
                    "Remaining Loans: " + remainingLoans + " books"
            ));

            profilePanel.add(new JLabel(" "));
            profilePanel.add(new JLabel("CURRENT LOANS"));

            if (activeBorrowings.isEmpty())
            {
                profilePanel.add(new JLabel("No books currently borrowed."));
            }
            else
            {
                for (Borrowing borrowing : activeBorrowings)
                {
                    boolean overdue =
                            borrowing.getDueDate().isBefore(LocalDate.now());

                    profilePanel.add(new JLabel(
                            "Book: " + borrowing.getBookTitle()
                    ));
                    profilePanel.add(new JLabel(
                            "Borrowed Date: " + borrowing.getBorrowDate()
                    ));
                    profilePanel.add(new JLabel(
                            "Due Date: " + borrowing.getDueDate()
                    ));
                    profilePanel.add(new JLabel(
                            "Status: " + (overdue ? "OVERDUE" : "BORROWED")
                    ));
                    profilePanel.add(new JLabel(" "));
                }
            }

            appendFineHistory(profilePanel, memberId);

            JScrollPane scrollPane = new JScrollPane(profilePanel);
            scrollPane.setPreferredSize(new java.awt.Dimension(430, 500));

            JOptionPane.showMessageDialog(
                    view,
                    scrollPane,
                    "Member Profile",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
        catch (RuntimeException e)
        {
            reportDatabaseFailure(e);
        }
    }

    private void appendFineHistory(JPanel profilePanel, int memberId)
    {
        profilePanel.add(new JLabel("OUTSTANDING FINES"));

        List<Fine> memberFines = fineDAO.getFinesByMemberId(memberId);

        BigDecimal outstandingTotal =
                fineDAO.getOutstandingAmount(memberId);

        profilePanel.add(new JLabel(
                "Total Outstanding: NPR " + outstandingTotal.toPlainString()
        ));

        if (memberFines.isEmpty())
        {
            profilePanel.add(new JLabel("No fine records found."));
        }
        else
        {
            for (Fine fine : memberFines)
            {
                profilePanel.add(new JLabel(
                        "Fine ID: " + fine.getId()
                ));
                profilePanel.add(new JLabel(
                        "Reason: " + fine.getReason()
                ));
                profilePanel.add(new JLabel(
                        "Total: NPR " + fine.getTotalAmount().toPlainString()
                ));
                profilePanel.add(new JLabel(
                        "Paid: NPR " + fine.getPaidAmount().toPlainString()
                ));
                profilePanel.add(new JLabel(
                        "Outstanding: NPR "
                        + fine.getOutstandingAmount().toPlainString()
                ));
                profilePanel.add(new JLabel(
                        "Status: " + fine.getStatus()
                ));
                profilePanel.add(new JLabel(" "));
            }
        }

        profilePanel.add(new JLabel("PAYMENT HISTORY"));

        List<FinePayment> paymentHistory =
                fineDAO.getPaymentsByMemberId(memberId);

        if (paymentHistory.isEmpty())
        {
            profilePanel.add(new JLabel("No payments recorded."));
        }
        else
        {
            for (FinePayment payment : paymentHistory)
            {
                profilePanel.add(new JLabel(
                        "Fine ID: " + payment.getFineId()
                ));
                profilePanel.add(new JLabel(
                        "Amount: NPR " + payment.getAmount().toPlainString()
                ));
                profilePanel.add(new JLabel(
                        "Payment Method: " + payment.getPaymentMethod()
                ));
                profilePanel.add(new JLabel(
                        "Payment Date: " + payment.getPaymentDate()
                ));
                profilePanel.add(new JLabel(
                        "Recorded By: " + payment.getRecordedByUsername()
                ));

                if (payment.getReference() != null
                        && !payment.getReference().trim().isEmpty())
                {
                    profilePanel.add(new JLabel(
                            "Reference: " + payment.getReference()
                    ));
                }

                profilePanel.add(new JLabel(" "));
            }
        }
    }

    private void loadMembers()
    {
        loadMembers(false);
    }

    private void loadMembers(boolean showNoResults)
    {
        try
        {
            String keyword = view.getSearchText();
            String filterType = view.getSelectedFilter();
            String sortBy = view.getSelectedSort();

            List<Member> members = memberDAO.find(
                    keyword,
                    filterType,
                    sortBy
            );

            DefaultTableModel model =
                    (DefaultTableModel) view.getMembersTable().getModel();
            model.setRowCount(0);

            for (Member member : members)
            {
                model.addRow(new Object[]{
                    member.getId(),
                    member.getMemberId(),
                    member.getName(),
                    member.getEmail(),
                    member.getPhone(),
                    member.getAddress(),
                    member.getMembershipType(),
                    member.getStatus()
                });
            }

            if (showNoResults && !keyword.isEmpty() && members.isEmpty())
            {
                JOptionPane.showMessageDialog(
                        view,
                        "No results found. Please try another search.",
                        "Search Results",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        }
        catch (RuntimeException e)
        {
            reportDatabaseFailure(e);
        }
    }

    private void addMember()
    {
        if (!UserSession.isAdmin())
        {
            warnAdminOnly();
            return;
        }

        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField addressField = new JTextField();

        addTextFieldClickSounds(nameField, emailField, phoneField, addressField);

        JComboBox<Membership> membershipBox = buildMembershipComboBox();

        membershipBox.addActionListener(e -> SoundManager.playClick());

        if (membershipBox.getItemCount() == 0)
        {
            SoundManager.playWarning();

            JOptionPane.showMessageDialog(
                    view,
                    "Please create a membership type before registering members.",
                    "No Membership Types",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        JPanel panel = buildMemberForm(
                nameField,
                emailField,
                phoneField,
                addressField,
                membershipBox
        );

        int result = JOptionPane.showConfirmDialog(
                view,
                panel,
                "Register Member",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION)
        {
            return;
        }

        Membership membership =
                (Membership) membershipBox.getSelectedItem();

        if (membership == null)
        {
            SoundManager.playError();
            return;
        }

        if (!isValidPhoneNumber(phoneField.getText()))
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "Phone number must be exactly 10 digits and start with 98 or 97.",
                    "Invalid Phone Number",
                    JOptionPane.WARNING_MESSAGE
            );
            phoneField.requestFocusInWindow();
            return;
        }

        SoundManager.playWarning();

        int confirmation = JOptionPane.showConfirmDialog(
                view,
                "Are you sure you want to register this member?",
                "Confirm Registration",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirmation != JOptionPane.YES_OPTION)
        {
            return;
        }

        try
        {
            boolean success = memberDAO.addMember(
                    nameField.getText(),
                    emailField.getText(),
                    phoneField.getText(),
                    addressField.getText(),
                    membership.getId()
            );

            if (!success)
            {
                SoundManager.playError();

                JOptionPane.showMessageDialog(
                        view,
                        "Invalid information or email address already registered.",
                        "Registration Failed",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            SoundManager.playSuccess();
            loadMembers();

            JOptionPane.showMessageDialog(
                    view,
                    "Member registered successfully."
            );
        }
        catch (RuntimeException e)
        {
            reportDatabaseFailure(e);
        }
    }

    private void editMember()
    {
        if (!UserSession.isAdmin())
        {
            warnAdminOnly();
            return;
        }

        JTable table = view.getMembersTable();
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1)
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "Please select a member to edit."
            );
            return;
        }

        int row = table.convertRowIndexToModel(selectedRow);

        int memberId = Integer.parseInt(
                table.getModel().getValueAt(row, 0).toString()
        );

        JTextField nameField = new JTextField(
                table.getModel().getValueAt(row, 2).toString()
        );

        JTextField emailField = new JTextField(
                table.getModel().getValueAt(row, 3).toString()
        );

        JTextField phoneField = new JTextField(
                table.getModel().getValueAt(row, 4).toString()
        );

        JTextField addressField = new JTextField(
                table.getModel().getValueAt(row, 5).toString()
        );

        addTextFieldClickSounds(nameField, emailField, phoneField, addressField);

        JComboBox<Membership> membershipBox = buildMembershipComboBox();

        membershipBox.addActionListener(e -> SoundManager.playClick());

        if (membershipBox.getItemCount() == 0)
        {
            SoundManager.playWarning();

            JOptionPane.showMessageDialog(
                    view,
                    "No membership types are available."
            );
            return;
        }

        selectMembership(
                membershipBox,
                table.getModel().getValueAt(row, 6).toString()
        );

        JPanel panel = buildMemberForm(
                nameField,
                emailField,
                phoneField,
                addressField,
                membershipBox
        );

        int result = JOptionPane.showConfirmDialog(
                view,
                panel,
                "Edit Member",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION)
        {
            return;
        }

        Membership membership =
                (Membership) membershipBox.getSelectedItem();

        if (membership == null)
        {
            SoundManager.playError();
            return;
        }

        if (!isValidPhoneNumber(phoneField.getText()))
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "Phone number must be exactly 10 digits and start with 98 or 97.",
                    "Invalid Phone Number",
                    JOptionPane.WARNING_MESSAGE
            );
            phoneField.requestFocusInWindow();
            return;
        }

        SoundManager.playWarning();

        int confirmation = JOptionPane.showConfirmDialog(
                view,
                "Are you sure you want to save these changes?",
                "Confirm Update",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirmation != JOptionPane.YES_OPTION)
        {
            return;
        }

        try
        {
            boolean success = memberDAO.updateMember(
                    memberId,
                    nameField.getText(),
                    emailField.getText(),
                    phoneField.getText(),
                    addressField.getText(),
                    membership.getId()
            );

            if (!success)
            {
                SoundManager.playError();

                JOptionPane.showMessageDialog(
                        view,
                        "Invalid information or email address already registered.",
                        "Update Failed",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            SoundManager.playSuccess();
            loadMembers();

            JOptionPane.showMessageDialog(
                    view,
                    "Member updated successfully."
            );
        }
        catch (RuntimeException e)
        {
            reportDatabaseFailure(e);
        }
    }

    private void deleteMember()
    {
        if (!UserSession.isAdmin())
        {
            SoundManager.playWarning();

            JOptionPane.showMessageDialog(
                    view,
                    "Access denied. Only administrators can delete members.",
                    "Permission Denied",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        JTable table = view.getMembersTable();
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1)
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "Please select a member to delete.",
                    "No Member Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int row = table.convertRowIndexToModel(selectedRow);

        int id = Integer.parseInt(
                table.getModel().getValueAt(row, 0).toString()
        );

        String name = table.getModel().getValueAt(row, 2).toString();
        String email = table.getModel().getValueAt(row, 3).toString();

        SoundManager.playWarning();

        int confirmation = JOptionPane.showConfirmDialog(
                view,
                "Permanently delete member '" + name + "'?\n\n"
                + "Email: " + email + "\n\n"
                + "This will permanently remove the member's profile "
                + "and all associated records, including borrowing "
                + "history, fines, payments, reservations and reports.\n\n"
                + "This action cannot be undone.",
                "Confirm Permanent Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirmation != JOptionPane.YES_OPTION)
        {
            return;
        }

        try
        {
            boolean deleted = memberDAO.deleteMember(id);

            if (!deleted)
            {
                SoundManager.playError();

                if (memberDAO.hasActiveLoans(id))
                {
                    SoundManager.playWarning();

                    JOptionPane.showMessageDialog(
                            view,
                            "This member cannot be deleted because they "
                            + "still have active loans. Process all "
                            + "outstanding returns first.",
                            "Active Loans Found",
                            JOptionPane.WARNING_MESSAGE
                    );
                }
                else
                {
                    JOptionPane.showMessageDialog(
                            view,
                            "The member could not be deleted. "
                            + "Check whether outstanding fines remain.",
                            "Delete Failed",
                            JOptionPane.WARNING_MESSAGE
                    );
                }

                loadMembers();
                return;
            }

            SoundManager.playSuccess();
            loadMembers();

            JOptionPane.showMessageDialog(
                    view,
                    "Member '" + name + "' and all associated records "
                    + "have been permanently deleted.",
                    "Member Deleted",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
        catch (RuntimeException e)
        {
            reportDatabaseFailure(e);
        }
    }

    private void addTextFieldClickSounds(JTextField... fields)
    {
        for (JTextField field : fields)
        {
            field.addMouseListener(new MouseAdapter()
            {
                @Override
                public void mouseClicked(MouseEvent e)
                {
                    SoundManager.playClick();
                }
            });
        }
    }

    private JComboBox<Membership> buildMembershipComboBox()
    {
        JComboBox<Membership> comboBox = new JComboBox<>();

        List<Membership> memberships =
                membershipDAO.getAllMemberships();

        for (Membership membership : memberships)
        {
            comboBox.addItem(membership);
        }

        comboBox.setRenderer((list, value, index, isSelected, cellHasFocus) ->
        {
            JLabel label = new JLabel(
                    value == null ? "" : value.getTypeName()
            );

            if (isSelected)
            {
                label.setOpaque(true);
                label.setBackground(list.getSelectionBackground());
                label.setForeground(list.getSelectionForeground());
            }

            return label;
        });

        return comboBox;
    }

    private void selectMembership(
            JComboBox<Membership> comboBox,
            String membershipName)
    {
        for (int i = 0; i < comboBox.getItemCount(); i++)
        {
            Membership membership = comboBox.getItemAt(i);

            if (membership.getTypeName().equalsIgnoreCase(membershipName))
            {
                comboBox.setSelectedIndex(i);
                return;
            }
        }
    }

    private JPanel buildMemberForm(
            JTextField nameField,
            JTextField emailField,
            JTextField phoneField,
            JTextField addressField,
            JComboBox<Membership> membershipBox)
    {
        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));

        panel.add(new JLabel("Full Name:"));
        panel.add(nameField);

        panel.add(new JLabel("Email:"));
        panel.add(emailField);

        panel.add(new JLabel("Phone:"));
        panel.add(phoneField);

        panel.add(new JLabel("Address:"));
        panel.add(addressField);

        panel.add(new JLabel("Membership Type:"));
        panel.add(membershipBox);

        return panel;
    }

    private boolean isValidPhoneNumber(String phone)
    {
        return phone != null && phone.matches("^(98|97)\\d{8}$");
    }

    private void warnAdminOnly()
    {
        SoundManager.playWarning();

        JOptionPane.showMessageDialog(
                view,
                "Only administrators can manage members.",
                "Access Denied",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private void reportDatabaseFailure(RuntimeException e)
    {
        SoundManager.playError();

        JOptionPane.showMessageDialog(
                view,
                "Database operation failed.\n" + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
