COMP301 – Software Architectures | gRPC Product Service
Buğra Ömer Demirel · Student ID 20241604035 · Individual submission

The server stores seven products in memory across Electronics, Books, Home and Accessories. The client connects to localhost:9090 and demonstrates unary calls, server streaming and error handling.
Build and run
Use JDK 21 and Maven 3.9.x or a compatible Maven 3.x release. Tested on macOS with Temurin 21.0.7 and Maven 3.10.3. Run each command from the directory containing pom.xml.
Check that mvn -version reports Java 21.

Build once, and repeat after changes to product.proto.
mvn clean compile
Start the server in terminal 1. The client uses localhost:9090.
mvn exec:java -Dexec.mainClass="com.example.product.server.ProductServer"
Run the client in terminal 2.
mvn exec:java -Dexec.mainClass="com.example.product.client.ProductClient"
Verified results
Call Observed result
GetProduct IDs 101, 102 and 103 returned Keyboard, Monitor and Dune. The monitor was marked unavailable.
GetProduct(999) The client caught NOT_FOUND and continued.
GetAvailableProducts One response contained IDs 101, 103, 104, 106 and 107.
StreamProducts The client printed the same five products individually as they arrived.
GetProduct(107) The normal run returned Mug. The delayed run produced DEADLINE_EXCEEDED. Both runs completed the subsequent list and stream calls.


The Product message adds float rating = 7 while preserving fields 1–6. The client displays the rating for each product.

The serialization check for ProductRequest produces
Hex: 08 96 01
Decoded ID: 150
Deadline demo
Stop the server with Ctrl+C. Restart it with the following command.
mvn -Ddemo.delay=true exec:java -Dexec.mainClass="com.example.product.server.ProductServer"
Run the same client again. Only GetProduct(107) waits three seconds, exceeding
the two-second deadline. Expect ID 107: DEADLINE_EXCEEDED, followed by the list
and stream. Restart the server without the flag for normal operation.
Limitations
The repository is in memory. This local lab uses plaintext transport.
No known lab requirements remain unimplemented in the application.