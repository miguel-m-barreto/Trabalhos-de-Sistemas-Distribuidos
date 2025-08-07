package tukano.blobs.grpc;

import io.grpc.netty.GrpcSslContexts;
import io.grpc.netty.NettyServerBuilder;
import io.netty.handler.ssl.SslContextBuilder;
import tukano.Discovery;
import tukano.api.java.Blobs;

import javax.net.ssl.KeyManagerFactory;
import java.io.FileInputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.security.KeyStore;
import java.util.logging.Logger;


public class GrpcBlobsServer {
    public static final int PORT = 9020;
    public static final int DISCOVERY_PORT = 8000;
    private static final String GRPC_CTX = "/grpc";
    private static final String SERVER_BASE_URI = "grpc://%s:%s%s";
    private static final String SERVICE = "blobs";
    private static final int BUF_SIZE = 1024;
    private static final Logger Log = Logger.getLogger(GrpcBlobsServer.class.getName());

    public static void main(String[] args) throws Exception {
        var keyStore = System.getProperty("javax.net.ssl.keyStore");
        var keyStorePassword = System.getProperty("javax.net.ssl.keyStorePassword");

        var keystore = KeyStore.getInstance(KeyStore.getDefaultType());
        try (var in = new FileInputStream(keyStore)) {
            keystore.load(in, keyStorePassword.toCharArray());
        }

        var keyManagerFactory = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        keyManagerFactory.init(keystore, keyStorePassword.toCharArray());

        var stub = new GrpcBlobsServerStub();

        var sslContext = GrpcSslContexts.configure(SslContextBuilder.forServer(keyManagerFactory)).build();
        var server = NettyServerBuilder.forPort(PORT).addService(stub).sslContext(sslContext).build();

        var serverURI = String.format(SERVER_BASE_URI, InetAddress.getLocalHost().getHostAddress(), PORT, GRPC_CTX);

        Log.info(String.format("%s gRPC Server ready @ %s\n", Blobs.NAME, serverURI));
        server.start();

        Discovery.getInstance().announce(SERVICE, serverURI);

        try (var ss = new ServerSocket(DISCOVERY_PORT)) {
            while (true) {
                var cs = ss.accept();

                int n;
                var buf = new byte[BUF_SIZE];

                while ((n = cs.getInputStream().read(buf)) > 0) System.out.write(buf, 0, n);

            }
        }

    }


}
