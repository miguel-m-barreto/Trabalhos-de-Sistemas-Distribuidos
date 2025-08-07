package lab4.impl.grpc.common;

import lab4.api.java.User;
import lab4.impl.grpc.generated_java.UsersProfoBuf.GrpcUser;

public class DataModelAdaptor {

	public static User GrpcUser_to_User( GrpcUser from )  {
		return new User( 
				from.getUserId(), 
				from.getPassword(), 
				from.getEmail(), 
				from.getDisplayName());
	}

	public static GrpcUser User_to_GrpcUser( User from )  {
		return GrpcUser.newBuilder()
				.setUserId( from.getUserId())
				.setPassword( from.getPwd())
				.setEmail( from.getEmail())
				.setDisplayName( from.getDisplayName())
				.build();
	}

}
