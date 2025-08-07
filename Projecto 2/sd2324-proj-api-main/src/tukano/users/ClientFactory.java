package tukano.users;

import tukano.api.java.Users;
import tukano.users.grpc.GrpcUsersClient;
import tukano.users.rest.RestUsersClient;

import java.net.URI;

public class ClientFactory {
    public ClientFactory() {
    }

    public Users getClient(String serverUrl) {
        if (findTypeOfServer(serverUrl)) {
            return new RestUsersClient(URI.create(serverUrl));
        } else {
            return new GrpcUsersClient(URI.create(serverUrl));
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
