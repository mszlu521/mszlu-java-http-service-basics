# 来源与依赖声明

正文、练习代码及合成 JSON 为本站编写，不包含第三方课程摘录、真实客户数据或外部图片。依赖的来源与许可证列于下表；本说明不额外授予第三方转售权。

源码 ZIP 只分发本项目文本和 Maven 坐标，不包含依赖 JAR、JDK、Maven 二进制。构建时由 Maven 仓库解析第三方依赖。若另外分发 target 下的 Boot JAR，需按其所含组件许可证保留相应声明。

## 构建依据

pom.xml 固定 Spring Boot parent 3.5.7，JDK21。DEPENDENCIES.txt 为本机 Maven 3.9.10 运行 dependency:list 的实际结果（含测试依赖），不是手填版本表。命令：

```text
mvn -B -ntp dependency:list "-DincludeScope=test" "-Dsort=true" "-DoutputFile=DEPENDENCIES.txt"
```

下表列出 Maven 依赖 POM 声明的许可证；声明缺失时沿 parent POM 查找。最后一列给出对应来源。该列表便于查阅依赖声明，不代表漏洞扫描或商标检查结果。

| 依赖坐标 | POM声明许可证 | 声明POM |
| --- | --- | --- |
| ch.qos.logback:logback-classic:1.5.20 | [Eclipse Public License - v 1.0](http://www.eclipse.org/legal/epl-v10.html) / [GNU Lesser General Public License](http://www.gnu.org/licenses/old-licenses/lgpl-2.1.html) | ch.qos.logback:logback-parent:1.5.20 |
| ch.qos.logback:logback-core:1.5.20 | [Eclipse Public License - v 1.0](http://www.eclipse.org/legal/epl-v10.html) / [GNU Lesser General Public License](http://www.gnu.org/licenses/old-licenses/lgpl-2.1.html) | ch.qos.logback:logback-parent:1.5.20 |
| com.fasterxml.jackson.core:jackson-annotations:2.19.2 | [The Apache Software License, Version 2.0](https://www.apache.org/licenses/LICENSE-2.0.txt) | com.fasterxml.jackson.core:jackson-annotations:2.19.2 |
| com.fasterxml.jackson.core:jackson-core:2.19.2 | [The Apache Software License, Version 2.0](https://www.apache.org/licenses/LICENSE-2.0.txt) | com.fasterxml.jackson.core:jackson-core:2.19.2 |
| com.fasterxml.jackson.core:jackson-databind:2.19.2 | [The Apache Software License, Version 2.0](https://www.apache.org/licenses/LICENSE-2.0.txt) | com.fasterxml.jackson.core:jackson-databind:2.19.2 |
| com.fasterxml.jackson.datatype:jackson-datatype-jdk8:2.19.2 | [The Apache Software License, Version 2.0](http://www.apache.org/licenses/LICENSE-2.0.txt) | com.fasterxml.jackson:jackson-base:2.19.2 |
| com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.19.2 | [The Apache Software License, Version 2.0](http://www.apache.org/licenses/LICENSE-2.0.txt) | com.fasterxml.jackson:jackson-base:2.19.2 |
| com.fasterxml.jackson.module:jackson-module-parameter-names:2.19.2 | [The Apache Software License, Version 2.0](http://www.apache.org/licenses/LICENSE-2.0.txt) | com.fasterxml.jackson:jackson-base:2.19.2 |
| com.fasterxml:classmate:1.7.1 | [Apache License, Version 2.0](https://www.apache.org/licenses/LICENSE-2.0.txt) | com.fasterxml:classmate:1.7.1 |
| com.jayway.jsonpath:json-path:2.9.0 | [The Apache Software License, Version 2.0](https://www.apache.org/licenses/LICENSE-2.0.txt) | com.jayway.jsonpath:json-path:2.9.0 |
| com.vaadin.external.google:android-json:0.0.20131108.vaadin1 | [Apache License 2.0](http://www.apache.org/licenses/LICENSE-2.0) | com.vaadin.external.google:android-json:0.0.20131108.vaadin1 |
| io.micrometer:micrometer-commons:1.15.5 | [The Apache Software License, Version 2.0](http://www.apache.org/licenses/LICENSE-2.0.txt) | io.micrometer:micrometer-commons:1.15.5 |
| io.micrometer:micrometer-observation:1.15.5 | [The Apache Software License, Version 2.0](http://www.apache.org/licenses/LICENSE-2.0.txt) | io.micrometer:micrometer-observation:1.15.5 |
| jakarta.activation:jakarta.activation-api:2.1.4 | [EDL 1.0](http://www.eclipse.org/org/documents/edl-v10.php) | jakarta.activation:jakarta.activation-api:2.1.4 |
| jakarta.annotation:jakarta.annotation-api:2.1.1 | [EPL 2.0](http://www.eclipse.org/legal/epl-2.0) / [GPL2 w/ CPE](https://www.gnu.org/software/classpath/license.html) | jakarta.annotation:jakarta.annotation-api:2.1.1 |
| jakarta.validation:jakarta.validation-api:3.0.2 | [Apache License 2.0](http://www.apache.org/licenses/LICENSE-2.0.txt) | jakarta.validation:jakarta.validation-api:3.0.2 |
| jakarta.xml.bind:jakarta.xml.bind-api:4.0.4 | [Eclipse Distribution License - v 1.0](http://www.eclipse.org/org/documents/edl-v10.php) | jakarta.xml.bind:jakarta.xml.bind-api-parent:4.0.4 |
| net.bytebuddy:byte-buddy-agent:1.17.8 | [Apache License, Version 2.0](https://www.apache.org/licenses/LICENSE-2.0.txt) | net.bytebuddy:byte-buddy-parent:1.17.8 |
| net.bytebuddy:byte-buddy:1.17.8 | [Apache License, Version 2.0](https://www.apache.org/licenses/LICENSE-2.0.txt) | net.bytebuddy:byte-buddy-parent:1.17.8 |
| net.minidev:accessors-smart:2.5.2 | [The Apache Software License, Version 2.0](http://www.apache.org/licenses/LICENSE-2.0.txt) | net.minidev:accessors-smart:2.5.2 |
| net.minidev:json-smart:2.5.2 | [The Apache Software License, Version 2.0](http://www.apache.org/licenses/LICENSE-2.0.txt) | net.minidev:json-smart:2.5.2 |
| org.apache.logging.log4j:log4j-api:2.24.3 | [Apache-2.0](https://www.apache.org/licenses/LICENSE-2.0.txt) | org.apache.logging.log4j:log4j-api:2.24.3 |
| org.apache.logging.log4j:log4j-to-slf4j:2.24.3 | [Apache-2.0](https://www.apache.org/licenses/LICENSE-2.0.txt) | org.apache.logging.log4j:log4j-to-slf4j:2.24.3 |
| org.apache.tomcat.embed:tomcat-embed-core:10.1.48 | [Apache License, Version 2.0](http://www.apache.org/licenses/LICENSE-2.0.txt) | org.apache.tomcat.embed:tomcat-embed-core:10.1.48 |
| org.apache.tomcat.embed:tomcat-embed-el:10.1.48 | [Apache License, Version 2.0](http://www.apache.org/licenses/LICENSE-2.0.txt) | org.apache.tomcat.embed:tomcat-embed-el:10.1.48 |
| org.apache.tomcat.embed:tomcat-embed-websocket:10.1.48 | [Apache License, Version 2.0](http://www.apache.org/licenses/LICENSE-2.0.txt) | org.apache.tomcat.embed:tomcat-embed-websocket:10.1.48 |
| org.apiguardian:apiguardian-api:1.1.2 | [The Apache License, Version 2.0](http://www.apache.org/licenses/LICENSE-2.0.txt) | org.apiguardian:apiguardian-api:1.1.2 |
| org.assertj:assertj-core:3.27.6 | [Apache-2.0](https://www.apache.org/licenses/LICENSE-2.0.txt) | org.assertj:assertj-core:3.27.6 |
| org.awaitility:awaitility:4.2.2 | [Apache 2.0](http://www.apache.org/licenses/LICENSE-2.0.txt) | org.awaitility:awaitility-parent:4.2.2 |
| org.hamcrest:hamcrest:3.0 | [BSD-3-Clause](https://raw.githubusercontent.com/hamcrest/JavaHamcrest/master/LICENSE) | org.hamcrest:hamcrest:3.0 |
| org.hibernate.validator:hibernate-validator:8.0.3.Final | [Apache License 2.0](https://www.apache.org/licenses/LICENSE-2.0.txt) | org.hibernate.validator:hibernate-validator:8.0.3.Final |
| org.jboss.logging:jboss-logging:3.6.1.Final | [Apache License 2.0](https://repository.jboss.org/licenses/apache-2.0.txt) | org.jboss.logging:jboss-logging:3.6.1.Final |
| org.junit.jupiter:junit-jupiter-api:5.12.2 | [Eclipse Public License v2.0](https://www.eclipse.org/legal/epl-v20.html) | org.junit.jupiter:junit-jupiter-api:5.12.2 |
| org.junit.jupiter:junit-jupiter-engine:5.12.2 | [Eclipse Public License v2.0](https://www.eclipse.org/legal/epl-v20.html) | org.junit.jupiter:junit-jupiter-engine:5.12.2 |
| org.junit.jupiter:junit-jupiter-params:5.12.2 | [Eclipse Public License v2.0](https://www.eclipse.org/legal/epl-v20.html) | org.junit.jupiter:junit-jupiter-params:5.12.2 |
| org.junit.jupiter:junit-jupiter:5.12.2 | [Eclipse Public License v2.0](https://www.eclipse.org/legal/epl-v20.html) | org.junit.jupiter:junit-jupiter:5.12.2 |
| org.junit.platform:junit-platform-commons:1.12.2 | [Eclipse Public License v2.0](https://www.eclipse.org/legal/epl-v20.html) | org.junit.platform:junit-platform-commons:1.12.2 |
| org.junit.platform:junit-platform-engine:1.12.2 | [Eclipse Public License v2.0](https://www.eclipse.org/legal/epl-v20.html) | org.junit.platform:junit-platform-engine:1.12.2 |
| org.mockito:mockito-core:5.17.0 | [MIT](https://opensource.org/licenses/MIT) | org.mockito:mockito-core:5.17.0 |
| org.mockito:mockito-junit-jupiter:5.17.0 | [MIT](https://opensource.org/licenses/MIT) | org.mockito:mockito-junit-jupiter:5.17.0 |
| org.objenesis:objenesis:3.3 | [Apache License, Version 2.0](http://www.apache.org/licenses/LICENSE-2.0.txt) | org.objenesis:objenesis-parent:3.3 |
| org.opentest4j:opentest4j:1.3.0 | [The Apache License, Version 2.0](https://www.apache.org/licenses/LICENSE-2.0.txt) | org.opentest4j:opentest4j:1.3.0 |
| org.ow2.asm:asm:9.7.1 | [BSD-3-Clause](https://asm.ow2.io/license.html) | org.ow2.asm:asm:9.7.1 |
| org.skyscreamer:jsonassert:1.5.3 | [The Apache Software License, Version 2.0](http://www.apache.org/licenses/LICENSE-2.0.txt) | org.skyscreamer:jsonassert:1.5.3 |
| org.slf4j:jul-to-slf4j:2.0.17 | [MIT](https://opensource.org/license/mit) | org.slf4j:slf4j-bom:2.0.17 |
| org.slf4j:slf4j-api:2.0.17 | [MIT](https://opensource.org/license/mit) | org.slf4j:slf4j-bom:2.0.17 |
| org.springframework.boot:spring-boot-autoconfigure:3.5.7 | [Apache License, Version 2.0](https://www.apache.org/licenses/LICENSE-2.0) | org.springframework.boot:spring-boot-autoconfigure:3.5.7 |
| org.springframework.boot:spring-boot-starter-json:3.5.7 | [Apache License, Version 2.0](https://www.apache.org/licenses/LICENSE-2.0) | org.springframework.boot:spring-boot-starter-json:3.5.7 |
| org.springframework.boot:spring-boot-starter-logging:3.5.7 | [Apache License, Version 2.0](https://www.apache.org/licenses/LICENSE-2.0) | org.springframework.boot:spring-boot-starter-logging:3.5.7 |
| org.springframework.boot:spring-boot-starter-test:3.5.7 | [Apache License, Version 2.0](https://www.apache.org/licenses/LICENSE-2.0) | org.springframework.boot:spring-boot-starter-test:3.5.7 |
| org.springframework.boot:spring-boot-starter-tomcat:3.5.7 | [Apache License, Version 2.0](https://www.apache.org/licenses/LICENSE-2.0) | org.springframework.boot:spring-boot-starter-tomcat:3.5.7 |
| org.springframework.boot:spring-boot-starter-validation:3.5.7 | [Apache License, Version 2.0](https://www.apache.org/licenses/LICENSE-2.0) | org.springframework.boot:spring-boot-starter-validation:3.5.7 |
| org.springframework.boot:spring-boot-starter-web:3.5.7 | [Apache License, Version 2.0](https://www.apache.org/licenses/LICENSE-2.0) | org.springframework.boot:spring-boot-starter-web:3.5.7 |
| org.springframework.boot:spring-boot-starter:3.5.7 | [Apache License, Version 2.0](https://www.apache.org/licenses/LICENSE-2.0) | org.springframework.boot:spring-boot-starter:3.5.7 |
| org.springframework.boot:spring-boot-test-autoconfigure:3.5.7 | [Apache License, Version 2.0](https://www.apache.org/licenses/LICENSE-2.0) | org.springframework.boot:spring-boot-test-autoconfigure:3.5.7 |
| org.springframework.boot:spring-boot-test:3.5.7 | [Apache License, Version 2.0](https://www.apache.org/licenses/LICENSE-2.0) | org.springframework.boot:spring-boot-test:3.5.7 |
| org.springframework.boot:spring-boot:3.5.7 | [Apache License, Version 2.0](https://www.apache.org/licenses/LICENSE-2.0) | org.springframework.boot:spring-boot:3.5.7 |
| org.springframework:spring-aop:6.2.12 | [Apache License, Version 2.0](https://www.apache.org/licenses/LICENSE-2.0) | org.springframework:spring-aop:6.2.12 |
| org.springframework:spring-beans:6.2.12 | [Apache License, Version 2.0](https://www.apache.org/licenses/LICENSE-2.0) | org.springframework:spring-beans:6.2.12 |
| org.springframework:spring-context:6.2.12 | [Apache License, Version 2.0](https://www.apache.org/licenses/LICENSE-2.0) | org.springframework:spring-context:6.2.12 |
| org.springframework:spring-core:6.2.12 | [Apache License, Version 2.0](https://www.apache.org/licenses/LICENSE-2.0) | org.springframework:spring-core:6.2.12 |
| org.springframework:spring-expression:6.2.12 | [Apache License, Version 2.0](https://www.apache.org/licenses/LICENSE-2.0) | org.springframework:spring-expression:6.2.12 |
| org.springframework:spring-jcl:6.2.12 | [Apache License, Version 2.0](https://www.apache.org/licenses/LICENSE-2.0) | org.springframework:spring-jcl:6.2.12 |
| org.springframework:spring-test:6.2.12 | [Apache License, Version 2.0](https://www.apache.org/licenses/LICENSE-2.0) | org.springframework:spring-test:6.2.12 |
| org.springframework:spring-web:6.2.12 | [Apache License, Version 2.0](https://www.apache.org/licenses/LICENSE-2.0) | org.springframework:spring-web:6.2.12 |
| org.springframework:spring-webmvc:6.2.12 | [Apache License, Version 2.0](https://www.apache.org/licenses/LICENSE-2.0) | org.springframework:spring-webmvc:6.2.12 |
| org.xmlunit:xmlunit-core:2.10.4 | [The Apache Software License, Version 2.0](http://www.apache.org/licenses/LICENSE-2.0.txt) | org.xmlunit:xmlunit-parent:2.10.4 |
| org.yaml:snakeyaml:2.4 | [Apache License, Version 2.0](http://www.apache.org/licenses/LICENSE-2.0.txt) | org.yaml:snakeyaml:2.4 |

## 技术资料

源码与测试展示本课程的实际行为。以下是相关技术的官方文档入口：

- [Spring Boot 3.5 文档](https://docs.spring.io/spring-boot/3.5/)：项目配置、MVC、测试与依赖管理。
- [Java 21 String](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/String.html)：length、codePointCount、strip。
- [Jakarta Bean Validation 3.0](https://jakarta.ee/specifications/bean-validation/3.0/)：NotBlank、Size。
- [Jackson 2.19 javadoc](https://javadoc.io/doc/com.fasterxml.jackson.core/jackson-databind/2.19.2/)：DeserializationFeature、CoercionConfig。
- [curl manpage](https://curl.se/docs/manpage.html)：data-binary、max-time、fail-with-body。

