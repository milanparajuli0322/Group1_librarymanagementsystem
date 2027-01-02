package controller;

import dao.CategoryDAO;
import model.Category;
import model.UserSession;
import view.CategoryPanel;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JViewport;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.table.JTableHeader;

public class CategoryController
{
    private final CategoryPanel view;
    private final CategoryDAO categoryDAO;

    public CategoryController(CategoryPanel view)
    {
        this.view = view;
        categoryDAO = new CategoryDAO();

        registerListeners();
        loadCategories();
    }

    private void styleTableForTranslucency()
    {
        JTable table = view.getCategoriesTable();

        table.setBackground(new Color(0, 0, 0, 0));
        table.setForeground(new Color(248, 250, 252));
        table.setSelectionBackground(new Color(71, 85, 105));
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(new Color(148, 163, 184, 100));
        table.setShowGrid(true);
        table.setFillsViewportHeight(true);

        table.setRowHeight(23);
        table.setFont(new Font("Liberation Sans", Font.PLAIN, 11));
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setCellSelectionEnabled(false);
        table.setRowSelectionAllowed(true);
        table.setColumnSelectionAllowed(false);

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

                setBorder(BorderFactory.createEmptyBorder(1, 6, 1, 6));

                if (isSelected)
                {
                    setOpaque(true);
                    setBackground(new Color(71, 85, 105));
                    setForeground(Color.WHITE);
                }
                else
                {
                    setOpaque(false);
                    setBackground(new Color(0, 0, 0, 0));
                    setForeground(new Color(248, 250, 252));
                }

                return this;
            }
        };

        table.setDefaultRenderer(Object.class, renderer);
        table.setDefaultRenderer(String.class, renderer);

        for (int i = 0; i < table.getColumnCount(); i++)
        {
            TableColumn column = table.getColumnModel().getColumn(i);
            column.setCellRenderer(renderer);
        }

        JTableHeader header = table.getTableHeader();

        if (header != null)
        {
            header.setOpaque(true);
            header.setBackground(new Color(30, 41, 59));
            header.setForeground(Color.WHITE);
            header.setFont(new Font("Liberation Sans", Font.BOLD, 11));
            header.setPreferredSize(
                    new Dimension(header.getPreferredSize().width, 26)
            );

            DefaultTableCellRenderer headerRenderer =
                    new DefaultTableCellRenderer();

            headerRenderer.setHorizontalAlignment(JLabel.CENTER);
            headerRenderer.setOpaque(true);
            headerRenderer.setBackground(new Color(30, 41, 59));
            headerRenderer.setForeground(Color.WHITE);
            headerRenderer.setFont(new Font("Liberation Sans", Font.BOLD, 11));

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
        view.addAddListener(e -> addCategory());
        view.addEditListener(e -> editCategory());
        view.addDeleteListener(e -> deleteCategory());

        view.addRefreshListener(e ->
        {
            SoundManager.playClick();
            loadCategories();
        });

        view.getCategoriesTable().addMouseListener(new MouseAdapter()
        {
            @Override
            public void mouseClicked(MouseEvent e)
            {
                if (e.getClickCount() == 2
                        && SwingUtilities.isLeftMouseButton(e))
                {
                    JTable table = view.getCategoriesTable();
                    int row = table.rowAtPoint(e.getPoint());

                    if (row != -1)
                    {
                        table.setRowSelectionInterval(row, row);
                        showCategoryDetails(row);
                    }
                }
            }
        });
    }

    private void loadCategories()
    {
        try
        {
            List<Category> categories = categoryDAO.getAllCategories();

            DefaultTableModel model =
                    (DefaultTableModel) view.getCategoriesTable().getModel();
            model.setRowCount(0);

            for (Category category : categories)
            {
                model.addRow(new Object[]{
                    category.getName(),
                    category.getDescription()
                });
            }

            styleTableForTranslucency();
        }
        catch (RuntimeException e)
        {
            reportDatabaseFailure("Failed to load categories.", e);
        }
    }

    private void showCategoryDetails(int selectedRow)
    {
        JTable table = view.getCategoriesTable();
        int modelRow = table.convertRowIndexToModel(selectedRow);

        Object nameValue = table.getModel().getValueAt(modelRow, 0);
        Object descriptionValue = table.getModel().getValueAt(modelRow, 1);

        String name = nameValue == null ? "" : nameValue.toString();
        String description = descriptionValue == null
                ? ""
                : descriptionValue.toString();

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 6));

        panel.add(new JLabel("Category:"));
        panel.add(new JLabel(name));

        panel.add(new JLabel("Description:"));

        JTextArea descriptionArea = new JTextArea(description, 2, 18);
        descriptionArea.setEditable(false);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setOpaque(false);
        descriptionArea.setBorder(BorderFactory.createEmptyBorder());

        panel.add(descriptionArea);

        JOptionPane.showMessageDialog(
                view,
                panel,
                "Category Details",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void addCategory()
    {
        if (!UserSession.isAdmin())
        {
            warnAdminRequired();
            return;
        }

        JTextField nameField = new JTextField();
        JTextField descField = new JTextField();

        JPanel panel = buildForm(nameField, descField);

        int result = JOptionPane.showConfirmDialog(
                view,
                panel,
                "Add Category",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION)
        {
            return;
        }

        String name = nameField.getText().trim();
        String description = descField.getText().trim();

        if (name.isEmpty())
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "Category name is required.",
                    "Invalid Input",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (description.isEmpty())
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "Description is required.",
                    "Invalid Input",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try
        {
            if (!categoryDAO.addCategory(name, description))
            {
                SoundManager.playError();

                JOptionPane.showMessageDialog(
                        view,
                        "Category already exists or the entered values are invalid.",
                        "Add Failed",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            SoundManager.playSuccess();
            loadCategories();

            JOptionPane.showMessageDialog(
                    view,
                    "Category added successfully."
            );
        }
        catch (RuntimeException e)
        {
            SoundManager.playError();
            reportDatabaseFailure("Failed to add category.", e);
        }
    }

    private void editCategory()
    {
        if (!UserSession.isAdmin())
        {
            warnAdminRequired();
            return;
        }

        JTable table = view.getCategoriesTable();
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1)
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "Please select a category to edit."
            );
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);

        Object oldNameValue = table.getModel().getValueAt(modelRow, 0);
        Object oldDescValue = table.getModel().getValueAt(modelRow, 1);

        String oldName = oldNameValue == null ? "" : oldNameValue.toString();
        String oldDesc = oldDescValue == null ? "" : oldDescValue.toString();

        JTextField nameField = new JTextField(oldName);
        JTextField descField = new JTextField(oldDesc);

        JPanel panel = buildForm(nameField, descField);

        int result = JOptionPane.showConfirmDialog(
                view,
                panel,
                "Edit Category",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION)
        {
            return;
        }

        String newName = nameField.getText().trim();
        String newDesc = descField.getText().trim();

        if (newName.isEmpty())
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "Category name is required.",
                    "Invalid Input",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (newDesc.isEmpty())
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "Description is required.",
                    "Invalid Input",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try
        {
            int categoryId = resolveCategoryId(oldName);

            if (categoryId <= 0)
            {
                SoundManager.playError();

                JOptionPane.showMessageDialog(
                        view,
                        "Category could not be found."
                );
                return;
            }

            if (!categoryDAO.updateCategory(categoryId, newName, newDesc))
            {
                SoundManager.playError();

                JOptionPane.showMessageDialog(
                        view,
                        "Category already exists or the entered values are invalid.",
                        "Update Failed",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            SoundManager.playSuccess();
            loadCategories();

            JOptionPane.showMessageDialog(
                    view,
                    "Category updated successfully."
            );
        }
        catch (RuntimeException e)
        {
            SoundManager.playError();
            reportDatabaseFailure("Failed to update category.", e);
        }
    }

    private void deleteCategory()
    {
        if (!UserSession.isAdmin())
        {
            warnAdminRequired();
            return;
        }

        JTable table = view.getCategoriesTable();
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1)
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "Please select a category to delete."
            );
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);

        Object nameValue = table.getModel().getValueAt(modelRow, 0);
        String name = nameValue == null ? "" : nameValue.toString();

        SoundManager.playWarning();

        int confirmation = JOptionPane.showConfirmDialog(
                view,
                "Are you sure you want to delete the category '" + name + "'?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirmation != JOptionPane.YES_OPTION)
        {
            return;
        }

        try
        {
            int categoryId = resolveCategoryId(name);

            if (categoryId <= 0)
            {
                SoundManager.playError();

                JOptionPane.showMessageDialog(
                        view,
                        "Category could not be found.",
                        "Delete Failed",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            if (categoryDAO.isCategoryUsedByBooks(categoryId))
            {
                SoundManager.playWarning();

                JOptionPane.showMessageDialog(
                        view,
                        "This category is being used by one or more books and cannot be deleted.",
                        "Category In Use",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            if (!categoryDAO.deleteCategory(categoryId))
            {
                SoundManager.playError();

                JOptionPane.showMessageDialog(
                        view,
                        "Failed to delete category. Please try again.",
                        "Delete Failed",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            SoundManager.playSuccess();
            loadCategories();

            JOptionPane.showMessageDialog(
                    view,
                    "Category deleted successfully."
            );
        }
        catch (RuntimeException e)
        {
            SoundManager.playError();
            reportDatabaseFailure("Failed to delete category.", e);
        }
    }

    private JPanel buildForm(JTextField nameField, JTextField descField)
    {
        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));

        panel.add(new JLabel("Category Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Description:"));
        panel.add(descField);

        return panel;
    }

    private int resolveCategoryId(String name)
    {
        List<Category> categories = categoryDAO.getAllCategories();

        for (Category category : categories)
        {
            if (category.getName().equalsIgnoreCase(name))
            {
                return category.getId();
            }
        }

        return -1;
    }

    private void warnAdminRequired()
    {
        SoundManager.playWarning();

        JOptionPane.showMessageDialog(
                view,
                "Access denied. Administrator access required.",
                "Permission Denied",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private void reportDatabaseFailure(String message, RuntimeException e)
    {
        SoundManager.playError();

        JOptionPane.showMessageDialog(
                view,
                message + "\n" + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
