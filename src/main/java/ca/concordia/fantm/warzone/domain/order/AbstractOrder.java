package ca.concordia.fantm.warzone.domain.order;

import java.io.Serializable;
import java.util.Objects;

public abstract class AbstractOrder implements Order, Serializable {

    /** The id of the order. */
    protected final int d_id;

    private static int ORDER_ID = 1;

    public AbstractOrder()
    {
        this.d_id = ORDER_ID++;
    }

    /**
     * Indicate if some other order is 'equal to ' this order
     *
     * @return true if both have the same name, false otherwise
     */
    public boolean equals(Object p_other) {
        if (p_other == this) {
            return true;
        }
        if (p_other == null || !(p_other instanceof AbstractOrder)) {
            return false;
        }

        return this.d_id == ((AbstractOrder) p_other).d_id;
    }

    /**
     * Override of hashCode, based on the id of the order ie orders with the same name will return the
     * same hashcode
     *
     * @return hash code of the Order object
     */
    @Override
    public int hashCode() {
        return Objects.hash(d_id);
    }
}
