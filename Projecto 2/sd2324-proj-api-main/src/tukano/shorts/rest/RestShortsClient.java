package tukano.shorts.rest;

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
import tukano.api.Short;
import tukano.api.java.Result;
import tukano.api.java.Result.ErrorCode;
import tukano.api.java.Shorts;
import tukano.api.rest.RestShorts;
import tukano.api.rest.RestUsers;
import tukano.users.rest.RestUsersClient;

import java.net.URI;
import java.util.List;
import java.util.logging.Logger;


public class RestShortsClient extends RestClient implements Shorts {
    protected static final int READ_TIMEOUT = 1000; // 5000
    protected static final int CONNECT_TIMEOUT = 1000; // 5000
    protected static final int MAX_RETRIES = 12; // 10
    protected static final int RETRY_SLEEP = 1000; // 1000
    private static Logger Log = Logger.getLogger(RestUsersClient.class.getName());
    final URI serverURI;
    final Client client;
    final ClientConfig config;

    final WebTarget target;

    public RestShortsClient(URI serverURI) {
        this.serverURI = serverURI;

        this.config = new ClientConfig();

        config.property(ClientProperties.READ_TIMEOUT, READ_TIMEOUT);
        config.property(ClientProperties.CONNECT_TIMEOUT, CONNECT_TIMEOUT);
        this.client = ClientBuilder.newClient(config);

        target = client.target(serverURI).path(RestShorts.PATH);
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
    public Result<Short> createShort(String userId, String password) {
        return reTry(() -> clt_createShort(userId, password));
    }

    private Result<Short> clt_createShort(String userId, String password) {
        return toJavaResult(target.path(userId)
                .queryParam(RestShorts.PWD, password).request()
                .accept(MediaType.APPLICATION_JSON)
                .post(null), Short.class);
    }

    @Override
    public Result<Void> deleteShort(String shortId, String password) {
        return reTry(() -> clt_deleteShort(shortId, password));
    }

    private Result<Void> clt_deleteShort(String shortId, String password) {
        return toJavaResult(target.path(shortId)
                .queryParam(RestShorts.PWD, password).request()
                .accept(MediaType.APPLICATION_JSON)
                .get(), Void.class);
    }

    @Override
    public Result<Short> getShort(String shortId) {
        return reTry(() -> clt_getShort(shortId));
    }

    private Result<Short> clt_getShort(String shortId) {
        return toJavaResult(target.path(shortId)
                .request()
                .accept(MediaType.APPLICATION_JSON)
                .get(), Short.class);
    }

    @SuppressWarnings("unchecked")
    @Override
    public Result<List<String>> getShorts(String userId) {

        for (int i = 0; i < MAX_RETRIES; i++) {
            try {
                Response r = target.path(userId)
                        .request()
                        .accept(MediaType.APPLICATION_JSON)
                        .get();

                var status = r.getStatus();
                if (status != Status.OK.getStatusCode())
                    return Result.error(getErrorCodeFrom(status));
                else {
                    return Result.ok(r.readEntity(List.class));
                }

                // return Result.ok(r.readEntity(List.class));
            } catch (ProcessingException x) {
                Log.info(x.getMessage());

                utils.Sleep.ms(RETRY_SLEEP);
            } catch (Exception x) {
                x.printStackTrace();
            }
        }
        return Result.error(ErrorCode.TIMEOUT);
    }

    @Override
    public Result<Void> follow(String userId1, String userId2, boolean isFollowing, String password) {
        return reTry(() -> clt_follow(userId1, userId2, isFollowing, password));
    }

    private Result<Void> clt_follow(String userId1, String userId2, boolean isFollowing, String password) {
        return toJavaResult(target.path(userId1)
                .path(userId2)
                .queryParam(RestUsers.PWD, password)
                .request()
                .accept(MediaType.APPLICATION_JSON)
                .post(Entity.entity(isFollowing, MediaType.APPLICATION_JSON)), Void.class);
    }

    @Override
    public Result<List<String>> followers(String userId, String password) {

        for (int i = 0; i < MAX_RETRIES; i++) {
            try {
                Response r = target.path(userId)
                        .queryParam(RestUsers.PWD, password)
                        .request()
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

    @Override
    public Result<Void> like(String shortId, String userId, boolean isLiked, String password) {
        return reTry(() -> clt_like(shortId, userId, isLiked, password));
    }

    private Result<Void> clt_like(String shortId, String userId, boolean isLiked, String password) {
        return toJavaResult(target.path("like")
                .queryParam("shortId", shortId)
                .queryParam("userId", userId)
                .queryParam("isLiked", isLiked)
                .queryParam("password", password)
                .request()
                .accept(MediaType.APPLICATION_JSON)
                .post(null), Void.class);
    }

    @Override
    public Result<List<String>> likes(String shortId, String password) {

        for (int i = 0; i < MAX_RETRIES; i++) {
            try {
                Response r = target.path(shortId)
                        .queryParam("password", password)
                        .request()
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

    @Override
    public Result<List<String>> getFeed(String userId, String password) {

        for (int i = 0; i < MAX_RETRIES; i++) {
            try {
                Response r = target.path("feed")
                        .queryParam("userId", userId)
                        .queryParam("password", password)
                        .request()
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

    @Override
    public Result<Void> deleteUserDependencies(String userId, String pwd) {
        return reTry(() -> clt_deleteUserDependencies(userId, pwd));
    }

    private Result<Void> clt_deleteUserDependencies(String userId, String pwd) { 

        var toReturn = toJavaResult(target.path(userId).path("/deleteUserDependencies")
                .queryParam(RestShorts.PWD, pwd)
                .request()
                .accept(MediaType.APPLICATION_JSON)
                .post(null), Void.class);

        return toReturn;
    }
}