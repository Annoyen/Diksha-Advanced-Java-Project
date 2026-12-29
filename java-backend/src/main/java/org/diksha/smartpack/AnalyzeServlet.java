package org.diksha.smartpack;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

@WebServlet(name = "AnalyzeServlet", urlPatterns = "/api/analyze")
public final class AnalyzeServlet extends HttpServlet {
    private static final int MAX_REQUEST_BYTES = 1_000_000;
    private static final ObjectMapper JSON = new ObjectMapper();
    private final ComplianceService complianceService = new ComplianceService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json");
        response.setHeader("Cache-Control", "no-store");

        if (request.getContentLengthLong() > MAX_REQUEST_BYTES) {
            writeJson(response, HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE,
                    Map.of("error", "Request too large. Maximum request size is 1 MB."));
            return;
        }

        try {
            JsonNode body = JSON.readTree(request.getInputStream());
            if (body == null || !body.isObject()) {
                writeJson(response, HttpServletResponse.SC_BAD_REQUEST,
                        Map.of("error", "Please send a JSON scan payload."));
                return;
            }
            String ocrText = body.path("ocrText").asText("");
            JsonNode context = body.path("context");
            writeJson(response, HttpServletResponse.SC_OK, complianceService.assess(ocrText, context));
        } catch (IOException | IllegalArgumentException ex) {
            writeJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    Map.of("error", "Please send a valid scan payload."));
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setHeader("Allow", "POST");
        writeJson(response, HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                Map.of("error", "Use POST with an OCR text payload."));
    }

    private static void writeJson(HttpServletResponse response, int status, Object body) throws IOException {
        response.setStatus(status);
        JSON.writeValue(response.getOutputStream(), body);
    }
}
