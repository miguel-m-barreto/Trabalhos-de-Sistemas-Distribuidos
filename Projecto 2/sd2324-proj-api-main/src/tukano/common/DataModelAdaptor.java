package tukano.common;

import tukano.api.Short;
import tukano.api.User;
import tukano.impl.grpc.generated_java.ShortsProtoBuf.GrpcShort;
import tukano.impl.grpc.generated_java.UsersProtoBuf.GrpcUser;

public class DataModelAdaptor {

    public static User GrpcUser_to_User(GrpcUser from) {
        return new User(
                from.getUserId(),
                from.getPassword(),
                from.getEmail(),
                from.getDisplayName());
    }

    public static GrpcUser User_to_GrpcUser(User from) {
        return GrpcUser.newBuilder()
                .setUserId(from.getUserId())
                .setPassword(from.getPwd())
                .setEmail(from.getEmail())
                .setDisplayName(from.getDisplayName())
                .build();
    }

    public static Short GrpcShort_to_Short(GrpcShort grpcShort) {
        return new Short(
                grpcShort.getShortId(),
                grpcShort.getOwnerId(),
                grpcShort.getBlobUrl(),
                grpcShort.getTimestamp(),
                grpcShort.getTotalLikes()
        );
    }

    public static GrpcShort Short_to_GrpcShort(Short shortModel) {
        return GrpcShort.newBuilder()
                .setShortId(shortModel.getShortId())
                .setOwnerId(shortModel.getOwnerId())
                .setBlobUrl(shortModel.getBlobUrl())
                .setTimestamp(shortModel.getTimestamp())
                .setTotalLikes(shortModel.getTotalLikes())
                .build();
    }
}