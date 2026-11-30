package view.Explore;

import java.util.function.BooleanSupplier;
import java.util.function.LongPredicate;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.SwingUtilities;

import use_case.discovery.NextPreviewOutputData;

import java.util.function.Consumer;

import interface_adapter.discovery.DiscoveryViewModel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.Color;
import java.awt.Font;

public class ExploreView extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JLabel picture;
    private final JLabel name;
    private final JLabel bio;
    private final JLabel interests;

    private final JButton openButton;
    private final JButton passButton;
    private final JButton likeButton;
    private final JButton retryButton;
    private final JButton recommendLessButton;
    private final JButton dislikeButton;
    private final JButton refreshButton;

    private Consumer<String> interactionListener;

    public ExploreView() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Heading
        JLabel title = new JLabel("Explore", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        add(title, BorderLayout.NORTH);

        // Profile information
        JPanel profilePanel = new JPanel(new GridLayout(1, 2, 20, 0));

        picture = new JLabel("Profile Picture", SwingConstants.CENTER);
        picture.setOpaque(true);
        picture.setBackground(Color.LIGHT_GRAY);

        name = new JLabel("", SwingConstants.CENTER);
        name.setFont(new Font("SansSerif", Font.BOLD, 28));

        bio = new JLabel("", SwingConstants.CENTER);
        interests = new JLabel("", SwingConstants.CENTER);

        JPanel infoPanel = new JPanel(new GridLayout(3, 1));
        infoPanel.add(name);
        infoPanel.add(bio);
        infoPanel.add(interests);

        profilePanel.add(picture);
        profilePanel.add(infoPanel);

        add(profilePanel, BorderLayout.CENTER);

        // Buttons
        openButton = new JButton("Open Profile");
        passButton = new JButton("Pass");
        likeButton = new JButton("Like");
        recommendLessButton = new JButton("Recommend Less");
        dislikeButton = new JButton("Dislike");
        retryButton = new JButton("Retry");
        refreshButton = new JButton("Refresh");
        retryButton.setVisible(false);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 0));

        buttonPanel.add(openButton);
        buttonPanel.add(passButton);
        buttonPanel.add(likeButton);
        buttonPanel.add(recommendLessButton);
        buttonPanel.add(dislikeButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(retryButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Button actions
        openButton.addActionListener(event -> {
            if (interactionListener != null) {
                interactionListener.accept("OPEN_PROFILE");
            }
        });

        passButton.addActionListener(event -> {
            if (interactionListener != null) {
                interactionListener.accept("PASS");
            }
        });

        likeButton.addActionListener(event -> {
            if (interactionListener != null) {
                interactionListener.accept("LIKE");
            }
        });

        recommendLessButton.addActionListener(event -> {
            if (interactionListener != null) {
                interactionListener.accept("RECOMMEND_LESS");
            }
        });

        dislikeButton.addActionListener(event -> {
            if (interactionListener != null) {
                interactionListener.accept("DISLIKE");
            }
        });

        retryButton.addActionListener(event -> {
            if (interactionListener != null) {
                interactionListener.accept("RETRY");
            }
        });

        refreshButton.addActionListener(event -> {
            if (interactionListener != null) {
                interactionListener.accept("REFRESH");
            }
        });

        // Wait for the backend to supply a candidate
        displayEmptyFeed();
    }

    public void showCandidate(String displayName, int age,
                              String bioExcerpt, String interestText,
                              String distanceText) {

        picture.setText("Profile Picture");
        name.setText(displayName + ", " + age);
        bio.setText(bioExcerpt);
        interests.setText("<html><center>Interests: " + interestText
                + "<br>" + distanceText + "</center></html>");

        openButton.setText("Open Profile");

        openButton.setEnabled(true);
        passButton.setEnabled(true);
        likeButton.setEnabled(true);
        recommendLessButton.setEnabled(true);
        dislikeButton.setEnabled(true);
        refreshButton.setEnabled(true);
        retryButton.setVisible(false);
    }

    public void displayDiscoveryResult(DiscoveryViewModel model) {
        if (model.getCard().isPresent()) {
            DiscoveryViewModel.Card card = model.getCard().get();

            showCandidate(
                    card.getDisplayName(),
                    card.getAgeYears(),
                    card.getBioExcerpt().orElse("No bio available"),
                    String.join(", ", card.getInterestLabels()),
                    card.getDistanceLabel().orElse("Distance unavailable")
            );

        } else if (model.getStatus() == NextPreviewOutputData.Status.EMPTY) {
            displayEmptyFeed();

        } else {
            displayError(model.getMessage());
        }
    }

    public void displayEmptyFeed() {
        openButton.setText("Open Profile");

        name.setText("No more profiles available");
        bio.setText("");
        interests.setText("");
        picture.setText("");

        openButton.setEnabled(false);
        passButton.setEnabled(false);
        likeButton.setEnabled(false);
        recommendLessButton.setEnabled(false);
        dislikeButton.setEnabled(false);
        refreshButton.setEnabled(true);
        retryButton.setVisible(false);
    }

    public void displayError(String message) {
        name.setText("Unable to load profiles");
        bio.setText(message);
        interests.setText("");
        picture.setText("");

        openButton.setEnabled(false);
        passButton.setEnabled(false);
        likeButton.setEnabled(false);
        recommendLessButton.setEnabled(false);
        dislikeButton.setEnabled(false);
        refreshButton.setEnabled(false);
        retryButton.setVisible(false);
    }

    public void displayRetryableError(String message) {
        displayError(message);

        retryButton.setEnabled(true);
        retryButton.setVisible(true);
    }

    public void setInteractionListener(Consumer<String> listener) {
        this.interactionListener = listener;
    }

    public void showFullProfile(
            String displayName,
            int age,
            String bio,
            String area,
            String interests,
            BooleanSupplier onOpened,
            LongPredicate onActiveView) {

        FullProfileDialog dialog = new FullProfileDialog(
                SwingUtilities.getWindowAncestor(this),
                displayName,
                age,
                bio,
                area,
                interests
        );

        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent event) {
                if (onOpened.getAsBoolean()) {
                    dialog.startTracking(onActiveView);
                } else {
                    dialog.dispose();
                }
            }
        });

        dialog.setVisible(true);
    }

}
