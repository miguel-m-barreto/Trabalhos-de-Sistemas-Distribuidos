package lab4.impl.grpc.clients;

import java.io.IOException;
import java.net.URI;
import java.util.logging.Logger;

import lab4.api.java.User;

public class UpdateUser {
    	private static Logger Log = Logger.getLogger(UpdateUser.class.getName());

	public static void main(String[] args) throws IOException {
		
		if( args.length != 5) {
			System.err.println( "Use: java lab4.clients.UpdateUser url userId password email displayName");
			return;
		}
		
		String serverUrl = args[0];
		String userId = args[1];
		String password = args[2];
        String email = args[3];
        String displayName = args[4];
        User user = new User (userId, password, email, displayName);
		System.out.println("user: " + user);
		var client = new GrpcUsersClient( URI.create( serverUrl ) );
		
		var result = client.updateUser(userId, password, user);
		if( result.isOK() )
			Log.info("user updated: " + result.value() );
		else
			Log.info("Update user failed with error: " + result.error());
	}
}
