
public class VolatileWriteDemo {
    private volatile boolean ready = false; //helps in synchronization
    private int value = 0;

    public void setValueCorrectly() {
        // this is correct because signalling happens after write
        value = 23;
        ready = true;
    }

    public void setValueIncorrectly() {
        // this is incorrect because signalling happens before write
        ready = true;
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        value = 37;
    }

    public void readValue() {
        while (!ready) {
            Thread.onSpinWait();
        }
        System.out.println("Value :" + String.valueOf(value));
    }

    public static void main(String[] args) throws InterruptedException {
        VolatileWriteDemo writeDemo = new VolatileWriteDemo();
        Thread t1 = new Thread(writeDemo::setValueCorrectly);
        Thread t2 = new Thread(writeDemo::readValue);

        t1.start();
        t2.start();
        t1.join();
        t2.join();

        Thread t3 = new Thread(writeDemo::setValueIncorrectly);
        Thread t4 = new Thread(writeDemo::readValue);

        writeDemo.ready = false;
        writeDemo.value = 0;
        t3.start();
        t4.start();

        
        t3.join();
        t4.join();

    }
    
}
