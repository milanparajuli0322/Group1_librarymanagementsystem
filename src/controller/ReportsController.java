package controller;

import dao.ReportDAO;
import dao.BookDAO;
import model.ReportActivity;
import model.ReportStatistic;
import model.Book;
import view.ReportsPanel;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Rectangle2D;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterJob;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.print.DocFlavor;
import javax.print.PrintService;
import javax.print.ServiceUI;
import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;

import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.ChartUtilities;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.entity.CategoryItemEntity;
import org.jfree.chart.entity.ChartEntity;
import org.jfree.chart.ChartMouseEvent;
import org.jfree.chart.ChartMouseListener;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.chart.title.TextTitle;
import org.jfree.data.category.DefaultCategoryDataset;

public final class ReportsController
{
    private final ReportsPanel view;
    private final ReportDAO reportDAO;
    private final BookDAO bookDAO;
    private final BookController bookController;
    private final MembersController membersController;

    private JFreeChart mostBorrowedChart;
    private JFreeChart mostActiveChart;

    private final List<ReportActivity> currentActivities = new ArrayList<>();
    private final Map<String, Integer> bookNameToId = new HashMap<>();
    private final Map<String, Integer> memberNameToId = new HashMap<>();

    private static final Color BAR_COLOR = Color.WHITE;
    private static final Color BAR_BORDER_COLOR = Color.WHITE;
    private static final Color TEXT_COLOR = Color.WHITE;
    private static final Color GRID_COLOR = new Color(255, 255, 255, 65);
    private static final Color CHART_BACKGROUND = new Color(0, 0, 0, 0);
    private static final Color EXPORT_BACKGROUND = new Color(30, 41, 59);

    public ReportsController(ReportsPanel view)
    {
        this(view, null, null);
    }

    public ReportsController(
            ReportsPanel view,
            BookController bookController,
            MembersController membersController)
    {
        this.view = view;
        this.bookController = bookController;
        this.membersController = membersController;
        reportDAO = new ReportDAO();
        bookDAO = new BookDAO();

        configureRecentActivityTableTransparency();
        initializeMonthFilter();
        initializeListeners();
        initializeRecentActivityTableListener();
        refreshReports();
    }

    private void configureRecentActivityTableTransparency()
    {
        JTable table = view.getRecentActivityTable();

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

    private void initializeMonthFilter()
    {
        String[] months =
        {
            "All Time",
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        };

        view.getReportMonthCombo().setModel(
                new javax.swing.DefaultComboBoxModel<>(months)
        );
    }

    private void initializeListeners()
    {
        view.addRefreshListener(e -> refreshReports());

        view.addMonthFilterListener(e -> refreshReports());

        view.addPrintMostBorrowedListener(
                e -> printChart(mostBorrowedChart)
        );

        view.addExportMostBorrowedListener(
                e -> exportChart(mostBorrowedChart, "most-borrowed-books")
        );

        view.addPrintMostActiveListener(
                e -> printChart(mostActiveChart)
        );

        view.addExportMostActiveListener(
                e -> exportChart(mostActiveChart, "most-active-members")
        );
    }

    private void initializeRecentActivityTableListener()
    {
        JTable table = view.getRecentActivityTable();

        table.addMouseListener(new MouseAdapter()
        {
            @Override
            public void mouseClicked(MouseEvent e)
            {
                if (e.getClickCount() == 2)
                {
                    int viewRow = table.rowAtPoint(e.getPoint());

                    if (viewRow < 0)
                    {
                        return;
                    }

                    int modelRow = table.convertRowIndexToModel(viewRow);

                    if (modelRow < 0 || modelRow >= currentActivities.size())
                    {
                        return;
                    }

                    ReportActivity activity = currentActivities.get(modelRow);

                    String user = activity.getUsername();
                    String action = activity.getAction();
                    String when = activity.getDate();
                    String details = activity.getDetails();

                    if (details == null || details.trim().isEmpty())
                    {
                        details = "No additional details.";
                    }

                    String message =
                            "User : " + user + "\n"
                            + "Action : " + action + "\n"
                            + "When : " + when + "\n\n"
                            + "Details :\n" + details;

                    JOptionPane.showMessageDialog(
                            view,
                            message,
                            "Activity Details",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                }
            }
        });
    }

    public void refreshReports()
    {
        try
        {
            int selectedMonth =
                    view.getReportMonthCombo().getSelectedIndex();

            List<ReportStatistic> borrowedBooks =
                    reportDAO.getMostBorrowedBooks(selectedMonth);

            List<ReportStatistic> activeMembers =
                    reportDAO.getMostActiveMembers(selectedMonth);

            List<ReportActivity> recentActivity =
                    reportDAO.getRecentActivity();

            mostBorrowedChart = createChart(
                    "Most Borrowed Books",
                    "Books",
                    "Borrowings",
                    borrowedBooks,
                    true
            );

            mostActiveChart = createChart(
                    "Most Active Members",
                    "Members",
                    "Borrowings",
                    activeMembers,
                    false
            );

            displayChart(view.getMostBorrowedBooksPanel(), mostBorrowedChart, true);
            displayChart(view.getMostActiveMembersPanel(), mostActiveChart, false);

            updateRecentActivityTable(recentActivity);
        }
        catch (RuntimeException e)
        {
            JOptionPane.showMessageDialog(
                    view,
                    e.getMessage(),
                    "Report Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private JFreeChart createChart(
            String title,
            String categoryLabel,
            String valueLabel,
            List<ReportStatistic> statistics,
            boolean isBookChart)
    {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        Map<String, Integer> idMap = isBookChart ? bookNameToId : memberNameToId;
        idMap.clear();

        for (ReportStatistic statistic : statistics)
        {
            String name = statistic.getLabel();

            if (dataset.getColumnKeys().contains(name))
            {
                name = name + " #" + statistic.getId();
            }

            idMap.put(name, statistic.getId());

            dataset.addValue(statistic.getCount(), "Borrowings", name);
        }

        String chartTitle = statistics.isEmpty()
                ? title + " - No records found"
                : title;

        JFreeChart chart = ChartFactory.createBarChart(
                chartTitle,
                categoryLabel,
                valueLabel,
                dataset,
                PlotOrientation.VERTICAL,
                false,
                true,
                false
        );

        chart.getTitle().setFont(new Font("Liberation Sans", Font.BOLD, 16));
        chart.getTitle().setPaint(TEXT_COLOR);

        TextTitle periodSubtitle = new TextTitle(getSelectedPeriod());
        periodSubtitle.setPaint(TEXT_COLOR);
        periodSubtitle.setFont(new Font("Liberation Sans", Font.PLAIN, 12));
        chart.addSubtitle(periodSubtitle);

        chart.setBackgroundPaint(CHART_BACKGROUND);

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(CHART_BACKGROUND);
        plot.setRangeGridlinePaint(GRID_COLOR);
        plot.setDomainGridlinePaint(GRID_COLOR);
        plot.setOutlineVisible(false);

        BarRenderer renderer = (BarRenderer) plot.getRenderer();

        renderer.setBarPainter(new StandardBarPainter());
        renderer.setSeriesPaint(0, BAR_COLOR);
        renderer.setSeriesFillPaint(0, BAR_COLOR);
        renderer.setBasePaint(BAR_COLOR);
        renderer.setSeriesOutlinePaint(0, BAR_BORDER_COLOR);
        renderer.setSeriesOutlineStroke(0, new BasicStroke(1.0f));
        renderer.setShadowVisible(false);
        renderer.setDrawBarOutline(true);

        NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
        rangeAxis.setStandardTickUnits(NumberAxis.createIntegerTickUnits());
        rangeAxis.setAutoRange(true);
        rangeAxis.setAutoRangeIncludesZero(true);
        rangeAxis.setLabelPaint(TEXT_COLOR);
        rangeAxis.setTickLabelPaint(TEXT_COLOR);
        rangeAxis.setLabelFont(new Font("Liberation Sans", Font.PLAIN, 12));
        rangeAxis.setTickLabelFont(new Font("Liberation Sans", Font.PLAIN, 11));

        CategoryAxis domainAxis = plot.getDomainAxis();
        domainAxis.setLabelPaint(TEXT_COLOR);
        domainAxis.setTickLabelPaint(TEXT_COLOR);
        domainAxis.setTickLabelsVisible(true);
        domainAxis.setMaximumCategoryLabelLines(3);
        domainAxis.setLabelFont(new Font("Liberation Sans", Font.PLAIN, 12));
        domainAxis.setTickLabelFont(new Font("Liberation Sans", Font.PLAIN, 11));

        return chart;
    }

    private String getSelectedPeriod()
    {
        String selected =
                String.valueOf(view.getReportMonthCombo().getSelectedItem());

        if ("All Time".equals(selected))
        {
            return "Reporting Period: All Time";
        }

        return "Reporting Period: " + selected + " "
                + java.time.Year.now().getValue();
    }

    private void displayChart(
            JPanel container,
            JFreeChart chart,
            boolean isBookChart)
    {
        container.removeAll();
        container.setLayout(new BorderLayout());
        container.setOpaque(false);
        container.setBackground(CHART_BACKGROUND);

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setOpaque(false);
        chartPanel.setBackground(CHART_BACKGROUND);
        chartPanel.setMouseWheelEnabled(true);
        chartPanel.setPreferredSize(new Dimension(600, 350));

        chartPanel.addChartMouseListener(new ChartMouseListener()
        {
            @Override
            public void chartMouseClicked(ChartMouseEvent event)
            {
                if (event.getTrigger().getClickCount() < 2)
                {
                    return;
                }

                ChartEntity entity = event.getEntity();

                if (!(entity instanceof CategoryItemEntity))
                {
                    return;
                }

                CategoryItemEntity item = (CategoryItemEntity) entity;

                if (item.getColumnKey() == null)
                {
                    return;
                }

                String name = item.getColumnKey().toString();

                Map<String, Integer> idMap =
                        isBookChart ? bookNameToId : memberNameToId;

                Integer id = idMap.get(name);

                if (id == null)
                {
                    return;
                }

                if (isBookChart)
                {
                    openBookDetails(id);
                }
                else
                {
                    openMemberProfile(id);
                }
            }

            @Override
            public void chartMouseMoved(ChartMouseEvent event)
            {
            }
        });

        container.add(chartPanel, BorderLayout.CENTER);
        container.revalidate();
        container.repaint();
    }

    private void openBookDetails(int bookId)
    {
        if (bookController != null)
        {
            bookController.showBookDetails(bookId);
            return;
        }

        showBookDetailsFallback(bookId);
    }

    private void openMemberProfile(int memberId)
    {
        if (membersController != null)
        {
            membersController.showMemberProfileById(memberId);
            return;
        }

        JOptionPane.showMessageDialog(
                view,
                "Member details can be viewed from the Members panel.",
                "Member Details",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void showBookDetailsFallback(int bookId)
    {
        try
        {
            Book book = bookDAO.getBookById(bookId);

            if (book == null)
            {
                JOptionPane.showMessageDialog(
                        view,
                        "Book not found.",
                        "Book Details",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));

            addDetail(panel, "Book ID:", String.valueOf(book.getId()));
            addDetail(panel, "Title:", book.getTitle());
            addDetail(panel, "Author:", book.getAuthor());
            addDetail(panel, "ISBN:", book.getIsbn());
            addDetail(panel, "Category:", book.getCategory());
            addDetail(panel, "Publication Date:", book.getPublicationDate());
            addDetail(panel, "Available Copies:", String.valueOf(book.getQuantity()));
            addDetail(panel, "Borrowed Copies:", String.valueOf(book.getBorrowedCount()));
            addDetail(panel, "Shelf:", displayPart(book.getShelf()));
            addDetail(panel, "Rack:", displayPart(book.getRack()));
            addDetail(panel, "Section:", displayPart(book.getSection()));
            addDetail(panel, "Location:", formatLocation(book));
            addDetail(panel, "Status:", book.getAvailabilityStatus());

            JOptionPane.showMessageDialog(
                    view,
                    panel,
                    "Book Details",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
        catch (RuntimeException e)
        {
            JOptionPane.showMessageDialog(
                    view,
                    "Unable to retrieve book details.",
                    "Book Details",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void addDetail(JPanel panel, String label, String value)
    {
        panel.add(new JLabel(label));
        panel.add(new JLabel(displayPart(value)));
    }

    private String displayPart(String value)
    {
        return value == null || value.trim().isEmpty()
                ? "Not assigned"
                : value;
    }

    private String formatLocation(Book book)
    {
        return "Shelf " + displayPart(book.getShelf())
                + " | Rack " + displayPart(book.getRack())
                + " | Section " + displayPart(book.getSection());
    }

    private void exportChart(JFreeChart chart, String defaultName)
    {
        if (chart == null)
        {
            JOptionPane.showMessageDialog(
                    view,
                    "No chart is available to export.",
                    "Export Report",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Report Chart");
        chooser.setSelectedFile(new File(defaultName + ".png"));

        if (chooser.showSaveDialog(view) != JFileChooser.APPROVE_OPTION)
        {
            return;
        }

        File file = chooser.getSelectedFile();

        if (!file.getName().toLowerCase().endsWith(".png"))
        {
            file = new File(file.getAbsolutePath() + ".png");
        }

        if (file.exists())
        {
            int choice = JOptionPane.showConfirmDialog(
                    view,
                    "The file already exists. Replace it?",
                    "Confirm Export",
                    JOptionPane.YES_NO_OPTION
            );

            if (choice != JOptionPane.YES_OPTION)
            {
                return;
            }
        }

        try
        {
            JFreeChart exportChart = (JFreeChart) chart.clone();

            exportChart.setBackgroundPaint(EXPORT_BACKGROUND);
            exportChart.getCategoryPlot().setBackgroundPaint(EXPORT_BACKGROUND);

            ChartUtilities.saveChartAsPNG(
                    file,
                    exportChart,
                    1600,
                    900
            );

            JOptionPane.showMessageDialog(
                    view,
                    "Chart exported successfully.",
                    "Export Complete",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
        catch (Exception e)
        {
            JOptionPane.showMessageDialog(
                    view,
                    "Unable to export chart: " + e.getMessage(),
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void printChart(JFreeChart chart)
    {
        if (chart == null)
        {
            JOptionPane.showMessageDialog(
                    view,
                    "No chart is available to print.",
                    "Print Report",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try
        {
            PrinterJob printerJob = PrinterJob.getPrinterJob();
            printerJob.setJobName("Library Report");

            PrintService[] services = PrinterJob.lookupPrintServices();

            if (services.length == 0)
            {
                JOptionPane.showMessageDialog(
                        view,
                        "No printers are available.",
                        "Print Error",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            PrintRequestAttributeSet attributes =
                    new HashPrintRequestAttributeSet();

            GraphicsConfiguration configuration =
                    GraphicsEnvironment.getLocalGraphicsEnvironment()
                            .getDefaultScreenDevice()
                            .getDefaultConfiguration();

            Rectangle bounds = configuration.getBounds();

            int dialogWidth = 600;
            int dialogHeight = 450;

            int x = bounds.x + Math.max(0, (bounds.width - dialogWidth) / 2);
            int y = bounds.y + Math.max(0, (bounds.height - dialogHeight) / 2);

            PrintService selectedService = ServiceUI.printDialog(
                    configuration,
                    x,
                    y,
                    services,
                    printerJob.getPrintService() == null
                            ? services[0]
                            : printerJob.getPrintService(),
                    DocFlavor.SERVICE_FORMATTED.PRINTABLE,
                    attributes
            );

            if (selectedService == null)
            {
                return;
            }

            printerJob.setPrintService(selectedService);

            printerJob.setPrintable(
                    (java.awt.Graphics graphics, PageFormat pageFormat, int pageIndex) ->
                    {
                        if (pageIndex > 0)
                        {
                            return Printable.NO_SUCH_PAGE;
                        }

                        Graphics2D graphics2D = (Graphics2D) graphics.create();

                        try
                        {
                            double scale = Math.min(
                                    pageFormat.getImageableWidth() / 1200.0,
                                    pageFormat.getImageableHeight() / 700.0
                            );

                            graphics2D.translate(
                                    pageFormat.getImageableX(),
                                    pageFormat.getImageableY()
                            );

                            graphics2D.scale(scale, scale);

                            chart.draw(
                                    graphics2D,
                                    new Rectangle2D.Double(0, 0, 1200, 700)
                            );

                            return Printable.PAGE_EXISTS;
                        }
                        finally
                        {
                            graphics2D.dispose();
                        }
                    }
            );

            printerJob.print(attributes);
        }
        catch (Exception ex)
        {
            JOptionPane.showMessageDialog(
                    view,
                    "Unable to print chart: " + ex.getMessage(),
                    "Print Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void updateRecentActivityTable(List<ReportActivity> activities)
    {
        currentActivities.clear();
        currentActivities.addAll(activities);

        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"User", "Action", "When"},
                0
        )
        {
            @Override
            public boolean isCellEditable(int row, int column)
            {
                return false;
            }
        };

        for (ReportActivity activity : activities)
        {
            String action = activity.getAction();
            String details = activity.getDetails();

            if (details != null && !details.trim().isEmpty())
            {
                action = action + " - " + details;
            }

            model.addRow(new Object[]{
                activity.getUsername(),
                action,
                activity.getDate()
            });
        }

        JTable table = view.getRecentActivityTable();
        table.setModel(model);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
    }
}
