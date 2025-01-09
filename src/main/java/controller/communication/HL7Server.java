package controller.communication;

import ca.uhn.hl7v2.DefaultHapiContext;
import ca.uhn.hl7v2.HapiContext;
import ca.uhn.hl7v2.app.HL7Service;
import org.jooq.DSLContext;
import controller.DatabaseConnection;
import java.net.InetAddress;

public class HL7Server {

    private HL7Service server = null;
    private int port = 1010;

    public String getServerAddress() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            e.printStackTrace();
            return "Unknown";
        }
    }

    public int getServerPort() {
        return port;
    }
    public void stopServer() {
        if (this.server != null) {
            server.stop();
        }
    }

    public void startServer() {
        try {
            // Create the HAPI context
            HapiContext hapiContext = new DefaultHapiContext();

            // Start the HL7 server on port 1010
            server = hapiContext.newServer(1010, false);

            // Get the database context using JOOQ
            DSLContext dslContext = DatabaseConnection.getInstance().getContext();

            // Register the handler for ADT A01 messages
            CommunicationsController controller = new CommunicationsController(
                    dslContext,
                    getServerAddress(),
                    getServerPort()
            );
            server.registerApplication("ADT", "A01", new ADTMessageHandler(dslContext, controller));

            // Register the handler for BAR P05 messages
            server.registerApplication("BAR", "P05", new BARMessageSender(dslContext));

            //Register the ConnectionListener to get notified if Connection comes in or gets lost
            server.registerConnectionListener(new TheConnectionListener());

            // Start the server and keep it running
            server.startAndWait();

            System.out.println("HL7 Server started on port 1010...");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

