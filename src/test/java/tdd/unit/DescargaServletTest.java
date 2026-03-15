package tdd.unit;

import documentos.web.DescargaServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.*;

class DescargaServletTest {

    @Test
    @DisplayName("GET /descargar con datos validos fuerza descarga y hace auditoria")
    void doGetDescargaExitosa() throws Exception {
        DescargaServlet servlet = new DescargaServlet();
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse resp = mock(HttpServletResponse.class);

        // Simula la petición del usuario
        when(req.getParameter("file")).thenReturn("demanda_firmada.pdf");
        when(req.getParameter("encargo")).thenReturn("1234");

        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        when(resp.getWriter()).thenReturn(pw);

        // Ejecuta
        servlet.doGet(req, resp);
        pw.flush();

        // Verifica que se enviaron las cabeceras HTTP correctas (CA01)
        verify(resp).setContentType("application/pdf");
        verify(resp).setHeader("Content-Disposition", "attachment; filename=\"demanda_firmada.pdf\"");

        // Verifica el registro de auditoría (CA03)
        assertFalse(DescargaServlet.ultimoRegistroAuditoria.isEmpty());
        assertTrue(DescargaServlet.ultimoRegistroAuditoria.contains("demanda_firmada.pdf"));
    }


    @Test
    @DisplayName("GET /descargar de un documento eliminado lógicamente devuelve error 410")
    void doGetDocumentoEliminadoLogicamente() throws Exception {
        DescargaServlet servlet = new DescargaServlet();
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse resp = mock(HttpServletResponse.class);

        when(req.getParameter("file")).thenReturn("borrador_antiguo.docx");
        when(req.getParameter("encargo")).thenReturn("1234");

        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        when(resp.getWriter()).thenReturn(pw);

        DescargaServlet.ultimoRegistroAuditoria = "";

        servlet.doGet(req, resp);
        pw.flush();

        verify(resp).setStatus(HttpServletResponse.SC_GONE);
        assertTrue(sw.toString().contains("Error: Documento no disponible."));

        assertTrue(DescargaServlet.ultimoRegistroAuditoria.isEmpty());
    }


    @Test
    @DisplayName("GET /descargar sin permisos devuelve error 403 y mensaje de acceso denegado")
    void doGetAccesoDenegado() throws Exception {
        DescargaServlet servlet = new DescargaServlet();
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse resp = mock(HttpServletResponse.class);

        when(req.getParameter("file")).thenReturn("documento_privado.pdf");
        when(req.getParameter("encargo")).thenReturn("9999");

        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        when(resp.getWriter()).thenReturn(pw);

        DescargaServlet.ultimoRegistroAuditoria = "";

        servlet.doGet(req, resp);
        pw.flush();

        verify(resp).setStatus(HttpServletResponse.SC_FORBIDDEN);
        assertTrue(sw.toString().contains("Error: Acceso denegado"));
        assertTrue(DescargaServlet.ultimoRegistroAuditoria.isEmpty());
    }

    @Test
    @DisplayName("GET /descargar con fallo interno devuelve 500 y mensaje de tolerancia a fallos")
    void doGetFalloInfraestructura() throws Exception {
        DescargaServlet servlet = new DescargaServlet();
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse resp = mock(HttpServletResponse.class);

        when(req.getParameter("file")).thenReturn("documento_corrupto.pdf");
        when(req.getParameter("encargo")).thenReturn("1234");

        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        when(resp.getWriter()).thenReturn(pw);


        servlet.doGet(req, resp);
        pw.flush();
        // Verifica que devuelve el estado 500
        verify(resp).setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        // Comprueba que el mensaje de error controlado coincide con el diseño UI
        assertTrue(sw.toString().contains("Error: Descargar no éxito el documento, inténtalo de nuevo"));
    }
}