package lab4.impl.grpc.clients;

import static lab4.api.java.Result.error;
import static lab4.api.java.Result.ok;
import static lab4.impl.grpc.common.DataModelAdaptor.GrpcUser_to_User;
import static lab4.impl.grpc.common.DataModelAdaptor.User_to_GrpcUser;

import java.net.URI;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

import io.grpc.ManagedChannelBuilder;
import io.grpc.Status;
import io.grpc.Status.Code;
import io.grpc.StatusRuntimeException;
import lab4.api.java.Result;
import lab4.api.java.Result.ErrorCode;
import lab4.api.java.User;
import lab4.api.java.Users;
import lab4.impl.grpc.generated_java.UsersGrpc;
import lab4.impl.grpc.generated_java.UsersProfoBuf.CreateUserArgs;
import lab4.impl.grpc.generated_java.UsersProfoBuf.DeleteUserArgs;
import lab4.impl.grpc.generated_java.UsersProfoBuf.GetUserArgs;
import lab4.impl.grpc.generated_java.UsersProfoBuf.UpdateUserArgs;

public class GrpcUsersClient implements Users {

	private static final long GRPC_REQUEST_TIMEOUT = 5000;
	final UsersGrpc.UsersBlockingStub stub;

	public GrpcUsersClient(URI serverURI) {
		var channel = ManagedChannelBuilder.forAddress(serverURI.getHost(), serverURI.getPort()).usePlaintext().build();
		stub = UsersGrpc.newBlockingStub( channel ).withDeadlineAfter(GRPC_REQUEST_TIMEOUT, TimeUnit.MILLISECONDS);
	}

	@Override
	public Result<String> createUser(User user) {
		return toJavaResult(() -> {
			var res = stub.createUser(CreateUserArgs.newBuilder()
				.setUser(User_to_GrpcUser(user))
				.build());
			return res.getUserId();
		});
	}

	@Override
	public Result<User> getUser(String userId, String pwd) {
		return toJavaResult(() -> {
			var res = stub.getUser(GetUserArgs.newBuilder()
				.setUserId(userId)
				.setPwd(pwd)
				.build());
			return GrpcUser_to_User(res.getUser());
		});
	}

	@Override
	public Result<User> updateUser(String userId, String pwd, User user) {
		return toJavaResult(() -> {
			var res = stub.updateUser(UpdateUserArgs.newBuilder()
				.setUser(User_to_GrpcUser(user))
				.setUserId(userId)
				.setPwd(pwd)
				.build());
			return GrpcUser_to_User(res.getUser());
		});
		//throw new RuntimeException("Not Implemented...");
	}

	@Override
	public Result<User> deleteUser(String userId, String pwd) {
		return toJavaResult(() -> {
			var res = stub.deleteUser(DeleteUserArgs.newBuilder()
				.setUserId(userId)
				.setPwd(pwd)
				.build());
			return GrpcUser_to_User(res.getUser());
		});
		//throw new RuntimeException("Not Implemented...");
	}

	@Override
	public Result<List<User>> searchUsers(String pattern) {
		throw new RuntimeException("Not Implemented...");
	}
	
	static <T> Result<T> toJavaResult(Supplier<T> func) {
		try {
			return ok(func.get());
		} catch(StatusRuntimeException sre) {
			var code = sre.getStatus().getCode();
			if( code == Code.UNAVAILABLE || code == Code.DEADLINE_EXCEEDED )
				throw sre;
			return error( statusToErrorCode( sre.getStatus() ) );
		}
	}
	
	static ErrorCode statusToErrorCode( Status status ) {
    	return switch( status.getCode() ) {
    		case OK -> ErrorCode.OK;
    		case NOT_FOUND -> ErrorCode.NOT_FOUND;
    		case ALREADY_EXISTS -> ErrorCode.CONFLICT;
    		case PERMISSION_DENIED -> ErrorCode.FORBIDDEN;
    		case INVALID_ARGUMENT -> ErrorCode.BAD_REQUEST;
    		case UNIMPLEMENTED -> ErrorCode.NOT_IMPLEMENTED;
    		default -> ErrorCode.INTERNAL_ERROR;
    	};
    }	
}
