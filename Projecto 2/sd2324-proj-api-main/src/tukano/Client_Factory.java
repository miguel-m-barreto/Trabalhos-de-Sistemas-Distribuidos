package tukano;

import tukano.api.java.Blobs;
import tukano.api.java.Shorts;
import tukano.api.java.Users;
import tukano.blobs.grpc.GrpcBlobsClient;
import tukano.blobs.rest.RestBlobsClient;
import tukano.shorts.grpc.GrpcShortsClient;
import tukano.shorts.rest.RestShortsClient;
import tukano.users.grpc.GrpcUsersClient;
import tukano.users.rest.RestUsersClient;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;


public class Client_Factory {
    private static Discovery d = Discovery.getInstance();

    public Client_Factory() {
    }

    public Users getUsersClient() {
        String type = "users";
        String serverUrl = getServerUrl(type);
        if (findTypeOfServer(serverUrl, type)) {
            return new RestUsersClient(URI.create(serverUrl));
        } else {
            return new GrpcUsersClient(URI.create(serverUrl));
        }
    }

    public Shorts getShortsClient() {
        String type = "shorts";
        String serverUrl = getServerUrl(type);
        if (findTypeOfServer(serverUrl, type)) {
            return new RestShortsClient(URI.create(serverUrl));
        } else {
            return new GrpcShortsClient(URI.create(serverUrl));
        }
    }

    public Blobs getBlobsClient(String serverUrl) {
        String type = "blobs";

        if (findTypeOfServer(serverUrl, type)) {
            return new RestBlobsClient(URI.create(serverUrl));
        } else {
            return new GrpcBlobsClient(URI.create(serverUrl));
        }
    }


    private boolean findTypeOfServer(String serverUrl, String type) {
        String[] url = serverUrl.split("/");

        for (int i = 0; i < url.length; i++) {
            if (url[i].toLowerCase().contains("rest")) return true;
        }
        return false;
    }

    private String getServerUrl(String type) {
        URI[] usersUris = d.knownUrisOf(type, 1);
        List<URI> cleanUris = cleanDupes(usersUris);
        return cleanUris.get(0).toString();
    }

    private List<URI> cleanDupes(URI[] uris) {
        List<URI> urisNonDupes = new ArrayList<>();

        for (int i = 0; i < uris.length; i++) {
            if (!urisNonDupes.contains(uris[i])) {
                urisNonDupes.add(uris[i]);
            }
        }

        return urisNonDupes;
    }
}
