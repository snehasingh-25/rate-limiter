public class Main {
    public static void main(String[] args) {
        RateLimiter limiter=new FixedWindowRateLimiter(5,10000);
        //Pretend 100 users/requests arrive at almost the same time.
        // Thread[] threads=new Thread[100];
        // int[] allowed={0};
        // for(int i=0;i<100;i++){
        //     threads[i]=new Thread(()->{
        //         synchronized()
        //     });
        // }

        for(int i=0;i<7;i++){
            System.out.println(
                "Request " + i + ": " + limiter.allowRequest("alice")
            );
        }

    }
}
