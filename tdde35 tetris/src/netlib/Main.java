package netlib;
import java.io.*;

public class Main {
    public static void main(String[] args) throws IOException {
        //NetLib.Init();
    	
        if (!NetLib.isSessionAuthority())
            // Wait for JOIN_RESPONSE
            NetLib.WaitUntilJoined();

        System.out.println("Joined with Node ID: " + Node.localUid);

        SampleEntity entity1 = new SampleEntity(0, 1, 2);
        SampleEntity entity2 = new SampleEntity(0, -100, 2);
        SampleEntity entity3 = new SampleEntity(0, -200, 2);
        SampleEntity entity4 = new SampleEntity(0, -300, 2);
        NetworkEntity.spawnNetworkEntity(entity1);
        NetworkEntity.spawnNetworkEntity(entity2);
        NetworkEntity.spawnNetworkEntity(entity3);
        NetworkEntity.spawnNetworkEntity(entity4);

        while (true) {
            // Process reads/updates and connections
            NetLib.ProcessSelector();

            // Game logic here...

            // Update entities, send updates
            NetLib.Update();
            try {
                Thread.sleep(100);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }
}