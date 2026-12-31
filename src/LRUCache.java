import java.util.HashMap;
import java.util.Map;
public class LRUCache<K, V> implements Cache<K, V> {

    private long hitCount;
    private long missCount;
    private long evictionCount;
    private long expirationCount;

    private static class Node<K, V>{
        private final K key;
        private V value;
        private long expiryTime;
        private boolean neverExpires = true;

        private Node<K, V> prev;
        private Node<K, V> next;

        private Node(K key, V value)
        {
            this.key = key;
            this.value = value;
        }
    }

    private final Map<K, Node<K, V>> cache;
    private int capacity;

    private final Node<K, V> head;
    private final Node<K, V> tail;

    public LRUCache(int capacity){
        if (capacity <= 0){
            throw new IllegalArgumentException("Capacity must be positive");
        }

        this.capacity = capacity;

        this.cache = new HashMap<>();

        this.head = new Node<>(null, null);
        this.tail = new Node<>(null, null);

        head.next = tail;
        tail.prev = head;
    }

    private void addToFront(Node<K, V> node){

        node.prev = head;
        node.next = head.next;

        head.next.prev = node;
        head.next = node;
    }

    private void removeNode(Node<K, V> node) {

        node.prev.next = node.next;
        node.next.prev = node.prev;
    }

    private void moveToFront(Node<K, V> node){
        removeNode(node);
        addToFront(node);
    }

    private boolean isExpired(Node<K, V> node){

        return !node.neverExpires &&
                System.currentTimeMillis() >= node.expiryTime;
    }

    @Override
    public synchronized V get(K key){
        Node<K, V> node = cache.get(key);

        if(node == null){
            missCount++;
            return null;
        }

        if(isExpired(node)){
            removeNode(node);
            cache.remove(key);
            expirationCount++;
            missCount++;
            return null;
        }

        hitCount++;
        moveToFront(node);

        return node.value;
    }

    @Override
    public synchronized void put(K key, V value, long ttlSeconds){

        if(ttlSeconds < 0){
            throw new IllegalArgumentException("TTL cannot be negative");
        }

        long expiryTime = 0;
        boolean neverExpires = (ttlSeconds == 0);

        if(ttlSeconds > 0){
            long currentTime = System.currentTimeMillis();

            if(ttlSeconds <= (Long.MAX_VALUE - currentTime) / 1000){
                expiryTime = currentTime + (ttlSeconds * 1000);
            }else{
                neverExpires = true;
            }
        }

        Node<K, V> existingNode = cache.get(key);

        if(existingNode != null){
            existingNode.value = value;
            existingNode.expiryTime = expiryTime;
            existingNode.neverExpires = neverExpires;
            moveToFront(existingNode);
            return;
        }

        Node<K, V> newNode = new Node<>(key, value);
        newNode.expiryTime = expiryTime;
        newNode.neverExpires = neverExpires;

        cache.put(key, newNode);
        addToFront(newNode);

        if(cache.size() > capacity){

            Node<K, V> lruNode = tail.prev;

            removeNode(lruNode);
            cache.remove(lruNode.key);
            evictionCount++;
        }
    }

    public synchronized void setCapacity(int newCapacity){
        if(newCapacity <= 0){
            throw new IllegalArgumentException("Capacity must be positive");
        }

        capacity = newCapacity;

        while(cache.size() > capacity){
            Node<K, V> lruNode = tail.prev;

            removeNode(lruNode);
            cache.remove(lruNode.key);

            evictionCount++;
        }
    }

    public synchronized long getHitCount(){
        return hitCount;
    }
    public synchronized long getMissCount(){
        return missCount;
    }
    public synchronized long getEvictionCount(){
        return evictionCount;
    }
    public synchronized long getExpirationCount(){return expirationCount;}

    public synchronized double getHitRate() {
        long totalRequests = hitCount + missCount;

        if (totalRequests == 0) {
            return 0.0;
        }

        return (double) hitCount / totalRequests * 100;
    }

    public synchronized int size() {
        return cache.size();
    }
}
