#set($symbol_dollar = '$')
FROM eclipse-temurin:25-jre
LABEL maintainer="${artifactId}"
WORKDIR /home/lin/app/${artifactId}/
ARG JAR_FILE=target/${artifactId}.jar

# 设置时区
ENV TZ=Asia/Shanghai
RUN ln -sf /usr/share/zoneinfo/${symbol_dollar}TZ /etc/localtime && \
    echo ${symbol_dollar}TZ > /etc/timezone

# 环境变量预留，允许在运行时通过 -e JAVA_OPTS 来覆盖默认值
ENV JAVA_OPTS="--add-opens=java.base/jdk.internal.loader=ALL-UNNAMED --add-opens=java.base/java.lang.invoke=ALL-UNNAMED --add-opens=java.base/java.lang=ALL-UNNAMED --add-opens=java.base/java.util=ALL-UNNAMED -Duser.timezone=GMT+08"

# 使用环境变量来动态设置JVM参数
COPY ${symbol_dollar}{JAR_FILE} app.jar
ENTRYPOINT ["sh", "-c", "exec java ${symbol_dollar}JAVA_OPTS -jar app.jar"]
