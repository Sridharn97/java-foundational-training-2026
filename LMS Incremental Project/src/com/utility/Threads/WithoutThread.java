package com.utility.Threads;

public class WithoutThread {
    void main() throws InterruptedException {
        long startTime=System.currentTimeMillis();
        uploadVideos("JAVA");
        uploadVideos("SQL");
        IO.println("All Videos took "+(System.currentTimeMillis()-startTime)+"ms");

            }
            static void uploadVideos(String course) throws  InterruptedException{
                for(int i=1;i<=3;i++){
                    IO.println("Thread " + Thread.currentThread().getName()
                            + " is uploading " + course + " video " + i);
                    Thread.sleep(1000);

                }
            }

}
