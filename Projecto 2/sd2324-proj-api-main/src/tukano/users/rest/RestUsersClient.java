package tukano.users.rest;

import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import org.glassfish.jersey.client.ClientConfig;
import org.glassfish.jersey.client.ClientProperties;
import tukano.RestClient;
import tukano.api.User;
import tukano.api.java.Result;
import tukano.api.java.Result.ErrorCode;
import tukano.api.java.Users;
import tukano.api.rest.RestUsers;

import java.net.URI;
import java.util.List;
import java.util.logging.Logger;

public class RestUsersClient extends RestClient implements Users {
    protected static final int READ_TIMEOUT = 1000; //5000
    protected static final int CONNECT_TIMEOUT = 1000; //5000
    protected static final int MAX_RETRIES = 12; //10
    protected static final int RETRY_SLEEP = 1000; //1000
    private static Logger Log = Logger.getLogger(RestUsersClient.class.getName());
    final URI serverURI;
    final Client client;
    final ClientConfig config;

    final WebTarget target;

    public RestUsersClient(URI serverURI) {
        this.serverURI = serverURI;

        this.config = new ClientConfig();

        config.property(ClientProperties.READ_TIMEOUT, READ_TIMEOUT);
        config.property(ClientProperties.CONNECT_TIMEOUT, CONNECT_TIMEOUT);

        this.client = ClientBuilder.newClient(config);

        target = client.target(serverURI).path(RestUsers.PATH);
    }

    public static ErrorCode getErrorCodeFrom(int status) {
        return switch (status) {
            case 200, 209 -> ErrorCode.OK;
            case 409 -> ErrorCode.CONFLICT;
            case 403 -> ErrorCode.FORBIDDEN;
            case 404 -> ErrorCode.NOT_FOUND;
            case 400 -> ErrorCode.BAD_REQUEST;
            case 500 -> ErrorCode.INTERNAL_ERROR;
            case 501 -> ErrorCode.NOT_IMPLEMENTED;
            default -> ErrorCode.INTERNAL_ERROR;
        };
    }

    @Override
    public Result<String> createUser(User user) {
        return super.reTry(() -> clt_createUser(user));
    }

    private Result<String> clt_createUser(User user) {
        return super.toJavaResult(
                target.request()
                        .accept(MediaType.APPLICATION_JSON)
                        .post(Entity.entity(user, MediaType.APPLICATION_JSON)), String.class);
    }

    @Override
    public Result<User> getUser(String userId, String pwd) {
        return super.reTry(() -> clt_getUser(userId, pwd));
    }

    private Result<User> clt_getUser(String userId, String pwd) {
        return super.toJavaResult(
                target.path(userId)
                        .queryParam(RestUsers.PWD, pwd).request()
                        .accept(MediaType.APPLICATION_JSON)
                        .get(), User.class);
    }

    @Override
    public Result<User> updateUser(String userId, String password, User user) {
        return super.reTry(() -> clt_updateUser(userId, password, user));


    }

    private Result<User> clt_updateUser(String userId, String password, User user) {
        return super.toJavaResult(target.path(userId)
                .queryParam(RestUsers.PWD, password).request()
                .accept(MediaType.APPLICATION_JSON)
                .get(), User.class);
    }

    @Override
    public Result<User> deleteUser(String userId, String password) {
        return super.reTry(() -> clt_deleteUser(userId, password));

    }

    private Result<User> clt_deleteUser(String userId, String password) {
        return toJavaResult(target.path(userId)
                .queryParam(RestUsers.PWD, password).request()
                .accept(MediaType.APPLICATION_JSON)
                .get(), User.class);
    }

    @SuppressWarnings("")
    @Override
    public Result<List<User>> searchUsers(String pattern) {

        for (int i = 0; i < MAX_RETRIES; i++) {
            try {
                Response r = target.queryParam(RestUsers.QUERY, pattern).request()
                        .accept(MediaType.APPLICATION_JSON)
                        .get();

                var status = r.getStatus();
                if (status != Status.OK.getStatusCode())
                    return Result.error(getErrorCodeFrom(status));
                else {
                    return Result.ok(r.readEntity(List.class));
                }

            } catch (ProcessingException x) {
                Log.info(x.getMessage());

                utils.Sleep.ms(RETRY_SLEEP);
            } catch (Exception x) {
                x.printStackTrace();
            }
        }
        return Result.error(ErrorCode.TIMEOUT);
    }
}
