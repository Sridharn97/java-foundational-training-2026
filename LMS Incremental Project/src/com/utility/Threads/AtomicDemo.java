package com.utility.Threads;

import java.util.concurrent.atomic.AtomicInteger;

public class AtomicDemo {
    AtomicInteger count=new AtomicInteger(0);
    void main() throws InterruptedException {
        Runnable task=()->{
            for(int i=0;i<1000000;i++){
                count.incrementAndGet();
            }
        };
        Thread t1=new Thread(task);
        Thread t2=new Thread(task);
        t1.start();
        t2.start();
        t1.join();
        t2.join();
        IO.println("Count: "+count);


    }

}
