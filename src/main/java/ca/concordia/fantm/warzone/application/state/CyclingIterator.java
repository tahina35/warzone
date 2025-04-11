package ca.concordia.fantm.warzone.application.state;

import java.io.Serializable;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * A cycling iterator that maintains a fixed iteration order even when elements are removed.
 * Implements {@link Serializable} to allow object serialization
 *
 * <p>This iterator cycles through a list of elements in the order determined by the original list.
 * Instead of physically removing elements (which would shift positions in the underlying list), it
 * marks them as inactive. This preserves the fixed order while allowing elements to be skipped
 * during iteration.
 *
 * <p>Caveats:
 *
 * <ul>
 *   <li>If many elements are removed, the iterator may need to iterate over a large number of
 *       inactive elements, which could impact performance.
 *   <li>The underlying list retains all originally added elements, so memory is not reclaimed for
 *       removed elements.
 *   <li>The iterator will throw a {@code NoSuchElementException} when all elements have been
 *       removed.
 * </ul>
 *
 * @param <T> the type of elements returned by this iterator.
 */
public class CyclingIterator<T> implements Serializable {
  /** Original list */
  private final List<T> d_original;

  /** Array of actives */
  private final boolean[] d_active;

  /** Current index of the iterator */
  private int d_currentIndex = 0;

  /** Active count */
  private int d_activeCount;

  /** Last returned index */
  private int d_lastReturnedIndex = -1;

  /**
   * Constructs a CyclingIterator using the provided list of elements.
   *
   * <p>The list is used to maintain a fixed iteration order. Elements are marked as inactive upon
   * removal, ensuring that the original order remains unchanged.
   *
   * @param p_elements the list of elements to cycle through.
   * @throws IllegalArgumentException if the provided list is null.
   * @throws NoSuchElementException if the provided list is empty.
   */
  public CyclingIterator(List<T> p_elements) {
    if (p_elements == null) {
      throw new IllegalArgumentException("The provided list must not be null.");
    }
    if (p_elements.isEmpty()) {
      throw new NoSuchElementException("The list must have at least one element to cycle.");
    }
    this.d_original = p_elements;
    this.d_active = new boolean[d_original.size()];
    Arrays.fill(d_active, true);
    this.d_activeCount = d_original.size();
  }

  /**
   * Returns the next active element in the cycle.
   *
   * <p>This method cycles through the underlying list in a fixed order, skipping over elements that
   * have been removed.
   *
   * @return the next active element in the cycle and null if none are left.
   */
  public T next() {
    if (d_activeCount == 0) {
      return null;
    }
    int l_start = d_currentIndex;
    // Skip inactive elements. This loop is guaranteed to terminate because activeCount > 0.
    while (!d_active[d_currentIndex]) {
      d_currentIndex = (d_currentIndex + 1) % d_original.size();
      if (d_currentIndex == l_start) {
        return null;
      }
    }
    d_lastReturnedIndex = d_currentIndex;
    T l_element = d_original.get(d_currentIndex);
    d_currentIndex = (d_currentIndex + 1) % d_original.size();
    return l_element;
  }

  /**
   * Removes the last element returned by {@link #next()} from the cycle.
   *
   * <p>Instead of physically removing the element from the underlying list (which would shift
   * positions), this method marks the element as inactive, preserving the fixed iteration order.
   * Once marked inactive, the element is skipped in subsequent iterations.
   *
   * @throws IllegalStateException if {@code remove()} is called before {@code next()} or if it has
   *     already been called after the last call to {@code next()}.
   */
  public void remove() {
    if (d_lastReturnedIndex == -1) {
      throw new IllegalStateException(
          "remove() cannot be called before next() or after it has already been called.");
    }
    if (!d_active[d_lastReturnedIndex]) {
      throw new IllegalStateException("Element already removed.");
    }
    d_active[d_lastReturnedIndex] = false;
    d_activeCount--;
    d_lastReturnedIndex = -1;
  }

  /**
   * Determines whether the specified element is currently active in the iterator.
   *
   * <p>This method searches for the element in the underlying list and returns whether the
   * corresponding element is marked as active.
   *
   * @param p_element the element to check for activity.
   * @return {@code true} if the element is active; {@code false} otherwise.
   * @throws NoSuchElementException if the element is not found in the iterator.
   */
  public boolean isActive(T p_element) {
    for (int i = 0; i < d_original.size(); i++) {
      T l_element = d_original.get(i);
      if ((p_element == null && l_element == null)
          || (p_element != null && p_element.equals(l_element))) {
        return d_active[i];
      }
    }
    throw new NoSuchElementException("Element " + p_element + " is not in the iterator.");
  }

  /**
   * Returns an unmodifiable view of the original list.
   *
   * @return an unmodifiable list of the original elements.
   */
  public List<T> getOriginalList() {
    return List.copyOf(d_original);
  }
}
