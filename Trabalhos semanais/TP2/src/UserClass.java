public class UserClass implements User {
    private final int MAX_Friends = 50;
    private String name, email, state;
    private User[] friends;
    private int counter;

    /**
     * @param name
     * @param email
     * @param state
     */
    public UserClass(String name, String email, String state) {
        this.name = name;
        this.email = email;
        this.state = state;
        this.friends = new User[MAX_Friends];
        this.counter = 0;
    }

    /**
     * @return name
     */
    public String getName() {
        return name;
    }

    public String getState() {
        return state;
    }

    /**
     * @param newState
     */
    public void setState(String newState) {
        state = newState;
    }

    public String getEmail() {
        return email;
    }

    /**
     * @param friendToAdd
     */
    public void addFriend(User friendToAdd) {
        friends[counter] = friendToAdd;
        counter++;
    }

    /**
     * @param friendToAdd
     * @return boolean value
     */
    public boolean isFriend(User friendToAdd) {
        if (counter == 0) return false;
        else if (friendToAdd.isEmpty()) return false;
        return getUserIndex(friendToAdd) >= 0;
    }

    /**
     * @param friendToAdd
     * @return
     */
    public int getUserIndex(User friendToAdd) {
        if (counter == 0) return -1;

        for (int i = 0; i < counter; i++)
            if (friends[i].equals(friendToAdd)) return i;

        return -1;
    }

    /**
     * @return
     */
    public Iterator getFriends() {
        return new IteratorClass(friends, counter);
    }

    public boolean isEmpty() {
        return counter == 0;
    }
}
