package tukano.blobs;

import tukano.blobs.rest.RestBlobsClient;

import java.io.IOException;
import java.net.URI;
import java.util.logging.Logger;

public class DownloadClass {
    private static Logger Log = Logger.getLogger(DownloadClass.class.getName());

    public static void main(String[] args) throws IOException {
        if (args.length != 2) {
            System.err.println("Use: java projeto1.clients.CreateShort url userId password");
            return;
        }

        String serverUrl = args[0];
        String blobId = args[1];


        var client = new RestBlobsClient(URI.create(serverUrl));

        var result = client.download(blobId);
        if (result.isOK())
            Log.info("download:" + result.value());
        else
            Log.info("download failed with error: " + result.error());
    }

}
