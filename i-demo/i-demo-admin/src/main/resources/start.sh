#!/bin/bash
#这里可替换为你自己的执行程序，其他代码无需更改
APP_NAME=i-demo-admin.jar
APP_PATH=/home/app/i-demo-admin
APP_spring_profiles_active=test
#使用说明，用来提示输入参数
usage() {
 echo "Usage: sh 脚本名.sh [start|stop|restart|status]"
 exit 1
}

#检查程序是否在运行
is_exist(){
 pid=`ps -ef|grep $APP_NAME|grep -v grep|awk '{print $2}' `
 #如果不存在返回1，存在返回0
 if [ -z "${pid}" ]; then
 return 1
 else
 return 0
 fi
}

#启动方法
start(){
 is_exist
 if [ $? -eq "0" ]; then
 echo "${APP_NAME} is already running. pid=${pid} ."
 else
 nohup java --add-opens=java.base/jdk.internal.loader=ALL-UNNAMED --add-opens=java.base/java.lang.invoke=ALL-UNNAMED --add-opens=java.base/java.lang=ALL-UNNAMED --add-opens=java.base/java.util=ALL-UNNAMED  -Dfile.encoding=UTF-8 -jar -Xmx256m -Xms256m -XX:+UnlockExperimentalVMOptions -XX:+UseZGC  $APP_PATH/$APP_NAME --spring.profiles.active=${APP_spring_profiles_active} >/dev/null 2>nohup.log &
 echo "${APP_NAME} start success"
 fi
}

#停止方法
stop(){
 is_exist
 if [ $? -eq "0" ]; then
 kill  $pid
 else
 echo "${APP_NAME} is not running"
 fi
}

#输出运行状态
status(){
 is_exist
 if [ $? -eq "0" ]; then
 echo "${APP_NAME} is running. Pid is ${pid}"
 else
 echo "${APP_NAME} is NOT running."
 fi
}

#重启
restart(){
 stop
 while true; do
         is_exist
         if [ $? -eq 1 ]; then
             # 进程不存在，可以启动了
             start
             break
         else
             # 进程还存在，等待一段时间再检查
             echo "Waiting for $APP_NAME to stop..."
             sleep 1
         fi
     done
}

#根据输入参数，选择执行对应方法，不输入则执行使用说明
case "$1" in
 "start")
 start
 ;;
 "stop")
 stop
 ;;
 "status")
 status
 ;;
 "restart")
 restart
 ;;
 *)
 usage
 ;;
esac
