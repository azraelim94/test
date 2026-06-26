@ECHO off
color 03
TITLE AIONMIX - CHAT SERVER CONSOLE
:START
ECHO Starting Lightning Digital - Chat Server in %MODE% mode.
"C:\Program Files\Java\jdk1.8.0_202\bin\java.exe" -Xms1024m -Xmx2048m -server -Duser.timezone=GMT+3 -Dfile.encoding=UTF-8 -cp ./libs/*;LD-Chat.jar com.aionemu.chatserver.ChatServer
SET CLASSPATH=%OLDCLASSPATH%
IF ERRORLEVEL 2 GOTO START
IF ERRORLEVEL 1 GOTO ERROR
IF ERRORLEVEL 0 GOTO END
:ERROR
ECHO.
ECHO AIONMIX - Chat Server has terminated abnormaly!
ECHO.
PAUSE
EXIT
:END
ECHO.
ECHO AIONMIX - Chat Server is terminated!
ECHO.
PAUSE
EXIT