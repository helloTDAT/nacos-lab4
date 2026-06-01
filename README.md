# 实验四：基于 Nacos 的微服务治理与动态配置

本项目用于完成《软件服务工程》实验四。项目包含两个 Spring Boot 微服务：

- `service-provider`：服务提供者，端口 `8081`，提供 `GET /api/provider/hello`
- `service-consumer`：服务消费者，端口 `8082`，通过 Nacos 服务发现调用 `service-provider`

Nacos 使用 Docker Compose 单机部署，端口为 `8848`。

## 一、环境要求

- Windows 11
- Docker Desktop
- JDK 17 或更高版本
- Maven 3.9+

当前项目使用 Java 17 编译目标，本机 JDK 23 也可以运行。

## 二、启动 Nacos

先启动 Docker Desktop，然后在 PowerShell 中进入项目目录：

```powershell
cd D:\vibeCoding\project\nacos-lab4
docker compose up -d
docker ps
```

浏览器打开：

```text
http://localhost:8848/nacos
```

默认账号密码：

```text
nacos / nacos
```

## 三、在 Nacos 中添加配置

进入 Nacos 控制台后，点击“配置管理” -> “配置列表” -> 右侧加号，新建两个配置。

### 1. service-provider.yaml

- Data ID：`service-provider.yaml`
- Group：`DEFAULT_GROUP`
- 配置格式：`YAML`
- 配置内容：

```yaml
lab:
  provider:
    message: Hello from Nacos provider config
```

### 2. service-consumer.yaml

- Data ID：`service-consumer.yaml`
- Group：`DEFAULT_GROUP`
- 配置格式：`YAML`
- 配置内容：

```yaml
lab:
  consumer:
    prefix: Hello from Nacos consumer config
```

## 四、编译项目

```powershell
cd D:\vibeCoding\project\nacos-lab4
mvn clean package
```

编译成功后，两个模块会分别生成 jar：

- `service-provider\target\service-provider-0.0.1-SNAPSHOT.jar`
- `service-consumer\target\service-consumer-0.0.1-SNAPSHOT.jar`

## 五、启动两个微服务

打开第一个 PowerShell 窗口，启动服务提供者：

```powershell
cd D:\vibeCoding\project\nacos-lab4
java -jar .\service-provider\target\service-provider-0.0.1-SNAPSHOT.jar
```

打开第二个 PowerShell 窗口，启动服务消费者：

```powershell
cd D:\vibeCoding\project\nacos-lab4
java -jar .\service-consumer\target\service-consumer-0.0.1-SNAPSHOT.jar
```

启动成功后，回到 Nacos 控制台，进入“服务管理” -> “服务列表”，应能看到：

- `service-provider`，健康实例数为 `1`
- `service-consumer`，健康实例数为 `1`

## 六、验证服务调用

打开新的 PowerShell 窗口，直接调用服务提供者：

```powershell
Invoke-RestMethod http://localhost:8081/api/provider/hello
```

应看到类似结果：

```text
service : service-provider
message : Hello from Nacos provider config
time    : 2026-06-01T18:00:00
```

调用服务消费者：

```powershell
Invoke-RestMethod http://localhost:8082/api/consumer/hello
```

应看到消费者返回内容中包含 provider 的返回数据，说明服务消费者已通过 Nacos 服务发现调用服务提供者。

## 七、验证动态配置刷新

不停止 `service-provider` 和 `service-consumer`。

在 Nacos 控制台修改 `service-provider.yaml`：

```yaml
lab:
  provider:
    message: Provider message changed without restart
```

点击“发布”。等待几秒后再次调用：

```powershell
Invoke-RestMethod http://localhost:8082/api/consumer/hello
```

返回结果中的 provider message 应变为：

```text
Provider message changed without restart
```

也可以继续修改 `service-consumer.yaml`：

```yaml
lab:
  consumer:
    prefix: Consumer prefix changed without restart
```

再次调用：

```powershell
Invoke-RestMethod http://localhost:8082/api/consumer/hello
```

返回结果中的 `prefix` 应同步变化。

## 八、实验报告截图清单

建议把以下截图放入实验报告：

1. `docker ps` 或 Docker Desktop 截图，证明 Nacos 容器已启动。
2. Nacos 控制台首页截图。
3. Nacos 配置列表截图，展示 `service-provider.yaml` 和 `service-consumer.yaml`。
4. `service-provider` 启动终端截图，能看到 `Tomcat started on port 8081` 或服务启动成功信息。
5. `service-consumer` 启动终端截图，能看到 `Tomcat started on port 8082` 或服务启动成功信息。
6. Nacos 服务列表截图，展示 `service-provider` 和 `service-consumer` 的健康实例数为 `1`。
7. 调用 `http://localhost:8081/api/provider/hello` 的结果截图。
8. 调用 `http://localhost:8082/api/consumer/hello` 的结果截图，证明消费者成功调用提供者。
9. 修改 Nacos 配置前的配置内容截图。
10. 修改配置后，不重启服务，再次调用消费者 API 的结果截图，证明动态配置已刷新。

## 九、知识点总结参考

报告中可以总结这些知识点：

- Nacos 同时提供服务注册发现和配置中心能力。
- 服务提供者启动后将自身实例信息注册到 Nacos。
- 服务消费者通过服务名 `service-provider` 发现并调用服务提供者，不需要写死 provider 的 IP 和端口。
- `@LoadBalanced RestTemplate` 可以基于服务名完成客户端负载均衡调用。
- Nacos 配置中心通过 Data ID 管理配置，本实验中 Data ID 分别为 `service-provider.yaml` 和 `service-consumer.yaml`。
- `spring.config.import: optional:nacos:xxx.yaml` 用于从 Nacos 加载指定 Data ID 的配置。
- `@RefreshScope` 配合 Nacos Config 可以在不重启应用的情况下刷新配置属性。

## 十、停止实验环境

停止两个 Java 服务后，关闭 Nacos：

```powershell
cd D:\vibeCoding\project\nacos-lab4
docker compose down
```
