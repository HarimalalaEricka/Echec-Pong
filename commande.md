javac -d bin -cp "D:\S5\Programmation\ChessPong - Copie\ChessPong-Ejb\target\chesspong-ejb-1.0-SNAPSHOT.jar;C:\wildfly-37.0.1.Final\wildfly-37.0.1.Final\bin\client\jboss-client.jar" src\chesspong\model\*.java src\chesspong\server\*.java

java -cp "bin;D:\S5\Programmation\ChessPong - Copie\ChessPong-Ejb\target\chesspong-ejb-1.0-SNAPSHOT.jar;C:\wildfly-37.0.1.Final\wildfly-37.0.1.Final\bin\client\jboss-client.jar" chesspong.server.Serveur


javac -d bin -cp "D:\S5\Programmation\ChessPong - Copie\ChessPong-Ejb\target\chesspong-ejb-1.0-SNAPSHOT.jar" src/chesspong/model/*.java src/chesspong/client/*.java

java -cp "bin;D:\S5\Programmation\ChessPong - Copie\ChessPong-Ejb\target\chesspong-ejb-1.0-SNAPSHOT.jar" chesspong.client.Client