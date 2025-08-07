package tukano.users.grpc;

import io.grpc.BindableService;
import io.grpc.ServerServiceDefinition;
import io.grpc.stub.StreamObserver;
import tukano.api.java.Result;
import tukano.api.java.Users;
import tukano.impl.grpc.generated_java.UsersGrpc;
import tukano.impl.grpc.generated_java.UsersProtoBuf.*;
import tukano.users.java.JavaUsers;

import static tukano.common.DataModelAdaptor.GrpcUser_to_User;
import static tukano.common.DataModelAdaptor.User_to_GrpcUser;

public class GrpcUsersServerStub implements UsersGrpc.AsyncService, BindableService {

    Users impl = new JavaUsers();

    protected static Throwable errorCodeToStatus(Result.ErrorCode error) {
        var status = switch (error) {
            case NOT_FOUND -> io.grpc.Status.NOT_FOUND;
            case CONFLICT -> io.grpc.Status.ALREADY_EXISTS;
            case FORBIDDEN -> io.grpc.Status.PERMISSION_DENIED;
            case NOT_IMPLEMENTED -> io.grpc.Status.UNIMPLEMENTED;
            case BAD_REQUEST -> io.grpc.Status.INVALID_ARGUMENT;
            default -> io.grpc.Status.INTERNAL;
        };

        return status.asException();
    }

    @Override
    public final ServerServiceDefinition bindService() {
        return UsersGrpc.bindService(this);
    }

    @Override
    public void createUser(CreateUserArgs request, StreamObserver<CreateUserResult> responseObserver) {
        var res = impl.createUser(GrpcUser_to_User(request.getUser()));
        if (!res.isOK())
            responseObserver.onError(errorCodeToStatus(res.error()));
        else {
            responseObserver.onNext(CreateUserResult.newBuilder().setUserId(res.value()).build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getUser(GetUserArgs request, StreamObserver<GetUserResult> responseObserver) {
        String id = request.getUserId();
        String pwd = request.getPassword();

        var res = impl.getUser(id, pwd);
        if (!res.isOK())
            responseObserver.onError(errorCodeToStatus(res.error()));
        else {
            responseObserver.onNext(GetUserResult.newBuilder().setUser(User_to_GrpcUser(res.value())).build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void updateUser(UpdateUserArgs request, StreamObserver<UpdateUserResult> responseObserver) {
        var res = impl.updateUser(request.getUserId(), request.getPassword(), GrpcUser_to_User(request.getUser()));

        if (!res.isOK())
            responseObserver.onError(errorCodeToStatus(res.error()));
        else {
            responseObserver.onNext(UpdateUserResult.newBuilder().setUser(User_to_GrpcUser(res.value())).build());
            responseObserver.onCompleted();
        }

    }

    @Override
    public void deleteUser(DeleteUserArgs request, StreamObserver<DeleteUserResult> responseObserver) {
        String userId = request.getUserId();
        String pwd = request.getPassword();

        var res = impl.deleteUser(userId, pwd);

        if (!res.isOK())
            responseObserver.onError(errorCodeToStatus(res.error()));
        else {
            responseObserver.onNext(DeleteUserResult.newBuilder().setUser(User_to_GrpcUser(res.value())).build());
            responseObserver.onCompleted();
        }

    }

    @Override
    public void searchUsers(SearchUserArgs request, StreamObserver<GrpcUser> responseObserver) {
        String pattern = request.getPattern();

        var res = impl.searchUsers(pattern);

        if (!res.isOK())
            responseObserver.onError(errorCodeToStatus(res.error()));
        else {
            //responseObserver.onNext();
            for (int i = 0; i < res.value().size(); i++) {
                responseObserver.onNext(User_to_GrpcUser(res.value().get(i)));
            }
            responseObserver.onCompleted();
        }
    }
}
