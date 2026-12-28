FROM openjdk:25
LABEL maintainer="u-monitor-admin"
WORKDIR /home/lin/app/u-monitor-admin/

# 设置时区
ENV TZ=Asia/Shanghai
RUN ln -sf /usr/share/zoneinfo/$TZ /etc/localtime && \
    echo $TZ > /etc/timezone

# 环境变量预留，允许在运行时通过 -e JAVA_OPTS 来覆盖默认值
ENV JAVA_OPTS="--add-opens=java.base/jdk.internal.loader=ALL-UNNAMED --add-opens=java.base/java.lang.invoke=ALL-UNNAMED --add-opens=java.base/java.lang=ALL-UNNAMED --add-opens=java.base/java.util=ALL-UNNAMED -Duser.timezone=GMT+08"

# 使用环境变量来动态设置JVM参数
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar u-monitor-admin.jar"]