package tukano.shorts;

import tukano.api.Short;

import java.util.Comparator;

public class ShortsComparator implements Comparator<Short> {

    @Override
    public int compare(Short o1, Short o2) {
        long value = o1.getTimestamp() - o2.getTimestamp();

        if (value < 0) return 1;
        else return -1;
    }

}
