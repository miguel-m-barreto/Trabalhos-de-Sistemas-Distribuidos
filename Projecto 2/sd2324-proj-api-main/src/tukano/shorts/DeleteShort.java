package tukano.shorts;

import tukano.shorts.rest.RestShortsClient;

import java.io.IOException;
import java.net.URI;
import java.util.logging.Logger;

public class DeleteShort {
    private static Logger Log = Logger.getLogger(DeleteShort.class.getName());

    public static void main(String[] args) throws IOException {
        if (args.length != 3) {
            System.err.println("Use: java projeto1.clients.DeleteShort url shortId password");
            return;
        }

        String serverUrl = args[0];
        String shortId = args[1];
        String password = args[2];

        var client = new RestShortsClient(URI.create(serverUrl));

        var result = client.deleteShort(shortId, password);

        if (result.isOK())
            Log.info("Created user:" + result.value());
        else
            Log.info("Create user failed with error: " + result.error());
    }
}
