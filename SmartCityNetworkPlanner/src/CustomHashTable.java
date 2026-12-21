public class CustomHashTable {
    static class Entry {
        String key;
        int value; // graph index
        Entry next;

        Entry(String key, int value) {
            this.key = key;
            this.value = value;
            this.next = null;
        }
    }

    private Entry[] buckets;
    private int capacity;
    private int size;
    private int collisions;

    public CustomHashTable(int capacity) {
        this.capacity = capacity;
        this.buckets = new Entry[capacity];
        this.size = 0;
        this.collisions = 0;
    }

    // Custom polynomial rolling hash function for strings
    public int hashFunction(String key) {
        long hash = 0;
        int prime = 31;
        String lower = key.toLowerCase();
        for (int i = 0; i < lower.length(); i++) {
            hash = (hash * prime + lower.charAt(i)) % capacity;
        }
        return (int) Math.abs(hash % capacity);
    }

    public void put(String key, int value) {
        int index = hashFunction(key);
        Entry head = buckets[index];

        // Update if already exists
        Entry curr = head;
        while (curr != null) {
            if (curr.key.equalsIgnoreCase(key)) {
                curr.value = value;
                return;
            }
            curr = curr.next;
        }

        // Collision occurred if bucket is already occupied
        if (head != null) {
            collisions++;
        }

        Entry newEntry = new Entry(key, value);
        newEntry.next = head;
        buckets[index] = newEntry;
        size++;
    }

    public int get(String key) {
        int index = hashFunction(key);
        Entry curr = buckets[index];
        while (curr != null) {
            if (curr.key.equalsIgnoreCase(key)) {
                return curr.value;
            }
            curr = curr.next;
        }
        return -1;
    }

    public boolean remove(String key) {
        int index = hashFunction(key);
        Entry curr = buckets[index];
        Entry prev = null;
        while (curr != null) {
            if (curr.key.equalsIgnoreCase(key)) {
                if (prev == null) {
                    buckets[index] = curr.next;
                } else {
                    prev.next = curr.next;
                }
                size--;
                return true;
            }
            prev = curr;
            curr = curr.next;
        }
        return false;
    }

    public double getLoadFactor() {
        return (double) size / capacity;
    }

    public int getCollisions() {
        return collisions;
    }

    public int getSize() {
        return size;
    }

    public void displayTable() {
        System.out.println("\n--- Hash Table (Separate Chaining) ---");
        for (int i = 0; i < capacity; i++) {
            System.out.printf("Bucket [%2d]: ", i);
            Entry curr = buckets[i];
            if (curr == null) {
                System.out.print("(empty)");
            } else {
                while (curr != null) {
                    System.out.print("[" + curr.key + " -> idx:" + curr.value + "]");
                    if (curr.next != null) System.out.print(" -> ");
                    curr = curr.next;
                }
            }
            System.out.println();
        }
        System.out.println("Total Entries : " + size);
        System.out.println("Capacity      : " + capacity);
        System.out.println("Collisions    : " + collisions);
        System.out.printf("Load Factor   : %.2f\n", getLoadFactor());
    }
}