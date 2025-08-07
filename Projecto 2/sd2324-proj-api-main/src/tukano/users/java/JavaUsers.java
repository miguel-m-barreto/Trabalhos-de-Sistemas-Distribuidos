package tukano.users.java;


import tukano.Client_Factory;
import tukano.api.User;
import tukano.api.java.Result;
import tukano.api.java.Result.ErrorCode;
import tukano.api.java.Users;
import tukano.persistence.Hibernate;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;


public class JavaUsers implements Users {
    private static Logger Log = Logger.getLogger(JavaUsers.class.getName());
    private final Hibernate h = Hibernate.getInstance();
    private Client_Factory client_Factory;

    public JavaUsers() {
        this.client_Factory = new Client_Factory();
    }

    @Override
    public Result<String> createUser(User user) {
        Log.info("createUser : " + user);

        if (user.userId() == null || user.pwd() == null || user.displayName() == null || user.email() == null) {
            Log.info("User object invalid.");
            return Result.error(ErrorCode.BAD_REQUEST);
        }

        List<User> u = h.jpql(String.format("SELECT u FROM User u WHERE u.userId = \"%s\"", user.getUserId()), User.class);

        if (!u.isEmpty()) {
            Log.info("User already exists.");
            return Result.error(ErrorCode.CONFLICT);
        }

        h.persist(user);
        return Result.ok(user.userId());
    }

    @Override
    public Result<User> getUser(String userId, String pwd) {
        Log.info("getUser : user = " + userId + "; pwd = " + pwd);

        List<User> u = h.jpql(String.format("SELECT u FROM User u WHERE u.userId = \"%s\"", userId), User.class);

        if (u.isEmpty()) {
            Log.info("User does not exist.");
            return Result.error(ErrorCode.NOT_FOUND);
        }

        User user = u.get(0);

        if (!user.pwd().equals(pwd)) {
            Log.info("Password is incorrect.");
            return Result.error(ErrorCode.FORBIDDEN);
        }

        return Result.ok(user);
    }

    public Result<User> getUserWithoutPWD(String userId) {
        Log.info("getUser : user = " + userId);

        List<User> u = h.jpql(String.format("SELECT u FROM User u WHERE u.userId = \"%s\"", userId), User.class);

        if (u.isEmpty()) {
            Log.info("User does not exist.");
            return Result.error(ErrorCode.NOT_FOUND);
        }

        User user = u.get(0);
        return Result.ok(user);
    }

    @Override
    public Result<User> updateUser(String userId, String pwd, User user) {
        Log.info("UpdateUser : user = " + userId + "; pwd = " + pwd);
        String displayName = user.getDisplayName();
        String email = user.getEmail();


        Log.info("UpdateUser : user = " + userId + "; pwd = " + pwd + "; user = " + user.toString());

        if (userId == null || pwd == null || (user.getUserId() != null && !userId.equals(user.getUserId()))) {
            if ((!user.getUserId().isEmpty() && !userId.equals(user.getUserId()))) {
                Log.info("Name or Password null.");
                return Result.error(ErrorCode.BAD_REQUEST);
            }
        }

        List<User> u = h.jpql(String.format("SELECT u FROM User u WHERE u.userId = \"%s\"", userId), User.class);

        if (u.isEmpty()) {
            Log.info("User does not exist.");
            return Result.error(ErrorCode.NOT_FOUND);
        }

        User oldUser = u.get(0);

        if (!oldUser.pwd().equals(pwd)) {
            Log.info("Password is incorrect.");
            return Result.error(ErrorCode.FORBIDDEN);
        }

        pwd = user.getPwd();
        userId = user.getUserId();


        if (user.getUserId() == null) {
            userId = oldUser.getUserId();
        } else if (user.getUserId().isEmpty()) {
            userId = oldUser.getUserId();
        }
        if (user.getPwd() == null) {
            pwd = oldUser.getPwd();
        } else if (user.getPwd().isEmpty()) {
            pwd = oldUser.getPwd();
        }
        if (user.getEmail() == null) {
            email = oldUser.getEmail();
        } else if (user.getEmail().isEmpty()) {
            email = oldUser.getEmail();
        }
        if (user.getDisplayName() == null) {
            displayName = oldUser.getDisplayName();
        } else if (user.getDisplayName().isEmpty()) {
            displayName = oldUser.getDisplayName();
        }

        User newUser = new User(userId, pwd, email, displayName);

        h.update(newUser);
        return Result.ok(newUser);
    }

    @Override
    public Result<User> deleteUser(String userId, String pwd) {
        Log.info("DeleteUser : user = " + userId + "; pwd = " + pwd);

        if (userId == null || pwd == null) {
            Log.info("Name or Password null.");
            return Result.error(ErrorCode.BAD_REQUEST);
        }

        List<User> u = h.jpql(String.format("SELECT u FROM User u WHERE u.userId = \"%s\"", userId), User.class);
        if (u.isEmpty()) {
            Log.info("User does not exist.");
            return Result.error(ErrorCode.NOT_FOUND);
        }
        User user = u.get(0);

        if (!user.pwd().equals(pwd)) {
            Log.info("Password is incorrect.");
            return Result.error(ErrorCode.FORBIDDEN);
        }


        client_Factory.getShortsClient().deleteUserDependencies(userId, pwd);//nao ta a chegar 

        h.delete(user);
        return Result.ok(user);
    }

    @Override
    public Result<List<User>> searchUsers(String pattern) {
        Log.info("searchUsers : pattern = " + pattern);

        if (pattern == null) {
            Log.info("Pattern null.");
            return Result.error(ErrorCode.BAD_REQUEST);
        }

        pattern = pattern.toLowerCase();
        List<User> sortedUsers = new ArrayList<User>();
        List<User> allUsers = h.jpql(String.format("SELECT u FROM User u"), User.class);

        for (User u : allUsers) {
            if (u.getUserId().toLowerCase().contains(pattern)) {
                sortedUsers.add(u);
            }
        }


        return Result.ok(sortedUsers);
    }
}

