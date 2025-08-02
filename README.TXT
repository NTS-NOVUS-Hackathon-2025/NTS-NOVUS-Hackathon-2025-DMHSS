Overview
This is a Java Swing desktop application combining:

A supportive chatbot that interacts with users, providing responses based on input text.

An incident tracker that allows users to log mental health-related incidents and view statistics.

Components
GUI Setup

The main window (JFrame) contains a JTabbedPane with two tabs:

Chatbot tab: Chat interface where the user sends messages and gets replies.

Incident Tracker tab: Allows users to select incident types, log incidents, and view history & statistics.

Chatbot Panel

A non-editable JTextArea (chatArea) displays conversation.

A JTextField (inputField) for user input.

A JButton (sendButton) to send messages.

When a user types and sends a message, it appends their text to the chat area and then calls an AI API to get a reply asynchronously.

Incident Tracker Panel

A JComboBox dropdown to select incident types (e.g., Depression, Anxiety, Suicidal Thoughts).

A JButton to log the selected incident.

A non-editable JTextArea to show the incident history with timestamps.

A JLabel to show aggregated counts of incidents logged so far.

How it Works Step-by-Step
1. User Sends Message to Chatbot
User enters text in the input field and clicks "Send" or presses Enter.

The app appends "You: <message>" to the chat area.

The input field and send button are temporarily disabled to prevent multiple requests.

The method getAIResponse(String prompt) is called, which sends the prompt to a Google Generative Language API endpoint asynchronously.

When the API response arrives, the app:

Parses the JSON response to extract the chatbot's reply.

Appends "Bot: <reply>" to the chat area.

Re-enables the input field and send button for further interaction.

2. Calling the AI API
The program constructs a JSON payload containing the user’s message.

It sends an HTTP POST request asynchronously to the Gemini AI model endpoint, using your API key.

The response JSON is parsed manually (via string manipulation) to extract the chatbot's textual reply.

If an error occurs or the API returns an error, a corresponding message is shown in the chat.

3. Logging an Incident
The user selects an incident type from the dropdown in the Incident Tracker tab.

Clicking "Log Incident" will:

Validate that a valid incident type was selected.

Increment the count for that incident in a HashMap.

Append a timestamped log entry in the incident history area.

Update the incident stats label with the latest counts.

Show a success message dialog.

4. Incident Statistics
Incident counts are shown live at the bottom of the Incident Tracker tab.

The stats are updated each time a new incident is logged.

Counts are displayed in a simple HTML formatted string for readability.

Summary
Chatbot: User interacts via text, which is sent to Google’s AI to generate supportive responses.

Incident Tracker: Users can report mental health-related incidents, track counts, and view history.

Asynchronous API calls: The chatbot response is fetched without freezing the UI.

GUI: Simple, clean tabbed interface separating chatbot and incident tracking.