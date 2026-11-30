# 使用 Ubuntu 24.04 纯净系统作为基础镜像
FROM ubuntu:22.04


ENV TZ=Asia/Shanghai
ENV JAVA_HOME=/usr/local/jdk
ENV PATH=$JAVA_HOME/bin:$PATH
ENV JAVA_TOOL_OPTIONS="-Duser.timezone=Asia/Shanghai"
# 将本地JDK21压缩包复制到容器内 /java 目录（/java是外层存放目录）
# 注意：这个压缩包必须放在【构建上下文】文件夹中和Dockerfile同级

RUN apt-get update \
    && apt-get install -y --no-install-recommends \
       fontconfig fonts-dejavu-core ca-certificates tzdata \
    && rm -rf /var/lib/apt/lists/*


COPY jdk-21.0.13.0.3_linux-x64_bin.tar.gz /java/

# 解压JDK压缩包到 /java 目录下
# -C /java/ ：指定解压目标目录为 /java
# 解压完成后删除压缩包，减小镜像体积
# mv 把解压出来带版本号的文件夹重命名为 jdk，固定路径，方便配置环境变量
RUN tar -xzf /java/jdk-21.0.13.0.3_linux-x64_bin.tar.gz -C /java/ \
    && rm /java/jdk-21.0.13.0.3_linux-x64_bin.tar.gz \
    && mv /java/jdk-21.0.13.0.3 /java/jdk

# 配置JAVA_HOME环境变量，指向JDK根目录
ENV JAVA_HOME=/java/jdk
# 将java命令目录加入系统PATH，任意位置都能调用java
ENV PATH=$JAVA_HOME/bin:$PATH

# 创建后端应用存放目录 /api
RUN mkdir -p /api
# 设置后续指令默认工作目录为 /api
WORKDIR /api

# 把上下文里的api.jar复制到容器内 /api/api.jar
COPY api.jar api.jar

# 声明容器对外暴露8080端口（仅声明，不会自动开放端口）
EXPOSE 8080

# 容器启动命令：运行springboot jar包
ENTRYPOINT ["java", "-jar", "/api/api.jar"]
