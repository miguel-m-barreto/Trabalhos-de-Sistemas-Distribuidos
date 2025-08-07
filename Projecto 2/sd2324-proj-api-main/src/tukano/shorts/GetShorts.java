package tukano.shorts;

import tukano.shorts.rest.RestShortsClient;

import java.io.IOException;
import java.net.URI;
import java.util.logging.Logger;

public class GetShorts {
    private static Logger Log = Logger.getLogger(CreateShort.class.getName());

    public static void main(String[] args) throws IOException {
        if (args.length != 2) {
            System.err.println("Use: java projeto1.clients.GetShorts url userId");
            return;
        }

        String serverUrl = args[0];
        String userId = args[1];


        var client = new RestShortsClient(URI.create(serverUrl));

        var result = client.getShorts(userId);
        if (result.isOK())
            Log.info("Created user:" + result.value());
        else
            Log.info("Create user failed with error: " + result.error());
    }
}
