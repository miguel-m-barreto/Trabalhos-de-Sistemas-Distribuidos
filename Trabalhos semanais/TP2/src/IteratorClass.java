public class IteratorClass implements Iterator {
    private User[] users; // vetor de Utilizadores
    private int size; // número de utilizadores no vetor
    private int nextIndex; // índice do próximo utilizadores

    /**
     * @param users
     * @param size
     */
    public IteratorClass(User[] users, int size) {
        this.users = users;
        this.size = size;
        nextIndex = 0;
    }

    /**
     * @return
     */
    public boolean hasNext() {
        return nextIndex < size;
    }

    /**
     * Pre: hasNext()
     */
    public User next() {
        return users[nextIndex++];
    }

    /**
     * set index to zero, reseting the iterator
     */
    public void init() {
        nextIndex = 0;
    }
}
