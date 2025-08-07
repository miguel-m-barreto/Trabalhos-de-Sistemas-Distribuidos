package tukano.shorts.rest;

import org.glassfish.jersey.jdkhttp.JdkHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;
import tukano.Discovery;

import javax.net.ssl.SSLContext;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.URI;
import java.util.logging.Logger;

public class RestShortsServer {

    public static final int PORT = 8040;
    public static final int DISCOVERY_PORT = 8000;
    public static final String SERVICE = "shorts";
    private static final String SERVER_URI_FMT = "https://%s:%s/rest";
    private static final int BUF_SIZE = 1024;
    private static Logger Log = Logger.getLogger(RestShortsServer.class.getName());
    private static Discovery d = Discovery.getInstance();

    static {
        System.setProperty("java.net.preferIPv4Stack", "true");
    }

    public static void main(String[] args) {
        try {
            ResourceConfig config = new ResourceConfig();
            config.register(RestShortsResource.class);

            String ip = InetAddress.getLocalHost().getHostName();//getHostAddress() -> getHostname()
            String serverURIString = String.format(SERVER_URI_FMT, ip, PORT);

            URI serverURI = new URI(serverURIString);

            JdkHttpServerFactory.createHttpServer(serverURI, config, SSLContext.getDefault());

            Log.info(String.format("%s Server ready @ %s\n", SERVICE, serverURI));

            // Announce server
            d.announce(SERVICE, serverURI.toString());

            try (var ss = new ServerSocket(DISCOVERY_PORT)) {
                Log.info("Accepting connections at: " + ss.getLocalSocketAddress());
                while (true) {
                    var cs = ss.accept();

                    Log.info("Accepted connection from client at: " + cs.getRemoteSocketAddress());

                    int n;
                    var buf = new byte[BUF_SIZE];

                    while ((n = cs.getInputStream().read(buf)) > 0)
                        System.out.write(buf, 0, n);

                }
            }

        } catch (Exception e) {

            e.printStackTrace();
        }

    }
}
