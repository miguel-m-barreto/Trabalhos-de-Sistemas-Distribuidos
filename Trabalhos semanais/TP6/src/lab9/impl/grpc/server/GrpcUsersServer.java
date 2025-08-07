package lab9.impl.grpc.server;

import java.io.FileInputStream;
import java.net.InetAddress;
import java.security.KeyStore;
import java.util.logging.Logger;

import javax.net.ssl.KeyManagerFactory;

import io.grpc.netty.GrpcSslContexts;
import io.grpc.netty.NettyServerBuilder;
import io.netty.handler.ssl.SslContextBuilder;
import lab9.api.java.Users;

public class GrpcUsersServer {
	public static final int PORT = 8080;

	private static final String GRPC_CTX = "/gprc";
	private static final String SERVER_BASE_URI = "grpc://%s:%s%s";

	private static Logger Log = Logger.getLogger(GrpcUsersServer.class.getName());

	public static void main(String[] args) throws Exception {

			var keyStore = System.getProperty("javax.net.ssl.keyStore");
			var keyStorePassword = System.getProperty("javax.net.ssl.keyStorePassword");

			var keystore = KeyStore.getInstance(KeyStore.getDefaultType());
			try (var in = new FileInputStream(keyStore)) {
				keystore.load(in, keyStorePassword.toCharArray());
			}
			
			var keyManagerFactory = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
			keyManagerFactory.init(keystore, keyStorePassword.toCharArray());

			var stub = new GrpcUsersServerStub();
			
			var sslContext = GrpcSslContexts.configure(SslContextBuilder.forServer(keyManagerFactory)).build();			
			var server = NettyServerBuilder.forPort(PORT).addService(stub).sslContext(sslContext).build();
			
		var serverURI = String.format(SERVER_BASE_URI, InetAddress.getLocalHost().getHostAddress(), PORT, GRPC_CTX);

		Log.info(String.format("%s gRPC Server ready @ %s\n", Users.NAME, serverURI));
		server.start().awaitTermination();
	}
}
