package fr.timeoms.util;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Tri fusion maison, stable et en O(n log n) dans tous les cas.
 * Stable : à égalité, l'ordre d'origine est gardé (utile pour départager deux loups de même niveau).
 */
public final class Sorting {

    private Sorting() {
    }

    /**
     * Renvoie une nouvelle liste triée, la liste d'origine n'est pas modifiée.
     *
     * @param list       éléments à trier
     * @param comparator ordre voulu
     * @param <T>        type des éléments
     * @return copie triée de {@code list}
     */
    public static <T> List<T> mergeSort(List<T> list, Comparator<? super T> comparator) {
        if (list == null || comparator == null) {
            throw new IllegalArgumentException("Liste et comparateur obligatoires");
        }
        List<T> copy = new ArrayList<>(list);
        if (copy.size() < 2) {
            return copy;
        }
        List<T> buffer = new ArrayList<>(copy);
        sort(copy, buffer, 0, copy.size(), comparator);
        return copy;
    }

    // trie [from, to[ en coupant en deux, buffer sert de zone de travail pour la fusion
    private static <T> void sort(List<T> list, List<T> buffer, int from, int to, Comparator<? super T> comparator) {
        if (to - from < 2) {
            return;
        }
        int middle = (from + to) >>> 1;
        sort(list, buffer, from, middle, comparator);
        sort(list, buffer, middle, to, comparator);
        // deja dans l'ordre : on evite la fusion
        if (comparator.compare(list.get(middle - 1), list.get(middle)) <= 0) {
            return;
        }
        merge(list, buffer, from, middle, to, comparator);
    }

    private static <T> void merge(List<T> list, List<T> buffer, int from, int middle, int to,
                                  Comparator<? super T> comparator) {
        for (int i = from; i < to; i++) {
            buffer.set(i, list.get(i));
        }
        int left = from;
        int right = middle;
        for (int i = from; i < to; i++) {
            // <= garde la stabilite : a egalite on prend celui de gauche
            if (right >= to || (left < middle && comparator.compare(buffer.get(left), buffer.get(right)) <= 0)) {
                list.set(i, buffer.get(left++));
            } else {
                list.set(i, buffer.get(right++));
            }
        }
    }
}
