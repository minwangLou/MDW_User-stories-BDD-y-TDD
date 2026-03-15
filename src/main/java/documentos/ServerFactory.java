package documentos;

import documentos.web.DescargaServlet;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;

public class ServerFactory {
    public static Server create(int port) {
        Server server = new Server(port);
        ServletContextHandler context = new ServletContextHandler(ServletContextHandler.SESSIONS);
        context.setContextPath("/");

        // Registra la ruta de descargas
        context.addServlet(new ServletHolder(new DescargaServlet()), "/descargar");

        server.setHandler(context);
        return server;
    }
}