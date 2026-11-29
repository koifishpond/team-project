package view.Explore;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import java.util.function.LongPredicate;
import java.util.concurrent.TimeUnit;

import javax.swing.*;
import java.awt.*;

public final class FullProfileDialog extends JDialog {

    private long activeViewMillis = 0;
    private long lastTickNanos = 0;
    private Timer viewingTimer;

    private boolean previouslyFocused;
    private long lastReportedMillis = 0;

    private LongPredicate activeViewHandler;

    public FullProfileDialog(
            Window owner,
            String displayName,
            int age,
            String bio,
            String area,
            String interests) {

        super(owner, "Full Profile",
                Dialog.ModalityType.APPLICATION_MODAL);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowLostFocus(WindowEvent event) {
                previouslyFocused = false;
                lastTickNanos = System.nanoTime();
            }

            @Override
            public void windowGainedFocus(WindowEvent event) {
                previouslyFocused = true;
                lastTickNanos = System.nanoTime();
            }
        });

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                stopTracking();
            }
        });

        setLayout(new BorderLayout(15, 15));

        JLabel heading = new JLabel(
                displayName + ", " + age,
                SwingConstants.CENTER
        );

        heading.setFont(new Font("SansSerif", Font.BOLD, 26));

        JTextArea details = new JTextArea(
                "Bio:\n" + bio
                        + "\n\nLocation:\n" + area
                        + "\n\nInterests:\n" + interests
        );

        details.setEditable(false);
        details.setLineWrap(true);
        details.setWrapStyleWord(true);
        details.setFont(new Font("SansSerif", Font.PLAIN, 16));
        details.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        JButton closeButton = new JButton("Back to Explore");
        closeButton.addActionListener(event -> dispose());

        add(heading, BorderLayout.NORTH);
        add(new JScrollPane(details), BorderLayout.CENTER);
        add(closeButton, BorderLayout.SOUTH);

        setSize(500, 400);
        setLocationRelativeTo(owner);
    }

    public void startTracking(LongPredicate onActiveView) {
        if (viewingTimer != null) {
            return;
        }

        activeViewHandler = onActiveView;

        lastTickNanos = System.nanoTime();
        previouslyFocused = isShowing() && isFocused();

        viewingTimer = new Timer(1000, event -> {
            long now = System.nanoTime();
            boolean focused = isShowing() && isFocused();

            if (focused && previouslyFocused) {
                activeViewMillis += TimeUnit.NANOSECONDS.toMillis(
                        now - lastTickNanos
                );
            }

            lastTickNanos = now;
            previouslyFocused = focused;

            if (activeViewMillis - lastReportedMillis >= 5000) {
                lastReportedMillis = activeViewMillis;

                if (!onActiveView.test(activeViewMillis)) {
                    stopTracking();
                    dispose();
                }
            }
        });

        viewingTimer.start();
    }

    public void stopTracking() {
        if (viewingTimer != null) {
            viewingTimer.stop();
            viewingTimer = null;

            if (activeViewHandler != null
                    && activeViewMillis > lastReportedMillis) {

                lastReportedMillis = activeViewMillis;
                activeViewHandler.test(activeViewMillis);
            }
        }
    }
}