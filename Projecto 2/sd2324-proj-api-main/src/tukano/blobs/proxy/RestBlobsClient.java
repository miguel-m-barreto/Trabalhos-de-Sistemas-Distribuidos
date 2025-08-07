package tukano.blobs.proxy;

import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.MediaType;
import org.glassfish.jersey.client.ClientConfig;
import org.glassfish.jersey.client.ClientProperties;
import tukano.RestClient;
import tukano.api.java.Blobs;
import tukano.api.java.Result;
import tukano.api.java.Result.ErrorCode;
import tukano.api.rest.RestBlobs;

import java.net.URI;
import java.util.logging.Logger;

public class RestBlobsClient extends RestClient implements Blobs {
    protected static final int READ_TIMEOUT = 1000; //5000
    protected static final int CONNECT_TIMEOUT = 1000; //5000
    protected static final int MAX_RETRIES = 12; //10
    protected static final int RETRY_SLEEP = 1000; //1000
    private static Logger Log = Logger.getLogger(RestBlobsClient.class.getName());
    final URI serverURI;
    final Client client;
    final ClientConfig config;

    final WebTarget target;

    public RestBlobsClient(URI serverURI) {
        this.serverURI = serverURI;

        this.config = new ClientConfig();

        config.property(ClientProperties.READ_TIMEOUT, READ_TIMEOUT);
        config.property(ClientProperties.CONNECT_TIMEOUT, CONNECT_TIMEOUT);

        this.client = ClientBuilder.newClient(config);

        target = client.target(serverURI).path(RestBlobs.PATH);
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
    public Result<Void> upload(String blobId, byte[] bytes) {
        return reTry(() -> clt_upload(blobId, bytes));
    }

    private Result<Void> clt_upload(String blobId, byte[] bytes) {
        return toJavaResult(target.path(blobId)
                .request()
                .accept(MediaType.APPLICATION_OCTET_STREAM)
                .post(Entity.entity(bytes, MediaType.APPLICATION_OCTET_STREAM)), Void.class);
    }

    @Override
    public Result<byte[]> download(String blobId) {
        return reTry(() -> clt_download(blobId));
    }

    private Result<byte[]> clt_download(String blobId) {
        return toJavaResult(target.path(blobId)
                .request()
                .accept(MediaType.APPLICATION_JSON)
                .get(), byte[].class);
    }

    @Override
    public Result<Void> delete(String blobId) {
        return reTry(() -> clt_delete(blobId));
    }

    private Result<Void> clt_delete(String blobId) {
        return toJavaResult(target.path(blobId).path("/delete")
                .request()
                .accept(MediaType.APPLICATION_JSON)
                .get(), Void.class);
    }
}
