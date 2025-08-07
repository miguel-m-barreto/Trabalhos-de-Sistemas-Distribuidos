package lab9.impl.grpc.client;

import static lab9.impl.grpc.common.DataModelAdaptor.User_to_GrpcUser;

import java.io.FileInputStream;
import java.net.URI;
import java.security.KeyStore;
import java.util.List;
import java.util.function.Supplier;

import javax.net.ssl.TrustManagerFactory;

import io.grpc.Status;
import io.grpc.Status.Code;
import io.grpc.StatusRuntimeException;
import io.grpc.netty.GrpcSslContexts;
import io.grpc.netty.NettyChannelBuilder;
import io.netty.handler.ssl.SslContextBuilder;
import lab9.api.java.Result;
import lab9.api.java.Result.ErrorCode;
import lab9.api.java.User;
import lab9.api.java.Users;
import lab9.impl.grpc.generated_java.UsersGrpc;
import lab9.impl.grpc.generated_java.UsersProtoBuf.CreateUserArgs;

public class GrpcUsersClient implements Users {

	final UsersGrpc.UsersBlockingStub stub;

	public GrpcUsersClient(URI serverURI) {
		try {
			var trustStore = System.getProperty("javax.net.ssl.trustStore");
			var trustStorePassword = System.getProperty("javax.net.ssl.trustStorePassword");

			var keystore = KeyStore.getInstance(KeyStore.getDefaultType());
			try (var in = new FileInputStream(trustStore)) {
				keystore.load(in, trustStorePassword.toCharArray());
			}

			var trustManagerFactory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
			trustManagerFactory.init(keystore);

			var sslContext = GrpcSslContexts.configure(SslContextBuilder.forClient().trustManager(trustManagerFactory))
					.build();

			var channel = NettyChannelBuilder.forAddress(serverURI.getHost(), serverURI.getPort())
					.sslContext(sslContext).build();

			stub = UsersGrpc.newBlockingStub(channel);
		} catch (Exception x) {
			x.printStackTrace();
			throw new RuntimeException(x);
		}
	}

	@Override
	public Result<String> createUser(User user) {
		return toJavaResult(() -> {
			var res = stub.createUser(CreateUserArgs.newBuilder().setUser(User_to_GrpcUser(user)).build());
			return res.getUserId();
		});
	}

	@Override
	public Result<User> getUser(String userId, String pwd) {
		throw new RuntimeException("Not Implemented...");
	}

	@Override
	public Result<User> updateUser(String userId, String pwd, User user) {
		throw new RuntimeException("Not Implemented...");
	}

	@Override
	public Result<User> deleteUser(String userId, String pwd) {
		throw new RuntimeException("Not Implemented...");
	}

	@Override
	public Result<List<User>> searchUsers(String pattern) {
		throw new RuntimeException("Not Implemented...");
	}

	static <T> Result<T> toJavaResult(Supplier<T> func) {
		try {
			return Result.ok(func.get());
		} catch (StatusRuntimeException sre) {
			var code = sre.getStatus().getCode();
			if (code == Code.UNAVAILABLE || code == Code.DEADLINE_EXCEEDED)
				throw sre;
			return Result.error(statusToErrorCode(sre.getStatus()));
		}
	}

	static Result.ErrorCode statusToErrorCode(Status status) {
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
}
