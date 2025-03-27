import java.util.*;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;



public class JobManager implements Manager {

    private final ReentrantLock lock = new ReentrantLock();// Lock for thread safety
    private final Queue<JobRequest> jobQueue = new LinkedList<>();// Queue to store job requests
    private final Map<String, Queue<Server>> availableServers = new HashMap<>();// Map to store available servers by type

    @Override
    public void specifyJob(JobRequest job) {
        lock.lock();// Acquire lock
        try {
            jobQueue.add(job);// Add job to queue
            allocateJobs(); // Attempt to allocate jobs 
        } finally {
            lock.unlock();// Release lock.
        }
    }

    @Override
    public String serverLogin(String type, int ID) {
        lock.lock();// Acquire lock
        try {
            Server server = new Server(type, ID, lock.newCondition());// Create a new server instance
            availableServers.putIfAbsent(type, new LinkedList<>());//Ensure server queue exists

            // Insert the new server into the queue in descending order of ID
            Queue<Server> serverQueue = availableServers.get(type);
            List<Server> tempList = new ArrayList<>(serverQueue);
            int insertPos = 0;
            while (insertPos < tempList.size() && tempList.get(insertPos).ID > ID) {
                insertPos++;
            }
            tempList.add(insertPos, server);
            serverQueue.clear();
            serverQueue.addAll(tempList);
            
            System.out.println("Server logged in: " + type + " ID: " + ID);

            allocateJobs();// Attempt to allocate jobs after server login

            // Wait until a job is assigned
            while (server.jobName == null) {
                server.condition.await();// Server waits on its condition variable
            }

            return server.jobName;// Return the assigned job name
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();// Restore the interrupted status
            return "";
        } finally {
            lock.unlock();// Release lock
        }
    }

    private void allocateJobs() {
        Iterator<JobRequest> iterator = jobQueue.iterator();
        while (iterator.hasNext()) {
            JobRequest job = iterator.next();
            if (canAssign(job)) {// Check if the job can be assigned
                assignJob(job);// Assign the job
                iterator.remove();// Remove job from the queue
                break; // Stop after assigning one job
            }
        }
    }

    private boolean canAssign(JobRequest job) {
        for (Map.Entry<String, Integer> entry : job.entrySet()) {
            String type = entry.getKey();
            int needed = entry.getValue();
            Queue<Server> servers = availableServers.getOrDefault(type, new LinkedList<>());
            if (servers.size() < needed) {
                return false;
            }
        }
        return true;// Job can be assigned
    }

    private void assignJob(JobRequest job) {
        for (Map.Entry<String, Integer> entry : job.entrySet()) {
            String type = entry.getKey();
            int count = entry.getValue();
            Queue<Server> servers = availableServers.get(type);
            if (servers == null || servers.isEmpty()) return; // Prevent NullPointerException

            for (int i = 0; i < count; i++) {
                Server server = servers.poll();
                if (server != null) {
                	System.out.println("Job assigned: " + job.jobName + " to server type: " + type);
                    server.jobName = job.jobName;
                    server.condition.signal();
                }
            }

            if (servers.isEmpty()) {
                availableServers.remove(type);
            }

        }
    }

    
    private static class Server {
        final String type;
        final int ID;
        String jobName;
        final Condition condition;

        Server(String type, int ID, Condition condition) {
            this.type = type;
            this.ID = ID;
            this.jobName = null;
            this.condition = condition;
        }
    }
}
