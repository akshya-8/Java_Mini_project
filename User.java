package socialapp;

import javax.swing.*;

import java.io.Serializable;
import java.util.ArrayList;

class User implements Serializable {
    private static final long serialVersionUID = 1L;
    private String name;
    private ArrayList<User> friends = new ArrayList<>();
    private ArrayList<User> requests = new ArrayList<>();

    public User(String name) { this.name = name; }
    public String getName() { return name; }
    public ArrayList<User> getFriends() { return friends; }
    public ArrayList<User> getRequests() { return requests; }

    public void sendRequest(User to) {
        if (to == this) {
            JOptionPane.showMessageDialog(null, "You can’t send a request to yourself!");
            return;
        }
        if (friends.contains(to)) {
            JOptionPane.showMessageDialog(null, to.getName() + " is already your friend.");
            return;
        }
        if (!to.requests.contains(this)) {
            to.requests.add(this);
            JOptionPane.showMessageDialog(null, "✅ Friend request sent to " + to.getName());
        } else {
            JOptionPane.showMessageDialog(null, "Request already sent!");
        }
    }

    public void acceptRequest(User from) { 
        if (requests.contains(from)) {
            requests.remove(from);
            friends.add(from);
            from.friends.add(this);
            JOptionPane.showMessageDialog(null, "🎉 You and " + from.getName() + " are now friends!");
        }
    }

    public void rejectRequest(User from) {
        if (requests.contains(from)) {
            requests.remove(from);
            JOptionPane.showMessageDialog(null, "❌ Friend request rejected.");
        }
    }
}