// v001 11/10/2024

	//	To implement the required concurrent functionality, your JobManager must use two Extrinsic Monitor classes:
	//			java.util.concurrent.locks.Condition;
	//			java.util.concurrent.locks.ReentrantLock;
	//	Note that you must not use the signalAll() method (as this creates inefficient polling activity).
	//
	//	No other thread-safe,  synchronised or scheduling classes or methods may be used. In particular:
	//	•	The keyword synchronized, and other classes from the package java.util.concurrent must be not be used. 
	//	•	Thread.Sleep() and any other methods that affect thread scheduling must not be used.
	//	•	“Busy waiting” techniques, such as spinlocks, must not be used. 
	//	Other non-thread-safe classes from SE17 may be used, e.g. LinkedLists, HashMaps and ArrayLists 
 	//	(these are unsynchronised and therefore not thread-safe).

    //See the Coursework spec for full list of constraints marking penalties

import java.util.*;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class JobManager implements Manager {
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition jobAvailable = lock.newCondition();
    private final Queue<JobRequest> jobQueue = new LinkedList<>();
    private final Map<String, Queue<Server>> availableServers = new HashMap<>();
    
    @Override
    public void specifyJob(JobRequest job) {
        lock.lock();
        try {
            jobQueue.add(job);
            allocateJobs();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public String serverLogin(String type, int ID) {
        lock.lock();
        try {
            availableServers.putIfAbsent(type, new LinkedList<>());
            Server server = new Server(type, ID);
            availableServers.get(type).add(server);
            
            while (server.jobName == null) {
                jobAvailable.await();
            }
            return server.jobName;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "";
        } finally {
            lock.unlock();
        }
    }

    private void allocateJobs() {
        Iterator<JobRequest> iterator = jobQueue.iterator();
        while (iterator.hasNext()) {
            JobRequest job = iterator.next();
            if (canAssign(job)) {
                assignJob(job);
                iterator.remove();
            }
        }
    }

    private boolean canAssign(JobRequest job) {
        for (Map.Entry<String, Integer> entry : job.entrySet()) { 
            String type = entry.getKey();
            int required = entry.getValue();
            if (availableServers.getOrDefault(type, new LinkedList<>()).size() < required) {
                return false;
            }
        }
        return true;
    }

    private void assignJob(JobRequest job) {
        for (Map.Entry<String, Integer> entry : job.entrySet()) {
            String type = entry.getKey();
            int required = entry.getValue();
            
            List<Server> servers = new ArrayList<>(availableServers.get(type));

            // Sort servers by ID in descending order (highest ID first)
            servers.sort((a, b) -> Integer.compare(b.ID, a.ID));

            for (int i = 0; i < required; i++) {
                if (!servers.isEmpty()) {
                    Server server = servers.remove(0); // Take the highest ID server
                    availableServers.get(type).remove(server);
                    server.jobName = job.jobName;
                    jobAvailable.signal(); // Notify one waiting thread
                }
            }
        
    }

    }


    //==================================== PRIVATE METHODS & CLASSES  ===============================================
    private static class Server {
        final String type;
        final int ID;
        String jobName;

        Server(String type, int ID) {
            this.type = type;
            this.ID = ID;
            this.jobName = null;
        }
    }
}
