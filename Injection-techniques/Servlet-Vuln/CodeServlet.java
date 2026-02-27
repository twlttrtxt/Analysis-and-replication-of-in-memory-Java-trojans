package org.example;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import jdk.jshell.JShell;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet(
        name="CodeServlet",
        urlPatterns = {"/example"}
)
public class CodeServlet extends HttpServlet{
    public void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/html");
        String checkParam = request.getParameter("login");
        boolean checkEnabled = "true".equalsIgnoreCase(checkParam);
        if (checkEnabled) {
            response.setHeader("WWW-Authenticate", "Basic realm=\"Restricted Area\"");
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        PrintWriter out = response.getWriter();
        out.println("<html><head>");
        out.println("<style>");
        out.println("body {");
        out.println("    font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Arial, sans-serif;");
        out.println("    background-color: #f4f6f9;");
        out.println("    margin: 40px;");
        out.println("    color: #333;");
        out.println("}");
        out.println("h1 {");
        out.println("    font-size: 28px;");
        out.println("    color: #1f2937;");
        out.println("    margin-bottom: 20px;");
        out.println("    border-bottom: 2px solid #e5e7eb;");
        out.println("    padding-bottom: 8px;");
        out.println("}");
        out.println("p {");
        out.println("    font-size: 16px;");
        out.println("    line-height: 1.6;");
        out.println("    margin-bottom: 16px;");
        out.println("    color: #4b5563;");
        out.println("}");
        out.println("label {");
        out.println("    font-weight: 600;");
        out.println("    display: block;");
        out.println("    margin-bottom: 6px;");
        out.println("    color: #374151;");
        out.println("}");
        out.println("button {");
        out.println("    background-color: #2563eb;");
        out.println("    color: white;");
        out.println("    border: none;");
        out.println("    padding: 10px 18px;");
        out.println("    border-radius: 6px;");
        out.println("    font-size: 14px;");
        out.println("    cursor: pointer;");
        out.println("    transition: background-color 0.2s ease, transform 0.1s ease;");
        out.println("}");
        out.println("button:hover {");
        out.println("    background-color: #1d4ed8;");
        out.println("}");
        out.println("button:active {");
        out.println("    transform: scale(0.97);");
        out.println("}");
        out.println("textarea {");
        out.println("    width: 100%;");
        out.println("    padding: 10px;");
        out.println("    border-radius: 6px;");
        out.println("    border: 1px solid #d1d5db;");
        out.println("    font-size: 14px;");
        out.println("    resize: vertical;");
        out.println("    margin-bottom: 12px;");
        out.println("}");
        out.println("textarea:focus {");
        out.println("    outline: none;");
        out.println("    border-color: #2563eb;");
        out.println("    box-shadow: 0 0 0 2px rgba(37, 99, 235, 0.2);");
        out.println("}");
        out.println("</style>");
        out.println("</head><body>");
        out.println("<h1>Example Code Injection Vulnerability</h1>");
        out.println("<p>This example illustrates how a Tomcat server can be infected through Java code execution vulnerabilities.</p>");
        out.println("<p>Enter the payload which dynamically registers a custom filter below:</p>");
        out.println("<form method='post' action='example'>");
        out.println("<label>Enter code here:</label><br>");
        out.println("<textarea name='payload' rows='15' cols='80'></textarea></br>");
        out.println("<button type='submit'>Submit code</button>");
        out.println("</form>");
        out.println("<p>After registering the Filter, the credential harvester can be tested using this login prompt:</p>");
        out.println("<button onclick=\"window.location='/example?login=true';\">Login</button>");
        out.println("</body></html>");
    }

    public void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        String payload = request.getParameter("payload");
        payload = payload.replace("\r\n", "\n");
        String[] lines = payload.split("\n");
        StringBuilder imports = new StringBuilder();
        StringBuilder code = new StringBuilder();
        for (String line : lines) {
            line = line.trim();
            if (line.startsWith("import ")) {
                imports.append(line).append("\n");
            } else if (!line.isEmpty()) {
                code.append(line).append("\n");
            }
        }
        String output = "";
        out.println("<html></head>");
        out.println("<style>");
        out.println("body {");
        out.println("    font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Arial, sans-serif;");
        out.println("    background-color: #f4f6f9;");
        out.println("    margin: 40px;");
        out.println("    color: #333;");
        out.println("}");
        out.println("h1 {");
        out.println("    font-size: 28px;");
        out.println("    color: #1f2937;");
        out.println("    margin-bottom: 20px;");
        out.println("    border-bottom: 2px solid #e5e7eb;");
        out.println("    padding-bottom: 8px;");
        out.println("}");
        out.println("p {");
        out.println("    font-size: 16px;");
        out.println("    line-height: 1.6;");
        out.println("    margin-bottom: 16px;");
        out.println("    color: #4b5563;");
        out.println("}");
        out.println("button {");
        out.println("    background-color: #2563eb;");
        out.println("    color: white;");
        out.println("    border: none;");
        out.println("    padding: 10px 18px;");
        out.println("    border-radius: 6px;");
        out.println("    font-size: 14px;");
        out.println("    cursor: pointer;");
        out.println("    transition: background-color 0.2s ease, transform 0.1s ease;");
        out.println("}");
        out.println("button:hover {");
        out.println("    background-color: #1d4ed8;");
        out.println("}");
        out.println("button:active {");
        out.println("    transform: scale(0.97);");
        out.println("}");
        out.println("</style>");
        out.println("</head><body>");
        out.println("<h1>Code has been executed!</h1>");
        try {
            JShell jshell = JShell.builder()
                    .executionEngine("local")
                    .build();
            if (!imports.isEmpty()) {
                jshell.eval(imports.toString());
            }
            if (!code.isEmpty()) {
                String wrappedCode = "void runCode() {\n" + code.toString() + "\n}";
                jshell.eval(wrappedCode);
                jshell.eval("runCode();");
            }
            output = "It worked!";
        }catch (Exception e){
            output = "Something went wrong!";
        }
        out.println("<p>" + output + "</p>");
        out.println("<button onclick=\"window.location='/example';\">Go Back</button>");
        out.println("</body></html>");
    }
}
