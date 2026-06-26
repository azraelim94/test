@ECHO off
color 03
TITLE AIONMIX - GAME SERVER CONSOLE
:START
ECHO Starting Aion Desire - Game Server in %MODE% mode.
"C:\Program Files\Java\jdk1.8.0_202\bin\java.exe" -Xms4096m -Xmx8192m -server -Duser.timezone=GMT+3 -Dfile.encoding=UTF-8 -cp ./libs/*;Game-4.8.jar org.lightning.digital.game.GameServer
SET CLASSPATH=%OLDCLASSPATH%
IF ERRORLEVEL 2 GOTO START
IF ERRORLEVEL 1 GOTO ERROR
IF ERRORLEVEL 0 GOTO END
:ERROR
ECHO.
ECHO AIONMIX - Game Server has terminated abnormaly!
ECHO.
PAUSE
EXIT
:END
ECHO.
ECHO AIONMIX - Game Server is terminated!
ECHO.
PAUSE
EXIT