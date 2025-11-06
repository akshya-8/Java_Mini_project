package socialapp;

import java.awt.*;
import java.io.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.ObjectOutputStream;

import javax.swing.*; 
import java.util.ArrayList;


@SuppressWarnings("serial")
public class SocialApp extends JFrame {
    private static final String DATA_FILE = "socialsphere.dat";
    private static ArrayList<User> users = new ArrayList<>();
    private User currentUser;

    private JPanel sidebar, mainPanel;
    private CardLayout cardLayout;

    private DefaultListModel<String> friendsModel = new DefaultListModel<>();
    private DefaultListModel<String> requestsModel = new DefaultListModel<>();
    private DefaultListModel<String> sendModel = new DefaultListModel<>();
    private DefaultListModel<String> allUsersModel = new DefaultListModel<>();

    private JList<String> friendsList = new JList<>(friendsModel);
    private JList<String> requestsList = new JList<>(requestsModel);
    private JList<String> sendList = new JList<>(sendModel);
    private JList<String> allUsersList = new JList<>(allUsersModel);

    public SocialApp() {
        setTitle("SocialSphere");
        setSize(850, 550);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        loadUsers(); // Load data from file on startup
        showLoginScreen();

        // Save data when window closes
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                saveUsers();
            }
        });
    }

    // LOGIN PAGE
    private void showLoginScreen() {
        getContentPane().removeAll();
        JPanel loginPanel = new GradientPanel(new Color(255, 182, 193), new Color(135, 206, 250));
        loginPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        JLabel title = new JLabel("💬 Welcome to SocialSphere");
        title.setFont(new Font("Comic Sans MS", Font.BOLD, 26));
        title.setForeground(Color.WHITE);

        JTextField username = new JTextField(15);
        username.setFont(new Font("Verdana", Font.PLAIN, 16));

        JButton loginBtn = new JButton("Login");
        JButton signupBtn = new JButton("Create Account");
        styleButton(loginBtn, new Color(65, 105, 225));
        styleButton(signupBtn, new Color(255, 105, 180));

        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridy = 0; gbc.gridwidth = 2; loginPanel.add(title, gbc);
        gbc.gridy++; gbc.gridwidth = 1; loginPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; loginPanel.add(username, gbc);
        gbc.gridx = 0; gbc.gridy++; gbc.gridwidth = 2; loginPanel.add(loginBtn, gbc);
        gbc.gridy++; loginPanel.add(signupBtn, gbc);

        loginBtn.addActionListener(e -> {
            String name = username.getText().trim();
            if (name.isEmpty()) return;
            for (User u : users) {
                if (u.getName().equalsIgnoreCase(name)) {
                    currentUser = u;
                    showDashboard();
                    return;
                }
            }
            JOptionPane.showMessageDialog(null, "User not found. Try creating a new account.");
        });

        signupBtn.addActionListener(e -> {
            String name = username.getText().trim();
            if (name.isEmpty()) return;
            for (User u : users) {
                if (u.getName().equalsIgnoreCase(name)) {
                    JOptionPane.showMessageDialog(null, "User already exists!");
                    return;
                }
            }
            User newUser = new User(name);
            users.add(newUser);
            saveUsers(); // Save immediately after new user is created
            currentUser = newUser;
            JOptionPane.showMessageDialog(null, "🎉 New account created for " + name + "!");
            showDashboard();
        });

        add(loginPanel);
        revalidate(); repaint();
    }

    // MAIN APP DASHBOARD
    private void showDashboard() {
        getContentPane().removeAll();
        setLayout(new BorderLayout());

        sidebar = new JPanel();
        sidebar.setBackground(new Color(44, 47, 51));
        sidebar.setLayout(new GridLayout(8, 1, 0, 10));

        JLabel profilePic = new JLabel("🧑‍🎨", JLabel.CENTER);
        profilePic.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        JLabel nameLabel = new JLabel(currentUser.getName(), JLabel.CENTER);
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 18));

        sidebar.add(profilePic);
        sidebar.add(nameLabel);

        JButton home = createSideButton("🏠 Dashboard");
        JButton friends = createSideButton("👫 Friends");
        JButton requests = createSideButton("💌 Requests");
        JButton sendReq = createSideButton("➕ Add Friend");
        JButton usersBtn = createSideButton("🌍 All Users");
        JButton logout = createSideButton("🚪 Logout");
        JButton deleteAcc = createSideButton("🗑️ Delete Account");

        
        sidebar.add(home);
        sidebar.add(friends);
        sidebar.add(requests);
        sidebar.add(sendReq);
        sidebar.add(usersBtn);
        sidebar.add(logout);
        sidebar.add(deleteAcc);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainPanel.add(createDashboardPanel(), "Dashboard");
        mainPanel.add(createFriendsPanel(), "Friends");
        mainPanel.add(createRequestsPanel(), "Requests");
        mainPanel.add(createSendPanel(), "Send");
        mainPanel.add(createUsersPanel(), "Users");

        home.addActionListener(e -> cardLayout.show(mainPanel, "Dashboard"));
        friends.addActionListener(e -> { updateLists(); cardLayout.show(mainPanel, "Friends"); });
        requests.addActionListener(e -> { updateLists(); cardLayout.show(mainPanel, "Requests"); });
        sendReq.addActionListener(e -> { updateLists(); cardLayout.show(mainPanel, "Send"); });
        usersBtn.addActionListener(e -> { updateLists(); cardLayout.show(mainPanel, "Users"); });
        logout.addActionListener(e -> {
            saveUsers();
            currentUser = null;
            showLoginScreen();
        });
        deleteAcc.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete your account permanently?",
                "⚠️ Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
            );

            if (confirm == JOptionPane.YES_OPTION) {
                // Remove current user from all friends and requests
                for (User u : users) {
                    u.getFriends().remove(currentUser);
                    u.getRequests().remove(currentUser);
                }

                // Remove from main list
                users.remove(currentUser);

                saveUsers();

                JOptionPane.showMessageDialog(this, "Your account has been deleted successfully.");

                currentUser = null;
                showLoginScreen();
            }
        });


        add(sidebar, BorderLayout.WEST);
        add(mainPanel, BorderLayout.CENTER);

        updateLists();
        revalidate();
        repaint();
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new GradientPanel(new Color(255, 192, 203), new Color(173, 216, 230));
        panel.setLayout(new BorderLayout());
        JLabel lbl = new JLabel("🌟 Hello, " + currentUser.getName() + "! Welcome to SocialSphere 🌟", JLabel.CENTER);
        lbl.setFont(new Font("Comic Sans MS", Font.BOLD, 24));
        lbl.setForeground(Color.WHITE);
        panel.add(lbl, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createFriendsPanel() {
        JPanel panel = createListPanel("👫 Your Friends", friendsList, new Color(224, 255, 255));
        return panel;
    }

    private JPanel createRequestsPanel() {
        JPanel panel = createListPanel("💌 Friend Requests", requestsList, new Color(255, 228, 225));
        JButton accept = new JButton("Accept");
        JButton reject = new JButton("Reject");
        styleButton(accept, new Color(144, 238, 144));
        styleButton(reject, new Color(255, 160, 122));
        JPanel btns = new JPanel();
        btns.add(accept);
        btns.add(reject);
        panel.add(btns, BorderLayout.SOUTH);

        accept.addActionListener(e -> {
            int idx = requestsList.getSelectedIndex();
            if (idx >= 0) {
                User from = currentUser.getRequests().get(idx);
                currentUser.acceptRequest(from);
                saveUsers();
                updateLists();
            }
        });

        reject.addActionListener(e -> {
            int idx = requestsList.getSelectedIndex();
            if (idx >= 0) {
                User from = currentUser.getRequests().get(idx);
                currentUser.rejectRequest(from);
                saveUsers();
                updateLists();
            }
        });
        return panel;
    }

    private JPanel createSendPanel() {
        JPanel panel = createListPanel("➕ Send Friend Request", sendList, new Color(255, 250, 205));
        JButton sendBtn = new JButton("Send Request");
        styleButton(sendBtn, new Color(255, 215, 0));
        panel.add(sendBtn, BorderLayout.SOUTH);

        sendBtn.addActionListener(e -> {
            int idx = sendList.getSelectedIndex();
            if (idx >= 0) {
                String selected = sendList.getSelectedValue().replace("👤 ", "").trim();
                for (User u : users) {
                    if (u.getName().equalsIgnoreCase(selected)) {
                        currentUser.sendRequest(u);
                        saveUsers();
                        break;
                    }
                }
                updateLists();
            }
        });

        return panel;
    }

    private JPanel createUsersPanel() {
        JPanel panel = createListPanel("🌍 All Users", allUsersList, new Color(240, 255, 240));
        return panel;
    }

    private JPanel createListPanel(String title, JList<String> list, Color bg) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(bg);
        JLabel lbl = new JLabel(title, JLabel.CENTER);
        lbl.setFont(new Font("Comic Sans MS", Font.BOLD, 22));
        lbl.setForeground(new Color(75, 0, 130));
        list.setFont(new Font("Verdana", Font.BOLD, 14));
        list.setForeground(Color.DARK_GRAY);
        panel.add(lbl, BorderLayout.NORTH);
        panel.add(new JScrollPane(list), BorderLayout.CENTER);
        return panel;
    }

    private JButton createSideButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Verdana", Font.BOLD, 14)); 
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(47, 49, 54));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(new Color(100, 149, 237)); }
            public void mouseExited(MouseEvent e) { btn.setBackground(new Color(47, 49, 54)); }
        });
        return btn;
    }

    private void styleButton(JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setFont(new Font("Verdana", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
    }

    private void updateLists() {
        friendsModel.clear();
        for (User u : currentUser.getFriends())
            friendsModel.addElement("💖 " + u.getName());

        requestsModel.clear();
        for (User u : currentUser.getRequests())
            requestsModel.addElement("📨 " + u.getName());

        sendModel.clear();
        for (User u : users)
            if (!u.equals(currentUser) && !currentUser.getFriends().contains(u))
                sendModel.addElement("👤 " + u.getName());

        allUsersModel.clear();
        for (User u : users)
            allUsersModel.addElement("🌟 " + u.getName());
    }

    // ----------------- FILE SAVE/LOAD -----------------
    @SuppressWarnings("unchecked")
    private void loadUsers() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(DATA_FILE))) {
            users = (ArrayList<User>) ois.readObject();
        } catch (Exception e) {
            users = new ArrayList<>();
        }
    }

    private void saveUsers() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(users);
        } catch (Exception e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    // Gradient background
    class GradientPanel extends JPanel {
        private Color c1, c2;
        public GradientPanel(Color c1, Color c2) { this.c1 = c1; this.c2 = c2; }
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            GradientPaint gp = new GradientPaint(0, 0, c1, getWidth(), getHeight(), c2);
            g2d.setPaint(gp);
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SocialApp().setVisible(true));
    }
}