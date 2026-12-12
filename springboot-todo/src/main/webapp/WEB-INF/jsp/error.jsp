<%@ include file="header.jsp" %>
<!-- Page content (Begin) -->

  <h1>Error <c:out value="${statusCode}" /></h1>
  <div class="error">
    Error: <c:out value="${errorMessage}" /><br/>
    URL: <c:out value="${url}" />
  </div>

<!-- Page content (End) -->
<%@ include file="footer.jsp" %>