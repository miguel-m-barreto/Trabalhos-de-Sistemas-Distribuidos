package tukano.shorts;

import tukano.shorts.rest.RestShortsClient;

import java.io.IOException;
import java.net.URI;
import java.util.logging.Logger;

public class GetShort {
    private static Logger Log = Logger.getLogger(GetShort.class.getName());

    public static void main(String[] args) throws IOException {
        if (args.length != 2) {
            System.err.println("Use: java projeto1.clients.GetUser url shortId");
            return;
        }

        String serverUrl = args[0];
        String shortId = args[1];

        var client = new RestShortsClient(URI.create(serverUrl));

        var result = client.getShort(shortId);
        if (result.isOK())
            Log.info("Created user:" + result.value());
        else
            Log.info("Create user failed with error: " + result.error());
    }
}
