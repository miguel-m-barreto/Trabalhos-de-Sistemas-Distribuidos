public class SocialNetworkClass implements SocialNetwork {
    private final int MAX_USERS = 500;
    User[] users;
    int current;

    public SocialNetworkClass() {
        users = new User[MAX_USERS];
        current = 0;
    }

    /**
     * pre hasUser = 0
     *
     * @param name
     * @param email
     * @param state
     */
    public void addUser(String name, String email, String state) {
        users[current] = new UserClass(name, email, state);
        current++;
    }

    /**
     * pre hasUser = 1
     *
     * @param name
     * @param newState
     */
    public void setState(String name, String newState) {
        getUserIT(name).setState(newState);
    }

    /**
     * pre hasUser = 1, both
     *
     * @param name
     * @param friendToAdd
     * @return
     */
    public void addFriend(String name, String friendToAdd) {
        User user = getUserIT(name);
        User friend = getUserIT(friendToAdd);

        user.addFriend(friend);
        friend.addFriend(user);
    }

    /**
     * pre hasUser = 1, both
     *
     * @param name
     * @param friend
     * @return
     */
    public boolean isFriend(String name, String friend) {
        return getUserIT(name).isFriend(getUserIT(friend));
    }

    /**
     * pre: User[] users not empty
     *
     * @param name
     * @return
     */
    public boolean hasUser(String name) {
        if (current == 0) return false;

        return getUserIndex(name) >= 0;
    }

    /**
     * pre: User[] users not empty
     *
     * @param name
     * @return
     */
    public int getUserIndex(String name) {
        for (int i = 0; i < current; i++)
            if (users[i].getName().equals(name)) return i;

        return -1;
    }

    /**
     * @param name
     * @return
     */
    public User getUserIT(String name) {
        Iterator it = new IteratorClass(users, users.length);
        it.init();

        while (it.hasNext()) {
            User next = it.next();
            if (next.getName().equals(name)) return next;
        }
        return null;
    }

    /**
     * @param name
     * @return
     */
    public Iterator getFriends(String name) {
        return getUserIT(name).getFriends();
    }

    public String getState(String name) {
        return getUserIT(name).getState();
    }

    public Iterator getUsers() {
        return new IteratorClass(users, current);
    }

    public boolean isEmpty() {
        return current == 0;
    }

    public boolean isFriendListEmpty(String name) {
        return getUserIT(name).isEmpty();
    }
}
