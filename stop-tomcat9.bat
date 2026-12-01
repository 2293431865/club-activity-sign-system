@echo off
chcp 65001 >nul
set JAVA_HOME=C:\Users\ADMIN\.jdks\ms-21.0.11
set CATALINA_HOME=D:\apache-tomcat-9.0.124
echo Stopping Tomcat 9 ...
call "%CATALINA_HOME%\bin\shutdown.bat"
