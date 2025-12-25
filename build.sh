#!/bin/bash

# 创建编译目录
mkdir -p build/classes

# 下载SQLite JDBC驱动和Gson库
mkdir -p lib
cd lib

if [ ! -f sqlite-jdbc-3.45.0.0.jar ]; then
    echo "Downloading SQLite JDBC driver..."
    wget https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.45.0.0/sqlite-jdbc-3.45.0.0.jar 2>/dev/null || \
    curl -L -o sqlite-jdbc-3.45.0.0.jar https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.45.0.0/sqlite-jdbc-3.45.0.0.jar
fi

if [ ! -f gson-2.10.1.jar ]; then
    echo "Downloading Gson library..."
    wget https://repo1.maven.org/maven2/com/google/code/gson/gson/2.10.1/gson-2.10.1.jar 2>/dev/null || \
    curl -L -o gson-2.10.1.jar https://repo1.maven.org/maven2/com/google/code/gson/gson/2.10.1/gson-2.10.1.jar
fi

if [ ! -f slf4j-api-2.0.9.jar ]; then
    echo "Downloading SLF4J API..."
    wget https://repo1.maven.org/maven2/org/slf4j/slf4j-api/2.0.9/slf4j-api-2.0.9.jar 2>/dev/null || \
    curl -L -o slf4j-api-2.0.9.jar https://repo1.maven.org/maven2/org/slf4j/slf4j-api/2.0.9/slf4j-api-2.0.9.jar
fi

if [ ! -f slf4j-simple-2.0.9.jar ]; then
    echo "Downloading SLF4J Simple..."
    wget https://repo1.maven.org/maven2/org/slf4j/slf4j-simple/2.0.9/slf4j-simple-2.0.9.jar 2>/dev/null || \
    curl -L -o slf4j-simple-2.0.9.jar https://repo1.maven.org/maven2/org/slf4j/slf4j-simple/2.0.9/slf4j-simple-2.0.9.jar
fi

cd ..

# 编译Java代码
echo "Compiling Java sources..."
find src/main/java -name "*.java" > sources.txt
javac -d build/classes -cp "lib/*" @sources.txt
rm sources.txt

echo "Build completed!"
