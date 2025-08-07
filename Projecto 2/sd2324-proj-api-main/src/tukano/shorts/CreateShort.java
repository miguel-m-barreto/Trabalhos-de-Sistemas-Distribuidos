package tukano.shorts;

import tukano.shorts.rest.RestShortsClient;

import java.io.IOException;
import java.net.URI;
import java.util.logging.Logger;

public class CreateShort {
    private static Logger Log = Logger.getLogger(CreateShort.class.getName());

    public static void main(String[] args) throws IOException {
        if (args.length != 3) {
            System.err.println("Use: java projeto1.clients.CreateShort url userId password");
            return;
        }

        String serverUrl = args[0];
        String userId = args[1];
        String password = args[2];


        var client = new RestShortsClient(URI.create(serverUrl));

        var result = client.createShort(userId, password);
        if (result.isOK())
            Log.info("Created short:" + result.value());
        else
            Log.info("Create short failed with error: " + result.error());
    }
}
