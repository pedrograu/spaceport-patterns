package spaceport.patterns.iterator;

import java.util.Iterator;
import java.util.NoSuchElementException;

public final class SlottedCargoBay implements Iterable<Shipment> {

    private final Shipment[] slots;

    public SlottedCargoBay(int slotCount) {
        this.slots = new Shipment[slotCount];
    }

    public void load(int slot, Shipment shipment) {
        if (slot < 0 || slot >= slots.length) {
            throw new IllegalArgumentException("No slot %d in a bay of %d slots".formatted(slot, slots.length));
        }
        slots[slot] = shipment;
    }

    @Override
    public Iterator<Shipment> iterator() {
        return new SlotIterator();
    }

    private final class SlotIterator implements Iterator<Shipment> {

        private int position = 0;

        @Override
        public boolean hasNext() {
            while (position < slots.length && slots[position] == null) {
                position++;
            }
            return position < slots.length;
        }

        @Override
        public Shipment next() {
            if (!hasNext()) {
                throw new NoSuchElementException("No more shipments in the bay");
            }
            return slots[position++];
        }
    }
}
