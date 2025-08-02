import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class SupportiveChatbot {
    JFrame frame = new JFrame("SafeNest Supportive Chatbot");
    JTextArea chatArea = new JTextArea();
    JTextField inputField = new JTextField();
    JButton sendButton = new JButton("Send");

    public SupportiveChatbot() {
        frame.setSize(600, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        // Set dark grey background for the main content pane
        frame.getContentPane().setBackground(new Color(50, 50, 50)); // dark grey

        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setBackground(new Color(30, 30, 30));  // even darker chat area bg
        chatArea.setForeground(Color.WHITE);            // white text for readability
        frame.add(new JScrollPane(chatArea), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(new Color(100, 100, 100)); // grey messaging bar background
        bottomPanel.add(inputField, BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);
        frame.add(bottomPanel, BorderLayout.SOUTH);

        // Style inputField and button for consistency
        inputField.setBackground(new Color(180, 180, 180));
        inputField.setForeground(Color.BLACK);

        sendButton.setBackground(new Color(120, 120, 120));
        sendButton.setForeground(Color.WHITE);

        sendButton.addActionListener(e -> sendMessage());
        inputField.addActionListener(e -> sendMessage());

        frame.setVisible(true);
    }

    private void sendMessage() {
        String userMessage = inputField.getText().trim();
        if (userMessage.isEmpty()) return;

        chatArea.append("You: " + userMessage + "\n");
        inputField.setText("");

        String botReply = getSupportiveResponse(userMessage.toLowerCase());
        chatArea.append("Bot: " + botReply + "\n");
    }

    private String getSupportiveResponse(String message) {
        if (message.contains("sad") || message.contains("depressed") || message.contains("unhappy") || message.contains("down")) {
            return "I'm really sorry you're feeling this way. Remember, you're not alone — I'm here to listen.";
        } else if (message.contains("stress") || message.contains("anxious") || message.contains("worried")) {
            return "Stress can be tough. Try taking deep breaths and taking small breaks. You’re doing your best.";
        } else if (message.contains("help") || message.contains("support")) {
            return "It's okay to ask for help. Talking to friends, family, or a professional can really make a difference.";
        } else if (message.contains("hello") || message.contains("hi")) {
            return "Hello! How are you feeling today?";
        } else if (message.contains("thank")) {
            return "You're very welcome! I'm here whenever you need to talk.";
        } else if (message.contains("bye") || message.contains("goodbye")) {
            return "Take care! Remember, you're stronger than you think.";
        } else {
            return "Sorry i didn't understant what you meant.";
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SupportiveChatbot::new);
    }
}
