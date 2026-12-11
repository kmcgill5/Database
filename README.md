@javac --module-path "C:\Program Files\Java\javafx-sdk-25.0.2\lib" --add-modules javafx.controls -cp ".;mysql-connector-j-26.10.0.jar" *.java
@java --module-path "C:\Program Files\Java\javafx-sdk-25.0.2\lib" --add-modules javafx.controls --enable-native-access=javafx.graphics -cp ".;mysql-connector-j-26.10.0.jar" Main

javac --module-path "C:\Program Files\Java\javafx-sdk-25.0.2\lib" --add-modules javafx.controls -cp ".;mysql-connector-j-26.10.0.jar;dotenv-java-3.2.0.jar" *.java
java --module-path "C:\Program Files\Java\javafx-sdk-25.0.2\lib" --add-modules javafx.controls --enable-native-access=javafx.graphics -cp ".;mysql-connector-j-26.10.0.jar;dotenv-java-3.2.0.jar" Main
