package view.Explore;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import interface_adapter.discovery.DetailViewModel;
import interface_adapter.discovery.DiscoveryViewModel;
import use_case.discovery.NextPreviewOutputData;

import java.awt.Image;
import java.net.URL;
import java.util.Locale;
import javax.swing.ImageIcon;

/**
 * Displays candidate previews and collects user interactions.
 */
public class ExploreView extends JPanel {

    /** Serialization identifier. */
    private static final long serialVersionUID = 1L;

    /** Main layout spacing. */
    private static final int LAYOUT_GAP = 10;

    /** Padding around the view. */
    private static final int PADDING = 15;

    /** Spacing between profile columns. */
    private static final int PROFILE_GAP = 20;

    /** Spacing between action buttons. */
    private static final int BUTTON_GAP = 8;

    /** Heading font size. */
    private static final int TITLE_FONT_SIZE = 24;

    /** Candidate name font size. */
    private static final int NAME_FONT_SIZE = 28;

    /** Number of profile information rows. */
    private static final int INFO_ROWS = 3;

    /** Number of primary action buttons. */
    private static final int PRIMARY_ACTIONS = 3;

    /** Maximum profile photo dimension. */
    private static final int PHOTO_SIZE = 400;

    /** Candidate photo placeholder. */
    private final JLabel picture;

    /** Candidate name and age. */
    private final JLabel name;

    /** Candidate biography. */
    private final JLabel bio;

    /** Candidate interests and distance. */
    private final JLabel interests;

    /** Opens the full profile. */
    private final JButton openButton;

    /** Passes on the current candidate. */
    private final JButton passButton;

    /** Likes the current candidate. */
    private final JButton likeButton;

    /** Retries a failed interaction. */
    private final JButton retryButton;

    /** Requests fewer similar recommendations. */
    private final JButton recommendLessButton;

    /** Dislikes the current candidate. */
    private final JButton dislikeButton;

    /** Skips the candidate or refreshes the feed. */
    private final JButton refreshButton;

    /** Callback receiving user interactions. */
    private Consumer<String> interactionListener;

    /**
     * Creates the Explore view and its interaction controls.
     */
    public ExploreView() {
        setLayout(new BorderLayout(LAYOUT_GAP, LAYOUT_GAP));
        setBorder(BorderFactory.createEmptyBorder(
                PADDING, PADDING, PADDING, PADDING));

        JLabel title = new JLabel("Explore", SwingConstants.CENTER);
        title.setFont(new Font(
                "SansSerif", Font.BOLD, TITLE_FONT_SIZE));
        add(title, BorderLayout.NORTH);

        JPanel profilePanel = new JPanel(
                new GridLayout(1, 2, PROFILE_GAP, 0));

        picture = new JLabel(
                "No photo available", SwingConstants.CENTER);
        picture.setOpaque(true);
        picture.setBackground(Color.LIGHT_GRAY);

        name = new JLabel("", SwingConstants.CENTER);
        name.setFont(new Font(
                "SansSerif", Font.BOLD, NAME_FONT_SIZE));

        bio = new JLabel("", SwingConstants.CENTER);
        interests = new JLabel("", SwingConstants.CENTER);

        JPanel infoPanel = new JPanel(new GridLayout(INFO_ROWS, 1));
        infoPanel.add(name);
        infoPanel.add(bio);
        infoPanel.add(interests);

        profilePanel.add(picture);
        profilePanel.add(infoPanel);

        add(profilePanel, BorderLayout.CENTER);

        openButton = new JButton("Open Profile");
        passButton = new JButton("Pass");
        likeButton = new JButton("Like");
        recommendLessButton = new JButton("Recommend Less");
        dislikeButton = new JButton("Dislike");
        retryButton = new JButton("Retry");
        refreshButton = new JButton("Refresh");
        retryButton.setVisible(false);

        JPanel buttonPanel = new JPanel(
                new GridLayout(2, 1, 0, BUTTON_GAP));

        JPanel primaryActions = new JPanel(
                new GridLayout(1, PRIMARY_ACTIONS, BUTTON_GAP, 0));
        primaryActions.add(passButton);
        primaryActions.add(openButton);
        primaryActions.add(likeButton);

        JPanel secondaryActions = new JPanel(
                new GridLayout(1, 0, BUTTON_GAP, 0));
        secondaryActions.add(recommendLessButton);
        secondaryActions.add(dislikeButton);
        secondaryActions.add(refreshButton);
        secondaryActions.add(retryButton);

        buttonPanel.add(primaryActions);
        buttonPanel.add(secondaryActions);

        add(buttonPanel, BorderLayout.SOUTH);

        openButton.addActionListener(
                event -> notifyInteraction("OPEN_PROFILE"));

        passButton.addActionListener(
                event -> notifyInteraction("PASS"));

        likeButton.addActionListener(
                event -> notifyInteraction("LIKE"));

        recommendLessButton.addActionListener(
                event -> notifyInteraction("RECOMMEND_LESS"));

        dislikeButton.addActionListener(
                event -> notifyInteraction("DISLIKE"));

        retryButton.addActionListener(
                event -> notifyInteraction("RETRY"));

        refreshButton.addActionListener(
                event -> notifyInteraction("REFRESH"));

        displayEmptyFeed();
    }

    /**
     * Forwards an interaction to the registered listener.
     *
     * @param action the interaction identifier
     */
    private void notifyInteraction(final String action) {
        if (interactionListener != null) {
            interactionListener.accept(action);
        }
    }

    /**
     * Displays a bundled candidate photo when available.
     *
     * @param displayName the candidate's name
     */
    private void displayPhoto(final String displayName) {
        picture.setIcon(null);
        picture.setText("No photo available");

        String filename = displayName.toLowerCase(Locale.ROOT)
                .replace(" ", "-") + ".jpg";

        URL resource = getClass().getResource(
                "/profile-photos/" + filename);

        if (resource != null) {
            ImageIcon original = new ImageIcon(resource);

            Image scaled = original.getImage().getScaledInstance(
                    PHOTO_SIZE, PHOTO_SIZE, Image.SCALE_SMOOTH);

            picture.setText("");
            picture.setIcon(new ImageIcon(scaled));
        }
    }

    /**
     * Displays a candidate preview.
     *
     * @param displayName the candidate's name
     * @param age the candidate's age
     * @param bioExcerpt the candidate's biography excerpt
     * @param interestText the candidate's interests
     * @param distanceText the candidate's distance
     */
    public void showCandidate(
            final String displayName,
            final int age,
            final String bioExcerpt,
            final String interestText,
            final String distanceText) {

        displayPhoto(displayName);
        name.setText(displayName + ", " + age);
        bio.setText(bioExcerpt);
        interests.setText("<html><center>Interests: " + interestText
                + "<br>" + distanceText + "</center></html>");

        openButton.setText("Open Profile");
        refreshButton.setText("Skip");

        openButton.setEnabled(true);
        passButton.setEnabled(true);
        likeButton.setEnabled(true);
        recommendLessButton.setEnabled(true);
        dislikeButton.setEnabled(true);
        refreshButton.setEnabled(true);
        retryButton.setVisible(false);
    }

    /**
     * Displays the result of a discovery request.
     *
     * @param model the discovery view model
     */
    public void displayDiscoveryResult(
            final DiscoveryViewModel model) {

        if (model.getCard().isPresent()) {
            DiscoveryViewModel.Card card = model.getCard().get();

            showCandidate(
                    card.getDisplayName(),
                    card.getAgeYears(),
                    card.getBioExcerpt().orElse("No bio available"),
                    String.join(", ", card.getInterestLabels()),
                    card.getDistanceLabel().orElse(
                            "Distance unavailable")
            );

        } else if (model.getStatus()
                == NextPreviewOutputData.Status.EMPTY) {
            displayEmptyFeed();

        } else {
            displayError(model.getMessage());
        }
    }

    /**
     * Displays an empty feed and allows the user to refresh.
     */
    public void displayEmptyFeed() {
        openButton.setText("Open Profile");
        refreshButton.setText("Refresh");

        name.setText("No more profiles available");
        bio.setText("");
        interests.setText("");
        picture.setText("");
        picture.setIcon(null);

        openButton.setEnabled(false);
        passButton.setEnabled(false);
        likeButton.setEnabled(false);
        recommendLessButton.setEnabled(false);
        dislikeButton.setEnabled(false);
        refreshButton.setEnabled(true);
        retryButton.setVisible(false);
    }

    /**
     * Displays an error and disables candidate interactions.
     *
     * @param message the error message
     */
    public void displayError(final String message) {
        name.setText("Unable to load profiles");
        bio.setText(message);
        interests.setText("");
        picture.setText("");
        picture.setIcon(null);

        openButton.setEnabled(false);
        passButton.setEnabled(false);
        likeButton.setEnabled(false);
        recommendLessButton.setEnabled(false);
        dislikeButton.setEnabled(false);
        refreshButton.setEnabled(false);
        retryButton.setVisible(false);
    }

    /**
     * Displays an error with an available retry action.
     *
     * @param message the error message
     */
    public void displayRetryableError(final String message) {
        displayError(message);

        retryButton.setEnabled(true);
        retryButton.setVisible(true);
    }

    /**
     * Enables or disables the interaction controls.
     *
     * @param enabled whether interactions should be enabled
     */
    public void setActionsEnabled(final boolean enabled) {
        openButton.setEnabled(enabled);
        passButton.setEnabled(enabled);
        likeButton.setEnabled(enabled);
        recommendLessButton.setEnabled(enabled);
        dislikeButton.setEnabled(enabled);
        refreshButton.setEnabled(enabled);
        retryButton.setEnabled(enabled);
    }

    /**
     * Registers the callback for user interactions.
     *
     * @param listener the interaction callback
     */
    public void setInteractionListener(
            final Consumer<String> listener) {
        this.interactionListener = listener;
    }

    /**
     * Creates a dialog displaying the candidate's full profile.
     *
     * @param model the full profile view model
     * @return the full profile dialog
     */
    public FullProfileDialog createDetailDialog(
            final DetailViewModel model) {

        return new FullProfileDialog(
                SwingUtilities.getWindowAncestor(this),
                model.getHeading(),
                model.getLines()
        );
    }
}
