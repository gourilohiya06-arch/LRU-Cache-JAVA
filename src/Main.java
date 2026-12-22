public class Main{
    public static void main(String[] args){

        LRUCache<Integer, String> cache = new LRUCache<>(3);

        cache.put(1, "Apple");
        cache.put(2, "Banana");
        cache.put(3, "Mango");

        cache.get(1);
        cache.get(2);
        cache.get(4);

        cache.put(4, "Orange");

        cache.get(3);
        cache.get(5);

        System.out.println("Cache Statistics");
        System.out.println("-----------------");

        System.out.println("Hits: " + cache.getHitCount());
        System.out.println("Misses: " + cache.getMissCount());
        System.out.println("Evictions: " + cache.getEvictionCount());

        System.out.println("Hit Rate: " + cache.getHitRate() + "%");
    }
}