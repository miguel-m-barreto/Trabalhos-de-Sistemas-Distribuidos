package lab9.impl.grpc.server;

import static lab9.impl.grpc.common.DataModelAdaptor.GrpcUser_to_User;

import io.grpc.BindableService;
import io.grpc.ServerServiceDefinition;
import io.grpc.stub.StreamObserver;
import lab9.api.java.Result;
import lab9.api.java.Users;
import lab9.impl.grpc.generated_java.UsersGrpc;
import lab9.impl.grpc.generated_java.UsersProtoBuf.CreateUserArgs;
import lab9.impl.grpc.generated_java.UsersProtoBuf.CreateUserResult;
import lab9.impl.grpc.generated_java.UsersProtoBuf.DeleteUserArgs;
import lab9.impl.grpc.generated_java.UsersProtoBuf.DeleteUserResult;
import lab9.impl.grpc.generated_java.UsersProtoBuf.GetUserArgs;
import lab9.impl.grpc.generated_java.UsersProtoBuf.GetUserResult;
import lab9.impl.grpc.generated_java.UsersProtoBuf.GrpcUser;
import lab9.impl.grpc.generated_java.UsersProtoBuf.SearchUserArgs;
import lab9.impl.grpc.generated_java.UsersProtoBuf.UpdateUserArgs;
import lab9.impl.grpc.generated_java.UsersProtoBuf.UpdateUserResult;
import lab9.impl.java.JavaUsers;

public class GrpcUsersServerStub implements UsersGrpc.AsyncService, BindableService{

	Users impl = new JavaUsers();
	
	 @Override 
	 public final ServerServiceDefinition bindService() {
	      return UsersGrpc.bindService(this);
	 }

	@Override
    public void createUser(CreateUserArgs request, StreamObserver<CreateUserResult> responseObserver) {
    	var res = impl.createUser( GrpcUser_to_User(request.getUser()));	
    	if( ! res.isOK() ) 
    		responseObserver.onError(errorCodeToStatus(res.error()));
    	else {
			responseObserver.onNext( CreateUserResult.newBuilder().setUserId( res.value() ).build());
			responseObserver.onCompleted();
    	}
    }

	@Override
    public void getUser(GetUserArgs request, StreamObserver<GetUserResult> responseObserver) {
		throw new RuntimeException("Not Implemented...");
    }

	@Override
    public void updateUser(UpdateUserArgs request, StreamObserver<UpdateUserResult> responseObserver) {
		throw new RuntimeException("Not Implemented...");
   }

	@Override
    public void deleteUser(DeleteUserArgs request, StreamObserver<DeleteUserResult> responseObserver) {
		throw new RuntimeException("Not Implemented...");
    }

	@Override
    public void searchUsers(SearchUserArgs request, StreamObserver<GrpcUser> responseObserver) {
		throw new RuntimeException("Not Implemented...");
  }
    
    protected static Throwable errorCodeToStatus( Result.ErrorCode error ) {
    	var status =  switch( error) {
    	case NOT_FOUND -> io.grpc.Status.NOT_FOUND; 
    	case CONFLICT -> io.grpc.Status.ALREADY_EXISTS;
    	case FORBIDDEN -> io.grpc.Status.PERMISSION_DENIED;
    	case NOT_IMPLEMENTED -> io.grpc.Status.UNIMPLEMENTED;
    	case BAD_REQUEST -> io.grpc.Status.INVALID_ARGUMENT;
    	default -> io.grpc.Status.INTERNAL;
    	};
    	
    	return status.asException();
    }
}
