public class Main{
    public static void main(String[] args) throws InterruptedException {

        LRUCache<Integer, String> cache = new LRUCache<>(5);

        Runnable task1 = () -> {
            for(int i = 1; i <= 1000; i++){
                cache.put(i, "Value" + i, 0);
                cache.get(i);
            }

            System.out.println("Thread 1 completed");
        };

        Runnable task2 = () -> {
            for(int i = 1001; i <= 2000; i++){
                cache.put(i, "Value" + i, 0);
                cache.get(i);
            }

            System.out.println("Thread 2 completed");
        };

        Thread t1 = new Thread(task1);
        Thread t2 = new Thread(task2);

        t1.start();
        t2.start();

        t1.join();
        t2.join();

        System.out.println("Both threads have finished execution");

        System.out.println("Cache size: " + cache.size());

        System.out.println("Hits: " + cache.getHitCount());
        System.out.println("Misses: " + cache.getMissCount());
        System.out.println("Evictions: " + cache.getEvictionCount());
        System.out.println("Hit Rate: " + cache.getHitRate() + "%");
        System.out.println("Expirations: " + cache.getExpirationCount());
    }
}