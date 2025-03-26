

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
	//Declare global list of events to log ServerThread completions in:
	ConcurrentLinkedQueue<String> events;	//"wait-free" FIFO queue
	String threadName = Thread.currentThread().getName();
	
	public void testUR1() {  
	    // Initialize event queue for logging  
	    events = new ConcurrentLinkedQueue<>();  
	    JobManager manager = new JobManager();  

	    // Log server initialization  
	    events.add(threadName + ": Launching 5 ComputeServers...");  
	    for (int serverID = 0; serverID < 5; serverID++) {  
	        new ServerThread(manager, "ComputeServer", serverID).start();  
	    }  

	    // Pause to allow servers to register  
	    delayExecution(100);  

	    // Define and submit job request  
	    JobRequest job01 = new JobRequest("job01");  
	    job01.put("ComputeServer", 2);  
	    events.add(threadName + ": Submitting job request: " + job01);  
	    manager.specifyJob(job01);  

	    // Allow processing time for servers  
	    events.add(threadName + ": Waiting for ComputeServers to be allocated...");  
	    delayExecution(100);  

	    // Print execution log  
	    System.out.println("Execution Log:");  
	    events.forEach(System.out::println);  
	}  

	// Helper method to handle execution delays  
	private void delayExecution(int duration) {  
	    try {  
	        Thread.sleep(duration);  
	    } catch (InterruptedException e) {  
	        Thread.currentThread().interrupt();  
	    }  
	}


			
	
	public void exampleUR2Test (){
		// This test 
		//   1. starts four ServerThreads of type = "ComputeServer" and one of type "StorageServer"
		//           Each of these threads calls: manager.serverLogin(type, ID);
		//   2. main thread sleeps to allow ServerThreads to start and run
		//   3. One job is specified ("job01") that requires two ComputeServers and one StorageServer
		//           jobName=job01, job={ComputeServer=2, StorageServer=1}
		//   4. Your JobManager should now release two ComputeServers and one StorageServer to run
		//   5. A ConcurrentLinkedQueue 'events' is used to collect ServerThreads events in a non-blocking way.
		//   6. The printout should be of the following form:
		//		Thread Releases:
		//				Thread-0: server_type=ComputeServer, job=job01, ID=100 -- released by jobManager.
		//				Thread-4: server_type=StorageServer, job=job01, ID=100 -- released by jobManager.
		//				Thread-1: server_type=ComputeServer, job=job01, ID=100 -- released by jobManager.
		//      Note that 
		//          a) the above lines can be in any order.
		//          b) value of ID does not matter in this example as there is only one job 
		//          c) the names of the threads ('Thread-0' etc. can change)

		 // Initialize event queue for logging  
	    events = new ConcurrentLinkedQueue<>(); // Non-blocking event tracker  
	    JobManager manager = new JobManager();  

	    // Log server initialization  
	    events.add(threadName + ": Launching 4 ComputeServers and 1 StorageServer...");  
	    for (int serverCount = 0; serverCount < 4; serverCount++) {  
	        new ServerThread(manager, "ComputeServer", 100).start();  
	    }  
	    new ServerThread(manager, "StorageServer", 100).start();  

	    // Pause to allow servers to register  
	    delayExecution(100);  

	    // Define and submit a job requiring both Compute and Storage servers  
	    JobRequest job01 = new JobRequest("job01");  
	    job01.put("ComputeServer", 2);  
	    job01.put("StorageServer", 1);  
	    events.add(threadName + ": Submitting job request: " + job01);  
	    manager.specifyJob(job01);  

	    // Allow processing time for servers  
	    events.add(threadName + ": Waiting for ComputeServers & StorageServer to be allocated...");  
	    events.add(threadName + ": Expecting release: 2 ComputeServers and 1 StorageServer.");  
	    delayExecution(100);  

	    // Print execution log  
	    System.out.println("Execution Log:");  
	    events.forEach(System.out::println);  
	}  

	// Utility method to introduce delays  
	private void delayExecution1(int duration) {  
	    try {  
	        Thread.sleep(duration);  
	    } catch (InterruptedException e) {  
	        Thread.currentThread().interrupt();  
	    }  
	}

	public void exampleUR3Test() {  
	    // Initialize event queue for logging  
	    events = new ConcurrentLinkedQueue<>();  
	    JobManager manager = new JobManager();  

	    // Define job requests before initializing servers  
	    JobRequest job01 = new JobRequest("job01");  
	    job01.put("ComputeServer", 2);  
	    JobRequest job02 = new JobRequest("job02");  
	    job02.put("ComputeServer", 2);  

	    // Log job requests and submit them  
	    events.add(threadName + ": Submitting job request: " + job01);  
	    manager.specifyJob(job01);  
	    events.add(threadName + ": Submitting job request: " + job02);  
	    manager.specifyJob(job02);  

	    // Launch ComputeServer threads  
	    events.add(threadName + ": Launching 5 ComputeServers...");  
	    for (int id = 0; id < 5; id++) {  
	        new ServerThread(manager, "ComputeServer", id).start();  
	    }  

	    // Pause execution to allow servers to register  
	    delayExecution1(100);  

	    // Allow additional processing time for job allocation  
	    events.add(threadName + ": Waiting for ComputeServers to be allocated...");  
	    delayExecution1(100);  

	    // Print execution log  
	    System.out.println("Execution Log:");  
	    events.forEach(System.out::println);  
	}  

				public void exampleUR4Test() {  
				    // Initialize event queue for logging  
				    events = new ConcurrentLinkedQueue<>();  
				    JobManager manager = new JobManager();  

				    // Launch initial ComputeServer threads  
				    events.add(threadName + ": launching 2 ComputeServers");  
				    for (int id = 0; id < 2; id++) {  
				        Thread server = new ServerThread(manager, "ComputeServer", id);  
				        server.start();  
				    }  

				    // Pause execution to allow servers to initialize  
				    delayExecution1(100);  

				    // Define and submit a job requiring two ComputeServers  
				    JobRequest job01 = new JobRequest("job01");  
				    job01.put("ComputeServer", 2);  
				    events.add(threadName + ": submitting job request: " + job01);  
				    manager.specifyJob(job01);  

				    // Launch additional ComputeServer threads  
				    events.add(threadName + ": launching 3 more ComputeServers");  
				    for (int id = 2; id < 5; id++) {  
				        new ServerThread(manager, "ComputeServer", id).start();  
				    }  

				    // Pause to allow job processing  
				    events.add(threadName + ": waiting for servers to process assignments");  
				    delayExecution1(100);  

				    // Print execution log  
				    System.out.println("Execution Log:");  
				    events.forEach(System.out::println);  
				} 
				
				public void exampleUR5Test() {  
				    // Initialize event queue for logging  
				    events = new ConcurrentLinkedQueue<>();  
				    JobManager manager = new JobManager();  

				    // Define job requests  
				    JobRequest job01 = new JobRequest("job01");  
				    job01.put("ComputeServer", 2);  
				    JobRequest job02 = new JobRequest("job02");  
				    job02.put("StorageServer", 1);  

				    // Log job submissions and specify them  
				    events.add(threadName + ": submitting job request - " + job01);  
				    manager.specifyJob(job01);  
				    events.add(threadName + ": submitting job request - " + job02);  
				    manager.specifyJob(job02);  

				    // Launch ComputeServer threads  
				    events.add(threadName + ": launching 4 ComputeServers");  
				    for (int id = 0; id < 4; id++) {  
				        new ServerThread(manager, "ComputeServer", id).start();  
				    }  

				    // Launch StorageServer threads  
				    events.add(threadName + ": launching 2 StorageServers");  
				    for (int id = 0; id < 2; id++) {  
				        new ServerThread(manager, "StorageServer", id).start();  
				    }  

				    // Pause execution to allow servers to initialize  
				    delayExecution1(100);  

				    // Allow additional processing time for job completion  
				    events.add(threadName + ": waiting for servers to complete assignments");  
				    delayExecution1(100);  

				    // Display execution log  
				    System.out.println("Execution Log:");  
				    events.forEach(System.out::println);  
				}  


		

	public void exampleUR6test (){
		// This test 
		//   1. starts five ServerThreads of type = "ComputeServer" and ID = 0 to 4
		//           Each of these threads calls: manager.serverLogin(type, ID);
		//   2. main thread sleeps to allow ComputeServers to start and run
		//   3. job01 is specified to require two ComputeServers
		//   4. main sleeps to allow job01 to release the two ComputeServers with the highest IDs (4 & 3)
		//   4. job02 is specified again to require two ComputeServers
		//   5. main sleeps to allow job02 to release the two ComputeServers with the next highest IDs (2 & 1)
		//   6. The printout should be of the following form:
		//			...
		//			Thread-4: server_type=ComputeServer, job=job01, ID=4 -- released by jobManager.
		//			Thread-3: server_type=ComputeServer, job=job01, ID=3 -- released by jobManager.
		//			...
		//			Thread-1: server_type=ComputeServer, job=job02, ID=1 -- released by jobManager.
		//			Thread-2: server_type=ComputeServer, job=job02, ID=2 -- released by jobManager.
		//	    Note that:
		//         job1's ComputeServers must have IDs of 3 & 4, but we do not know which will be released first (ID 3 or 4).
		//         Similarly, while job2's ComputeServers must have IDs of 1 & 2, we also do not know which will be released first.
		//         So:
		//			...
		//			Thread-3: server_type=ComputeServer, job=job01, ID=3 -- released by jobManager.
		//			Thread-4: server_type=ComputeServer, job=job01, ID=4 -- released by jobManager.
		//			...
		//			Thread-2: server_type=ComputeServer, job=job02, ID=2 -- released by jobManager.
		//			Thread-1: server_type=ComputeServer, job=job02, ID=1 -- released by jobManager.
		//		
		//		   would also be a correct console output.
		//	       Note that the names of the threads ('Thread-0' etc. can change)	   
		//		
		
		
		// Initialize event queue for logging  
	    events = new ConcurrentLinkedQueue<>();  
	    JobManager manager = new JobManager();  

	    // Define job requests  
	    JobRequest job01 = new JobRequest("job01");  
	    job01.put("ComputeServer", 2);  
	    JobRequest job02 = new JobRequest("job02");  
	    job02.put("ComputeServer", 2);  

	    // Launch ComputeServer threads  
	    events.add(threadName + ": launching 5 ComputeServers, ID=[0, 1, 2, 3, 4]");  
	    for (int id = 0; id < 5; id++) {  
	        new ServerThread(manager, "ComputeServer", id).start();  
	    }  

	    // Pause execution to allow servers to initialize  
	    delayExecution1(100);  

	    // Log job1 submission and specify job  
	    events.add(threadName + ": servers initialized, now submitting job1");  
	    events.add(threadName + ": submitting job request: " + job01);  
	    events.add(threadName + ": expecting ComputeServers 'job01' [ID=4 & 3] to be released");  
	    manager.specifyJob(job01);  

	    // Allow job1 processing  
	    delayExecution1(100);  

	    // Log job2 submission and specify job  
	    events.add(threadName + ": job1 assigned, now submitting job2");  
	    events.add(threadName + ": submitting job request: " + job02);  
	    events.add(threadName + ": expecting ComputeServers 'job02' [ID=2 & 1] to be released");  
	    manager.specifyJob(job02);  

	    // Allow job2 processing  
	    delayExecution1(100);  

	    // Display execution log  
	    System.out.println("Execution Log:");  
	    events.forEach(System.out::println);  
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