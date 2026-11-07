Community Services App
======================

Requirements
- Java 17 or newer
- MySQL 8
- MySQL JDBC driver (mysql-connector-j .jar) from https://dev.mysql.com/downloads/connector/j/

Setup
1. Run sql/schema.sql in MySQL (MySQL Workbench: File > Open SQL Script, then Execute).
2. Put the mysql-connector-j .jar file in the lib folder.
3. Put your MySQL user and password in db.properties.

Open in Eclipse
- File > Import > General > Existing Projects into Workspace > select this folder > Finish.
- Right-click the .jar in lib > Build Path > Add to Build Path.
- Right-click src/communityapp/Main.java > Run As > Java Application.

Open in IntelliJ IDEA
- File > Open > select this folder. Any .jar in lib is picked up automatically.
- If asked for a JDK: File > Project Structure > Project > SDK, choose 17 or newer.
- Open src/communityapp/Main.java and click Run.

Sample login
- sam@example.com / resident123

Phase I features: create an account, log in, view upcoming community events, log out.
