package task1lw5.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class ActiveUsers implements Serializable {
    private static final long serialVersionUID = 1L;
    private List<User> users;
    
    public ActiveUsers() {
        users = new ArrayList<>();
    }
    
    public void add(User user) {
        if (!contains(user)) {
            users.add(user);
        }
    }
    
    public boolean contains(User user) {
        return users.contains(user);
    }
    
    public boolean isEmpty() {
        return users.isEmpty();
    }
    
    public int size() {
        return users.size();
    }
    
    public User get(int index) {
        return users.get(index);
    }
    
    public List<User> getUsers() {
        return new ArrayList<>(users);
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (User u : users) {
            sb.append(u).append("\n");
        }
        return sb.toString();
    }
}
