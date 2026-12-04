package com.sportsclub.service;

import java.util.ArrayList;

/**
 * Utility class providing generic in-place sorting for lists of {@link Comparable} objects
 * using the Selection Sort algorithm.
 */
public class GenericSorter {

    // Prevents instantiation of this utility class
    private GenericSorter() {
    }

    /**
     * Sorts the given list in ascending order based on natural ordering.
     *
     * @param <E>  the element type, which must implement {@link Comparable}
     * @param list the list to be sorted in place (ignored if null or size &lt; 2)
     */
    public static <E extends Comparable<? super E>> void sort(ArrayList<E> list) {
        sort(list, false);
    }

    /**
     * Sorts the given list in place in either ascending or descending order.
     *
     * @param <E>  the element type, which must implement {@link Comparable}
     * @param list the list to be sorted in place (ignored if null or size &lt; 2)
     * @param desc {@code true} for descending order, {@code false} for ascending order
     */
    public static <E extends Comparable<? super E>> void sort(ArrayList<E> list, boolean desc)  {
        if (list == null || list.size() < 2) {
            return;
        }

        for (int i = 0; i < list.size() - 1; i++) {
            int targetIndex = i;

            for (int j = i + 1; j < list.size(); j++) {
                int comparison = list.get(j).compareTo(list.get(targetIndex));

                if ((desc && comparison > 0) || (!desc && comparison < 0)) {
                    targetIndex = j;
                }
            }

            if (targetIndex != i) {
                E temp = list.get(i);
                list.set(i, list.get(targetIndex));
                list.set(targetIndex, temp);
            }
        }
    }
}
