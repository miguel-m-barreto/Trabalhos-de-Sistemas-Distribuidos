package tukano;

import java.net.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/**
 * <p>A class interface to perform service discovery based on periodic
 * announcements over multicast communication.</p>
 */

public interface Discovery {

    /**
     * Get the instance of the Discovery service
     *
     * @return the singleton instance of the Discovery service
     */
    public static Discovery getInstance() {
        return DiscoveryImpl.getInstance();
    }

    /**
     * Used to announce the URI of the given service name.
     *
     * @param serviceName - the name of the service
     * @param serviceURI  - the uri of the service
     */
    public void announce(String serviceName, String serviceURI);

    /**
     * Get discovered URIs for a given service name
     *
     * @param serviceName - name of the service
     * @param minReplies  - minimum number of requested URIs. Blocks until the number is satisfied.
     * @return array with the discovered URIs for the given service name.
     */
    public URI[] knownUrisOf(String serviceName, int minReplies);
}

/**
 * Implementation of the multicast discovery service
 */
class DiscoveryImpl implements Discovery {

    static final int DISCOVERY_RETRY_TIMEOUT = 10000;

    //The multicast endpoint assigned to perform discovery.
    static final int DISCOVERY_ANNOUNCE_PERIOD = 1000;
    // allowed IP Multicast range: 224.0.0.1 - 239.255.255.255
    static final InetSocketAddress DISCOVERY_ADDR = new InetSocketAddress("225.225.0.0", 8000);
    // Used to separate the two fields that make up a service announcement.
    private static final String DELIMITER = "\t";
    private static final int MAX_DATAGRAM_SIZE = 65536;
    private static Logger Log = Logger.getLogger(Discovery.class.getName());
    private static Discovery singleton;

    private final Map<String, List<URI>> discoveredServices = new HashMap<>();

    private DiscoveryImpl() {
        this.startListener();
    }

    synchronized static Discovery getInstance() {
        if (singleton == null) {
            singleton = new DiscoveryImpl();
        }
        return singleton;
    }

    @Override
    public void announce(String serviceName, String serviceURI) {
        Log.info(String.format("Starting Discovery announcements on: %s for: %s -> %s\n", DISCOVERY_ADDR, serviceName,
                serviceURI));

        var pktBytes = String.format("%s%s%s", serviceName, DELIMITER, serviceURI).getBytes();
        var pkt = new DatagramPacket(pktBytes, pktBytes.length, DISCOVERY_ADDR);

        // start thread to send periodic announcements
        new Thread(() -> {
            try (var ds = new DatagramSocket()) {
                while (true) {
                    try {
                        ds.send(pkt);
                        Thread.sleep(DISCOVERY_ANNOUNCE_PERIOD);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    @Override
    public URI[] knownUrisOf(String serviceName, int minEntries) {
        //Check: enough entries for the service?
        if (discoveredServices.containsKey(serviceName) &&
                discoveredServices.get(serviceName).size() >= minEntries) {
            //Convert list to array and return
            return discoveredServices.get(serviceName).toArray(new URI[0]);
        } else {
            // Not enough entries: return empty array
            return new URI[0];
        }
    }

    private void startListener() {
        Log.info(String.format("Starting discovery on multicast group: %s, port: %d\n", DISCOVERY_ADDR.getAddress(),
                DISCOVERY_ADDR.getPort()));

        new Thread(() -> {
            try (var ms = new MulticastSocket(DISCOVERY_ADDR.getPort())) {
                ms.joinGroup(DISCOVERY_ADDR, NetworkInterface.getByInetAddress(InetAddress.getLocalHost()));
                for (; ; ) {
                    try {
                        var pkt = new DatagramPacket(new byte[MAX_DATAGRAM_SIZE], MAX_DATAGRAM_SIZE);
                        ms.receive(pkt);

                        var msg = new String(pkt.getData(), 0, pkt.getLength());
                        //Log.info(String.format("Received: %s", msg));

                        var parts = msg.split(DELIMITER);
                        if (parts.length == 2) {
                            var serviceName = parts[0];
                            var uri = URI.create(parts[1]);

                            updateDiscoveredUris(serviceName, uri);

                        }

                    } catch (Exception x) {
                        x.printStackTrace();
                    }
                }
            } catch (Exception x) {
                x.printStackTrace();
            }
        }).start();
    }

    private void updateDiscoveredUris(String serviceName, URI uri) {
        if (discoveredServices.containsKey(serviceName)) {
            discoveredServices.get(serviceName).add(uri);
        } else {
            discoveredServices.put(serviceName, new ArrayList<>());
            discoveredServices.get(serviceName).add(uri);
        }
    }
}