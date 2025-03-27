//////////////////////////////////////////////////////////////////////////////////////////////////////////////
//
//        EXAMPLE TESTS
//        Provided as examples ONLY
//
//        NOTE: 1. When these tests are run with the original JobManager.java file they 
//                 will fail to produce the correct output (i.e. that described in the tests below).
//				   As the JobManager supplied has no code in its .serverLogin() method, calls to this 
//                 method will return immediately (thereby 'releasing' ALL server threads to continue).
//              2. You must write your own tests here to make sure that your JobManager.java meets the UR
//              3. You may use any Java SE17 libraries or code in THIS Tests.java file but the only concurrent, 
//				   thread safe classes you may use in JobManager.java are ReentrantLock and its Condition variables.
//
//////////////////////////////////////////////////////////////////////////////////////////////////////////////
//
// v001 11/10/2024




import java.util.concurrent.ConcurrentLinkedQueue;

public class Tests {
	
	ConcurrentLinkedQueue<String> events;	
	String threadName = Thread.currentThread().getName();
	
	public void UR1Test() {  
		events = new ConcurrentLinkedQueue<>();
        JobManager manager = new JobManager();

        // Launch 5 ComputeServer threads
        events.add(threadName + ": launching 5 ComputeServers");
        for (int i = 0; i < 5; i++) {
            new ServerThread(manager, "ComputeServer", i).start();
        }

        pause(100); 

        // Create and specify a job requiring 2 ComputeServers
        JobRequest job01 = new JobRequest("job01");
        job01.put("ComputeServer", 2);
        events.add(threadName + ": calling specifyJob(" + job01 + ")");
        manager.specifyJob(job01);

        pause(100);

     // Display the collected event logs
        printEvents();
    }

			
	
	public void UR2Test (){

		
		 events = new ConcurrentLinkedQueue<>();
	        JobManager manager = new JobManager();

	        // Setup 4 ComputeServers + 1 StorageServer
	        events.add(threadName + ": launching 4 ComputeServers + 1 StorageServer");
	        for (int i = 0; i < 4; i++) {
	            new ServerThread(manager, "ComputeServer", i).start();
	        }
	        new ServerThread(manager, "StorageServer", 4).start();

	        pause(100);

	        // Request job needing 2 ComputeServers and 1 StorageServer
	        JobRequest job01 = new JobRequest("job01");
	        job01.put("ComputeServer", 2);
	        job01.put("StorageServer", 1);
	        events.add(threadName + ": calling specifyJob(" + job01 + ")");
	        manager.specifyJob(job01);

	        events.add(threadName + ": giving time for servers to be released");
	        events.add(threadName + ": expecting 2 ComputeServers and 1 StorageServer to proceed");

	        pause(100);
	        printEvents();
	    }


	public void UR3Test() {  
        events = new ConcurrentLinkedQueue<>();
        JobManager manager = new JobManager();

        // Preload jobs before any servers exist
        JobRequest job01 = new JobRequest("job01");
        job01.put("ComputeServer", 2);
        JobRequest job02 = new JobRequest("job02");
        job02.put("ComputeServer", 2);

        events.add(threadName + ": specifyJob(" + job01 + ")");
        manager.specifyJob(job01);
        events.add(threadName + ": specifyJob(" + job02 + ")");
        manager.specifyJob(job02);

        // Start servers afterwards
        events.add(threadName + ": launching 5 ComputeServers");
        for (int i = 0; i < 5; i++) {
            new ServerThread(manager, "ComputeServer", i).start();
        }

        events.add(threadName + ": giving time for job assignments");
        pause(100);
        printEvents();
    }



	public void UR4Test() {  
		events = new ConcurrentLinkedQueue<>();
        JobManager manager = new JobManager();

     // Launch 2 ComputeServers initially
        events.add(threadName + ": launching 2 ComputeServers");
        for (int i = 0; i < 2; i++) {
            new ServerThread(manager, "ComputeServer", i).start();
        }

        pause(100);

        // Submit job requiring 2 ComputeServers
        JobRequest job01 = new JobRequest("job01");
        job01.put("ComputeServer", 2);
        events.add(threadName + ": specifyJob(" + job01 + ")");
        manager.specifyJob(job01);

        // Start 3 more ComputeServers after the job is specified
        events.add(threadName + ": launching 3 more ComputeServers");
        for (int i = 2; i < 5; i++) {
            new ServerThread(manager, "ComputeServer", i).start();
        }

        events.add(threadName + ": waiting to observe server activity");
        pause(100);
        printEvents();
    }


	public void UR5Test() {  
		 events = new ConcurrentLinkedQueue<>();
	        JobManager manager = new JobManager();

	        // Define two jobs
	        JobRequest job01 = new JobRequest("job01");
	        job01.put("ComputeServer", 2);
	        JobRequest job02 = new JobRequest("job02");
	        job02.put("StorageServer", 1);

	        // Submit both jobs
	        events.add(threadName + ": specifyJob(" + job01 + ")");
	        manager.specifyJob(job01);
	        events.add(threadName + ": specifyJob(" + job02 + ")");
	        manager.specifyJob(job02);

	        // Launch 4 ComputeServers + 2 StorageServers
	        events.add(threadName + ": launching 4 ComputeServers");
	        for (int i = 0; i < 4; i++) {
	            new ServerThread(manager, "ComputeServer", i).start();
	        }

	        events.add(threadName + ": launching 2 StorageServers");
	        for (int i = 0; i < 2; i++) {
	            new ServerThread(manager, "StorageServer", i).start();
	        }

	        events.add(threadName + ": observing server behavior");
	        pause(100);
	        printEvents();
	    }

		

	public void UR6Test (){
		
		
		 events = new ConcurrentLinkedQueue<>();
	        JobManager manager = new JobManager();

	     // Define two similar jobs
	        JobRequest job01 = new JobRequest("job01");
	        job01.put("ComputeServer", 2);
	        JobRequest job02 = new JobRequest("job02");
	        job02.put("ComputeServer", 2);

	        // Launch 5 ComputeServers
	        events.add(threadName + ": launching ComputeServers [ID=0 to 4]");
	        for (int i = 0; i < 5; i++) {
	            new ServerThread(manager, "ComputeServer", i).start();
	        }

	        pause(100);
	        events.add(threadName + ": first job will be specified now");

	        // Specify first job
	        events.add(threadName + ": specifyJob(" + job01 + ")");
	        events.add(threadName + ": expecting ComputeServers for job01 (ID=3 & 4)");
	        manager.specifyJob(job01);

	        pause(100);
	        events.add(threadName + ": second job will be specified now");

	        // Specify second job
	        events.add(threadName + ": specifyJob(" + job02 + ")");
	        events.add(threadName + ": expecting ComputeServers for job02 (ID=1 & 2)");
	        manager.specifyJob(job02);

	        pause(100);
	        printEvents();
	    }

	    

	    private void pause(int millis) {
	        try {
	            Thread.sleep(millis);
	        } catch (InterruptedException e) {
	            e.printStackTrace();
	        }
	    }

	    private void printEvents() {
	        System.out.println("Event Log:");
	        for (String event : events) {
	            System.out.println(event);
	        }
	    }



	private class ServerThread extends Thread {
		JobManager manager;
		String type;
		int ID = 100;
		String threadName;
		ServerThread (JobManager manager, String type, int ID){
			this.manager = manager;
			this.type = type;
			this.ID = ID;
		};
		public void run(){
			this.threadName = Thread.currentThread().getName();
			events.add(threadName +": started & calling serverLogin(" + type + ", ID=" + ID + ")" );
			String job = manager.serverLogin(type, ID);
	        events.add(threadName +": server_type=" + type + ", job=" + job + ", ID=" + ID + " -- released by jobManager." );
		};	
	};
	

}
