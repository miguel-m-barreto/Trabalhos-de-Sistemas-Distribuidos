package tukano.shorts;

import tukano.api.java.Shorts;
import tukano.shorts.grpc.GrpcShortsClient;
import tukano.shorts.rest.RestShortsClient;

import java.net.URI;

public class ClientFactory {
    public ClientFactory() {
    }

    public Shorts getClient(String serverUrl) {

        if (findTypeOfServer(serverUrl)) {
            return new RestShortsClient(URI.create(serverUrl));
        } else {
            return new GrpcShortsClient(URI.create(serverUrl));
        }
    }

    private boolean findTypeOfServer(String serverUrl) {
        String[] url = serverUrl.split("/");

        for (int i = 0; i < url.length; i++) {
            if (url[i].toLowerCase().contains("rest")) return true;
        }

        return false;
    }
}
