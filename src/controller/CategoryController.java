package controller;

import dao.CategoryDAO;
import model.Category;
import model.UserSession;
import view.CategoryPanel;

import java.awt.Color;
import java.awt.Component;
import java.awt.GridLayout;
import java.util.List;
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

public class CategoryController
{
    private final CategoryPanel view;
    private final CategoryDAO categoryDAO;

    public CategoryController(CategoryPanel view)
    {
        this.view = view;
        categoryDAO = new CategoryDAO();

        initializeListeners();
        loadCategories();
    }

    private void configureTableTransparency()
    {
        JTable table = view.getCategoriesTable();

        table.setOpaque(false);
        table.setBackground(new Color(0, 0, 0, 0));
        table.setForeground(new Color(248, 250, 252));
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

        table.repaint();
    }

    private void initializeListeners()
    {
        view.addAddListener(e -> addCategory());
        view.addEditListener(e -> editCategory());
        view.addDeleteListener(e -> deleteCategory());
        view.addRefreshListener(e -> loadCategories());
    }

    private void loadCategories()
    {
        try
        {
            List<Category> categories = categoryDAO.getAllCategories();

            DefaultTableModel model = new DefaultTableModel(
                    new Object[]{"Category", "Description"}, 0)
            {
                @Override
                public boolean isCellEditable(int row, int column)
                {
                    return false;
                }
            };

            for (Category category : categories)
            {
                model.addRow(new Object[]{
                    category.getName(),
                    category.getDescription()
                });
            }

            view.getCategoriesTable().setModel(model);
            configureTableTransparency();
        }
        catch (RuntimeException e)
        {
            showDatabaseError("Failed to load categories.", e);
        }
    }

    private void addCategory()
    {
        if (!UserSession.isAdmin())
        {
            showAdminAccessRequired();
            return;
        }

        JTextField nameField = new JTextField();
        JTextField descField = new JTextField();

        JPanel panel = createForm(nameField, descField);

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
                JOptionPane.showMessageDialog(
                        view,
                        "Category already exists or the entered values are invalid.",
                        "Add Failed",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            loadCategories();

            JOptionPane.showMessageDialog(
                    view,
                    "Category added successfully."
            );
        }
        catch (RuntimeException e)
        {
            showDatabaseError("Failed to add category.", e);
        }
    }

    private void editCategory()
    {
        if (!UserSession.isAdmin())
        {
            showAdminAccessRequired();
            return;
        }

        JTable table = view.getCategoriesTable();
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1)
        {
            JOptionPane.showMessageDialog(
                    view,
                    "Please select a category to edit."
            );
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);

        String oldName = table.getModel().getValueAt(modelRow, 0).toString();
        String oldDesc = table.getModel().getValueAt(modelRow, 1).toString();

        JTextField nameField = new JTextField(oldName);
        JTextField descField = new JTextField(oldDesc);

        JPanel panel = createForm(nameField, descField);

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
            int categoryId = findCategoryId(oldName);

            if (categoryId <= 0)
            {
                JOptionPane.showMessageDialog(
                        view,
                        "Category could not be found."
                );
                return;
            }

            if (!categoryDAO.updateCategory(categoryId, newName, newDesc))
            {
                JOptionPane.showMessageDialog(
                        view,
                        "Category already exists or the entered values are invalid.",
                        "Update Failed",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            loadCategories();

            JOptionPane.showMessageDialog(
                    view,
                    "Category updated successfully."
            );
        }
        catch (RuntimeException e)
        {
            showDatabaseError("Failed to update category.", e);
        }
    }

    private void deleteCategory()
    {
        if (!UserSession.isAdmin())
        {
            showAdminAccessRequired();
            return;
        }

        JTable table = view.getCategoriesTable();
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1)
        {
            JOptionPane.showMessageDialog(
                    view,
                    "Please select a category to delete."
            );
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);
        String name = table.getModel().getValueAt(modelRow, 0).toString();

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
            int categoryId = findCategoryId(name);

            if (categoryId <= 0 || !categoryDAO.deleteCategory(categoryId))
            {
                JOptionPane.showMessageDialog(
                        view,
                        "Failed to delete category. It may be used by one or more books.",
                        "Delete Failed",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            loadCategories();

            JOptionPane.showMessageDialog(
                    view,
                    "Category deleted successfully."
            );
        }
        catch (RuntimeException e)
        {
            showDatabaseError("Failed to delete category.", e);
        }
    }

    private JPanel createForm(JTextField nameField, JTextField descField)
    {
        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));

        panel.add(new JLabel("Category Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Description:"));
        panel.add(descField);

        return panel;
    }

    private int findCategoryId(String name)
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

    private void showAdminAccessRequired()
    {
        JOptionPane.showMessageDialog(
                view,
                "Access denied. Administrator access required.",
                "Permission Denied",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private void showDatabaseError(String message, RuntimeException e)
    {
        JOptionPane.showMessageDialog(
                view,
                message + "\n" + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
