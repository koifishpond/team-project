# Group 13 Dating App

**Domain:** Local dating and matchmaking.

Group 13's Java Swing app lets people create an account, browse recommended profiles, manage matches, and chat with people they have matched with. Explore shows one profile at a time and respects both people's deal-breakers. The main app saves accounts, match and block records, and messages in local JSON files. Explore has a separate demo with sample profiles.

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
| MM-2 | As a user, I want future recommendations to reflect the profiles I like, pass or explicitly dislike so that the feed becomes more relevant to me. | The Explore demo accepts Pass and Like and uses them to update recommendations. Explicit Dislike and stronger feedback from a confirmed match are implemented in the use-case layer and need app wiring on this branch. | Mike Chen |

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

The team successfully called the live API in a separate Swing test. Its Toronto–Mississauga example displayed **Within 30 km**. The checked-in `ExploreDemo` uses bundled city coordinates so it can run offline. The main app currently launches account, Matches and Chat screens. Explore runs in its own demo.

## Run the app and demos

Use **JDK 11** and Maven. Import `pom.xml` as a Maven project in IntelliJ IDEA and select JDK 11 for the project. From the project root, run `mvn verify` to build and test the project. In IntelliJ, run the class for the flow you want to try.

| Entry point | What to try |
| --- | --- |
| `Main` | Create a sample account or sign in. Choose **Texting** to open Matches. Select an active match and choose **Open chat**. The app loads `profiles.json`, `matches.json` and `chats.json` from the working directory. Profiles are saved when the window closes. A fresh directory starts without matches. |
| `ExploreDemo` | Taylor appears first. Choose **Open Profile**, dismiss the details and select **Pass**. Casey appears next. To try Like, pass on Casey and like Morgan. This demo uses sample profiles and in-memory feedback. |
| `app.ManageMatchesDemo` | Select a sample match, choose **Open chat**, and send a message. You can also return to Matches and try Unmatch or Block. The demo's matches and messages reset when it closes. |

### Try chat persistence with sample accounts

1. Run `Main` with a fresh working directory. Create two sample accounts, then close the window so the app writes `profiles.json`.
2. In the same directory, create `matches.json` using the two accounts' `userId` values from `profiles.json`. The IDs below are examples. Keep the `blocks` array empty for this demo.

   ```json
   {
     "matches": [
       {
         "firstUserId": 100000000,
         "secondUserId": 100000001,
         "matchedAt": "2026-12-01T18:00:00Z",
         "active": true
       }
     ],
     "blocks": []
   }
   ```

3. Launch `Main` from that directory again, sign in, and choose **Texting → Open chat** for the sample match. Send a message, restart the app, and reopen the conversation to see the saved message.
