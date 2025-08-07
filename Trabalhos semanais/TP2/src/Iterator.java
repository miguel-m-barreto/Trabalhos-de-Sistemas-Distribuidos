public interface Iterator {
    boolean hasNext();

    /**
     * Pre: hasNext()
     */
    User next();

    void init();
}
