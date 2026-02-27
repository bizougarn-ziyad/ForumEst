<%@ page import="jakarta.servlet.http.HttpSession" %>
<%
HttpSession currentSession = request.getSession(false);
if (currentSession != null && currentSession.getAttribute("loggedStudent") != null) {
    response.sendRedirect(request.getContextPath() + "/home");
} else {
    response.sendRedirect(request.getContextPath() + "/login");
}
%>
