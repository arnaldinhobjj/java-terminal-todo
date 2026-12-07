@echo off
if not exist out mkdir out
javac -d out src\com\todo\model\*.java src\com\todo\storage\*.java src\com\todo\service\*.java src\com\todo\cli\*.java src\com\todo\Main.java
if errorlevel 1 exit /b 1
java -cp out com.todo.Main %*
