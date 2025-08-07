package tukano.users;

import java.io.IOException;
import java.net.URI;
import java.util.logging.Logger;

import tukano.users.rest.RestUsersClient;

public class SearchUsers {
    private static Logger Log = Logger.getLogger(SearchUsers.class.getName());

	public static void main(String[] args) throws IOException {
		
		if( args.length != 2) {
			System.err.println( "Use: java lab2.clients.SearchUsers url pattern ");
			return;
		}
		
		String serverUrl = args[0];
		String pattern = args[1];

        var client = new RestUsersClient( URI.create( serverUrl ) );
        var result = client.searchUsers(pattern);
        if(result.isOK()){
            Log.info("Search users:" + result.value() );
        }else{
            Log.info("Search users failed with error: " + result.error());  
        }
}
}