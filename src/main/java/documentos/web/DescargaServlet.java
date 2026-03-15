package documentos.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;

public class DescargaServlet extends HttpServlet {

    // Simula un registro de auditoría en memoria para poder testearlo
    public static String ultimoRegistroAuditoria = "";

    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String filename = req.getParameter("file");
        String encargo = req.getParameter("encargo");

        // Simulación de camino funcional (CA01)
        if ("demanda_firmada.pdf".equals(filename) && "1234".equals(encargo)) {
            // 1. Cabeceras para forzar la descarga en el navegador
            resp.setContentType("application/pdf");
            resp.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"");
            // 2. Registro de auditoría
            ultimoRegistroAuditoria = "Usuario_Test descargó " + filename + " en " + System.currentTimeMillis();
            // 3. Escribir el contenido del archivo
            PrintWriter out = resp.getWriter();
            out.print("%PDF-1.4... (Contenido binario simulado del PDF)");
            out.flush();

        // Simulación de Eliminación Lógica (CA02)
        } else if ("borrador_antiguo.docx".equals(filename) && "1234".equals(encargo)) {
            resp.setStatus(HttpServletResponse.SC_GONE); // Error 410: Recurso eliminado
            resp.setContentType("text/plain;charset=UTF-8");
            PrintWriter out = resp.getWriter();
            out.print("Error: Documento no disponible.");
            out.flush();

        // Simula un error interno de infraestructura (CA03)
        } else if ("documento_corrupto.pdf".equals(filename) && "1234".equals(encargo)) {
            // Establece el código 500 de error interno del servidor
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.setContentType("text/plain;charset=UTF-8");
            PrintWriter out = resp.getWriter();
            out.print("Error: Descargar no éxito el documento, inténtalo de nuevo");
            out.flush();

        // Simula la falta de permisos o encargo incorrecto (CA04)
        } else {
            // Establece el código 403 de acceso prohibido
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            resp.setContentType("text/plain;charset=UTF-8");
            PrintWriter out = resp.getWriter();
            out.print("Error: Acceso denegado");
            out.flush();
        }
    }


}