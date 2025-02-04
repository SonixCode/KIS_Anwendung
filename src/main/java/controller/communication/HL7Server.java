package controller.communication;

import ca.uhn.hl7v2.DefaultHapiContext;
import ca.uhn.hl7v2.HapiContext;
import ca.uhn.hl7v2.app.HL7Service;
import ca.uhn.hl7v2.llp.MinLowerLayerProtocol;
import ca.uhn.hl7v2.llp.MllpConstants;
import ca.uhn.hl7v2.protocol.ReceivingApplication;
import ca.uhn.hl7v2.validation.builder.support.NoValidationBuilder;
import org.jooq.DSLContext;
import controller.DatabaseConnection;
import java.net.InetAddress;
import java.sql.SQLException;

public class HL7Server {

    private HL7Service server = null;

    private final CommunicationsController communicationsController;

    public HL7Server(CommunicationsController controller) {
        this.communicationsController = controller;
    }

    public static String getServerAddress() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            e.printStackTrace();
            return "Unknown";
        }
    }

    public static int getServerPort() {
        return 1010;
    }

    public void stopServer() {
        if (this.server != null) {
            server.stop();
        }
    }

    public void startServer() throws InterruptedException, SQLException {
        try {
            // property for encoding
            System.setProperty(MllpConstants.CHARSET_KEY, "UTF-8");

            // Create a HAPI context
            HapiContext context = new DefaultHapiContext();

            // Configure MinLowerLayerProtocol to use UTF-8 encoding
            MinLowerLayerProtocol utf = new MinLowerLayerProtocol();
            utf.setCharset("UTF-8");
            context.setLowerLayerProtocol(utf);

            // Disable validation to accept all HL7 messages
            context.setValidationRuleBuilder(new NoValidationBuilder());

            int port = 1010;
            server = context.newServer(port, false);

            DSLContext dslContext = DatabaseConnection.getInstance().getContext();

            server.registerApplication("ADT", "A01", new ADTMessageHandler(dslContext, communicationsController));
            server.registerApplication("BAR", "P05", new BARMessageSender(dslContext, communicationsController));

            server.registerConnectionListener(new TheConnectionListener());

            server.startAndWait();

            System.out.println("HL7 Server started on port " + port);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error starting HL7 Server", e);
        }
    }
}
