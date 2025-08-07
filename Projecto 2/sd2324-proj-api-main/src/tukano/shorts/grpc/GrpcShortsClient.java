package tukano.shorts.grpc;

import io.grpc.Status;
import io.grpc.Status.Code;
import io.grpc.StatusRuntimeException;
import io.grpc.netty.GrpcSslContexts;
import io.grpc.netty.NettyChannelBuilder;
import io.netty.handler.ssl.SslContextBuilder;
import tukano.api.Short;
import tukano.api.java.Result;
import tukano.api.java.Result.ErrorCode;
import tukano.api.java.Shorts;
import tukano.impl.grpc.generated_java.ShortsGrpc;
import tukano.impl.grpc.generated_java.ShortsProtoBuf.*;

import javax.net.ssl.TrustManagerFactory;
import java.io.FileInputStream;
import java.net.URI;
import java.security.KeyStore;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

import static tukano.api.java.Result.error;
import static tukano.api.java.Result.ok;
import static tukano.common.DataModelAdaptor.GrpcShort_to_Short;


public class GrpcShortsClient implements Shorts {
    private static final long GRPC_REQUEST_TIMEOUT = 5000;
    final ShortsGrpc.ShortsBlockingStub stub;

    public GrpcShortsClient(URI serverURI) {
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
            stub = ShortsGrpc.newBlockingStub(channel).withDeadlineAfter(GRPC_REQUEST_TIMEOUT, TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
/*
        var channel = ManagedChannelBuilder.forAddress(serverURI.getHost(), serverURI.getPort()).usePlaintext().build();
        stub = ShortsGrpc.newBlockingStub(channel).withDeadlineAfter(GRPC_REQUEST_TIMEOUT, TimeUnit.MILLISECONDS);
    */
    }

    static <T> Result<T> toJavaResult(Supplier<T> func) {
        try {
            return ok(func.get());
        } catch (StatusRuntimeException sre) {
            var code = sre.getStatus().getCode();
            if (code == Code.UNAVAILABLE || code == Code.DEADLINE_EXCEEDED) throw sre;
            return error(statusToErrorCode(sre.getStatus()));
        }
    }

    static ErrorCode statusToErrorCode(Status status) {
        return switch (status.getCode()) {
            case OK -> ErrorCode.OK;
            case NOT_FOUND -> ErrorCode.NOT_FOUND;
            case ALREADY_EXISTS -> ErrorCode.CONFLICT;
            case PERMISSION_DENIED -> ErrorCode.FORBIDDEN;
            case INVALID_ARGUMENT -> ErrorCode.BAD_REQUEST;
            case UNIMPLEMENTED -> ErrorCode.NOT_IMPLEMENTED;
            default -> ErrorCode.INTERNAL_ERROR;
        };
    }

    @Override
    public Result<Short> createShort(String userId, String password) {
        return toJavaResult(() -> {
            var res = stub.createShort(CreateShortArgs.newBuilder().setUserId(userId).setPassword(password).build());

            return GrpcShort_to_Short(res.getValue());
        });
    }

    public Result<Void> deleteShort(String shortId, String password) {
        return toJavaResult(() -> {
            var res = stub.deleteShort(DeleteShortArgs.newBuilder().setShortId(shortId).setPassword(password).build());

            return null;
        });
    }

    @Override
    public Result<Short> getShort(String shortId) {
        return toJavaResult(() -> {
            var res = stub.getShort(GetShortArgs.newBuilder().setShortId(shortId).build());
            return GrpcShort_to_Short(res.getValue());
        });
    }

    @Override
    public Result<List<String>> getShorts(String userId) {
        return toJavaResult(() -> {
            var res = stub.getShorts(GetShortsArgs.newBuilder().setUserId(userId).build());

            return new ArrayList<>(res.getShortIdList());
        });
    }

    @Override
    public Result<Void> follow(String userId1, String userId2, boolean isFollowing, String password) {
        return toJavaResult(() -> {
            stub.follow(FollowArgs.newBuilder().setUserId1(userId1).setUserId2(userId2).setIsFollowing(isFollowing).setPassword(password).build());
            return null;
        });
    }


    @Override
    public Result<List<String>> followers(String userId, String password) {
        return toJavaResult(() -> {
            var res = stub.followers(FollowersArgs.newBuilder().setUserId(userId).setPassword(password).build());

            return new ArrayList<>(res.getUserIdList());
        });
    }

    @Override
    public Result<Void> like(String shortId, String userId, boolean isLiked, String password) {
        return toJavaResult(() -> {
            stub.like(LikeArgs.newBuilder().setShortId(shortId).setUserId(userId).setIsLiked(isLiked).setPassword(password).build());

            return null;
        });
    }

    @Override
    public Result<List<String>> likes(String shortId, String password) {
        return toJavaResult(() -> {
            var res = stub.likes(LikesArgs.newBuilder().setShortId(shortId).setPassword(password).build());

            List<String> likedUserIds = res.getUserIdList();
            return likedUserIds;
        });
    }

    @Override
    public Result<List<String>> getFeed(String userId, String password) {
        return toJavaResult(() -> {
            var res = stub.getFeed(GetFeedArgs.newBuilder().setUserId(userId).setPassword(password).build());

            List<String> shortIds = new ArrayList<>();
            shortIds.addAll(res.getShortIdList());
            return shortIds;
        });
    }

    @Override
    public Result<Void> deleteUserDependencies(String userId, String pwd) {
        return toJavaResult(() ->{
            stub.deleteDependencies(DeleteDependenciesArgs.newBuilder().setUserId(userId).setPassword(pwd).build());

            return null;
        });
    }

}
