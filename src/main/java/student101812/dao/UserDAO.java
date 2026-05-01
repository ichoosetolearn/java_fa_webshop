package student101812.dao;

import student101812.beans.User;

public interface UserDAO {
    boolean register(User user);
    User findByEmail(String email);
}
