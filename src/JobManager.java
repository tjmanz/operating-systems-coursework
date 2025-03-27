import java.util.*;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;



public class JobManager implements Manager {

    private final ReentrantLock lock = new ReentrantLock();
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
            Server server = new Server(type, ID, lock.newCondition());
            availableServers.putIfAbsent(type, new LinkedList<>());

            
            Queue<Server> serverQueue = availableServers.get(type);
            List<Server> tempList = new ArrayList<>(serverQueue);
            int insertPos = 0;
            while (insertPos < tempList.size() && tempList.get(insertPos).ID > ID) {
                insertPos++;
            }
            tempList.add(insertPos, server);
            serverQueue.clear();
            serverQueue.addAll(tempList);

            allocateJobs();

            while (server.jobName == null) {
                server.condition.await();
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
                break; 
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
        return true;
    }

    private void assignJob(JobRequest job) {
        for (Map.Entry<String, Integer> entry : job.entrySet()) {
            String type = entry.getKey();
            int count = entry.getValue();
            Queue<Server> servers = availableServers.get(type);

            for (int i = 0; i < count; i++) {
                Server server = servers.poll();
                if (server != null) {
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
