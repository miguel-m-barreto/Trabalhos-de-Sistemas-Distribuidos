package lab4.impl.grpc.servers;

import static lab4.impl.grpc.common.DataModelAdaptor.GrpcUser_to_User;
import static lab4.impl.grpc.common.DataModelAdaptor.User_to_GrpcUser;

import io.grpc.BindableService;
import io.grpc.ServerServiceDefinition;
import io.grpc.stub.StreamObserver;
import lab4.api.java.Result;
import lab4.api.java.Users;
import lab4.impl.grpc.generated_java.UsersGrpc;
import lab4.impl.grpc.generated_java.UsersProfoBuf.CreateUserArgs;
import lab4.impl.grpc.generated_java.UsersProfoBuf.CreateUserResult;
import lab4.impl.grpc.generated_java.UsersProfoBuf.DeleteUserArgs;
import lab4.impl.grpc.generated_java.UsersProfoBuf.DeleteUserResult;
import lab4.impl.grpc.generated_java.UsersProfoBuf.GetUserArgs;
import lab4.impl.grpc.generated_java.UsersProfoBuf.GetUserResult;
import lab4.impl.grpc.generated_java.UsersProfoBuf.GrpcUser;
import lab4.impl.grpc.generated_java.UsersProfoBuf.SearchUserArgs;
import lab4.impl.grpc.generated_java.UsersProfoBuf.UpdateUserArgs;
import lab4.impl.grpc.generated_java.UsersProfoBuf.UpdateUserResult;
import lab4.impl.java.JavaUsers;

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
		String id = request.getUserId();
		String pwd = request.getPwd();
		
		var res = impl.getUser(id, pwd);
		if( ! res.isOK() ) 
			responseObserver.onError(errorCodeToStatus(res.error()));
		else {
			responseObserver.onNext( GetUserResult.newBuilder().setUser(User_to_GrpcUser(res.value())).build());
			responseObserver.onCompleted();
		}
    }

	@Override
    public void updateUser(UpdateUserArgs request, StreamObserver<UpdateUserResult> responseObserver) {
		String userId = request.getUserId();
		String pwd = request.getPwd();

		String updatedDisplayName = request.getUser().getDisplayName();
    	String updatedEmail = request.getUser().getEmail();

		var user = impl.getUser(userId, pwd);

		user.value().setDisplayName(updatedDisplayName);
		user.value().setEmail(updatedEmail);

		var res = impl.updateUser(userId, pwd, user.value());
		
		if( ! res.isOK() ) 
			responseObserver.onError(errorCodeToStatus(res.error()));
		else {
			responseObserver.onNext( UpdateUserResult.newBuilder().setUser(User_to_GrpcUser(res.value())).build());
			responseObserver.onCompleted();
		}

		//throw new RuntimeException("Not Implemented...");
   }

	@Override
    public void deleteUser(DeleteUserArgs request, StreamObserver<DeleteUserResult> responseObserver) {
		String userId = request.getUserId();
		String pwd = request.getPwd();

		var res = impl.deleteUser(userId, pwd);

		if( ! res.isOK() ) 
			responseObserver.onError(errorCodeToStatus(res.error()));
		else {
			responseObserver.onNext(DeleteUserResult.newBuilder().setUser(User_to_GrpcUser(res.value())).build());
			responseObserver.onCompleted();
		}

		//throw new RuntimeException("Not Implemented...");
    }

	@Override
    public void searchUsers(SearchUserArgs request, StreamObserver<GrpcUser> responseObserver) {
		String pattern = request.getPattern();

		var res = impl.searchUsers(pattern);

		if( ! res.isOK() ) 
			responseObserver.onError(errorCodeToStatus(res.error()));
		else {
			//responseObserver.onNext(DeleteUserResult.newBuilder().setUser(User_to_GrpcUser(res.value())).build());
			responseObserver.onCompleted();	
		}
		//throw new RuntimeException("Not Implemented...");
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
