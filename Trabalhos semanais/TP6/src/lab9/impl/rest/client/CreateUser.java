package lab9.impl.rest.client;

import java.net.URI;

import lab9.api.java.User;

public class CreateUser {

	public static void main(String[] args) throws Exception {
		if( args.length != 1 ) {
			System.err.println("usage: missing argument <server_uri>");
			System.exit(0);
		}
		var serverURI = args[0];
		
		var users = new RestUsersClient( URI.create( serverURI ));
		
		var res = users.createUser( new User("Jimmy Wales", "12345", "wales@wikipedia.com", "Jimmy 'wikipedia' Wales"));
		System.out.println( res );
	}

}
