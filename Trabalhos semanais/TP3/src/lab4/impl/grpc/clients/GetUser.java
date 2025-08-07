package lab4.impl.grpc.clients;

import java.io.IOException;
import java.net.URI;
import java.util.logging.Logger;

import lab4.api.java.User;

public class GetUser {
    	private static Logger Log = Logger.getLogger(CreateUser.class.getName());

	public static void main(String[] args) throws IOException {
		
		if( args.length != 3) {
			System.err.println( "Use: java lab4.clients.CreateUser url userId password ");
			return;
		}
		
		String serverUrl = args[0];
		String userId = args[1];
		String password = args[2];
		
		var client = new GrpcUsersClient( URI.create( serverUrl ) );
		
		var result = client.getUser(userId, password);
		if( result.isOK() )
			Log.info("user found: " + result.value() );
		else
			Log.info("Get user failed with error: " + result.error());
	}
}
