package view.Explore;

import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.LongConsumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.Timer;

/**
 * Displays a candidate's full profile and tracks active viewing time.
 */
public final class FullProfileDialog extends JDialog {

    /** Spacing between dialog components. */
    private static final int SPACING = 15;

    /** Font size of the profile heading. */
    private static final int HEADING_FONT_SIZE = 26;

    /** Font size of the profile details. */
    private static final int DETAILS_FONT_SIZE = 16;

    /** Dialog width in pixels. */
    private static final int DIALOG_WIDTH = 500;

    /** Dialog height in pixels. */
    private static final int DIALOG_HEIGHT = 400;

    /** Interval between timer updates in milliseconds. */
    private static final int TIMER_INTERVAL = 1000;

    /** Interval between active viewing reports in milliseconds. */
    private static final int REPORT_INTERVAL = 5000;

    /** Total accumulated active viewing time. */
    private long activeViewMillis = 0;

    /** Timestamp of the previous timer update. */
    private long lastTickNanos = 0;

    /** Timer responsible for tracking active viewing. */
    private Timer viewingTimer;

    /** Whether the dialog was previously focused. */
    private boolean previouslyFocused;

    /** Most recently reported active viewing duration. */
    private long lastReportedMillis = 0;

    /** Callback for reporting active viewing duration. */
    private LongConsumer activeViewHandler;

    /**
     * Creates a full profile dialog.
     *
     * @param owner the parent window
     * @param profileHeading the candidate's profile heading
     * @param profileLines the candidate's profile details
     */
    public FullProfileDialog(
            final Window owner,
            final String profileHeading,
            final List<String> profileLines) {

        super(owner, "Full Profile",
                Dialog.ModalityType.APPLICATION_MODAL);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowLostFocus(final WindowEvent event) {
                previouslyFocused = false;
                lastTickNanos = System.nanoTime();
            }

            @Override
            public void windowGainedFocus(final WindowEvent event) {
                previouslyFocused = true;
                lastTickNanos = System.nanoTime();
            }
        });

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(final WindowEvent event) {
                stopTracking();
            }
        });

        setLayout(new BorderLayout(SPACING, SPACING));

        JLabel heading = new JLabel(
                profileHeading,
                SwingConstants.CENTER
        );

        heading.putClientProperty("html.disable", Boolean.TRUE);

        heading.setFont(new Font(
                "SansSerif", Font.BOLD, HEADING_FONT_SIZE));

        JTextArea details = new JTextArea(
                String.join("\n\n", profileLines)
        );

        details.setEditable(false);
        details.setLineWrap(true);
        details.setWrapStyleWord(true);

        details.setFont(new Font(
                "SansSerif", Font.PLAIN, DETAILS_FONT_SIZE));

        details.setBorder(
                BorderFactory.createEmptyBorder(
                        SPACING, SPACING, SPACING, SPACING)
        );

        JButton closeButton = new JButton("Back to Explore");
        closeButton.addActionListener(event -> dispose());

        add(heading, BorderLayout.NORTH);
        add(new JScrollPane(details), BorderLayout.CENTER);
        add(closeButton, BorderLayout.SOUTH);

        setSize(DIALOG_WIDTH, DIALOG_HEIGHT);
        setLocationRelativeTo(owner);
    }

    /**
     * Starts tracking active viewing while the dialog is focused.
     *
     * @param onActiveView callback receiving cumulative viewing time
     */
    public void startTracking(final LongConsumer onActiveView) {
        if (viewingTimer != null) {
            return;
        }

        activeViewHandler = onActiveView;

        lastTickNanos = System.nanoTime();
        previouslyFocused = isShowing() && isFocused();

        viewingTimer = new Timer(TIMER_INTERVAL, event -> {
            long now = System.nanoTime();
            boolean focused = isShowing() && isFocused();

            if (focused && previouslyFocused) {
                activeViewMillis += TimeUnit.NANOSECONDS.toMillis(
                        now - lastTickNanos
                );
            }

            lastTickNanos = now;
            previouslyFocused = focused;

            if (activeViewMillis - lastReportedMillis
                    >= REPORT_INTERVAL) {

                lastReportedMillis = activeViewMillis;

                onActiveView.accept(activeViewMillis);
            }
        });

        viewingTimer.start();
    }

    /**
     * Stops tracking and reports any remaining accumulated viewing time.
     */
    public void stopTracking() {
        if (viewingTimer != null) {
            viewingTimer.stop();
            viewingTimer = null;

            if (activeViewHandler != null
                    && activeViewMillis > lastReportedMillis) {

                lastReportedMillis = activeViewMillis;
                activeViewHandler.accept(activeViewMillis);
            }
        }
    }
}
