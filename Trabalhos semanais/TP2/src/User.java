public interface User {
    String getName();

    void addFriend(User friendToAdd);

    boolean isFriend(User friendToAdd);

    Iterator getFriends();

    String getState();

    void setState(String newState);

    String getEmail();

    boolean isEmpty();
}
