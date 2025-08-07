public interface SocialNetwork {
    void addUser(String name, String email, String state);

    void addFriend(String name, String friendToAdd);

    void setState(String name, String newState);

    boolean isFriend(String name, String friend);

    boolean hasUser(String name);

    int getUserIndex(String name);

    User getUserIT(String name);

    Iterator getFriends(String name);

    String getState(String name);

    Iterator getUsers();

    boolean isEmpty();

    boolean isFriendListEmpty(String name);
}
