@echo off
chcp 65001 >nul
set JAVA_HOME=C:\Users\ADMIN\.jdks\ms-21.0.11
set CATALINA_HOME=D:\apache-tomcat-9.0.124
echo Starting Tomcat 9 on http://localhost:8080/club-sign/ ...
call "%CATALINA_HOME%\bin\startup.bat"
