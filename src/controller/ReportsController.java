package controller;

import dao.ReportDAO;
import model.ReportActivity;
import model.ReportStatistic;
import view.ReportsPanel;

import java.awt.BorderLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.List;

import javax.swing.JFileChooser;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPopupMenu;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.ChartUtilities;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

public class ReportsController
{
    private final ReportsPanel view;
    private final ReportDAO reportDAO;

    private JFreeChart mostBorrowedChart;
    private JFreeChart mostActiveChart;

    public ReportsController(ReportsPanel view)
    {
        this.view = view;
        reportDAO = new ReportDAO();

        initializeMonthFilter();
        initializeListeners();
        refreshReports();
    }

    private void initializeMonthFilter()
    {
        String[] months =
        {
            "All Time",
            "January",
            "February",
            "March",
            "April",
            "May",
            "June",
            "July",
            "August",
            "September",
            "October",
            "November",
            "December"
        };

        view.getReportMonthCombo().setModel(
                new javax.swing.DefaultComboBoxModel<>(months)
        );
    }

    private void initializeListeners()
    {
        view.addRefreshListener(e -> refreshReports());

        view.addMonthFilterListener(e -> refreshReports());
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
                    "Book",
                    "Borrowings",
                    borrowedBooks
            );

            mostActiveChart = createChart(
                    "Most Active Members",
                    "Member",
                    "Borrowings",
                    activeMembers
            );

            displayChart(
                    view.getMostBorrowedBooksPanel(),
                    mostBorrowedChart
            );

            displayChart(
                    view.getMostActiveMembersPanel(),
                    mostActiveChart
            );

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
            List<ReportStatistic> statistics)
    {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        for (ReportStatistic statistic : statistics)
        {
            dataset.addValue(
                    statistic.getCount(),
                    "Borrowings",
                    statistic.getLabel()
            );
        }

        String period = getSelectedPeriod();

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

        chart.addSubtitle(
                new org.jfree.chart.title.TextTitle(period)
        );

        chart.setBackgroundPaint(java.awt.Color.WHITE);

        CategoryPlot plot = chart.getCategoryPlot();

        plot.setBackgroundPaint(java.awt.Color.WHITE);
        plot.setRangeGridlinePaint(new java.awt.Color(210, 210, 210));

        plot.getDomainAxis().setCategoryMargin(0.25);
        plot.getRangeAxis().setStandardTickUnits(
                org.jfree.chart.axis.NumberAxis.createIntegerTickUnits()
        );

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

        return "Reporting Period: " + selected + " " +
                java.time.Year.now().getValue();
    }

    private void displayChart(
            javax.swing.JPanel container,
            JFreeChart chart)
    {
        container.removeAll();
        container.setLayout(new BorderLayout());

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setMouseWheelEnabled(true);
        chartPanel.setPopupMenu(createChartPopupMenu(chart));

        container.add(chartPanel, BorderLayout.CENTER);

        container.revalidate();
        container.repaint();
    }

    private JPopupMenu createChartPopupMenu(JFreeChart chart)
    {
        JPopupMenu popupMenu = new JPopupMenu();

        JMenuItem exportItem = new JMenuItem("Export as PNG");
        JMenuItem printItem = new JMenuItem("Print Chart");

        exportItem.addActionListener(e -> exportChart(chart));
        printItem.addActionListener(e -> printChart(chart));

        popupMenu.add(exportItem);
        popupMenu.add(printItem);

        return popupMenu;
    }

    private void exportChart(JFreeChart chart)
    {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Report Chart");

        chooser.setSelectedFile(
                new File("library-report.png")
        );

        if (chooser.showSaveDialog(view) != JFileChooser.APPROVE_OPTION)
        {
            return;
        }

        File file = chooser.getSelectedFile();

        if (!file.getName().toLowerCase().endsWith(".png"))
        {
            file = new File(file.getAbsolutePath() + ".png");
        }

        try
        {
            ChartUtilities.saveChartAsPNG(
                    file,
                    chart,
                    1200,
                    700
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
        PrinterJob printerJob = PrinterJob.getPrinterJob();

        printerJob.setJobName("Library Report");

        printerJob.setPrintable((Graphics graphics,
                                 PageFormat pageFormat,
                                 int pageIndex) ->
        {
            if (pageIndex > 0)
            {
                return Printable.NO_SUCH_PAGE;
            }

            Graphics2D graphics2D = (Graphics2D) graphics;

            graphics2D.translate(
                    pageFormat.getImageableX(),
                    pageFormat.getImageableY()
            );

            double width = pageFormat.getImageableWidth();
            double height = pageFormat.getImageableHeight();

            chart.draw(
                    graphics2D,
                    new java.awt.geom.Rectangle2D.Double(
                            0,
                            0,
                            width,
                            height
                    )
            );

            return Printable.PAGE_EXISTS;
        });

        if (printerJob.printDialog())
        {
            try
            {
                printerJob.print();
            }
            catch (PrinterException e)
            {
                JOptionPane.showMessageDialog(
                        view,
                        "Unable to print chart: " + e.getMessage(),
                        "Print Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    private void updateRecentActivityTable(
            List<ReportActivity> activities)
    {
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"Action", "When"},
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
            model.addRow(new Object[]
            {
                activity.getAction(),
                activity.getDate()
            });
        }

        JTable table = view.getRecentActivityTable();
        table.setModel(model);
        table.setAutoCreateRowSorter(true);
    }
}
