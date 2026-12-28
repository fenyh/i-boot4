#!/bin/bash

# 应用程序相关变量
# cron配置：*/5 * * * * sh /home/app/telecontrol-api/java_status_monitor.sh
APP_NAME="i-demo-api.jar"
APP_PATH="/home/app/i-demo-api"
APP_SPRING_PROFILES_ACTIVE=prod  # 默认为prod，可通过外部参数覆盖

# 检查程序是否在运行
is_exist(){
    pid=$(ps -ef | grep $APP_NAME | grep -v grep | awk '{print $2}')
    if [ -z "${pid}" ]; then
        return 1
    else
        echo "Application is running with PID: ${pid}"
        return 0
    fi
}

# 输出运行状态并尝试启动程序（如果未运行）
status(){
    is_exist
    if [ $? -eq 1 ]; then
        echo "Attempting to start application..."
        cd ${APP_PATH}
        nohup java --add-opens java.base/java.lang=ALL-UNNAMED --add-opens java.base/java.util=ALL-UNNAMED  -Dfile.encoding=UTF-8 -jar -Xmx4g -Xms4g -XX:+UnlockExperimentalVMOptions -XX:+UseZGC $APP_PATH/$APP_NAME --spring.profiles.active=${APP_spring_profiles_active} >/dev/null 2>nohup.log &
        sleep 5 # 等待几秒确保应用程序有足够的时间启动
        is_exist || echo "Failed to start application, please check the application log file"
    else
        echo "Application is already running."
    fi
}

# 加载环境变量
source /etc/profile

# 执行状态检查
status