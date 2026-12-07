# Group 13 Dating App

**Domain:** Local dating and matchmaking.

Group 13's Java Swing app lets people create an account, edit their
preferences, browse recommended profiles, manage matches, and chat
with people they have matched with. Explore shows one profile at a
time and respects both people's deal-breakers. Reciprocal Likes
automatically create a mutual match, allowing both users to open a
conversation. The main application saves accounts, preferences,
Explore feedback, matches, blocks, and messages in local JSON files.

The integrated demonstration uses prepared sample accounts, profile
pictures, existing matches, and conversation history to demonstrate
how the application's features work together.

## Account and profile

### User stories

| ID | User story | Scope | Lead |
| --- | --- | --- | --- |
| PC-1 |As a user, I want to be able to register and create a new account Using my own username, password, email, and phone number, so that I can use the dating app with a private account| MVP a Create Account screen that takes in username, password, email, and phone as input and stores it in a database| Simba Zhou| 
| PC-2 |As a user, I want to be able to login to the account that I have created so that I can access the services that the dating app provides| MVP a Login screen that takes in username and password as input and verifies if the password and username match the one stored in the database| Simba Zhou| 
| PC-3 |As a user, I want to be able to retrieve access to my account if I forget my login credentials, so that I can still access my account| MVP a Reset Password screen that takes in username and phone number as input, checks if they match in the database; and if they do, allow the user to input a new password | Simba Zhou| 

### Use case: Create a new Profile

**Related story:** PC-1

**Primary actor:** User without an associated profile

**Lead:** Simba Zhou

**Preconditions:** The User inputs a valid non-empty username, password, email, and phone number, and the username, email, and phone number is not already recorded in the database

**Trigger:** The User clicks on the create profile button

**Success outcome:** The Profile gets saved in the database and a userid is assigned to the Profile, and the User gets a prompt that their Profile has been created

**Main success scenario**
1. The User inputs the fields and submits them through the create profile button
2. The system checks if the fields are empty
3. The system checks if the fields are invalid i.e. letters in phone number
4. The system checks if username, email, or phone number is already in saved in another profile in the databse
5. The system confirms that this is a valid Profile, saves it to the database, and informs the user that their profile has been created

**MVP acceptance criteria**

- All Profiles has distinct userIDs, as well as username, Email, and Phone number
- Profiles can be created and the user can login with their username and password
- if invalid fields are passed, they are all caught by exceptions or statements in the code

## Matchmaking

### User stories

| ID | User story | Scope | Lead |
| --- | --- | --- | --- |
| MM-1 | As a user, I want to receive a recommended profile that satisfies both mine and a potential partner's preferences and deal-breakers, so that I can find a potential match without browsing unsuitable profiles. | MVP: deterministic candidate selection and a displayed preview. | Mike Chen |
| MM-2 | As a user, I want future recommendations to reflect the profiles I like, pass or explicitly dislike so that the feed becomes more relevant to me. | MVP: Like, Pass, Recommend Less and Dislike feedback integrated into the main application's Explore interface, with additional feedback from confirmed mutual matches. | Mike Chen |
### Use case: Receive a potential-match recommendation

**Related stories:** MM-1, MM-2

**Primary actor:** Signed-in user

**Lead:** Mike Chen

**Preconditions:** The user has an active, published profile and an authenticated session.

**Trigger:** The user opens Explore.

**Success outcome:** The user sees one eligible candidate's preview.

**Main success scenario**

1. The user opens Explore.
2. The app checks that the viewer's session and profile are available.
3. The app filters out unavailable profiles, profiles blocked in either direction, and profiles that fail either person's deal-breakers.
4. The viewer sees one eligible recommendation, chosen using their stated preferences for interests, distance and age, along with accepted feedback.
5. The viewer can open the profile to see more public details, pass on it, or like it. Explore asks for the next recommendation after it accepts a Pass or Like.

**Extensions**

- If nobody qualifies, Explore shows an empty-feed message.
- If a profile becomes unavailable after it appears, Explore rejects an attempt to open or like that card.
- If a Pass or Like fails temporarily, the viewer can retry it from the same card.

**MVP acceptance criteria**

- Blocks and hard preferences are enforced in both directions. Unknown data required by a hard preference prevents selection.
- Ranking is viewer-oriented and deterministic; equal scores use a stable profile-ID tie-breaker. Missing optional fields have defined fallbacks.
- The request produces one preview, an empty-feed result or an actionable error. The Swing interface remains responsive.

## Explore and profile interaction

### User stories

| ID | User story | Scope | Lead |
| --- | --- | --- | --- |
| EX-1 | As a user, I want to browse recommended profiles and open their full details so that I can make informed decisions about potential matches. | MVP: interactive profile previews and a full-profile dialog. | Hayden |
| EX-2 | As a user, I want to like or pass on recommended profiles so that I can express my interest and form mutual matches. | MVP: Like and Pass controls, automatic mutual-match creation, and integration with Matches and Chat. | Hayden |
| EX-3 | As a user, I want to provide additional feedback on recommendations so that future recommendations better reflect my preferences. | MVP: Recommend Less and Dislike controls connected to the matchmaking system. | Hayden |

### Use case: Explore profiles and form a mutual match

**Related stories:** EX-1, EX-2, EX-3

**Primary actor:** Signed-in user with a published profile

**Lead:** Hayden

**Preconditions:** The user is authenticated and has completed and published their profile preferences.

**Trigger:** The user selects Matching from the home screen.

**Success outcome:** The user can interact with recommended profiles and form a mutual match when both users like each other.

**Main success scenario**

1. The user opens Explore from the home screen.
2. The system displays an eligible recommended profile.
3. The user opens the full profile to view additional public information.
4. The user returns to Explore and selects Like.
5. The system records the feedback and checks for reciprocal interest.
6. If both users have liked each other, the system creates and persists a single mutual match.
7. Both users can access the match through Texting and open a conversation.

**Extensions**

- The user selects Pass, Recommend Less, Dislike, or Skip instead of Like.
- If no eligible candidates remain, the system displays an empty-feed message.
- If saving a mutual match fails temporarily, the user can retry without creating a duplicate match.
- If the user logs out, the Explore session is closed and a new session is established for the next signed-in account.

**MVP acceptance criteria**

- Explore is accessible from the main application.
- Recommendations and interactions are associated with the active account.
- Profile interactions are delivered to the matchmaking system.
- Pending Likes are retained when switching accounts during the same application run.
- Reciprocal Likes create exactly one persistent match.
- Completed matches are accessible through Matches and Chat.
- Temporary storage failures support retry without duplicate matches.

### Application screenshots

**Preference management**

![Edit Preferences](docs/images/edit-preferences.png)

**Recommended profile**

![Recommended Profile](docs/images/explore-preview.png)

**Full-profile dialog**

![Full Profile](docs/images/explore-full-profile.png)

**Empty-feed state**

![Empty Feed](docs/images/explore-empty-feed.png)

## Manage matches

### User stories

| ID | User story | Scope | Lead |
| --- | --- | --- | --- |
| RM-1 | As a user, I want to see the list of the people I have matched with, so that I can choose who to talk to. | MVP: a Matches screen listing each active match's display name and match date, with an empty state when there are no matches | Sarah Aslam |
| RM-2 | As a user, I want to open a conversation with one of my matches, so that I can start or continue talking. | MVP: selecting a match opens the chat log | Sarah Aslam |
| RM-3 | As a user, I want to unmatch someone, so that they no longer appear in my matches. | MVP: an unmatch control with a confirmation step; the match is removed for both users | Sarah Aslam |
| RM-4 | As a user, I want to block someone, so that they can never contact me again. | MVP: a block control with a confirmation step; the block is stored and respected | Sarah Aslam |

### Use Case: Review and Manage Matches

**Related Stories:** RM-1, RM-2, RM-3, RM-4

**Primary Actor:** Signed-in user with at least one match

**Lead:** Sarah Aslam

**Preconditions:** The user is logged in and has a profile.

**Trigger:** The user opens Matches screen.

**Success outcome:** The user sees their active matches and can open a conversation, unmatch, or block any of them.

**Main Success Scenario**
1. The user opens the Matches screen.
2. The system loads the user's active matches, not including anyone that is unmatched or blocked (by either user).
3. The system displays each match's name and match date. Matches with messages appear first, ordered by most recent message. The remaining matches appear newest first by match date.
4. The user selects a match and chooses to open the conversation.
5. The system opens their chat log which shows previous message history.

**Extensions**
- 2a. The user has no active matches - an empty state ("No matches yet") is displayed.
- 4a. The user chooses Unmatch:
  - system asks user to confirm
  - system ends match for both users and removes from both match lists
- 4b. The user chooses Block
    - system asks user to confirm.
    - system records who blocked whom and removes the match from both lists
    - neither users can send new messages in that conversation.
- 4c. The match was ended by another user while the list was open: the system shows a message and list is refreshed.

**MVP acceptance criteria**
- Only active matches appear; unmatched and blocked users never do. 
- Unmatch and block need confirmation to take effect.
- A user cannot start or continue a chat with someone they have unmatched or blocked, or who has unmatched or blocked them.
- Blocks are stored.
- The list shows an empty state when there are no matches, Swing interface remains responsive.

**Screenshots**

![Matches list with a match selected](docs/images/matches-list.png)
![Block asks for confirmation](docs/images/matches-block-confirm.png)
![After blocking, the match is removed](docs/images/matches-after-block.png)

## Chat

### User stories

| ID | User story | Scope | Lead |
| --- | --- | --- | --- |
| CH-1 | As a user, I want to receive and view messages from someone I've matched with, so that I can read our conversation. | MVP: open an active match's conversation and view saved messages in chronological order. | Raymond |
| CH-2 | As a user, I want to send text messages to someone I've matched with, so that we can communicate through text. | MVP: send non-empty text in an active match's conversation and save it locally for reload; no networking or real-time messaging. | Raymond |

### Use case: Chat with a matched user

**Related stories:** CH-1, CH-2

**Primary actor:** Signed-in user with an active match

**Lead:** Raymond

**Preconditions:** The user is signed in, both participants have profiles, and their match is active and neither has blocked the other.

**Trigger:** The user opens the conversation for a matched user.

**Success outcome:** The user can view the conversation's saved messages in chronological order and send a non-empty text message that is saved locally and reloadable.

**Main success scenario**

1. The user selects an active match and opens that matched user's conversation.
2. The system verifies that the selected match is active; access is denied for inactive or unknown matches.
3. The system loads the conversation's saved messages and presents them in chronological order.
4. The user enters text and submits the message.
5. The system rejects an empty or whitespace-only message and shows a meaningful validation error.
6. The system saves a valid non-empty message locally and reloads it in the conversation history.

**MVP acceptance criteria**

- The conversation is available only for active, unblocked matches; inactive and unknown matches cannot be opened.
- Saved messages are displayed in chronological order after save and reload.
- Empty and whitespace-only messages are rejected without being saved.
- Sent messages are saved locally and remain available after the application is reloaded.
- Invalid match access and message-save failures produce meaningful errors.
- The feature does not claim to provide networking or real-time messaging.

**Screenshots**

![Chat with a matched user](docs/images/chat-conversation.png)

## Domain entities

| Entity | Instance fields | Relevant methods |
| --- | --- | --- |
| `Profile` | User ID, username, password, email, phone number | `getUserId()`, `getUsername()`, `setNewPassword(...)` and `restore(...)` support account identity and recovery. |
| `DiscoveryProfile` | Profile ID, revision, discovery status, and `ProfileFields` containing display details and preferences | `matchingOn(date)` returns the information used to select candidates. `publicOn(date)` returns the preview details. |
| `PartnerPreferences` | Audience mode, accepted genders, preferred interests, age preference, distance preference | `getAudience()`, `getAcceptedGenders()`, `getPreferredInterestTags()`, `getAgePreference()` and `getDistancePreference()` expose the saved preferences. |
| `Match` | Both participants' user IDs, match timestamp, active status | `involves(userId)` and `getOtherUserId(userId)` identify participants. `isActive()` checks the match state and `end()` ends it. |
| `ChatConversation` | Both participants' user IDs and message history | `containsUser(userId)` checks membership. `addMessage(...)` appends a participant's message and `getHistory()` returns the conversation history. |

## External API

Open-Meteo geocodes the cities used in Explore. `OpenMeteoGeocodingDataAccess` sends a city name and country code and reads the city's latitude and longitude. Explore uses the calculated distance for distance limits, ranking, and the approximate distance on the profile card. [Open-Meteo Geocoding API documentation](https://open-meteo.com/en/docs/geocoding-api)

`Main` looks up the supported Ontario city centres before starting Swing. It reuses the last verified city coordinates in `build/explore-demo/geocoding-cache.properties` when a lookup fails, then falls back to bundled centres for cities absent from the cache. The same straight-line distance feeds selection, the card, and full profile. Distance is unavailable when either profile has no city.

Set the VM option `-Dteam.project.offline=true` to skip live requests. For a cold offline comparison, use a fresh working directory with the same sample account and preference files and no geocoding cache.

In a signed-in Toronto–Mississauga rehearsal, both the card and full profile displayed **Within 30 km** after a successful live lookup and **Within 25 km** on a cold offline run.

## Run the application

Use **JDK 11** and Maven. Import `pom.xml` as a Maven project in IntelliJ IDEA and select JDK 11 for the project.

From the project root, run `mvn verify` to build and test the project.

Run `src/main/java/Main.java` to launch the integrated application. Ensure that the working directory is the project root so that the application can load and save its local JSON files.

| Entry point | Description |
| --- | --- |
| `Main` | Complete integrated application, including account management, preferences, recommendations, Explore, mutual matching, match management and messaging. |
| `ExploreDemo` | Standalone Explore demonstration using sample profiles. |
| `app.ManageMatchesDemo` | Standalone demonstration of match management and messaging using temporary sample data. |

### Integrated application demonstration

[Download the prepared demonstration package](https://github.com/koifishpond/team-project/releases/tag/v1.0-demo)

The package includes the application source code, five prepared
sample accounts, profile pictures, existing matches, conversation
history, and utilities for resetting the demonstration.

Extract the ZIP, open the extracted project in IntelliJ IDEA,
and run `Main.java` using JDK 11.

#### Demo accounts

| Profile | Username | Password |
| --- | --- | --- |
| Alex Morgan | `alex` | `Demo2026!` |
| Hayden | `hayden` | `Demo2026!` |
| Nikki Freeman | `nikki` | `Demo2026!` |
| Bob Burger | `bob` | `Demo2026!` |
| Anna Banana | `anna` | `Demo2026!` |

Alex Morgan is the primary account used throughout the demonstration.

#### Initial demonstration state

- Alex initially has a preference for female candidates.
- Alex and Nikki have compatible preferences.
- Nikki has already liked Alex, but a mutual match has not yet been established.
- Hayden becomes eligible when Alex expands his preferences to include male candidates.
- Alex has existing mutual matches with Bob and Anna.
- Alex and Bob have an existing conversation.

#### 1. Account management

1. Run `Main.java`.
2. Create a new account to demonstrate account registration.
3. Demonstrate login and account management functionality.
4. Log into the prepared Alex account.

#### 2. Preference management and recommendations

1. Select **Edit Preference** from the home screen.
2. Review Alex's personal information, location and matching preferences.
3. Save the preferences and return to the home screen.
4. Open **Matching** to view Nikki's recommended profile.
5. Observe the candidate's profile information and approximate distance.

#### 3. Explore and mutual matching

1. Return to the home screen and open **Edit Preference**.
2. Expand Alex's matching preferences to include both male and female candidates.
3. Save the preferences, log out and log back into Alex to establish a new discovery session.
4. Open **Matching** and observe that Hayden is now an eligible recommendation.
5. Review the available interaction controls: Like, Pass, Skip, Recommend Less and Dislike.
6. Pass on Hayden's profile to continue to Nikki.
7. Select **Open Profile** to view Nikki's additional public information, including location and relationship intent.
8. Return to Explore and select **Like**.
9. Observe the empty-feed state and the option to refresh when no eligible candidates remain.
10. Return to the home screen and select **Texting**.
11. Verify that Nikki has been added to Alex's existing matches alongside Bob and Anna.

The reciprocal Likes between Alex and Nikki automatically create a mutual match that is available to both users through Matches and Chat.

#### 4. Manage matches

1. Open Alex's match list.
2. Verify that Bob, Anna and Nikki are present.
3. Select Nikki and demonstrate the Unmatch functionality, including its confirmation step.
4. Select Anna and demonstrate the Block functionality, including its confirmation step.
5. Verify that the ended matches are removed from the active match list.
6. Switch accounts as needed to demonstrate that match removal and blocking are respected by both participants.

#### 5. Messaging and persistence

1. Return to Alex's account and open the conversation with Bob.
2. Review the existing conversation history.
3. Send a new message.
4. Log out and sign into Bob's account.
5. Open the conversation with Alex and send a reply.
6. Close and restart the application using the same working directory.
7. Verify that the conversation history, saved preferences and updated match records persist.

### Resetting the demonstration

The prepared demonstration package contains a `demo-reset/` directory with the original JSON files.

Close the application before restoring the demo data.

**Windows:** Run `RESET-DEMO.bat` from the packaged project directory.

**macOS/Linux:** Run the following command from the packaged project root:

```bash
cp demo-reset/*.json .
```

Restart the application to return to the original demonstration state.

The demonstration should be reset between rehearsals, but not between individual presenters during the integrated walkthrough.

The prepared demonstration data is distributed separately from the source repository. Running the repository without these files requires creating accounts and publishing preferences manually.

### Persistence

- `profiles.json`: registered accounts.
- `matches.json`: matches, match status and blocks.
- `chats.json`: conversation history.
- `preferences.json`: saved preferences, including an optional stable city code such as `TORONTO`. Older records can omit the code. Saved preferences are republished to Explore at startup.
- `discovery.json`: saved Explore Likes and Dislikes.
