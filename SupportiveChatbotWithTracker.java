import javax.swing.*;
import java.awt.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class SupportiveChatbotWithTracker {

    private JFrame frame = new JFrame("SafeNest Supportive Chatbot + Incident Tracker");

    private JTextArea chatArea = new JTextArea();
    private JTextField inputField = new JTextField();
    private JButton sendButton = new JButton("Send");

    private JComboBox<String> incidentTypeCombo;
    private JButton logIncidentButton = new JButton("Log Incident");
    private JTextArea incidentHistoryArea = new JTextArea();
    private JLabel incidentStatsLabel = new JLabel();

    private Map<String, Integer> incidentCounts = new HashMap<>();

    private final String API_KEY = "AIzaSyDJI1RpY_srSKQv-Wufazed6FRmvMEfZaA"; 

    public SupportiveChatbotWithTracker() {
        frame.setSize(700, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        JTabbedPane tabs = new JTabbedPane();

        JPanel chatbotPanel = createChatbotPanel();
        JPanel incidentTrackerPanel = createIncidentTrackerPanel();

        tabs.addTab("Chatbot", chatbotPanel);
        tabs.addTab("Incident Tracker", incidentTrackerPanel);

        frame.add(tabs, BorderLayout.CENTER);
        frame.setVisible(true);

        chatArea.append("Bot: Hi there! I'm here to support you. How are you feeling today?\n");
    }

    private JPanel createChatbotPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setBackground(new Color(30, 30, 30));
        chatArea.setForeground(Color.WHITE);
        panel.add(new JScrollPane(chatArea), BorderLayout.CENTER);

        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.setBackground(new Color(100, 100, 100));
        inputField.setBackground(new Color(180, 180, 180));
        inputField.setForeground(Color.BLACK);
        sendButton.setBackground(new Color(120, 120, 120));
        sendButton.setForeground(Color.WHITE);

        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);
        panel.add(inputPanel, BorderLayout.SOUTH);

        sendButton.addActionListener(e -> sendMessage());
        inputField.addActionListener(e -> sendMessage());

        return panel;
    }

    private JPanel createIncidentTrackerPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(50, 50, 50));

        String[] incidentTypes = {
                "Select Incident Type",
                "Depression",
                "Anxiety",
                "Bullying",
                "Stress",
                "Suicidal Thoughts",
                "Other"
            };
        incidentTypeCombo = new JComboBox<>(incidentTypes);

        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Incident Type:"));
        topPanel.add(incidentTypeCombo);
        topPanel.add(logIncidentButton);
        panel.add(topPanel, BorderLayout.NORTH);

        incidentHistoryArea.setEditable(false);
        incidentHistoryArea.setLineWrap(true);
        incidentHistoryArea.setWrapStyleWord(true);
        panel.add(new JScrollPane(incidentHistoryArea), BorderLayout.CENTER);

        incidentStatsLabel.setForeground(Color.WHITE);
        incidentStatsLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        panel.add(incidentStatsLabel, BorderLayout.SOUTH);

        logIncidentButton.addActionListener(e -> logIncident());

        return panel;
    }

    private void sendMessage() {
        String message = inputField.getText().trim();
        if (message.isEmpty()) {
            return;
        }

        chatArea.append("You: " + message + "\n");
        inputField.setText("");
        sendButton.setEnabled(false);
        inputField.setEditable(false);

        getAIResponse(message).thenAccept(reply -> {
            SwingUtilities.invokeLater(() -> {
                chatArea.append("Bot: " + reply + "\n");
                sendButton.setEnabled(true);
                inputField.setEditable(true);
                inputField.requestFocusInWindow();
            });
        });
    }

    private CompletableFuture<String> getAIResponse(String prompt) {
    String endpoint = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + API_KEY;

    String jsonBody = "{"
            + "\"contents\":[{"
            + "\"parts\":[{"
            + "\"text\":\"" + escapeJson(prompt) + "\""
            + "}]"
            + "}]"
            + "}";

    HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(endpoint))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
            .build();

    HttpClient client = HttpClient.newHttpClient();

    return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
            .thenApply(response -> {
                if (response.statusCode() == 200) {
                    String body = response.body();

                    try {
                        // Locate "candidates"
                        int candidatesIndex = body.indexOf("\"candidates\"");
                        if (candidatesIndex == -1) return "No candidates found in response.\nRaw: " + body;

                        // Locate "content" after "candidates"
                        int contentIndex = body.indexOf("\"content\"", candidatesIndex);
                        if (contentIndex == -1) return "No content found in response.\nRaw: " + body;

                        // Locate "parts" inside "content"
                        int partsIndex = body.indexOf("\"parts\"", contentIndex);
                        if (partsIndex == -1) return "No parts found in response.\nRaw: " + body;

                        // Locate "text" inside "parts"
                        int textIndex = body.indexOf("\"text\"", partsIndex);
                        if (textIndex == -1) return "No text found in response.\nRaw: " + body;

                        // Extract value of "text"
                        int colonIndex = body.indexOf(":", textIndex);
                        int startQuote = body.indexOf("\"", colonIndex);
                        int endQuote = body.indexOf("\"", startQuote + 1);

                        if (startQuote == -1 || endQuote == -1) 
                            return "Malformed text field.\nRaw: " + body;

                        String textValue = body.substring(startQuote + 1, endQuote);

                        // Unescape common escape sequences:
                        textValue = textValue.replace("\\n", "\n")
                                             .replace("\\\"", "\"")
                                             .replace("\\\\", "\\");

                        return textValue;

                    } catch (Exception ex) {
                        return "Error parsing AI response: " + ex.getMessage() + "\nRaw: " + body;
                    }
                } else {
                    return "API error: " + response.statusCode();
                }
            })
            .exceptionally(e -> "Request failed: " + e.getMessage());
}


    private String escapeJson(String text) {
        return text.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r");
    }

    private void logIncident() {
        String selectedType = (String) incidentTypeCombo.getSelectedItem();

        if (selectedType == null || selectedType.equals("Select Incident Type")) {
            JOptionPane.showMessageDialog(frame, "Please select an incident type to log.", "Oops!", JOptionPane.ERROR_MESSAGE);
            return;
        }

        incidentCounts.put(selectedType, incidentCounts.getOrDefault(selectedType, 0) + 1);

        String timestamp = java.time.LocalDateTime.now().toString();
        incidentHistoryArea.append(String.format("[%s] Incident logged: %s%n", timestamp, selectedType));

        updateIncidentStats();

        JOptionPane.showMessageDialog(frame, "Incident logged successfully. Thank you!", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void updateIncidentStats() {
        StringBuilder stats = new StringBuilder("<html><b>Incident Counts:</b><br>");
        for (Map.Entry<String, Integer> entry : incidentCounts.entrySet()) {
            stats.append(entry.getKey()).append(": ").append(entry.getValue()).append("<br>");
        }
        stats.append("</html>");
        incidentStatsLabel.setText(stats.toString());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SupportiveChatbotWithTracker::new);
    }
}
