package com.example;

public class CounterWithDeadlock {
    private int count = 0;
    private final Object lock1 = new Object();
    private final Object lock2 = new Object();

    public void incrementThread1() {
        synchronized (lock1) {
            System.out.println(Thread.currentThread().getName() + ": Acquired lock1");
            try {
                Thread.sleep(100); // Simulate work to increase deadlock likelihood
            } catch (InterruptedException e) {
                System.out.println(Thread.currentThread().getName() + ": Interrupted");
            }
            synchronized (lock2) {
                count++;
                System.out.println(Thread.currentThread().getName() + ": Incremented to " + count);
            }
        }
    }

    public void incrementThread2() {
        synchronized (lock2) {
            System.out.println(Thread.currentThread().getName() + ": Acquired lock2");
            try {
                Thread.sleep(100); // Simulate work to increase deadlock likelihood
            } catch (InterruptedException e) {
                System.out.println(Thread.currentThread().getName() + ": Interrupted");
            }
            synchronized (lock1) {
                count++;
                System.out.println(Thread.currentThread().getName() + ": Incremented to " + count);
            }
        }
    }

    public int getCount() {
        return count;
    }

    public static void main(String[] args) throws InterruptedException {
        CounterWithDeadlock counter = new CounterWithDeadlock();
        System.out.println("Initial count: " + counter.getCount());

        Runnable task1 = () -> {
            counter.incrementThread1();
        };

        Runnable task2 = () -> {
            counter.incrementThread2();
        };

        Thread t1 = new Thread(task1, "Thread-1");
        Thread t2 = new Thread(task2, "Thread-2");

        t1.start();
        t2.start();

        t1.join(2000); // Timeout to prevent infinite wait
        t2.join(2000);

        if (t1.isAlive() || t2.isAlive()) {
            System.out.println("Deadlock detected: Threads did not complete");
            t1.interrupt();
            t2.interrupt();
        }

        System.out.println("Final count: " + counter.getCount()); // Likely 0 or low
    }
}