package tukano.users;

import java.io.IOException;
import java.util.logging.Logger;


public class DeleteUser {
    private static Logger Log = Logger.getLogger(DeleteUser.class.getName());

    public static void main(String[] args) throws IOException {

        if (args.length != 3) {
            System.err.println("Use: java lab2.clients.CreateUser url userId password");
            return;
        }

        String serverUrl = args[0];
        String userId = args[1];
        String password = args[2];

        ClientFactory f = new ClientFactory();
        var client = f.getClient(serverUrl);

        var result = client.deleteUser(userId, password);
        if (result.isOK())
            Log.info("Deleted user:" + result.value());
        else
            Log.info("Delete user failed with error: " + result.error());
    }
}
