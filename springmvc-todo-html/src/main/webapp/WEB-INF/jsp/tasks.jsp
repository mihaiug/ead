<%@ include file="header.jsp" %>
<!-- Page content (Begin)  -->

    <c:choose>
      <c:when test="${not empty filteredUser}">
        <h1>Tasks for user: <c:out value="${filteredUser.name}"/></h1>
        <div class="infoblock">
          Active filter: showing tasks assigned to <strong><c:out value="${filteredUser.name}"/></strong>
          (<c:out value="${filteredUser.email}"/>) - 
          <a href="<c:url value='/tasks'/>">Clear filter (Show all tasks)</a>
        </div>
      </c:when>
      <c:otherwise>
        <h1>List of tasks</h1>
      </c:otherwise>
    </c:choose>

    <c:if test="${not empty message}">
      <div class="infoblock"><c:out value="${message}"/></div>
    </c:if>
	
    <c:if test="${not empty errorMessage}">
      <div class="errorblock"><c:out value="${errorMessage}"/></div>
    </c:if>
	
    <div>
      <a href="<c:url value='/task/add'/>">Add New Task</a> | 
      <a href="<c:url value='/users'/>">View Users</a>
      <c:if test="${not empty filteredUser}">
        | <a href="<c:url value='/tasks'/>">View All Tasks</a>
      </c:if>
    </div>
    <br/>

    <c:choose>
      <c:when test="${empty tasks}">
        <p>No tasks found<c:if test="${not empty filteredUser}"> for <strong><c:out value="${filteredUser.name}"/></strong></c:if>.</p>
      </c:when>
      <c:otherwise>
        <table border="1" cellpadding="4" cellspacing="0">
          <thead>
            <tr>
              <th>Id</th>
              <th>Name</th>
              <th>Status</th>
              <th>Assigned User</th>    		
              <th>Due Date</th>
              <th>Description</th>
              <th colspan="2">Operations</th>
            </tr>
          </thead>
          <tbody>
            <c:forEach items="${tasks}" var="task">
              <tr>
                <td><c:out value="${task.id}"/></td>
                <td><c:out value="${task.name}"/></td>
                <td><c:out value="${task.status.displayName}"/></td>
                <td>
                  <a href="<c:url value='/user/${task.user.id}/tasks'/>">
                    <c:out value="${task.user.name}"/>
                  </a>
                </td>
                <td><c:out value="${task.dueDate}"/></td>
                <td><c:out value="${task.description}"/></td>
                <td><a href="<c:url value='/task/update?id=${task.id}'/>">Edit</a></td>
                <td>
                  <a href="<c:url value='/task/delete?id=${task.id}'/>"
                     onclick="return confirm('Are you sure you want to delete this task?');">Delete</a>
                </td>
              </tr>    	
            </c:forEach>
          </tbody>
        </table>
      </c:otherwise>
    </c:choose>
    
<!-- Page content (End)    -->
<%@ include file="footer.jsp" %>