#!/bin/bash

# 运行电商购物系统

# 编译项目
echo "正在编译项目..."
./build.sh

if [ $? -ne 0 ]; then
    echo "编译失败，请检查错误信息"
    exit 1
fi

# 启动服务器
echo "正在启动服务器..."
java -cp "build/classes:lib/*" com.ecommerce.Application
