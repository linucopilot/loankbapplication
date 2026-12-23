# loankbapplication

Spring Boot 3.5 · Java 21 · MyBatis (XML) · Oracle (JNDI) · WAR on external Tomcat 10.1+

## Build
    mvn clean package          # -> target/loankb.war

## Deploy (external Tomcat 10.1+ on JDK 21)
1. Copy `ojdbc11.jar` to `$CATALINA_HOME/lib/`
2. Edit the password in `src/main/webapp/META-INF/context.xml` (or move the Resource to Tomcat's conf)
3. Copy `target/loankb.war` to `$CATALINA_HOME/webapps/`
4. Check: http://localhost:8080/loankb/api/health  and  /api/health/db

## Local run (no Tomcat)
    DB_PASSWORD=... mvn spring-boot:run -Dspring-boot.run.profiles=local
In IntelliJ, enable "Include dependencies with 'Provided' scope" in the run configuration.

## Layout
    kh.com.loankb.app
      LoankbApplication        main + @MapperScan
      ServletInitializer       WAR bootstrap
      <feature>/mapper         MyBatis interfaces   (XML in resources/mapper)
