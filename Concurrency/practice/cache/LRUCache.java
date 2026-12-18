package practice.cache;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class LRUCache {
    // simple hashmap workes because we are using synchronized keyword to prevent
    // any 
    private final Map<String, LLNode> cache = new HashMap<>();
    private final int capacity;
    private final LLNode head = new LLNode();
    private final LLNode tail = new LLNode();

    public LRUCache(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Capacity >= 1");
        }
        this.capacity = capacity;
        head.next = tail;
        tail.prev = head;
    }

    private void insertNode(LLNode node) {
        LLNode temp = head.next;
        head.next = node;
        node.prev = head;
        node.next = temp;
        temp.prev = node;
    }

    private void deleteNode(LLNode node) {
        LLNode prevNode = node.prev;
        LLNode nextNode = node.next;
        prevNode.next = nextNode;
        nextNode.prev = prevNode;
    } 

    public synchronized Integer get(String key) {
        LLNode node = cache.get(key);
        if (node == null) {
            return -1;
        }
        moveToHead(node);
        return node.getValue();
    }

    private void moveToHead(LLNode node) {
        if (node == head.next) {
            // already at the head
            return;
        }
        deleteNode(node);
        insertNode(node);
    }

    public synchronized void put(String key, Integer value) {
        LLNode node = cache.get(key);
        if (node != null) {
            node.setValue(value);
            moveToHead(node);
            return;
        }
        
        node = new LLNode(key, value);
        if (cache.size() == capacity) {
            // evict LRU node
            // System.out.println("Evicting :" + tail.prev.toString());
            LLNode evictNode = tail.prev;
            cache.remove(evictNode.getKey());
            deleteNode(evictNode);
        }
        
        insertNode(node);
        cache.put(key, node);
        return;
    }

    public synchronized void clearCache() {
        this.cache.clear();
        this.head.next = tail;
        this.tail.prev = head;
        head.prev = tail.next = null;
    }

    public static void main(String[] args) throws Exception {
        LRUCache cache = new LRUCache(10);

        for (int i = 1; i < 11; i++) {
            cache.put(String.valueOf(i), i * 10);
        }

        System.out.println(cache.get("1"));
        System.out.println(cache.get("2"));
        System.out.println(cache.get("-1"));

        cache.put("1", 23);
        System.out.println(cache.get("1"));

        cache.put("12", 120);
        System.out.println(cache.get("12"));
        System.out.println(cache.get("3"));
        System.out.println(cache.get("10"));

        cache.clearCache();
        System.out.println("Concurrent now...");

        ExecutorService writerService = Executors.newFixedThreadPool(10);
        ExecutorService readerService = Executors.newFixedThreadPool(10);
        List<Future<?>> writes = new ArrayList<>();

        for (int i = 1; i < 11; i++) {
            int idx = i;
            writes.add(writerService.submit(() -> cache.put(String.valueOf(idx), idx * 10)));
        }

        writerService.shutdown();
        for (Future<?> write : writes) {
            write.get();
        }

        List<Future<Integer>> reads = new ArrayList<>();
        for (int i = 1; i < 11; i++) {
            int idx = i;
            reads.add(readerService.submit(() -> cache.get(String.valueOf(idx))));
        }
   
        readerService.shutdown();

        for (int i = 0; i < reads.size(); i++) {
            int expected = (i + 1) * 10;
            int actual = reads.get(i).get();
            System.out.println(String.format("exp: %d, actua;%d", expected, actual));

            if (actual != expected) {
                throw new AssertionError(
                    "Expected " + expected + ", got " + actual
                );
            }
        }

    }

}
