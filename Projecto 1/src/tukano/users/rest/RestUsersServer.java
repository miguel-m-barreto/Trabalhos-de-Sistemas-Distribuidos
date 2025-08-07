package tukano.users.rest;

import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.URI;
import java.util.logging.Logger;

import org.glassfish.jersey.jdkhttp.JdkHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;

import tukano.Discovery;

public class RestUsersServer {

	private static Logger Log = Logger.getLogger(RestUsersServer.class.getName());

	static {
		System.setProperty("java.net.preferIPv4Stack", "true");
	}

	public static final int PORT = 8080;
	public static final int DISCOVERY_PORT = 9000;
	public static final String SERVICE = "UsersService";
	private static final String SERVER_URI_FMT = "http://%s:%s/rest";

	private static final int BUF_SIZE = 1024;

	public static void main(String[] args) {
		try {
			ResourceConfig config = new ResourceConfig();
			config.register(RestUsersResource.class);

			String ip = InetAddress.getLocalHost().getHostAddress();
			String serverURIString = String.format(SERVER_URI_FMT, ip, PORT);
			System.out.printf("RestUsersServer %s \n", serverURIString);

			// build the URI
			URI serverURI = new URI(serverURIString);

			JdkHttpServerFactory.createHttpServer(serverURI, config);

			Log.info(String.format("%s Server ready @ %s\n", SERVICE, serverURI));

			// Announce server
			Discovery.getInstance().announce(SERVICE, serverURI.toString());

			try (var ss = new ServerSocket(DISCOVERY_PORT)) {
				Log.info("Accepting connections at: " + ss.getLocalSocketAddress());
				while (true) {
					var cs = ss.accept();

					Log.info("Accepted connection from client at: " + cs.getRemoteSocketAddress());

					int n;
					var buf = new byte[BUF_SIZE];

					while ((n = cs.getInputStream().read(buf)) > 0)
						System.out.write(buf, 0, n);

					Log.info("Connection closed.");
				}
			}

		} catch (Exception e) {

			e.printStackTrace();
		}

	}

}

