package fr.timeoms.util;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Historique borné des derniers tours : quand il est plein, la valeur la plus ancienne sort.
 * Itérable du plus ancien au plus récent, donc utilisable dans un for-each.
 *
 * @param <T> type de valeur enregistrée à chaque tour (magie totale, nombre de personnages...)
 */
public class TurnHistory<T> implements Iterable<T> {
    private final int capacity;
    private final Deque<T> values;

    /**
     * @param capacity nombre maximum de tours gardés (au moins 1)
     */
    public TurnHistory(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Capacité de l'historique invalide : " + capacity);
        }
        this.capacity = capacity;
        this.values = new ArrayDeque<>(capacity);
    }

    /**
     * Ajoute la valeur du tour qui vient de se finir.
     *
     * @param value valeur à garder, non nulle
     */
    public void record(T value) {
        if (value == null) {
            throw new IllegalArgumentException("Valeur nulle dans l'historique");
        }
        if (values.size() == capacity) {
            values.removeFirst();
        }
        values.addLast(value);
    }

    /**
     * @return la valeur la plus récente
     * @throws NoSuchElementException si rien n'a encore été enregistré
     */
    public T latest() {
        if (values.isEmpty()) {
            throw new NoSuchElementException("Historique vide");
        }
        return values.getLast();
    }

    /**
     * @return la valeur d'avant la plus récente, ou {@code null} s'il n'y en a pas
     */
    public T previous() {
        if (values.size() < 2) {
            return null;
        }
        Iterator<T> fromNewest = values.descendingIterator();
        fromNewest.next();
        return fromNewest.next();
    }

    /** @return le nombre de tours enregistrés */
    public int size() {
        return values.size();
    }

    /** @return le nombre maximum de tours gardés */
    public int getCapacity() {
        return capacity;
    }

    /** @return {@code true} si rien n'est enregistré */
    public boolean isEmpty() {
        return values.isEmpty();
    }

    // iterateur a nous : lecture seule, l'historique ne se modifie que par record()
    /** @return un itérateur en lecture seule, du plus ancien au plus récent */
    @Override
    public Iterator<T> iterator() {
        Iterator<T> source = values.iterator();
        return new Iterator<>() {
            @Override
            public boolean hasNext() {
                return source.hasNext();
            }

            @Override
            public T next() {
                return source.next();
            }
        };
    }
}
