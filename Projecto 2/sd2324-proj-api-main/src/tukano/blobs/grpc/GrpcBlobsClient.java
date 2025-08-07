package tukano.blobs.grpc;

import io.grpc.Status;
import io.grpc.Status.Code;
import io.grpc.StatusRuntimeException;
import io.grpc.netty.GrpcSslContexts;
import io.grpc.netty.NettyChannelBuilder;
import io.netty.handler.ssl.SslContextBuilder;
import tukano.api.java.Blobs;
import tukano.api.java.Result;
import tukano.impl.grpc.generated_java.BlobsGrpc;
import tukano.impl.grpc.generated_java.BlobsProtoBuf;

import javax.net.ssl.TrustManagerFactory;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URI;
import java.security.KeyStore;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import java.util.logging.Logger;

import static tukano.api.java.Result.error;
import static tukano.api.java.Result.ok;


public class GrpcBlobsClient implements Blobs {
    private static final long GRPC_REQUEST_TIMEOUT = 5000;
    private static Logger Log = Logger.getLogger(GrpcBlobsClient.class.getName());
    private final BlobsGrpc.BlobsBlockingStub stub;

    public GrpcBlobsClient(URI serverURI) {
        try {
            var trustStore = System.getProperty("javax.net.ssl.trustStore");
            var trustStorePassword = System.getProperty("javax.net.ssl.trustStorePassword");

            var keystore = KeyStore.getInstance(KeyStore.getDefaultType());

            try (var in = new FileInputStream(trustStore)) {
                keystore.load(in, trustStorePassword.toCharArray());
            }

            var trustManagerFactory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
            trustManagerFactory.init(keystore);

            var scb = SslContextBuilder.forClient().trustManager(trustManagerFactory);
            var sslContext = GrpcSslContexts.configure(scb).build();

            var channel = NettyChannelBuilder.forAddress(serverURI.getHost(), serverURI.getPort()).sslContext(sslContext).build();
            stub = BlobsGrpc.newBlockingStub(channel).withDeadlineAfter(GRPC_REQUEST_TIMEOUT, TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }

        /*
        var channel = ManagedChannelBuilder.forAddress(serverURI.getHost(), serverURI.getPort())
                .usePlaintext().build();
        stub = BlobsGrpc.newBlockingStub(channel).withDeadlineAfter(GRPC_REQUEST_TIMEOUT, TimeUnit.MILLISECONDS);
        */
    }

    static <T> Result<T> toJavaResult(Supplier<T> func) {
        try {
            return ok(func.get());
        } catch (StatusRuntimeException sre) {
            var code = sre.getStatus().getCode();
            if (code == Code.UNAVAILABLE || code == Code.DEADLINE_EXCEEDED)
                throw sre;
            return error(statusToErrorCode(sre.getStatus()));
        }
    }

    static Result.ErrorCode statusToErrorCode(Status status) {
        return switch (status.getCode()) {
            case OK -> Result.ErrorCode.OK;
            case NOT_FOUND -> Result.ErrorCode.NOT_FOUND;
            case ALREADY_EXISTS -> Result.ErrorCode.CONFLICT;
            case PERMISSION_DENIED -> Result.ErrorCode.FORBIDDEN;
            case INVALID_ARGUMENT -> Result.ErrorCode.BAD_REQUEST;
            case UNIMPLEMENTED -> Result.ErrorCode.NOT_IMPLEMENTED;
            default -> Result.ErrorCode.INTERNAL_ERROR;
        };
    }

    @Override
    public Result<Void> upload(String blobId, byte[] bytes) {
        return toJavaResult(() -> {
            var request = BlobsProtoBuf.UploadArgs.newBuilder()
                    .setBlobId(blobId)
                    .setData(com.google.protobuf.ByteString.copyFrom(bytes))
                    .build();
            stub.upload(request);
            return null;
        });
    }

    @Override
    public Result<byte[]> download(String blobId) {
        return toJavaResult(() -> {
            var request = BlobsProtoBuf.DownloadArgs.newBuilder()
                    .setBlobId(blobId)
                    .build();
            var response = stub.download(request);
            Log.info("GRPCBlobsClient Download");

            List<byte[]> byteList = new ArrayList<>();

            while (response.hasNext()) {
                byteList.add(response.next().toByteArray());
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            for (byte[] byteArray : byteList) {
                try {
                    outputStream.write(byteArray);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
            byte[] data = outputStream.toByteArray();
            try {
                outputStream.close();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

            return data;
        });
    }


    @Override
    public Result<Void> delete(String blobId) {
        return toJavaResult(() -> {
            var request = BlobsProtoBuf.DeleteArgs.newBuilder()
                    .setBlobId(blobId)
                    .build();
            return null;
        });
    }
}
