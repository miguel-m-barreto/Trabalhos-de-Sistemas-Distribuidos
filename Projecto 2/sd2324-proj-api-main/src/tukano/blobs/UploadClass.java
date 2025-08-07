package tukano.blobs;

import tukano.blobs.rest.RestBlobsClient;

import java.io.IOException;
import java.net.URI;
import java.util.logging.Logger;

public class UploadClass {
    private static Logger Log = Logger.getLogger(UploadClass.class.getName());

    public static void main(String[] args) throws IOException {
        if (args.length != 3) {
            System.err.println("Use: java projeto1.clients.CreateShort url userId password");
            return;
        }

        String serverUrl = args[0];
        String blobId = args[1];
        String b = args[2];

        byte[] bytes = args[2].getBytes();

        var client = new RestBlobsClient(URI.create(serverUrl));

        var result = client.upload(blobId, bytes);
        if (result.isOK())
            Log.info("upload : " + result.value());
        else
            Log.info("upload failed with error: " + result.error());
    }
}
