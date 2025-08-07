package tukano.shorts.grpc;

import io.grpc.netty.GrpcSslContexts;
import io.grpc.netty.NettyServerBuilder;
import io.netty.handler.ssl.SslContextBuilder;
import tukano.Discovery;
import tukano.api.java.Shorts;

import javax.net.ssl.KeyManagerFactory;
import java.io.FileInputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.security.KeyStore;
import java.util.logging.Logger;

public class GrpcShortsServer {
    public static final int PORT = 9040;
    public static final int DISCOVERY_PORT = 8000;

    private static final int BUF_SIZE = 1024;

    private static final String SERVICE = "shorts";
    private static final String GRPC_CTX = "/grpc";
    private static final String SERVER_BASE_URI = "grpc://%s:%s%s";
    private static Discovery d = Discovery.getInstance();

    private static Logger Log = Logger.getLogger(GrpcShortsServer.class.getName());

    public static void main(String[] args) throws Exception {

        var keyStore = System.getProperty("javax.net.ssl.keyStore");
        var keyStorePassword = System.getProperty("javax.net.ssl.keyStorePassword");

        var keystore = KeyStore.getInstance(KeyStore.getDefaultType());
        try (var in = new FileInputStream(keyStore)) {
            keystore.load(in, keyStorePassword.toCharArray());
        }

        var keyManagerFactory = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        keyManagerFactory.init(keystore, keyStorePassword.toCharArray());

        var stub = new GrpcShortsServerStub();

        var sslContext = GrpcSslContexts.configure(SslContextBuilder.forServer(keyManagerFactory)).build();
        var server = NettyServerBuilder.forPort(PORT).addService(stub).sslContext(sslContext).build();

        var serverURI = String.format(SERVER_BASE_URI, InetAddress.getLocalHost().getHostName(), PORT, GRPC_CTX);//getHostAddress() -> getHostName()

        Log.info(String.format("%s gRPC Server ready @ %s\n", Shorts.NAME, serverURI));
        server.start();

        d.announce(SERVICE, serverURI);

        try (var ss = new ServerSocket(DISCOVERY_PORT)) {
            while (true) {
                var cs = ss.accept();

                int n;
                var buf = new byte[BUF_SIZE];

                while ((n = cs.getInputStream().read(buf)) > 0)
                    System.out.write(buf, 0, n);

                Log.info("Connection closed.");
            }
        }

    }
}
